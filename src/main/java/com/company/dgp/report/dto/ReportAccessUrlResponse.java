package com.company.dgp.report.dto;

import java.time.OffsetDateTime;

public record ReportAccessUrlResponse(
        String url,
        Integer expireSeconds,
        String usage,
        String format,
        OffsetDateTime expireAt
) {
}
