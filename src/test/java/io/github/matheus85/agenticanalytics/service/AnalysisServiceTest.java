package io.github.matheus85.agenticanalytics.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.github.matheus85.agenticanalytics.agent.NarrativeAnalystAgent;
import io.github.matheus85.agenticanalytics.agent.TextToSqlAgent;
    
@ExtendWith(MockitoExtension.class)
public class AnalysisServiceTest {

    @Mock TextToSqlAgent textToSqlAgent;
    @Mock NarrativeAnalystAgent narrativeAnalystAgent;
    @InjectMocks AnalysisService analysisService;

    @Test
    void shouldOrchestrateBothAgents() {
        when(textToSqlAgent.ask("Quantos abertos?")).thenReturn("[{count=7}]");
        when(narrativeAnalystAgent.analyse(anyString(), eq("Quantos abertos?")))
            .thenReturn("Há 7 chamados abertos.");

        String resultado = analysisService.analyse("Quantos abertos?");

        assertEquals("Há 7 chamados abertos.", resultado);
        verify(textToSqlAgent).ask("Quantos abertos?");
        verify(narrativeAnalystAgent).analyse(anyString(), eq("Quantos abertos?"));
    }
}
