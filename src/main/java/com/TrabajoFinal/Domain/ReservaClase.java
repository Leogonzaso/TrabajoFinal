package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "reserva_clase")
public class ReservaClase {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_reserva")
    private Long idReserva;

    @ManyToOne
    @JoinColumn(name = "id_clase")
    private ClaseCurso clase;

    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    // El curso y la capacidad se usan para validar el cupo en la base de datos.
    @Column(name = "id_curso")
    private Long idCurso;

    @Column(name = "cupos_clase")
    private Integer cuposClase;

    @Column(name = "numero_cupo")
    private Integer numeroCupo;
}
