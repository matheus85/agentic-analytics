package io.github.matheus85.agenticanalytics.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import io.github.matheus85.agenticanalytics.dto.AtendenteResponse;
import io.github.matheus85.agenticanalytics.dto.CategoriaResponse;
import io.github.matheus85.agenticanalytics.dto.ChamadoResponse;
import io.github.matheus85.agenticanalytics.entity.Canal;
import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Prioridade;
import io.github.matheus85.agenticanalytics.entity.Senioridade;
import io.github.matheus85.agenticanalytics.entity.Status;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.service.ChamadoService;

@WebMvcTest(ChamadoController.class)
class ChamadoControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    ChamadoService chamadoService;

    private ChamadoResponse chamadoResponse() {
        return new ChamadoResponse(
            1L, "Erro no login", "Não consigo entrar",
            Status.ABERTO, Prioridade.ALTA, Canal.EMAIL,
            LocalDateTime.now(), null,
            new CategoriaResponse(10L, "Bug"),
            new AtendenteResponse(20L, "Ana Souza", Equipe.N1, Senioridade.JUNIOR)
        );
    }

    @Test
    void shouldReturn200AndChamado() throws Exception {
        when(chamadoService.findById(1L)).thenReturn(chamadoResponse());

        mockMvc.perform(get("/api/chamados/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.titulo").value("Erro no login"))
            .andExpect(jsonPath("$.status").value("ABERTO"))
            .andExpect(jsonPath("$.categoria.nome").value("Bug"))
            .andExpect(jsonPath("$.atendente.nome").value("Ana Souza"));
    }

    @Test
    void shouldReturn404WhenNotFound() throws Exception {
        when(chamadoService.findById(99L))
            .thenThrow(new NotFoundException("Chamado não encontrado"));

        mockMvc.perform(get("/api/chamados/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn201WhenCreated() throws Exception {
        when(chamadoService.save(any())).thenReturn(chamadoResponse());

        mockMvc.perform(post("/api/chamados")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "titulo": "Erro no login",
                          "descricao": "Não consigo entrar",
                          "prioridade": "ALTA",
                          "canal": "EMAIL",
                          "categoriaId": 10,
                          "atendenteId": 20
                        }
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.categoria.nome").value("Bug"));
    }

    @Test
    void shouldReturn400WhenTituloBlank() throws Exception {
        mockMvc.perform(post("/api/chamados")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "titulo": "",
                          "descricao": "Não consigo entrar",
                          "prioridade": "ALTA",
                          "canal": "EMAIL",
                          "categoriaId": 10,
                          "atendenteId": 20
                        }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn204WhenDeleted() throws Exception {
        mockMvc.perform(delete("/api/chamados/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn200AndListOnFindAll() throws Exception {
        when(chamadoService.findAll()).thenReturn(List.of(chamadoResponse()));

        mockMvc.perform(get("/api/chamados"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1))
            .andExpect(jsonPath("$[0].titulo").value("Erro no login"));
    }

    @Test
    void shouldReturn200WhenUpdated() throws Exception {
        when(chamadoService.update(eq(1L), any())).thenReturn(chamadoResponse());

        mockMvc.perform(put("/api/chamados/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {
                          "titulo": "Erro no login",
                          "descricao": "Não consigo entrar",
                          "prioridade": "ALTA",
                          "canal": "EMAIL",
                          "categoriaId": 10,
                          "atendenteId": 20
                        }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.categoria.nome").value("Bug"));
    }
}