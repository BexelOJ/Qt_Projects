package com.eilabs.yantrasthiti.dto;

import java.time.OffsetDateTime;

public record ServerStatusResponse(
    Long serverId,
    String status,
    String statusMessage,
    OffsetDateTime updatedAt
) {}
