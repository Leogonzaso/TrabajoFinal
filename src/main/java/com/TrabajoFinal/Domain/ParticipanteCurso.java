package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Data;

// Persona que llevó un curso, con sus fechas de emisión y vencimiento
@Data
@Entity
@Table(name = "participante_curso")
public class ParticipanteCurso {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_participante")
    private Long idParticipante;

    @ManyToOne
    @JoinColumn(name = "id_curso")
    private Curso curso;

    @Column(name = "nombre_participante")
    private String nombreParticipante;

    @Column(name = "correo")
    private String correo;

    @Column(name = "fecha_emision")
    private LocalDate fechaEmision;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "estado")
    private String estado;
}
