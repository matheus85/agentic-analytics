package io.github.matheus85.agenticanalytics.service;

import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import io.github.matheus85.agenticanalytics.dto.CategoriaRequest;
import io.github.matheus85.agenticanalytics.dto.CategoriaResponse;
import io.github.matheus85.agenticanalytics.entity.Categoria;
import io.github.matheus85.agenticanalytics.exception.NotFoundException;
import io.github.matheus85.agenticanalytics.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    @Transactional
    public CategoriaResponse save(CategoriaRequest request) {
        Categoria categoria = toEntity(request, null);
        return toResponse(categoriaRepository.save(categoria));
    }

    public CategoriaResponse findById(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
        return toResponse(categoria);
    }

    public List<CategoriaResponse> findAll() {
        return categoriaRepository.findAll()
            .stream()
            .map(this::toResponse)
            .toList();
    }

    @Transactional
    public CategoriaResponse update(Long id, CategoriaRequest request) {
        Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
        categoria = toEntity(request, categoria);
        return toResponse(categoriaRepository.save(categoria));
    }

    @Transactional
    public void delete(Long id) {
        Categoria categoria = categoriaRepository.findById(id)
            .orElseThrow(() -> new NotFoundException("Categoria não encontrada"));
        categoriaRepository.delete(categoria);
    }

    private Categoria toEntity(CategoriaRequest request, Categoria categoria) {
        if (categoria == null) {
            categoria = new Categoria();
        }
        categoria.setNome(request.nome());
        return categoria;
    }

    private CategoriaResponse toResponse(Categoria categoria) {
        return new CategoriaResponse(
            categoria.getId(),
            categoria.getNome()
        );
    }
}
