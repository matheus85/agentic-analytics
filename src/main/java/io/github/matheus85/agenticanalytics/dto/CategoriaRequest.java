package io.github.matheus85.agenticanalytics.dto;

import jakarta.validation.constraints.*;

public record CategoriaRequest(
    @NotBlank @Size(max = 255) String nome
) {}
