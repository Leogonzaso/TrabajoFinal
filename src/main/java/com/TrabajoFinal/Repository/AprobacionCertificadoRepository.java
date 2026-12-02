package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.AprobacionCertificado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AprobacionCertificadoRepository
        extends JpaRepository<AprobacionCertificado, Integer> {

    // Aprobaciones de un certificado, la más reciente primero
    List<AprobacionCertificado> findByCertificadoIdCertificadoOrderByFechaAprobacionDesc(Long idCertificado);
}
