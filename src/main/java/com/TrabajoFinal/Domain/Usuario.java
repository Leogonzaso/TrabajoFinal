package com.TrabajoFinal.Domain;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "usuario")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Long idUsuario;

    @Column(length = 100)
    private String nombre;

    @Column(length = 100, unique = true)
    private String correo;

    @Column(length = 255)
    private String password;
    @Column(name = "intentos_fallidos")
    private Integer intentosFallidos = 0;

    @Column(name = "bloqueo_hasta")
    private LocalDateTime bloqueoHasta;

    @ManyToOne
    @JoinColumn(name = "id_rol")
    private Rol rol;

    @ManyToOne
    @JoinColumn(name = "id_empresa")
    private Empresa empresa;

    @Column(length = 100)
    private String claveRecuperacion;

    @Column(length = 100)
    private String apellidos;

    @Column(nullable = false)
    private boolean activo = true;

    // URL de la foto de perfil (Firebase o carpeta local)
    @Column(name = "imagen", length = 1024)
    private String imagen;

}
