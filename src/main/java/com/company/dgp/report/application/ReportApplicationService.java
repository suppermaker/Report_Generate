package com.company.dgp.report.application;

import com.company.dgp.common.exception.BusinessException;
import com.company.dgp.common.result.PageResult;
import com.company.dgp.file.application.FileFacade;
import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportExportFormat;
import com.company.dgp.report.domain.ReportStatus;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportCreateCommand;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportQueryRequest;
import com.company.dgp.report.dto.ReportResponse;
import com.company.dgp.report.dto.ReportVersionCreateCommand;
import com.company.dgp.report.dto.ReportVersionFilesCommand;
import com.company.dgp.report.dto.ReportVersionResponse;
import com.company.dgp.report.repository.ReportRepository;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;

@Service
public class ReportApplicationService implements ReportFacade {

    private static final Set<String> VALID_REPORT_STATUSES = Set.of(
            ReportStatus.DRAFT,
            ReportStatus.SUBMITTED,
            ReportStatus.GENERATING,
            ReportStatus.KNOWLEDGE_RETRIEVING,
            ReportStatus.AGENT_PROCESSING,
            ReportStatus.RENDERING,
            ReportStatus.REVIEWING,
            ReportStatus.COMPLETED,
            ReportStatus.FAILED,
            ReportStatus.RETRYING,
            ReportStatus.ARCHIVED,
            ReportStatus.DELETED
    );

    private final ReportRepository reportRepository;
    private final FileFacade fileFacade;

    public ReportApplicationService(ReportRepository reportRepository, FileFacade fileFacade) {
        this.reportRepository = reportRepository;
        this.fileFacade = fileFacade;
    }

    @Override
    @Transactional
    public ReportDetailResponse createDraftReport(ReportCreateCommand command) {
        validateCreateCommand(command);
        Report report = new Report();
        report.setReportCode(defaultIfBlank(command.reportCode(), nextReportCode()));
        report.setReportName(command.reportName());
        report.setReportType(command.reportType());
        report.setProjectId(command.projectId());
        report.setTemplateId(command.templateId());
        report.setStatus(ReportStatus.DRAFT);
        report.setDescription(command.description());
        report.setCreatedBy(command.createdBy());
        report.setUpdatedBy(command.createdBy());
        reportRepository.save(report);

        ReportVersion version = buildVersion(new ReportVersionCreateCommand(
                report.getId(),
                defaultIfBlank(command.versionNo(), "1.0"),
                command.projectId(),
                command.templateId(),
                command.templateVersionNo(),
                command.generateParamsJson(),
                command.createdBy()
        ));
        reportRepository.saveVersion(version);
        report.setCurrentVersionId(version.getId());
        reportRepository.updateCurrentVersion(report.getId(), version.getId(), command.createdBy());
        return new ReportDetailResponse(ReportResponse.from(report), ReportVersionResponse.from(version));
    }

    @Override
    @Transactional
    public ReportVersionResponse createVersion(ReportVersionCreateCommand command) {
        validateVersionCreateCommand(command);
        Report report = findReport(command.reportId());
        ReportVersion version = buildVersion(command);
        reportRepository.saveVersion(version);
        reportRepository.updateCurrentVersion(report.getId(), version.getId(), command.createdBy());
        return ReportVersionResponse.from(version);
    }

    @Override
    public PageResult<ReportResponse> pageReports(ReportQueryRequest request, int pageNum, int pageSize) {
        ReportQueryRequest normalizedRequest = request == null
                ? new ReportQueryRequest(null, null, null, null, null, null)
                : request;
        PageHelper.startPage(pageNum, pageSize);
        List<Report> reports = reportRepository.findByCondition(normalizedRequest);
        PageInfo<Report> pageInfo = new PageInfo<>(reports);
        List<ReportResponse> records = reports.stream()
                .map(ReportResponse::from)
                .toList();
        return PageResult.of(records, pageInfo.getTotal(), pageNum, pageSize);
    }

    @Override
    public ReportDetailResponse getReport(Long reportId) {
        Report report = findReport(reportId);
        ReportVersion currentVersion = findCurrentVersion(report);
        return new ReportDetailResponse(ReportResponse.from(report), ReportVersionResponse.from(currentVersion));
    }

    @Override
    public List<ReportVersionResponse> listVersions(Long reportId) {
        findReport(reportId);
        return reportRepository.findVersions(reportId).stream()
                .map(ReportVersionResponse::from)
                .toList();
    }

    @Override
    public ReportAccessUrlResponse generatePreviewUrl(Long reportId, int expireSeconds) {
        ReportVersion currentVersion = findCurrentVersion(findReport(reportId));
        Long fileId = currentVersion.getPreviewFileId() == null
                ? currentVersion.getPdfFileId()
                : currentVersion.getPreviewFileId();
        if (fileId == null) {
            throw new BusinessException(4044, "report preview file not found");
        }
        String url = fileFacade.generateDownloadUrl(fileId, Duration.ofSeconds(expireSeconds));
        return new ReportAccessUrlResponse(
                url,
                expireSeconds,
                "PREVIEW",
                currentVersion.getPreviewFileId() == null ? ReportExportFormat.PDF : "PREVIEW",
                OffsetDateTime.now().plusSeconds(expireSeconds)
        );
    }

