package io.github.matheus85.agenticanalytics.dto;

import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Senioridade;
import jakarta.validation.constraints.*;

public record AtendenteRequest(
    @NotBlank @Size(max = 255) String nome,
    @NotNull Equipe equipe,
    Senioridade senioridade
) {}
