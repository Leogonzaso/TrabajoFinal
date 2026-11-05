package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import lombok.Data;

// Curso de capacitación asignado a una empresa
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

    // Cuántos meses dura vigente el curso desde que se emite
    @Column(name = "vigencia_meses")
    private Integer vigenciaMeses;
}
