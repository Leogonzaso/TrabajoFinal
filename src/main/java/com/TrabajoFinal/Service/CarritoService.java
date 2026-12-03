package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.ItemCarrito;
import com.TrabajoFinal.Repository.CotizacionRepository;
import com.TrabajoFinal.Repository.DetalleCotizacionRepository;
import com.TrabajoFinal.Repository.ItemRepository;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import com.TrabajoFinal.Domain.Item;
import java.util.Optional;
import java.math.BigDecimal;
import com.TrabajoFinal.Domain.Cotizacion;
import com.TrabajoFinal.Domain.DetalleCotizacion;
import com.TrabajoFinal.Domain.Empresa;
import java.time.LocalDate;
import org.springframework.transaction.annotation.Transactional;

@Service
public class CarritoService {

    private static final String ATTRIBUTE_CARRITO = "carrito";

    private final ItemRepository itemRepository;
    private final CotizacionRepository cotizacionRepository;
    private final DetalleCotizacionRepository detalleCotizacionRepository;

    public CarritoService(ItemRepository itemRepository,
            CotizacionRepository cotizacionRepository,
            DetalleCotizacionRepository detalleCotizacionRepository) {
        this.itemRepository = itemRepository;
        this.cotizacionRepository = cotizacionRepository;
        this.detalleCotizacionRepository = detalleCotizacionRepository;
    }

    // --- 1. Gestión de Sesión ---
    public List<ItemCarrito> obtenerCarrito(HttpSession session) {
        @SuppressWarnings("unchecked")
        List<ItemCarrito> carrito = (List<ItemCarrito>) session.getAttribute(ATTRIBUTE_CARRITO);
        if (carrito == null) {
            carrito = new ArrayList<>();
        }
        return carrito;
    }

    public void guardarCarrito(HttpSession session, List<ItemCarrito> carrito) {
        session.setAttribute(ATTRIBUTE_CARRITO, carrito);
        
    }

    public void agregarItem(List<ItemCarrito> carrito, Long idItem) {
        // 1. Buscar el servicio en BD
        Item item = itemRepository.findById(idItem)
                .orElseThrow(() -> new RuntimeException("Servicio no encontrado."));

        // 2. Buscar si el servicio ya existe en el carrito
        Optional<ItemCarrito> itemExistente = carrito.stream()
                .filter(i -> i.getItem().getIdItem().equals(idItem))
                .findFirst();

        int cantidad = 1;

        if (itemExistente.isPresent()) {
            // 3. Si ya existe, se suma la cantidad
            ItemCarrito itemCarrito = itemExistente.get();
            itemCarrito.setCantidad(itemCarrito.getCantidad() + cantidad);
        } else {
            // 4. Si no existe, se crea y se agrega al carrito
            ItemCarrito nuevoItem = new ItemCarrito();
            nuevoItem.setItem(item);
            nuevoItem.setCantidad(cantidad);
            nuevoItem.setPrecioHistorico(item.getPrecio()); // Capturar precio actual
            carrito.add(nuevoItem);
        }
    }

    public ItemCarrito buscarItem(List<ItemCarrito> carrito, Long idItem) {
        if (carrito == null) {
            return null;
        }

        return carrito.stream()
                .filter(i -> i.getItem().getIdItem().equals(idItem)) // Filtra por el ID
                .findFirst() // Obtiene el primer elemento
                .orElse(null);                                        // Retorna null si no lo encuentra
    }

    public void eliminarItem(List<ItemCarrito> carrito, Long idItem) {
        // Usar List.removeIf es una forma concisa de eliminar por condición
        carrito.removeIf(i -> i.getItem().getIdItem().equals(idItem));
    }

    public void actualizarCantidad(List<ItemCarrito> carrito, Long idItem, int nuevaCantidad) {
        if (nuevaCantidad <= 0) {
            eliminarItem(carrito, idItem);
            return;
        }

        Optional<ItemCarrito> itemExistente = carrito.stream()
                .filter(i -> i.getItem().getIdItem().equals(idItem))
                .findFirst();

        if (itemExistente.isPresent()) {
            itemExistente.get().setCantidad(nuevaCantidad);
        }
    }

    public int contarUnidades(List<ItemCarrito> carrito) {
        if (carrito == null || carrito.isEmpty()) {
            return 0;
        }
        return carrito.stream()
                .mapToInt(ItemCarrito::getCantidad) // Mapea cada ItemCarrito a su cantidad
                .sum();                             // Suma todos los valores
    }

    public BigDecimal calcularTotal(List<ItemCarrito> carrito) {
        // Sumar todos los subtotales de la lista
        return carrito.stream()
                .map(ItemCarrito::getSubTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void limpiarCarrito(HttpSession session) {
        List<ItemCarrito> carrito = obtenerCarrito(session);
        if (carrito != null) {
            carrito.clear();
        }
        guardarCarrito(session, carrito);
    }

    @Transactional
    public Cotizacion procesarSolicitud(List<ItemCarrito> carrito, Empresa empresa) {
        System.out.println("Se va a procesar la solicitud...");
        if (carrito == null || carrito.isEmpty()) {
            throw new RuntimeException("No hay servicios seleccionados para enviar la solicitud.");
        }

        // 1. CREAR Y PERSISTIR COTIZACION
        Cotizacion cotizacion = new Cotizacion();
        cotizacion.setEmpresa(empresa);
        cotizacion.setSubtotal(calcularTotal(carrito));
        cotizacion.setDescuentoTotal(BigDecimal.ZERO);
        cotizacion.setImpuesto(BigDecimal.ZERO);
        cotizacion.setTotal(calcularTotal(carrito));
        cotizacion.setFechaCreacion(LocalDate.now());
        cotizacion.setFechaVencimiento(LocalDate.now().plusDays(30));
        cotizacion.setEstado("ENVIADA");
        cotizacion = cotizacionRepository.save(cotizacion); // Persistir para obtener el idCotizacion

        // 2. CREAR Y PERSISTIR LINEAS DE DETALLE (DetalleCotizacion)
        for (ItemCarrito itemCarrito : carrito) {
            DetalleCotizacion detalle = new DetalleCotizacion();
            detalle.setCotizacion(cotizacion);
            detalle.setItem(itemCarrito.getItem());
            detalle.setCantidad(itemCarrito.getCantidad());
            detalle.setPrecioUnitario(itemCarrito.getPrecioHistorico());
            detalle.setDescuento(BigDecimal.ZERO);
            detalle.setSubtotal(itemCarrito.getSubTotal());
            detalleCotizacionRepository.save(detalle);
        }

        // 3. Limpiar carrito (El controller se encargará de esto)
        return cotizacion;
    }
}
