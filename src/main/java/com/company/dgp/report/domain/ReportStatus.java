package com.company.dgp.report.domain;

public final class ReportStatus {

    public static final String DRAFT = "DRAFT";
    public static final String SUBMITTED = "SUBMITTED";
    public static final String GENERATING = "GENERATING";
    public static final String KNOWLEDGE_RETRIEVING = "KNOWLEDGE_RETRIEVING";
    public static final String AGENT_PROCESSING = "AGENT_PROCESSING";
    public static final String RENDERING = "RENDERING";
    public static final String REVIEWING = "REVIEWING";
    public static final String COMPLETED = "COMPLETED";
    public static final String FAILED = "FAILED";
    public static final String RETRYING = "RETRYING";
    public static final String ARCHIVED = "ARCHIVED";
    public static final String DELETED = "DELETED";

    private ReportStatus() {
    }
}
