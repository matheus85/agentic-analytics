package io.github.matheus85.agenticanalytics.controller;

import io.github.matheus85.agenticanalytics.dto.ChamadoRequest;
import io.github.matheus85.agenticanalytics.dto.ChamadoResponse;
import io.github.matheus85.agenticanalytics.service.ChamadoService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/chamados")
@RequiredArgsConstructor
public class ChamadoController {

    private final ChamadoService chamadoService;
    
    @PostMapping
    public ResponseEntity<ChamadoResponse> create(@Valid @RequestBody ChamadoRequest request) {
        ChamadoResponse response = chamadoService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ChamadoResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(chamadoService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<ChamadoResponse>> findAll() {
        return ResponseEntity.ok(chamadoService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ChamadoResponse> update(@PathVariable Long id, @Valid @RequestBody ChamadoRequest request) {
        return ResponseEntity.ok(chamadoService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        chamadoService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
