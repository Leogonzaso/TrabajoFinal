package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Auditoría de cambios de estado de un certificado.
 */
@Data
@Entity
@Table(name = "historial_certificado")
public class HistorialCertificado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_historial_certificado")
    private Long idHistorial;

    @ManyToOne
    @JoinColumn(name = "id_certificado")
    private Certificado certificado;

    @Column(name = "estado_anterior")
    private String estadoAnterior;

    @Column(name = "estado_nuevo")
    private String estadoNuevo;

    @Column(name = "fecha_cambio")
    private LocalDateTime fechaCambio;

    @Column(name = "usuario_responsable")
    private String usuarioResponsable;
}
