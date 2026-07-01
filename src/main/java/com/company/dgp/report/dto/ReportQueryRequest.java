package com.company.dgp.report.dto;

import java.time.LocalDateTime;

public record ReportQueryRequest(
        String reportType,
        String status,
        Long createdBy,
        LocalDateTime startTime,
        LocalDateTime endTime,
        String keyword
) {
}
