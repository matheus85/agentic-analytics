package io.github.matheus85.agenticanalytics.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import io.github.matheus85.agenticanalytics.entity.Categoria;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {

}
