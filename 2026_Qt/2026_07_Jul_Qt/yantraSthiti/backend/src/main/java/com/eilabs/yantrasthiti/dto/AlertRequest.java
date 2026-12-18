package com.eilabs.yantrasthiti.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record AlertRequest(

    @NotNull
    @Positive
    Long serverId,

    @NotBlank
    @Size(max = 50)
    String alertType,

    @NotBlank
    @Pattern(regexp = "Info|Warning|Critical",
             message = "Severity must be Info, Warning, or Critical")
    String severity,

    @NotBlank
    String message

) {}


