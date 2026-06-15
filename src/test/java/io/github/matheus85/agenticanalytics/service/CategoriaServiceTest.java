package io.github.matheus85.agenticanalytics.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.github.matheus85.agenticanalytics.dto.CategoriaRequest;
import io.github.matheus85.agenticanalytics.dto.CategoriaResponse;
import io.github.matheus85.agenticanalytics.entity.Categoria;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.repository.CategoriaRepository;

@ExtendWith(MockitoExtension.class)
class CategoriaServiceTest {

    @Mock
    CategoriaRepository categoriaRepository;

    @InjectMocks
    CategoriaService categoriaService;

    @Test
    void shouldSaveAndReturnResponse() {
        Categoria saved = new Categoria();
        saved.setId(1L);
        saved.setNome("Hardware");
        when(categoriaRepository.save(any(Categoria.class))).thenReturn(saved);
        CategoriaResponse response = categoriaService.save(new CategoriaRequest("Hardware"));
        assertEquals(1L, response.id());
        assertEquals("Hardware", response.nome());
    }

    @Test
    void shouldReturnCategoriaWhenFound() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        categoria.setNome("Bug");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        assertEquals("Bug", categoriaService.findById(1L).nome());
    }

    @Test
    void shouldThrowNotFoundWhenMissing() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> categoriaService.findById(99L));
    }

    @Test
    void shouldDeleteWhenFound() {
        Categoria categoria = new Categoria();
        categoria.setId(1L);
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(categoria));
        categoriaService.delete(1L);
        verify(categoriaRepository).delete(categoria);
    }

    @Test
    void shouldReturnAllCategorias() {
        Categoria c1 = new Categoria();
        c1.setId(1L);
        c1.setNome("Bug");
        Categoria c2 = new Categoria();
        c2.setId(2L);
        c2.setNome("Dúvida");
        when(categoriaRepository.findAll()).thenReturn(List.of(c1, c2));
        List<CategoriaResponse> result = categoriaService.findAll();
        assertEquals(2, result.size());
        assertEquals("Bug", result.get(0).nome());
    }

    @Test
    void shouldUpdateExisting() {
        Categoria existing = new Categoria();
        existing.setId(1L);
        existing.setNome("Bug");
        when(categoriaRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoriaRepository.save(any(Categoria.class))).thenAnswer(inv -> inv.getArgument(0));
        CategoriaResponse response = categoriaService.update(1L, new CategoriaRequest("Bug Crítico"));
        assertEquals(1L, response.id());
        assertEquals("Bug Crítico", response.nome());
    }

    @Test
    void shouldThrowNotFoundOnUpdate() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class,
            () -> categoriaService.update(99L, new CategoriaRequest("X")));
    }

    @Test
    void shouldThrowNotFoundOnDelete() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> categoriaService.delete(99L));
    }
}