package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Curso;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {
}
