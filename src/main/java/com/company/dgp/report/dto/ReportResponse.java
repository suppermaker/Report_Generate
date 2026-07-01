package com.company.dgp.report.dto;

import com.company.dgp.report.domain.Report;

import java.time.LocalDateTime;

public record ReportResponse(
        Long id,
        String reportCode,
        String reportName,
        String reportType,
        Long projectId,
        Long templateId,
        Long currentVersionId,
        String status,
        String description,
        Long createdBy,
        Long updatedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ReportResponse from(Report report) {
        return new ReportResponse(
                report.getId(),
                report.getReportCode(),
                report.getReportName(),
                report.getReportType(),
                report.getProjectId(),
                report.getTemplateId(),
                report.getCurrentVersionId(),
                report.getStatus(),
                report.getDescription(),
                report.getCreatedBy(),
                report.getUpdatedBy(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}
