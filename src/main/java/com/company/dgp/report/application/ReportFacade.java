package com.company.dgp.report.application;

import com.company.dgp.common.result.PageResult;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportCreateCommand;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportQueryRequest;
import com.company.dgp.report.dto.ReportResponse;
import com.company.dgp.report.dto.ReportVersionCreateCommand;
import com.company.dgp.report.dto.ReportVersionFilesCommand;
import com.company.dgp.report.dto.ReportVersionResponse;

import java.util.List;

public interface ReportFacade {

    ReportDetailResponse createDraftReport(ReportCreateCommand command);

    ReportVersionResponse createVersion(ReportVersionCreateCommand command);

    PageResult<ReportResponse> pageReports(ReportQueryRequest request, int pageNum, int pageSize);

    ReportDetailResponse getReport(Long reportId);

    List<ReportVersionResponse> listVersions(Long reportId);

    ReportAccessUrlResponse generatePreviewUrl(Long reportId, int expireSeconds);

    ReportAccessUrlResponse generateDownloadUrl(Long reportId, String format, int expireSeconds);

    void updateReportStatus(Long reportId, String status, Long updatedBy);

    void updateVersionStatus(Long versionId, String status, String failureReason, Long updatedBy);

    void updateVersionFiles(ReportVersionFilesCommand command);

    void setCurrentVersion(Long reportId, Long versionId, Long updatedBy);

    void delete(Long reportId, Long deletedBy);
}
