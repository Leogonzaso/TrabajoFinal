package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import lombok.Data;

// Empresa cliente (clínica u hospital)
@Data
@Entity
@Table(name = "empresa")
public class Empresa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_empresa")
    private Long idEmpresa;

    @Column(nullable = false, length = 100)
    private String nombre;

    @Column(name = "cedula_juridica", length = 50)
    private String cedulaJuridica;

    @Column(length = 200)
    private String direccion;

    @Column(length = 30)
    private String telefono;

    @Column(length = 100)
    private String correo;

    @Column(length = 20)
    private String estado = "ACTIVA";

    
}
