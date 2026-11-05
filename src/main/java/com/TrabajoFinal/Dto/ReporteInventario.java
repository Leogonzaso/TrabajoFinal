package com.TrabajoFinal.Dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Resultado completo del reporte de inventario con sus métricas.
 */
@Getter
@AllArgsConstructor
public class ReporteInventario {

    private final List<FilaInventario> filas;

    private final long criticos;

    private final long bajos;

    private final long optimos;

    private final int unidadesTotales;

    private final BigDecimal valorTotal;

    private final LocalDate periodoDesde;

    private final LocalDate periodoHasta;

    public int getTotalProductos() {
        return filas.size();
    }

    public int getPorcentajeCriticos() {
        return porcentaje(criticos);
    }

    public int getPorcentajeBajos() {
        return porcentaje(bajos);
    }

    public int getPorcentajeOptimos() {
        if (filas.isEmpty()) {
            return 0;
        }
        return 100 - getPorcentajeCriticos() - getPorcentajeBajos();
    }

    // Porcentaje sobre el total de productos, para la barra de distribución
    private int porcentaje(long cantidad) {
        if (filas.isEmpty()) {
            return 0;
        }
        return (int) Math.round(cantidad * 100.0 / filas.size());
    }
}
