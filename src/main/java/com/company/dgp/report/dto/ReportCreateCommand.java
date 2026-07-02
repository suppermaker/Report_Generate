package com.company.dgp.report.dto;

public record ReportCreateCommand(
        String reportCode,
        String reportName,
        String reportType,
        Long projectId,
        Long templateId,
        String versionNo,
        String templateVersionNo,
        String generateParamsJson,
        String description,
        Long createdBy
) {
}
