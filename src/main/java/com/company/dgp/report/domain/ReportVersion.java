package com.company.dgp.report.domain;

import java.time.LocalDateTime;

public class ReportVersion {

    private Long id;
    private Long reportId;
    private String versionNo;
    private String status;
    private Long generateTaskId;
    private Long projectId;
    private Long templateId;
    private String templateVersionNo;
    private String generateParamsJson;
    private Long wordFileId;
    private Long pdfFileId;
    private Long markdownFileId;
    private Long previewFileId;
    private String failureReason;
    private Long createdBy;
    private Long updatedBy;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean deleted;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReportId() {
        return reportId;
    }

    public void setReportId(Long reportId) {
        this.reportId = reportId;
    }

    public String getVersionNo() {
        return versionNo;
    }

    public void setVersionNo(String versionNo) {
        this.versionNo = versionNo;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getGenerateTaskId() {
        return generateTaskId;
    }

    public void setGenerateTaskId(Long generateTaskId) {
        this.generateTaskId = generateTaskId;
    }

    public Long getProjectId() {
        return projectId;
    }

    public void setProjectId(Long projectId) {
        this.projectId = projectId;
    }

    public Long getTemplateId() {
        return templateId;
    }

    public void setTemplateId(Long templateId) {
        this.templateId = templateId;
    }

    public String getTemplateVersionNo() {
        return templateVersionNo;
    }

    public void setTemplateVersionNo(String templateVersionNo) {
        this.templateVersionNo = templateVersionNo;
    }

    public String getGenerateParamsJson() {
        return generateParamsJson;
    }

    public void setGenerateParamsJson(String generateParamsJson) {
        this.generateParamsJson = generateParamsJson;
    }

    public Long getWordFileId() {
        return wordFileId;
    }

    public void setWordFileId(Long wordFileId) {
        this.wordFileId = wordFileId;
    }

    public Long getPdfFileId() {
        return pdfFileId;
    }

    public void setPdfFileId(Long pdfFileId) {
        this.pdfFileId = pdfFileId;
    }

    public Long getMarkdownFileId() {
        return markdownFileId;
    }

    public void setMarkdownFileId(Long markdownFileId) {
        this.markdownFileId = markdownFileId;
    }

    public Long getPreviewFileId() {
        return previewFileId;
    }

    public void setPreviewFileId(Long previewFileId) {
        this.previewFileId = previewFileId;
    }

    public String getFailureReason() {
        return failureReason;
    }

    public void setFailureReason(String failureReason) {
        this.failureReason = failureReason;
    }

    public Long getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(Long createdBy) {
        this.createdBy = createdBy;
    }

    public Long getUpdatedBy() {
        return updatedBy;
    }

    public void setUpdatedBy(Long updatedBy) {
        this.updatedBy = updatedBy;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Boolean getDeleted() {
        return deleted;
    }

    public void setDeleted(Boolean deleted) {
        this.deleted = deleted;
    }
}
