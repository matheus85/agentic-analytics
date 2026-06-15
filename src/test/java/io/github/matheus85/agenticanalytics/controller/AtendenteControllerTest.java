package io.github.matheus85.agenticanalytics.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import io.github.matheus85.agenticanalytics.dto.AtendenteResponse;
import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Senioridade;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.service.AtendenteService;

@WebMvcTest(AtendenteController.class)
class AtendenteControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    AtendenteService atendenteService;

    @Test
    void shouldReturn200AndAtendente() throws Exception {
        when(atendenteService.findById(1L))
            .thenReturn(new AtendenteResponse(1L, "Ana Souza", Equipe.N1, Senioridade.JUNIOR));
        mockMvc.perform(get("/api/atendentes/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Ana Souza"))
            .andExpect(jsonPath("$.equipe").value("N1"));
    }

    @Test
    void shouldReturn404WhenNotFound() throws Exception {
        when(atendenteService.findById(99L))
            .thenThrow(new NotFoundException("Atendente não encontrado"));
        mockMvc.perform(get("/api/atendentes/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn201WhenCreated() throws Exception {
        when(atendenteService.save(any()))
            .thenReturn(new AtendenteResponse(1L, "Ana Souza", Equipe.N1, Senioridade.JUNIOR));
        mockMvc.perform(post("/api/atendentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Ana Souza", "equipe": "N1", "senioridade": "JUNIOR" }
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nome").value("Ana Souza"));
    }

    @Test
    void shouldReturn400WhenNomeBlank() throws Exception {
        mockMvc.perform(post("/api/atendentes")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "", "equipe": "N1", "senioridade": "JUNIOR" }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn204WhenDeleted() throws Exception {
        mockMvc.perform(delete("/api/atendentes/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn200AndListOnFindAll() throws Exception {
        when(atendenteService.findAll()).thenReturn(List.of(
            new AtendenteResponse(1L, "Ana Souza", Equipe.N1, Senioridade.JUNIOR),
            new AtendenteResponse(2L, "Bruno Lima", Equipe.N2, Senioridade.PLENO)));

        mockMvc.perform(get("/api/atendentes"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nome").value("Ana Souza"));
    }

    @Test
    void shouldReturn200WhenUpdated() throws Exception {
        when(atendenteService.update(eq(1L), any()))
            .thenReturn(new AtendenteResponse(1L, "Bruno Lima", Equipe.N2, Senioridade.PLENO));

        mockMvc.perform(put("/api/atendentes/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Bruno Lima", "equipe": "N2", "senioridade": "PLENO" }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.equipe").value("N2"));
    }
}