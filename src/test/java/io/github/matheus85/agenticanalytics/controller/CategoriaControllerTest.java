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
import io.github.matheus85.agenticanalytics.dto.CategoriaResponse;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.service.CategoriaService;

@WebMvcTest(CategoriaController.class)
class CategoriaControllerTest {

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    CategoriaService categoriaService;

    @Test
    void shouldReturn200AndCategoria() throws Exception {
        when(categoriaService.findById(1L)).thenReturn(new CategoriaResponse(1L, "Bug"));

        mockMvc.perform(get("/api/categorias/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.nome").value("Bug"));
    }

    @Test
    void shouldReturn404WhenNotFound() throws Exception {
        when(categoriaService.findById(99L))
            .thenThrow(new NotFoundException("Categoria não encontrada"));

        mockMvc.perform(get("/api/categorias/99"))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn201WhenCreated() throws Exception {
        when(categoriaService.save(any())).thenReturn(new CategoriaResponse(1L, "Hardware"));

        mockMvc.perform(post("/api/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Hardware" }
                        """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.nome").value("Hardware"));
    }

    @Test
    void shouldReturn400WhenNomeBlank() throws Exception {
        mockMvc.perform(post("/api/categorias")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "" }
                        """))
            .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturn204WhenDeleted() throws Exception {
        mockMvc.perform(delete("/api/categorias/1"))
            .andExpect(status().isNoContent());
    }

    @Test
    void shouldReturn200AndListOnFindAll() throws Exception {
        when(categoriaService.findAll()).thenReturn(List.of(
            new CategoriaResponse(1L, "Bug"),
            new CategoriaResponse(2L, "Dúvida")));

        mockMvc.perform(get("/api/categorias"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(2))
            .andExpect(jsonPath("$[0].nome").value("Bug"));
    }

    @Test
    void shouldReturn200WhenUpdated() throws Exception {
        when(categoriaService.update(eq(1L), any()))
            .thenReturn(new CategoriaResponse(1L, "Bug Crítico"));

        mockMvc.perform(put("/api/categorias/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        { "nome": "Bug Crítico" }
                        """))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.nome").value("Bug Crítico"));
    }
}