package io.github.matheus85.agenticanalytics.dto;

import io.github.matheus85.agenticanalytics.entity.Canal;
import io.github.matheus85.agenticanalytics.entity.Prioridade;
import jakarta.validation.constraints.*;

public record ChamadoRequest(
    @NotBlank @Size(max = 255) String titulo,
    @NotBlank @Size(max = 2000) String descricao,
    @NotNull Prioridade prioridade,
    @NotNull Canal canal,
    @NotNull Long categoriaId,
    @NotNull Long atendenteId
) {}
