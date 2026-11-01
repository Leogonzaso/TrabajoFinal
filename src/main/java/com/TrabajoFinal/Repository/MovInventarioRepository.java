package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.MovInventario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovInventarioRepository extends JpaRepository<MovInventario, Long> {

    List<MovInventario> findByFechaMovimientoBetween(LocalDateTime desde, LocalDateTime hasta);
}
