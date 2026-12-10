package com.TrabajoFinal.Dto;

import com.TrabajoFinal.Domain.Producto;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Una fila del reporte de inventario: el producto, su nivel de stock
 * y la rotación (entradas/salidas) dentro del periodo filtrado.
 */
@Getter
@AllArgsConstructor
public class FilaInventario {

    private final Producto producto;

    /** CRITICO, BAJO u OPTIMO. */
    private final String nivel;

    private final int entradas;

    private final int salidas;

    // Clave del nivel de stock para la tabla y los archivos descargables.
    public String getNivelMensaje() {
        switch (nivel) {
            case "CRITICO":
                return "supervisor.stock.critico";
            case "BAJO":
                return "supervisor.stock.bajo";
            default:
                return "supervisor.stock.optimo";
        }
    }

    // Color de Bootstrap según el nivel (danger = rojo, warning = amarillo, success = verde)
    public String getNivelColor() {
        switch (nivel) {
            case "CRITICO":
                return "danger";
            case "BAJO":
                return "warning";
            default:
                return "success";
        }
    }
}
