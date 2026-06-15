package io.github.matheus85.agenticanalytics.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import io.github.matheus85.agenticanalytics.entity.Chamado;

public interface ChamadoRepository extends JpaRepository<Chamado, Long> {

}
