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

    @Column(name = "nombre")
    private String nombre;

    @Column(name = "cedula_juridica")
    private String cedulaJuridica;

    @Column(name = "direccion")
    private String direccion;

    @Column(name = "telefono")
    private String telefono;

    @Column(name = "correo")
    private String correo;

    @Column(name = "estado")
    private String estado;
}
