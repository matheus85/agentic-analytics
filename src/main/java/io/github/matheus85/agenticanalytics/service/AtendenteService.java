package io.github.matheus85.agenticanalytics.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.github.matheus85.agenticanalytics.dto.AtendenteRequest;
import io.github.matheus85.agenticanalytics.dto.AtendenteResponse;
import io.github.matheus85.agenticanalytics.entity.Atendente;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.repository.AtendenteRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AtendenteService {

    private final AtendenteRepository atendenteRepository;

    @Transactional
    public AtendenteResponse save(AtendenteRequest request) {
        Atendente atendente = toEntity(request, null);
        return toResponse(atendenteRepository.save(atendente));
    }

    public AtendenteResponse findById(Long id) {
        Atendente atendente = atendenteRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Atendente não encontrado"));
        return toResponse(atendente);
    }

    public List<AtendenteResponse> findAll() {
        return atendenteRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public AtendenteResponse update(Long id, AtendenteRequest request) {
        Atendente atendente = atendenteRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Atendente não encontrado"));
        atendente = toEntity(request, atendente);
        return toResponse(atendenteRepository.save(atendente));
    }

    @Transactional
    public void delete(Long id) {
        Atendente atendente = atendenteRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Atendente não encontrado"));
        atendenteRepository.delete(atendente);
    }

    private Atendente toEntity(AtendenteRequest request, Atendente atendente) {
        if (atendente == null) {
            atendente = new Atendente();
        }
        atendente.setNome(request.nome());
        atendente.setEquipe(request.equipe());
        atendente.setSenioridade(request.senioridade());
        return atendente;
    }

    private AtendenteResponse toResponse(Atendente atendente) {
        return new AtendenteResponse(
            atendente.getId(),
            atendente.getNome(),
            atendente.getEquipe(),
            atendente.getSenioridade()
        );
    }
}
