package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Certificado;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    List<Certificado> findAllByOrderByIdCertificadoDesc();

    List<Certificado> findByEstadoOrderByIdCertificadoDesc(String estado);

    List<Certificado> findTop5ByEstadoOrderByIdCertificadoDesc(String estado);

    long countByEstado(String estado);
}
