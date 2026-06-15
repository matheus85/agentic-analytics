package io.github.matheus85.agenticanalytics.service;

import org.springframework.stereotype.Service;
import io.github.matheus85.agenticanalytics.agent.NarrativeAnalystAgent;
import io.github.matheus85.agenticanalytics.agent.TextToSqlAgent;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AnalysisService {

    private final TextToSqlAgent textToSqlAgent;
    private final NarrativeAnalystAgent narrativeAnalystAgent;

    public String analyse(String question) {
        String rawDataSql = textToSqlAgent.ask(question);
        String data = "Resultado da consulta no banco de dados: " + rawDataSql;
        return narrativeAnalystAgent.analyse(data, question);
    }
}
