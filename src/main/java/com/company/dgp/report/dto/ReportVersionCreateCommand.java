package com.company.dgp.report.dto;

public record ReportVersionCreateCommand(
        Long reportId,
        String versionNo,
        Long projectId,
        Long templateId,
        String templateVersionNo,
        String generateParamsJson,
        Long createdBy
) {
}
