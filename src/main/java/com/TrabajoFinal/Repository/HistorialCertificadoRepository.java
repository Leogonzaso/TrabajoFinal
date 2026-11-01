package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.HistorialCertificado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HistorialCertificadoRepository
        extends JpaRepository<HistorialCertificado, Long> {

    List<HistorialCertificado> findByCertificadoIdCertificadoOrderByFechaCambioDesc(Long idCertificado);
}
