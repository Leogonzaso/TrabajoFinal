package com.TrabajoFinal.Dto;

import java.time.LocalDate;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

/**
 * Filtros del reporte de inventario (HU-017). Se llena desde los
 * parámetros GET del formulario de filtros.
 */
@Data
public class FiltroInventario {

    private String categoria;

    private String ubicacion;

    /** CRITICO, BAJO u OPTIMO. Vacío = todos. */
    private String nivel;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate desde;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate hasta;

    // true si el filtro trae algo escrito (no null y no vacío)
    public boolean tieneTexto(String valor) {
        return valor != null && !valor.isBlank();
    }
}
