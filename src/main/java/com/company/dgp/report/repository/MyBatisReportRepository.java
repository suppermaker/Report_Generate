package com.company.dgp.report.repository;

import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportQueryRequest;
import com.company.dgp.report.mapper.ReportMapper;
import com.company.dgp.report.mapper.ReportVersionMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public class MyBatisReportRepository implements ReportRepository {

    private final ReportMapper reportMapper;
    private final ReportVersionMapper reportVersionMapper;

    public MyBatisReportRepository(ReportMapper reportMapper, ReportVersionMapper reportVersionMapper) {
        this.reportMapper = reportMapper;
        this.reportVersionMapper = reportVersionMapper;
    }

    @Override
    public Report save(Report report) {
        reportMapper.insert(report);
        return report;
    }

    @Override
    public ReportVersion saveVersion(ReportVersion version) {
        reportVersionMapper.insert(version);
        return version;
    }

    @Override
    public Optional<Report> findById(Long id) {
        return Optional.ofNullable(reportMapper.selectById(id));
    }

    @Override
    public List<Report> findByCondition(ReportQueryRequest request) {
        return reportMapper.selectByCondition(
                request.reportType(),
                request.status(),
                request.createdBy(),
                request.startTime(),
                request.endTime(),
                request.keyword()
        );
    }

    @Override
    public Optional<ReportVersion> findVersionById(Long id) {
        return Optional.ofNullable(reportVersionMapper.selectById(id));
    }

    @Override
    public List<ReportVersion> findVersions(Long reportId) {
        return reportVersionMapper.selectByReportId(reportId);
    }

    @Override
    public void updateCurrentVersion(Long reportId, Long currentVersionId, Long updatedBy) {
        reportMapper.updateCurrentVersion(reportId, currentVersionId, updatedBy);
    }

    @Override
    public void updateStatus(Long reportId, String status, Long updatedBy) {
        reportMapper.updateStatus(reportId, status, updatedBy);
    }

    @Override
    public void updateVersionStatus(Long versionId, String status, String failureReason, Long updatedBy) {
        reportVersionMapper.updateStatus(versionId, status, failureReason, updatedBy);
    }

    @Override
    public void updateVersionFiles(Long versionId, Long wordFileId, Long pdfFileId, Long markdownFileId, Long previewFileId, Long updatedBy) {
        reportVersionMapper.updateFiles(versionId, wordFileId, pdfFileId, markdownFileId, previewFileId, updatedBy);
    }

    @Override
    public void delete(Long reportId, Long deletedBy) {
        reportMapper.logicalDelete(reportId, deletedBy);
        reportVersionMapper.logicalDeleteByReportId(reportId, deletedBy);
    }
}
