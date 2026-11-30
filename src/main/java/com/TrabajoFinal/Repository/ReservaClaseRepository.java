package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.ReservaClase;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReservaClaseRepository extends JpaRepository<ReservaClase, Long> {

    //Este método busca los cupos ocupados de la clase en orden.
    List<ReservaClase> findByClase_IdClaseOrderByNumeroCupoAsc(Long idClase);

    //Este método cuenta las reservas de una clase.
    int countByClase_IdClase(Long idClase);

    //Este método busca las próximas reservas del usuario.
    List<ReservaClase> findByUsuario_IdUsuarioAndClase_FechaHoraAfterOrderByClase_FechaHoraAsc(
            Long idUsuario, LocalDateTime fechaHora);

    //Este método busca la reserva únicamente entre las del usuario.
    Optional<ReservaClase> findByIdReservaAndUsuario_IdUsuario(Long idReserva, Long idUsuario);
}
