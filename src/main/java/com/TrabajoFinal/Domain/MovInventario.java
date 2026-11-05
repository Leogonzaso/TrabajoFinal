package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

// Entradas y salidas de inventario, se usan para la rotación del reporte
@Data
@Entity
@Table(name = "mov_inventario")
public class MovInventario {

    public static final String ENTRADA = "ENTRADA";
    public static final String SALIDA = "SALIDA";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_movimiento")
    private Long idMovimiento;

    @ManyToOne
    @JoinColumn(name = "id_producto")
    private Producto producto;

    @Column(name = "tipo_movimiento")
    private String tipoMovimiento;

    @Column(name = "cantidad")
    private Integer cantidad;

    @Column(name = "fecha_movimiento")
    private LocalDateTime fechaMovimiento;

    @Column(name = "usuario_responsable")
    private String usuarioResponsable;
}
