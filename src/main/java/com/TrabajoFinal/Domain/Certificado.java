package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import lombok.Data;
//para la fecha de creacion de certificado
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "certificado")
public class Certificado {

    // Estados posibles del certificado (columna estado)
    public static final String PENDIENTE = "PENDIENTE";
    public static final String APROBADO = "APROBADO";
    public static final String RECHAZADO = "RECHAZADO";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_certificado")
    private Long idCertificado;

    // Empresa cliente dueña del equipo
    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(name = "codigo_certificado")
    private String codigoCertificado;

    @Column(name = "tipo_certificado")
    private String tipoCertificado;

    @Column(name = "fecha_emision")
    private LocalDate fechaEmision;

    @Column(name = "fecha_vencimiento")
    private LocalDate fechaVencimiento;

    @Column(name = "archivo_pdf")
    private String archivoPdf;

    @Column(name = "estado")
    private String estado;

    // Medición del técnico en la que se basa el certificado
    @ManyToOne
    @JoinColumn(name = "id_medicion")
    private Medicion medicion;

    // Método de ayuda para las vistas: ${c.pendiente}
    public boolean isPendiente() {
        return PENDIENTE.equals(estado);

    }
    @ManyToOne
    @JoinColumn(name = "id_usuario_creador")
    private Usuario usuarioCreador;

    @Column(name = "fecha_creacion")
    private LocalDateTime fechaCreacion;
}
