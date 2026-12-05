package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.ClaseCurso;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaseCursoRepository extends JpaRepository<ClaseCurso, Long> {

    //Este método ordena la agenda por fecha y hora.
    List<ClaseCurso> findAllByOrderByFechaHoraDesc();

    //Este método cuenta las clases cuya fecha y hora todavía no han pasado.
    long countByFechaHoraAfter(LocalDateTime fechaHora);

    //Este método obtiene las cinco clases más cercanas para el resumen.
    List<ClaseCurso> findTop5ByFechaHoraAfterOrderByFechaHoraAscIdClaseAsc(LocalDateTime fechaHora);

    //Este método consulta las próximas clases de una empresa.
    List<ClaseCurso> findByIdEmpresaAndFechaHoraAfterOrderByFechaHoraAsc(
            Long idEmpresa, LocalDateTime fechaHora);

    //Este método indica si un curso ya tiene clases agendadas.
    boolean existsByCurso_IdCurso(Long idCurso);
}
