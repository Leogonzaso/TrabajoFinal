package com.TrabajoFinal.Domain;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ItemCarrito implements Serializable {
    private static final long serialVersionUID = 1L;

    // Referencia a la entidad Item (servicio, producto o curso)
    private Item item;

    // Cantidad solicitada por el cliente
    private int cantidad;
    private BigDecimal precioHistorico;

    // Método para calcular el subtotal
    public BigDecimal getSubTotal() {
        return item.getPrecio().multiply(new BigDecimal(cantidad));
    }
}