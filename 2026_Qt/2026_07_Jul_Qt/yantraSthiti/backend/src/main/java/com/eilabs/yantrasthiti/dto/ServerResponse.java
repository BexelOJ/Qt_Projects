package com.eilabs.yantrasthiti.dto;

import java.time.OffsetDateTime;

public record ServerResponse(
    Long serverId,
    String deviceName,
    String hostname,
    String ip,
    String osName,
    Boolean isActive,
    OffsetDateTime registeredAt,
    OffsetDateTime lastSeen
) {}
