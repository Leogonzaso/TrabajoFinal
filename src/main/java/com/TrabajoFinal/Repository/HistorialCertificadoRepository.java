package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.HistorialCertificado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialCertificadoRepository
        extends JpaRepository<HistorialCertificado, Long> {

    // Historial de cambios de estado de un certificado (auditoría)
    List<HistorialCertificado> findByCertificadoIdCertificadoOrderByFechaCambioDesc(Long idCertificado);
}
