package com.company.dgp.report.dto;

import com.company.dgp.report.domain.ReportVersion;

import java.time.LocalDateTime;

public record ReportVersionResponse(
        Long id,
        Long reportId,
        String versionNo,
        String status,
        Long generateTaskId,
        Long projectId,
        Long templateId,
        String templateVersionNo,
        String generateParamsJson,
        Long wordFileId,
        Long pdfFileId,
        Long markdownFileId,
        Long previewFileId,
        String failureReason,
        Long createdBy,
        Long updatedBy,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {

    public static ReportVersionResponse from(ReportVersion version) {
        return new ReportVersionResponse(
                version.getId(),
                version.getReportId(),
                version.getVersionNo(),
                version.getStatus(),
                version.getGenerateTaskId(),
                version.getProjectId(),
                version.getTemplateId(),
                version.getTemplateVersionNo(),
                version.getGenerateParamsJson(),
                version.getWordFileId(),
                version.getPdfFileId(),
                version.getMarkdownFileId(),
                version.getPreviewFileId(),
                version.getFailureReason(),
                version.getCreatedBy(),
                version.getUpdatedBy(),
                version.getCreatedAt(),
                version.getUpdatedAt()
        );
    }
}
