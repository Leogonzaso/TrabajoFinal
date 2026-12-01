package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Empresa;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CertificadoRepository extends JpaRepository<Certificado, Long> {

    // Spring Data arma la consulta solo con el nombre del método

    // Todos, del más nuevo al más viejo
    List<Certificado> findAllByOrderByIdCertificadoDesc();

    // Filtrados por estado (PENDIENTE, APROBADO, RECHAZADO)
    List<Certificado> findByEstadoOrderByIdCertificadoDesc(String estado);

    // Los últimos 5 de un estado, para la tabla del resumen
    List<Certificado> findTop5ByEstadoOrderByIdCertificadoDesc(String estado);

    // Cantidad por estado, para las tarjetas
    long countByEstado(String estado);

    Optional<Certificado> findTopByMedicion_IdMedicionOrderByIdCertificadoDesc(Long idMedicion);

    public List<Certificado> findByEmpresaAndEstadoOrderByFechaEmisionDesc(Empresa empresa, String estado);
}