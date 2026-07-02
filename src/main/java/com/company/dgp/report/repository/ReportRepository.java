package com.company.dgp.report.repository;

import com.company.dgp.report.domain.Report;
import com.company.dgp.report.domain.ReportVersion;
import com.company.dgp.report.dto.ReportQueryRequest;

import java.util.List;
import java.util.Optional;

public interface ReportRepository {

    Report save(Report report);

    ReportVersion saveVersion(ReportVersion version);

    Optional<Report> findById(Long id);

    List<Report> findByCondition(ReportQueryRequest request);

    Optional<ReportVersion> findVersionById(Long id);

    List<ReportVersion> findVersions(Long reportId);

    void updateCurrentVersion(Long reportId, Long currentVersionId, Long updatedBy);

    void updateStatus(Long reportId, String status, Long updatedBy);

    void updateVersionStatus(Long versionId, String status, String failureReason, Long updatedBy);

    void updateVersionFiles(Long versionId, Long wordFileId, Long pdfFileId, Long markdownFileId, Long previewFileId, Long updatedBy);

    void delete(Long reportId, Long deletedBy);
}
