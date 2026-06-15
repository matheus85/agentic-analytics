package io.github.matheus85.agenticanalytics.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import io.github.matheus85.agenticanalytics.dto.AtendenteResponse;
import io.github.matheus85.agenticanalytics.dto.CategoriaResponse;
import io.github.matheus85.agenticanalytics.dto.ChamadoRequest;
import io.github.matheus85.agenticanalytics.dto.ChamadoResponse;
import io.github.matheus85.agenticanalytics.entity.Categoria;
import io.github.matheus85.agenticanalytics.entity.Atendente;
import io.github.matheus85.agenticanalytics.entity.Chamado;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.repository.AtendenteRepository;
import io.github.matheus85.agenticanalytics.repository.CategoriaRepository;
import io.github.matheus85.agenticanalytics.repository.ChamadoRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ChamadoService {

    private final ChamadoRepository chamadoRepository;
    private final AtendenteRepository atendenteRepository;
    private final CategoriaRepository categoriaRepository;

    @Transactional
    public ChamadoResponse save(ChamadoRequest request) {
        Chamado chamado = toEntity(request, null);
        return toResponse(chamadoRepository.save(chamado));
    }

    public ChamadoResponse findById(Long id) {
        Chamado chamado = chamadoRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Chamado não encontrado"));
        return toResponse(chamado);
    }

    public List<ChamadoResponse> findAll() {
        return chamadoRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public ChamadoResponse update(Long id, ChamadoRequest request) {
        Chamado chamado = chamadoRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Chamado não encontrado"));
        chamado = toEntity(request, chamado);
        return toResponse(chamadoRepository.save(chamado));
    }

    @Transactional
    public void delete(Long id) {
        Chamado chamado = chamadoRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Chamado não encontrado"));
        chamadoRepository.delete(chamado);
    }

    private Chamado toEntity(ChamadoRequest request, Chamado chamado) {
        if (chamado == null) {
            chamado = new Chamado();
        }
        chamado.setTitulo(request.titulo());
        chamado.setDescricao(request.descricao());
        chamado.setPrioridade(request.prioridade());
        chamado.setCanal(request.canal());

        Categoria categoria = categoriaRepository.findById(request.categoriaId())
            .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
        chamado.setCategoria(categoria);

        Atendente atendente = atendenteRepository.findById(request.atendenteId())
            .orElseThrow(() -> new NotFoundException("Atendente não encontrado"));
        chamado.setAtendente(atendente);

        return chamado;
    }

    private ChamadoResponse toResponse(Chamado chamado) {
        Categoria c = chamado.getCategoria();
        Atendente a = chamado.getAtendente();

        return new ChamadoResponse(
            chamado.getId(),
            chamado.getTitulo(),
            chamado.getDescricao(),
            chamado.getStatus(),
            chamado.getPrioridade(),
            chamado.getCanal(),
            chamado.getCriadoEm(),
            chamado.getResolvidoEm(),
            new CategoriaResponse(c.getId(), c.getNome()),
            new AtendenteResponse(a.getId(), a.getNome(), a.getEquipe(), a.getSenioridade())
        );
    }
}
