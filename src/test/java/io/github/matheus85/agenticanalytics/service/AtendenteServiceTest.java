package io.github.matheus85.agenticanalytics.service;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import io.github.matheus85.agenticanalytics.dto.AtendenteRequest;
import io.github.matheus85.agenticanalytics.dto.AtendenteResponse;
import io.github.matheus85.agenticanalytics.entity.Atendente;
import io.github.matheus85.agenticanalytics.entity.Equipe;
import io.github.matheus85.agenticanalytics.entity.Senioridade;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.repository.AtendenteRepository;

@ExtendWith(MockitoExtension.class)
class AtendenteServiceTest {

    @Mock
    AtendenteRepository atendenteRepository;

    @InjectMocks
    AtendenteService atendenteService;

    private Atendente atendente(Long id) {
        Atendente a = new Atendente();
        a.setId(id);
        a.setNome("Ana Souza");
        a.setEquipe(Equipe.N1);
        a.setSenioridade(Senioridade.JUNIOR);
        return a;
    }

    @Test
    void shouldSaveAndReturnResponse() {
        when(atendenteRepository.save(any(Atendente.class))).thenReturn(atendente(1L));
        AtendenteResponse response = atendenteService.save(
            new AtendenteRequest("Ana Souza", Equipe.N1, Senioridade.JUNIOR));
        assertEquals(1L, response.id());
        assertEquals("Ana Souza", response.nome());
        assertEquals(Equipe.N1, response.equipe());
    }

    @Test
    void shouldReturnAtendenteWhenFound() {
        when(atendenteRepository.findById(1L)).thenReturn(Optional.of(atendente(1L)));
        assertEquals("Ana Souza", atendenteService.findById(1L).nome());
    }

    @Test
    void shouldThrowNotFoundWhenMissing() {
        when(atendenteRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> atendenteService.findById(99L));
    }

    @Test
    void shouldReturnAllAtendentes() {
        when(atendenteRepository.findAll()).thenReturn(List.of(atendente(1L), atendente(2L)));
        assertEquals(2, atendenteService.findAll().size());
    }

    @Test
    void shouldUpdateExisting() {
        when(atendenteRepository.findById(1L)).thenReturn(Optional.of(atendente(1L)));
        when(atendenteRepository.save(any(Atendente.class))).thenAnswer(inv -> inv.getArgument(0));
        AtendenteResponse response = atendenteService.update(1L,
            new AtendenteRequest("Bruno Lima", Equipe.N2, Senioridade.PLENO));
        assertEquals("Bruno Lima", response.nome());
        assertEquals(Equipe.N2, response.equipe());
    }

    @Test
    void shouldThrowNotFoundOnUpdate() {
        when(atendenteRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> atendenteService.update(99L,
            new AtendenteRequest("X", Equipe.N1, Senioridade.JUNIOR)));
    }

    @Test
    void shouldDeleteWhenFound() {
        Atendente a = atendente(1L);
        when(atendenteRepository.findById(1L)).thenReturn(Optional.of(a));
        atendenteService.delete(1L);
        verify(atendenteRepository).delete(a);
    }

    @Test
    void shouldThrowNotFoundOnDelete() {
        when(atendenteRepository.findById(99L)).thenReturn(Optional.empty());
        assertThrows(NotFoundException.class, () -> atendenteService.delete(99L));
    }
}