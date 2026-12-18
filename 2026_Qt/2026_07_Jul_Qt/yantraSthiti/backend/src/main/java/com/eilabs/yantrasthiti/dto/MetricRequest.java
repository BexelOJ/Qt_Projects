package com.eilabs.yantrasthiti.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record MetricRequest(

    @NotNull
    @Positive
    Long serverId,

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    Double cpuUsage,

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    Double ramUsage,

    @NotNull
    @DecimalMin("0.0")
    @DecimalMax("100.0")
    Double diskUsage

) {}

