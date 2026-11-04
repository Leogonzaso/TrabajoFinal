package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Empresa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    List<Certificado> findAllByOrderByIdCertificadoDesc();

    List<Certificado> findByEstadoOrderByIdCertificadoDesc(String estado);

    List<Certificado> findTop5ByEstadoOrderByIdCertificadoDesc(String estado);

    long countByEstado(String estado);

    Optional<Certificado> findTopByMedicion_IdMedicionOrderByIdCertificadoDesc(Long idMedicion);

    public List<Certificado> findByEmpresaAndEstadoOrderByFechaEmisionDesc(Empresa empresa, String estado);
}