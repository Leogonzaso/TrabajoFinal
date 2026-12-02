package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

// Guarda cada decisión del supervisor (aprobar o rechazar) sobre un certificado
@Data
@Entity
@Table(name = "aprobacion_certificado")
public class AprobacionCertificado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_aprobacion")
    private Integer idAprobacion;

    @ManyToOne
    @JoinColumn(name = "id_certificado")
    private Certificado certificado;

    // Supervisor que tomó la decisión
    @ManyToOne
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @Column(name = "estado")
    private String estado;

    @Column(name = "fecha_aprobacion")
    private LocalDateTime fechaAprobacion;

    @Column(name = "comentario")
    private String comentario;
}
