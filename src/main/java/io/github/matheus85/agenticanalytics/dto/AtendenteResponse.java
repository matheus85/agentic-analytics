package io.github.matheus85.agenticanalytics.dto;

import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Senioridade;

public record AtendenteResponse(
    Long id,
    String nome,
    Equipe equipe,
    Senioridade senioridade
) {}
