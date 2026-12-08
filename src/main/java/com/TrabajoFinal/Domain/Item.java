package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import lombok.Data;

// Catálogo de productos, servicios y cursos que vende Radiation Group
@Data
@Entity
@Table(name = "item")
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_item")
    private Long idItem;

    @Column(name = "codigo")
    private String codigo;

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "descripcion")
    private String descripcion;

    // PRODUCTO, SERVICIO o CURSO
    @Column(name = "tipo_item")
    private String tipoItem;

    @Column(name = "precio")
    private BigDecimal precio;

    @Column(name = "estado")
    private String estado;

    @Column(name = "categoria")
    private String categoria;

    // URL de la imagen del producto (Firebase o carpeta local)
    @Column(name = "imagen", length = 1024)
    private String imagen;
}
