package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

// Stock de un item físico del inventario
@Data
@Entity
@Table(name = "producto")
public class Producto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_producto")
    private Long idProducto;

    @ManyToOne
    @JoinColumn(name = "id_item")
    private Item item;

    @Column(name = "stock_actual")
    private Integer stockActual;

    // Si el stock baja de aquí el producto se considera crítico
    @Column(name = "stock_minimo")
    private Integer stockMinimo;

    @Column(name = "fecha_actualizacion")
    private LocalDateTime fechaActualizacion;

    @Column(name = "ubicacion")
    private String ubicacion;
}
