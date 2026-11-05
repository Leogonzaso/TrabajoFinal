package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.MovInventario;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovInventarioRepository extends JpaRepository<MovInventario, Long> {

    // Movimientos entre dos fechas, para calcular la rotación del reporte
    List<MovInventario> findByFechaMovimientoBetween(LocalDateTime desde, LocalDateTime hasta);
}
