package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "equipo")
public class Equipo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_equipo")
    private Long idEquipo;

    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    private String identificador;

    private String fabricante;

    private String modelo;

    @Column(name = "numero_serie")
    private String numeroSerie;

    private String ubicacion;

    private String estado;
}