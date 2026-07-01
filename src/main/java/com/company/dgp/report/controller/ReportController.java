package com.company.dgp.report.controller;

import com.company.dgp.common.result.ApiResponse;
import com.company.dgp.common.result.PageResult;
import com.company.dgp.report.application.ReportFacade;
import com.company.dgp.report.dto.ReportAccessUrlResponse;
import com.company.dgp.report.dto.ReportDetailResponse;
import com.company.dgp.report.dto.ReportQueryRequest;
import com.company.dgp.report.dto.ReportResponse;
import com.company.dgp.report.dto.ReportVersionResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.List;

@Validated
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private static final int DEFAULT_EXPIRE_SECONDS = 600;
    private static final int MAX_EXPIRE_SECONDS = 3600;

    private final ReportFacade reportFacade;

    public ReportController(ReportFacade reportFacade) {
        this.reportFacade = reportFacade;
    }

    @GetMapping
    public ApiResponse<PageResult<ReportResponse>> listReports(
            @RequestParam(value = "reportType", required = false) String reportType,
            @RequestParam(value = "status", required = false) String status,
            @RequestParam(value = "createdBy", required = false) Long createdBy,
            @RequestParam(value = "startTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam(value = "endTime", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime,
            @RequestParam(value = "keyword", required = false) String keyword,
            @RequestParam(value = "pageNum", defaultValue = "1") @Min(1) Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10") @Min(1) @Max(100) Integer pageSize,
            HttpServletRequest request
    ) {
        PageResult<ReportResponse> response = reportFacade.pageReports(
                new ReportQueryRequest(reportType, status, createdBy, startTime, endTime, keyword),
                pageNum,
                pageSize
        );
        return ApiResponse.success(response, request.getRequestId());
    }

    @GetMapping("/{reportId}")
    public ApiResponse<ReportDetailResponse> getReport(@PathVariable Long reportId, HttpServletRequest request) {
        return ApiResponse.success(reportFacade.getReport(reportId), request.getRequestId());
    }

    @GetMapping("/{reportId}/versions")
    public ApiResponse<List<ReportVersionResponse>> listVersions(
            @PathVariable Long reportId,
            HttpServletRequest request
    ) {
        return ApiResponse.success(reportFacade.listVersions(reportId), request.getRequestId());
    }

    @GetMapping("/{reportId}/preview-url")
    public ApiResponse<ReportAccessUrlResponse> previewUrl(
            @PathVariable Long reportId,
            @RequestParam(value = "expireSeconds", defaultValue = "600") @Min(1) @Max(MAX_EXPIRE_SECONDS) Integer expireSeconds,
            HttpServletRequest request
    ) {
        int normalizedExpireSeconds = expireSeconds == null ? DEFAULT_EXPIRE_SECONDS : expireSeconds;
        return ApiResponse.success(
                reportFacade.generatePreviewUrl(reportId, normalizedExpireSeconds),
                request.getRequestId()
        );
    }

    @GetMapping("/{reportId}/download-url")
    public ApiResponse<ReportAccessUrlResponse> downloadUrl(
            @PathVariable Long reportId,
            @RequestParam(value = "format", defaultValue = "PDF") String format,
            @RequestParam(value = "expireSeconds", defaultValue = "600") @Min(1) @Max(MAX_EXPIRE_SECONDS) Integer expireSeconds,
            HttpServletRequest request
    ) {
        int normalizedExpireSeconds = expireSeconds == null ? DEFAULT_EXPIRE_SECONDS : expireSeconds;
        return ApiResponse.success(
                reportFacade.generateDownloadUrl(reportId, format, normalizedExpireSeconds),
                request.getRequestId()
        );
    }

    @DeleteMapping("/{reportId}")
    public ApiResponse<Void> delete(@PathVariable Long reportId, HttpServletRequest request) {
        reportFacade.delete(reportId, null);
        return ApiResponse.success(null, request.getRequestId());
    }
}
