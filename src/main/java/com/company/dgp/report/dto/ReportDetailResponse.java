package com.company.dgp.report.dto;

public record ReportDetailResponse(
        ReportResponse report,
        ReportVersionResponse currentVersion
) {
}
