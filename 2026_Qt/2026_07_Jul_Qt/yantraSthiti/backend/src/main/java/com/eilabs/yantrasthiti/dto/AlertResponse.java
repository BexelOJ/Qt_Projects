package com.eilabs.yantrasthiti.dto;

import java.time.OffsetDateTime;

public record AlertResponse(
    Long alertId,
    Long serverId,
    String alertType,
    String severity,
    String message,
    OffsetDateTime triggeredAt,
    OffsetDateTime resolvedAt
) {}
