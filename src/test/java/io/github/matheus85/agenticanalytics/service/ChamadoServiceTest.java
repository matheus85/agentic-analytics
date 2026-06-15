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
import io.github.matheus85.agenticanalytics.dto.ChamadoRequest;
import io.github.matheus85.agenticanalytics.dto.ChamadoResponse;
import io.github.matheus85.agenticanalytics.entity.Atendente;
import io.github.matheus85.agenticanalytics.entity.Canal;
import io.github.matheus85.agenticanalytics.entity.Categoria;
import io.github.matheus85.agenticanalytics.entity.Chamado;
import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Prioridade;
import io.github.matheus85.agenticanalytics.entity.Senioridade;
import io.github.matheus85.agenticanalytics.entity.Status;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.repository.AtendenteRepository;
import io.github.matheus85.agenticanalytics.repository.CategoriaRepository;
import io.github.matheus85.agenticanalytics.repository.ChamadoRepository;

@ExtendWith(MockitoExtension.class)
class ChamadoServiceTest {

    @Mock ChamadoRepository chamadoRepository;
    @Mock CategoriaRepository categoriaRepository;
    @Mock AtendenteRepository atendenteRepository;

    @InjectMocks
    ChamadoService chamadoService;

    private Categoria categoria(Long id) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNome("Bug");
        return c;
    }

    private Atendente atendente(Long id) {
        Atendente a = new Atendente();
        a.setId(id);
        a.setNome("Ana Souza");
        a.setEquipe(Equipe.N1);
        a.setSenioridade(Senioridade.JUNIOR);
        return a;
    }

    @Test
    void shouldSaveResolvingCategoriaAndAtendente() {
        when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoria(10L)));
        when(atendenteRepository.findById(20L)).thenReturn(Optional.of(atendente(20L)));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(inv -> inv.getArgument(0));
        ChamadoRequest request = new ChamadoRequest(
            "Erro no login", "Não consigo entrar", Prioridade.ALTA, Canal.EMAIL, 10L, 20L);
        ChamadoResponse response = chamadoService.save(request);
        assertEquals("Erro no login", response.titulo());
        assertEquals(Status.ABERTO, response.status());          // default da entidade
        assertEquals("Bug", response.categoria().nome());        // DTO aninhado
        assertEquals("Ana Souza", response.atendente().nome());
    }

    @Test
    void shouldThrowNotFoundWhenCategoriaMissing() {
        when(categoriaRepository.findById(99L)).thenReturn(Optional.empty());
        ChamadoRequest request = new ChamadoRequest(
            "t", "d", Prioridade.BAIXA, Canal.CHAT, 99L, 20L);
        assertThrows(NotFoundException.class, () -> chamadoService.save(request));
    }

    @Test
    void shouldThrowNotFoundWhenAtendenteMissing() {
        when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoria(10L)));
        when(atendenteRepository.findById(99L)).thenReturn(Optional.empty());
        ChamadoRequest request = new ChamadoRequest(
            "t", "d", Prioridade.BAIXA, Canal.CHAT, 10L, 99L);
        assertThrows(NotFoundException.class, () -> chamadoService.save(request));
    }

    @Test
    void shouldReturnChamadoWhenFound() {
        Chamado chamado = new Chamado();
        chamado.setId(1L);
        chamado.setTitulo("Erro no login");
        chamado.setStatus(Status.ABERTO);
        chamado.setCategoria(categoria(10L));
        chamado.setAtendente(atendente(20L));
        when(chamadoRepository.findById(1L)).thenReturn(Optional.of(chamado));
        ChamadoResponse response = chamadoService.findById(1L);
        assertEquals("Erro no login", response.titulo());
        assertEquals("Bug", response.categoria().nome());
    }

    @Test
    void shouldThrowNotFoundWhenChamadoMissing() {
        when(chamadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> chamadoService.findById(99L));
    }

    @Test
    void shouldDeleteWhenFound() {
        Chamado chamado = new Chamado();
        chamado.setId(1L);
        when(chamadoRepository.findById(1L)).thenReturn(Optional.of(chamado));
        chamadoService.delete(1L);
        verify(chamadoRepository).delete(chamado);
    }

    @Test
    void shouldReturnAllChamados() {
        Chamado chamado = new Chamado();
        chamado.setId(1L);
        chamado.setTitulo("Erro no login");
        chamado.setStatus(Status.ABERTO);
        chamado.setCategoria(categoria(10L));
        chamado.setAtendente(atendente(20L));
        when(chamadoRepository.findAll()).thenReturn(List.of(chamado));
        List<ChamadoResponse> result = chamadoService.findAll();
        assertEquals(1, result.size());
        assertEquals("Erro no login", result.get(0).titulo());
        assertEquals("Bug", result.get(0).categoria().nome());
    }

    @Test
    void shouldUpdateExisting() {
        Chamado existing = new Chamado();
        existing.setId(1L);
        existing.setTitulo("Erro antigo");
        existing.setCategoria(categoria(10L));
        existing.setAtendente(atendente(20L));
        when(chamadoRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(categoriaRepository.findById(10L)).thenReturn(Optional.of(categoria(10L)));
        when(atendenteRepository.findById(20L)).thenReturn(Optional.of(atendente(20L)));
        when(chamadoRepository.save(any(Chamado.class))).thenAnswer(inv -> inv.getArgument(0));
        ChamadoRequest request = new ChamadoRequest(
            "Erro atualizado", "nova descricao", Prioridade.CRITICA, Canal.CHAT, 10L, 20L);
        ChamadoResponse response = chamadoService.update(1L, request);
        assertEquals(1L, response.id());
        assertEquals("Erro atualizado", response.titulo());
        assertEquals(Prioridade.CRITICA, response.prioridade());
    }

    @Test
    void shouldThrowNotFoundOnUpdate() {
        when(chamadoRepository.findById(99L)).thenReturn(Optional.empty());
        ChamadoRequest request = new ChamadoRequest(
            "t", "d", Prioridade.BAIXA, Canal.EMAIL, 10L, 20L);
        assertThrows(NotFoundException.class, () -> chamadoService.update(99L, request));
    }

    @Test
    void shouldThrowNotFoundOnDelete() {
        when(chamadoRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> chamadoService.delete(99L));
    }
}