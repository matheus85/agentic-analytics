package io.github.matheus85.agenticanalytics.controller;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import io.github.matheus85.agenticanalytics.service.AnalysisService;

@WebMvcTest(AnalyticsController.class)
class AnalyticsControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AnalysisService analysisService;

    @Test
    void shouldReturnAnalysisFromService() throws Exception {
        when(analysisService.analyse("Quantos chamados abertos?"))
            .thenReturn("Há 7 chamados abertos no momento.");

        mockMvc.perform(post("/api/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "question": "Quantos chamados abertos?" }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.answer").value("Há 7 chamados abertos no momento."));

        verify(analysisService).analyse("Quantos chamados abertos?");
    }

    @Test
    void shouldReturn400WhenQuestionBlank() throws Exception {
        mockMvc.perform(post("/api/ask")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "question": "" }
                        """))
            .andExpect(status().isBadRequest());
    }
}