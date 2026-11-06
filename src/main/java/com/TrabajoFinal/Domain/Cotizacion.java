package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Data;

@Data
@Entity
@Table(name = "cotizacion")
public class Cotizacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cotizacion")
    private Long idCotizacion;

    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @ManyToOne
    @JoinColumn(name = "id_item")
    private Item item;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "precio_unitario", precision = 12, scale = 2)
    private BigDecimal precioUnitario;

    @Column(precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(name = "descuento_total", precision = 12, scale = 2)
    private BigDecimal descuentoTotal;

    @Column(precision = 12, scale = 2)
    private BigDecimal impuesto;

    @Column(precision = 12, scale = 2)
    private BigDecimal total;

    @Column(name = "fecha_creacion")
    private LocalDate fechaCreacion;

    private String estado;
}
