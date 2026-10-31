package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "curso")
public class Curso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_curso")
    private Long idCurso;

    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @ManyToOne
    @JoinColumn(name = "id_responsable")
    private Usuario responsable;

    @Column(name = "descripcion")
    private String descripcion;

    @Column(name = "vigencia_meses")
    private Integer vigenciaMeses;
}
