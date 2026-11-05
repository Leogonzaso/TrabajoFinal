package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.ParticipanteCurso;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipanteCursoRepository extends JpaRepository<ParticipanteCurso, Long> {

    // Ordenados por vencimiento para que los más urgentes salgan primero
    List<ParticipanteCurso> findAllByOrderByFechaVencimientoAsc();
}
