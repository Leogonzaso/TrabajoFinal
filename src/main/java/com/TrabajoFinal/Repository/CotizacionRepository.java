package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Cotizacion;
import com.TrabajoFinal.Domain.Empresa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CotizacionRepository extends JpaRepository<Cotizacion, Long> {

    public List<Cotizacion> findByEmpresaOrderByFechaCreacionDesc(Empresa empresa);
}