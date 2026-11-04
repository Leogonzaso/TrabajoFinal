package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Cotizacion;
import com.TrabajoFinal.Domain.DetalleCotizacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DetalleCotizacionRepository extends JpaRepository<DetalleCotizacion, Long> {

    public List<DetalleCotizacion> findByCotizacion(Cotizacion cotizacion);
}