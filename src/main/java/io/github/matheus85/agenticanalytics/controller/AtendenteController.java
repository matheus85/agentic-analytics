package io.github.matheus85.agenticanalytics.controller;

import io.github.matheus85.agenticanalytics.dto.AtendenteRequest;
import io.github.matheus85.agenticanalytics.dto.AtendenteResponse;
import io.github.matheus85.agenticanalytics.service.AtendenteService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/atendentes")
@RequiredArgsConstructor
public class AtendenteController {

    private final AtendenteService atendenteService;
    
    @PostMapping
    public ResponseEntity<AtendenteResponse> create(@Valid @RequestBody AtendenteRequest request) {
        AtendenteResponse response = atendenteService.save(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<AtendenteResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(atendenteService.findById(id));
    }

    @GetMapping
    public ResponseEntity<List<AtendenteResponse>> findAll() {
        return ResponseEntity.ok(atendenteService.findAll());
    }

    @PutMapping("/{id}")
    public ResponseEntity<AtendenteResponse> update(@PathVariable Long id, @Valid @RequestBody AtendenteRequest request) {
        return ResponseEntity.ok(atendenteService.update(id, request));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        atendenteService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
