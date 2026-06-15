package io.github.matheus85.agenticanalytics.dto;

import jakarta.validation.constraints.*;

public record AnalyticsRequest(
    @NotBlank @Size(max = 1000) String question
) {}