    @Override
    public ReportAccessUrlResponse generateDownloadUrl(Long reportId, String format, int expireSeconds) {
        String normalizedFormat = normalizeFormat(format);
        ReportVersion currentVersion = findCurrentVersion(findReport(reportId));
        Long fileId = fileIdForFormat(currentVersion, normalizedFormat);
        if (fileId == null) {
            throw new BusinessException(4045, "report file not found");
        }
        String url = fileFacade.generateDownloadUrl(fileId, Duration.ofSeconds(expireSeconds));
        return new ReportAccessUrlResponse(
                url,
                expireSeconds,
                "DOWNLOAD",
                normalizedFormat,
                OffsetDateTime.now().plusSeconds(expireSeconds)
        );
    }

    @Override
    public void updateReportStatus(Long reportId, String status, Long updatedBy) {
        findReport(reportId);
        validateStatus(status);
        reportRepository.updateStatus(reportId, status, updatedBy);
    }

    @Override
    public void updateVersionStatus(Long versionId, String status, String failureReason, Long updatedBy) {
        findVersion(versionId);
        validateStatus(status);
        reportRepository.updateVersionStatus(versionId, status, failureReason, updatedBy);
    }

    @Override
    public void updateVersionFiles(ReportVersionFilesCommand command) {
        if (command == null || command.versionId() == null) {
            throw new BusinessException(4001, "report version id is required");
        }
        findVersion(command.versionId());
        reportRepository.updateVersionFiles(
                command.versionId(),
                command.wordFileId(),
                command.pdfFileId(),
                command.markdownFileId(),
                command.previewFileId(),
                command.updatedBy()
        );
    }

    @Override
    public void setCurrentVersion(Long reportId, Long versionId, Long updatedBy) {
        Report report = findReport(reportId);
        ReportVersion version = findVersion(versionId);
        if (!report.getId().equals(version.getReportId())) {
            throw new BusinessException(4001, "report version does not belong to report");
        }
        reportRepository.updateCurrentVersion(reportId, versionId, updatedBy);
    }

    @Override
    @Transactional
    public void delete(Long reportId, Long deletedBy) {
        findReport(reportId);
        reportRepository.delete(reportId, deletedBy);
    }

    private void validateCreateCommand(ReportCreateCommand command) {
        if (command == null) {
            throw new BusinessException(4001, "report create command is required");
        }
        if (isBlank(command.reportName())) {
            throw new BusinessException(4001, "report name is required");
        }
        if (isBlank(command.reportType())) {
            throw new BusinessException(4001, "report type is required");
        }
    }

    private void validateVersionCreateCommand(ReportVersionCreateCommand command) {
        if (command == null || command.reportId() == null) {
            throw new BusinessException(4001, "report id is required");
        }
        if (isBlank(command.versionNo())) {
            throw new BusinessException(4001, "report version no is required");
        }
    }

    private ReportVersion buildVersion(ReportVersionCreateCommand command) {
        ReportVersion version = new ReportVersion();
        version.setReportId(command.reportId());
        version.setVersionNo(defaultIfBlank(command.versionNo(), "1.0"));
        version.setStatus(ReportStatus.DRAFT);
        version.setProjectId(command.projectId());
        version.setTemplateId(command.templateId());
        version.setTemplateVersionNo(command.templateVersionNo());
        version.setGenerateParamsJson(command.generateParamsJson());
        version.setCreatedBy(command.createdBy());
        version.setUpdatedBy(command.createdBy());
        return version;
    }

    private Report findReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(4044, "report not found"));
    }

    private ReportVersion findVersion(Long versionId) {
        return reportRepository.findVersionById(versionId)
                .orElseThrow(() -> new BusinessException(4045, "report version not found"));
    }

    private ReportVersion findCurrentVersion(Report report) {
        if (report.getCurrentVersionId() == null) {
            throw new BusinessException(4045, "report current version not found");
        }
        ReportVersion currentVersion = reportRepository.findVersionById(report.getCurrentVersionId())
                .orElseThrow(() -> new BusinessException(4045, "report current version not found"));
        if (!report.getId().equals(currentVersion.getReportId())) {
            throw new BusinessException(4045, "report current version not found");
        }
        return currentVersion;
    }

    private String normalizeFormat(String format) {
        if (format == null || format.isBlank()) {
            return ReportExportFormat.PDF;
        }
        String normalizedFormat = format.toUpperCase(Locale.ROOT);
        if (!ReportExportFormat.PDF.equals(normalizedFormat)
                && !ReportExportFormat.DOCX.equals(normalizedFormat)
                && !ReportExportFormat.MARKDOWN.equals(normalizedFormat)) {
            throw new BusinessException(4001, "report format is invalid");
        }
        return normalizedFormat;
    }

    private void validateStatus(String status) {
        if (isBlank(status)) {
            throw new BusinessException(4001, "report status is required");
        }
        if (!VALID_REPORT_STATUSES.contains(status)) {
            throw new BusinessException(4001, "report status is invalid");
        }
    }

    private Long fileIdForFormat(ReportVersion version, String format) {
        if (ReportExportFormat.PDF.equals(format)) {
            return version.getPdfFileId();
        }
        if (ReportExportFormat.DOCX.equals(format)) {
            return version.getWordFileId();
        }
        return version.getMarkdownFileId();
    }

    private String nextReportCode() {
        return "R" + java.util.UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT);
    }

    private String defaultIfBlank(String value, String defaultValue) {
        return isBlank(value) ? defaultValue : value;
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
