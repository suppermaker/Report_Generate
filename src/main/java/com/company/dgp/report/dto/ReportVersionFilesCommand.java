package com.company.dgp.report.dto;

public record ReportVersionFilesCommand(
        Long versionId,
        Long wordFileId,
        Long pdfFileId,
        Long markdownFileId,
        Long previewFileId,
        Long updatedBy
) {
}
