package io.github.matheus85.agenticanalytics.dto;

import java.time.LocalDateTime;
import io.github.matheus85.agenticanalytics.entity.Canal;
import io.github.matheus85.agenticanalytics.entity.Prioridade;
import io.github.matheus85.agenticanalytics.entity.Status;

public record ChamadoResponse(
    Long id,
    String titulo,
    String descricao,
    Status status,
    Prioridade prioridade,
    Canal canal,
    LocalDateTime criadoEm,
    LocalDateTime resolvidoEm,
    CategoriaResponse categoria,
    AtendenteResponse atendente
) {}
