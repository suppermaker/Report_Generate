package com.company.dgp.report.application;

import com.company.dgp.common.exception.BusinessException;
import com.company.dgp.common.result.PageResult;
import com.company.dgp.file.application.FileFacade;
import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportExportFormat;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportQueryRequest;
import com.company.dgp.report.dto.ReportResponse;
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

@Service
public class ReportApplicationService implements ReportFacade {

    private final ReportRepository reportRepository;
    private final FileFacade fileFacade;

    public ReportApplicationService(ReportRepository reportRepository, FileFacade fileFacade) {
        this.reportRepository = reportRepository;
        this.fileFacade = fileFacade;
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
    @Transactional
    public void delete(Long reportId, Long deletedBy) {
        findReport(reportId);
        reportRepository.delete(reportId, deletedBy);
    }

    private Report findReport(Long reportId) {
        return reportRepository.findById(reportId)
                .orElseThrow(() -> new BusinessException(4044, "report not found"));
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

    private Long fileIdForFormat(ReportVersion version, String format) {
        if (ReportExportFormat.PDF.equals(format)) {
            return version.getPdfFileId();
        }
        if (ReportExportFormat.DOCX.equals(format)) {
            return version.getWordFileId();
        }
        return version.getMarkdownFileId();
    }
}
