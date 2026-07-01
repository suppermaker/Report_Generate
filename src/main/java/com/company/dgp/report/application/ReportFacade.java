package com.company.dgp.report.application;

import com.company.dgp.common.result.PageResult;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportQueryRequest;
import com.company.dgp.report.dto.ReportResponse;
import com.company.dgp.report.dto.ReportVersionResponse;

import java.util.List;

public interface ReportFacade {

    PageResult<ReportResponse> pageReports(ReportQueryRequest request, int pageNum, int pageSize);

    ReportDetailResponse getReport(Long reportId);

    List<ReportVersionResponse> listVersions(Long reportId);

    ReportAccessUrlResponse generatePreviewUrl(Long reportId, int expireSeconds);

    ReportAccessUrlResponse generateDownloadUrl(Long reportId, String format, int expireSeconds);

    void delete(Long reportId, Long deletedBy);
}
