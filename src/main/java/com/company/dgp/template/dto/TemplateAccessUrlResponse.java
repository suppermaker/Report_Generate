package com.company.dgp.template.dto;

import java.time.OffsetDateTime;

public record TemplateAccessUrlResponse(
        String url,
        Integer expireSeconds,
        String usage,
        OffsetDateTime expireAt
) {
}
