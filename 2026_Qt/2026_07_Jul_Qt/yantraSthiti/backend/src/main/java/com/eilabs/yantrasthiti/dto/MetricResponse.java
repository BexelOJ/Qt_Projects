package com.eilabs.yantrasthiti.dto;

import java.time.OffsetDateTime;

public record MetricResponse(
    Long metricId,
    Long serverId,
    OffsetDateTime recordedAt,
    Double cpuUsage,
    Double ramUsage,
    Double diskUsage
) {}
