package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Cotizacion;
import com.TrabajoFinal.Domain.DetalleCotizacion;
import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Domain.Item;
import com.TrabajoFinal.Repository.CotizacionRepository;
import com.TrabajoFinal.Repository.DetalleCotizacionRepository;
import com.TrabajoFinal.Repository.ItemRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;
    private final DetalleCotizacionRepository detalleCotizacionRepository;
    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<Item> getServicios() {
        return itemRepository.findByTipoItemAndEstado("SERVICIO", "ACTIVO");
    }

    @Transactional(readOnly = true)
    public List<Cotizacion> getCotizaciones(Empresa empresa) {
        return cotizacionRepository.findByEmpresaOrderByFechaCreacionDesc(empresa);
    }

    @Transactional(readOnly = true)
    public Cotizacion getCotizacion(Long idCotizacion, Empresa empresa) {
        Cotizacion cotizacion = cotizacionRepository.findById(idCotizacion).orElseThrow(
                () -> new IllegalArgumentException("La cotización no existe."));
        if (!cotizacion.getEmpresa().getIdEmpresa().equals(empresa.getIdEmpresa())) {
            throw new IllegalArgumentException("La cotización no pertenece a su empresa.");
        }
        return cotizacion;
    }

    @Transactional(readOnly = true)
    public List<DetalleCotizacion> getDetalles(Cotizacion cotizacion) {
        return detalleCotizacionRepository.findByCotizacion(cotizacion);
    }

    @Transactional
    public void save(Empresa empresa, Long idItem, Integer cantidad) {
        Item item = itemRepository.findById(idItem).orElseThrow(
                () -> new IllegalArgumentException("El servicio no existe."));
        BigDecimal subtotal = item.getPrecio().multiply(BigDecimal.valueOf(cantidad));

        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setEmpresa(empresa);
        cotizacion.setItem(item);
        cotizacion.setPrecioUnitario(item.getPrecio());
        cotizacion.setSubtotal(subtotal);
        cotizacion.setDescuentoTotal(BigDecimal.ZERO);
        cotizacion.setImpuesto(BigDecimal.ZERO);
        cotizacion.setTotal(subtotal);
        cotizacion.setFechaCreacion(LocalDate.now());
        cotizacion.setFechaVencimiento(LocalDate.now().plusDays(30));
        cotizacion.setEstado("ENVIADA");
        cotizacion = cotizacionRepository.save(cotizacion);

        DetalleCotizacion detalle = new DetalleCotizacion();
        detalle.setCotizacion(cotizacion);
        detalle.setItem(item);
        detalle.setCantidad(cantidad);
        detalle.setPrecioUnitario(item.getPrecio());
        detalle.setDescuento(BigDecimal.ZERO);
        detalle.setSubtotal(subtotal);
        detalleCotizacionRepository.save(detalle);
    }

    @Transactional
    public void cambiarEstado(Long idCotizacion, String estado, Empresa empresa) {
        Cotizacion cotizacion = getCotizacion(idCotizacion, empresa);
        cotizacion.setEstado(estado);
        cotizacionRepository.save(cotizacion);
    }

    @Transactional
    public void delete(Long idCotizacion, Empresa empresa) {
        Cotizacion cotizacion = getCotizacion(idCotizacion, empresa);
        if (!"ENVIADA".equals(cotizacion.getEstado())) {
            throw new IllegalStateException("Solo se pueden cancelar cotizaciones enviadas.");
        }
        detalleCotizacionRepository.deleteAll(getDetalles(cotizacion));
        cotizacionRepository.delete(cotizacion);
    }
}