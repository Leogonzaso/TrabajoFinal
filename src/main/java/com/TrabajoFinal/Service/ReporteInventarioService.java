package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.MovInventario;
import com.TrabajoFinal.Domain.Producto;
import com.TrabajoFinal.Dto.FilaInventario;
import com.TrabajoFinal.Dto.FiltroInventario;
import com.TrabajoFinal.Dto.ReporteInventario;
import com.TrabajoFinal.Repository.MovInventarioRepository;
import com.TrabajoFinal.Repository.ProductoRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * HU-017: reportes de inventario con métricas de stock.
 *
 * Reglas de nivel:
 *  - CRITICO: stock actual menor o igual al stock mínimo, o 5 unidades o menos (HU-016).
 *  - BAJO:    stock actual menor o igual al doble del stock mínimo.
 *  - OPTIMO:  el resto.
 */
@Service
public class ReporteInventarioService {

    public static final int UMBRAL_CRITICO = 5;
    public static final int DIAS_PERIODO_DEFECTO = 30;

    @Autowired
    private ProductoRepository productoRepository;

    @Autowired
    private MovInventarioRepository movInventarioRepository;

    @Transactional(readOnly = true)
    public ReporteInventario generar(FiltroInventario filtro) {

        // Si el usuario no escoge fechas, se toman los últimos 30 días
        LocalDate hasta = filtro.getHasta() != null ? filtro.getHasta() : LocalDate.now();
        LocalDate desde = filtro.getDesde() != null
                ? filtro.getDesde()
                : hasta.minusDays(DIAS_PERIODO_DEFECTO);

        // Rotación: entradas y salidas por producto dentro del periodo.
        // El mapa guarda idProducto -> [entradas, salidas]
        Map<Long, int[]> rotacion = new HashMap<>();
        List<MovInventario> movimientos = movInventarioRepository.findByFechaMovimientoBetween(
                // plusDays(1) para que incluya todo el día "hasta"
                desde.atStartOfDay(), hasta.plusDays(1).atStartOfDay());
        for (MovInventario mov : movimientos) {
            if (mov.getProducto() == null || mov.getCantidad() == null) {
                continue;
            }
            // Si el producto todavía no está en el mapa se crea con [0, 0]
            int[] totales = rotacion.computeIfAbsent(
                    mov.getProducto().getIdProducto(), k -> new int[2]);
            if (MovInventario.ENTRADA.equalsIgnoreCase(mov.getTipoMovimiento())) {
                totales[0] += mov.getCantidad();
            } else if (MovInventario.SALIDA.equalsIgnoreCase(mov.getTipoMovimiento())) {
                totales[1] += mov.getCantidad();
            }
        }

        // Variables para las métricas de arriba del reporte
        List<FilaInventario> filas = new ArrayList<>();
        long criticos = 0;
        long bajos = 0;
        long optimos = 0;
        int unidades = 0;
        BigDecimal valor = BigDecimal.ZERO;

        for (Producto p : productoRepository.findAllConItem()) {
            // Se salta el producto si no cumple categoría, ubicación o fechas
            if (!cumpleFiltros(p, filtro)) {
                continue;
            }
            String nivel = calcularNivel(p);
            // El filtro de nivel se aplica después porque primero hay que calcularlo
            if (filtro.tieneTexto(filtro.getNivel()) && !filtro.getNivel().equals(nivel)) {
                continue;
            }

            int[] mov = rotacion.getOrDefault(p.getIdProducto(), new int[2]);
            filas.add(new FilaInventario(p, nivel, mov[0], mov[1]));

            switch (nivel) {
                case "CRITICO":
                    criticos++;
                    break;
                case "BAJO":
                    bajos++;
                    break;
                default:
                    optimos++;
            }

            // Valor del inventario = precio del item * unidades en stock
            int stock = valorSeguro(p.getStockActual());
            unidades += stock;
            if (p.getItem().getPrecio() != null) {
                valor = valor.add(p.getItem().getPrecio().multiply(BigDecimal.valueOf(stock)));
            }
        }

        return new ReporteInventario(filas, criticos, bajos, optimos,
                unidades, valor, desde, hasta);
    }

    /** Cantidad de productos en nivel crítico (para el resumen). */
    @Transactional(readOnly = true)
    public List<Producto> productosCriticos() {
        List<Producto> lista = new ArrayList<>();
        for (Producto p : productoRepository.findAllConItem()) {
            if ("CRITICO".equals(calcularNivel(p))) {
                lista.add(p);
            }
        }
        return lista;
    }

    @Transactional(readOnly = true)
    public List<String> categorias() {
        return productoRepository.findCategorias();
    }

    @Transactional(readOnly = true)
    public List<String> ubicaciones() {
        return productoRepository.findUbicaciones();
    }

    public String calcularNivel(Producto p) {
        int stock = valorSeguro(p.getStockActual());
        int minimo = valorSeguro(p.getStockMinimo());

        // Primero se revisa crítico, luego bajo; si no entra en ninguno es óptimo
        if (stock <= minimo || stock <= UMBRAL_CRITICO) {
            return "CRITICO";
        }
        if (stock <= minimo * 2) {
            return "BAJO";
        }
        return "OPTIMO";
    }

    private boolean cumpleFiltros(Producto p, FiltroInventario f) {
        if (p.getItem() == null) {
            return false;
        }
        if (f.tieneTexto(f.getCategoria())
                && !f.getCategoria().equals(p.getItem().getCategoria())) {
            return false;
        }
        if (f.tieneTexto(f.getUbicacion())
                && !f.getUbicacion().equals(p.getUbicacion())) {
            return false;
        }
        // Filtro de fechas sobre la última actualización del producto
        LocalDateTime act = p.getFechaActualizacion();
        if (f.getDesde() != null && act != null && act.toLocalDate().isBefore(f.getDesde())) {
            return false;
        }
        if (f.getHasta() != null && act != null && act.toLocalDate().isAfter(f.getHasta())) {
            return false;
        }
        return true;
    }

    // Evita NullPointerException si en la BD el stock viene null
    private int valorSeguro(Integer valor) {
        return valor == null ? 0 : valor;
    }
}
