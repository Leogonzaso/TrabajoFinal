package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import lombok.Data;

/**
 * Valores técnicos medidos por el técnico en un equipo de rayos X (HU-009). El
 * supervisor los consulta al revisar un certificado (HU-011).
 */
@Data
@Entity
@Table(name = "medicion")
public class Medicion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_medicion")
    private Long idMedicion;

    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    // Técnico que hizo la medición
    @ManyToOne
    @JoinColumn(name = "id_tecnico")
    private Usuario tecnico;

    @ManyToOne
    @JoinColumn(name = "id_equipo")
    private Equipo equipo;

    @Column(name = "equipo_descripcion")
    private String equipoDescripcion;

    @Column(name = "numero_serie")
    private String numeroSerie;

    // Valores técnicos medidos en el equipo
    @Column(name = "kvp")
    private BigDecimal kvp;

    @Column(name = "ma")
    private BigDecimal ma;

    @Column(name = "tiempo_exposicion")
    private BigDecimal tiempoExposicion;

    @Column(name = "dosis")
    private BigDecimal dosis;

    @Column(name = "fecha_medicion")
    private LocalDateTime fechaMedicion;

    @Column(name = "observaciones")
    private String observaciones;
}
