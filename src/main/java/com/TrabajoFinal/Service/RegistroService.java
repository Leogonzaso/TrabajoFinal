/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.RequestParam;

/**
 *
 * @author leogo
 */
@Service
public class RegistroService {

    private final UsuarioRepository usuarioRepository;
    private final CorreoService correoService;
    private final UsuarioService usuarioService;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService,
            CorreoService correoService) {

        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.correoService = correoService;
    }

    public void recuperarPassword(String correo)
            throws Exception {

        Usuario usuario
                = usuarioRepository.findByCorreo(correo);

        if (usuario == null) {

            throw new Exception(
                    "No existe un usuario registrado con ese correo.");
        }

        String clave = demeClave();
        System.out.println("CLAVE GENERADA: " + clave);

        usuario.setClaveRecuperacion(clave);
        System.out.println("ANTES DE GUARDAR: "
                + usuario.getClaveRecuperacion());

        usuarioRepository.save(usuario);
        System.out.println("DESPUES DE GUARDAR");

        String enlace
                = "http://localhost:8081/recuperar/"
                + usuario.getCorreo()
                + "/"
                + clave;

        String mensaje
                = "<h2>Radiation Group</h2>"
                + "<p>Se ha solicitado la recuperación de contraseña.</p>"
                + "<p>Para continuar, haga clic en el siguiente enlace:</p>"
                + "<p>"
                + "<a href='" + enlace + "'>"
                + "Recuperar contraseña"
                + "</a>"
                + "</p>"
                + "<p>Si usted no solicitó este cambio puede ignorar este correo.</p>";

        correoService.enviarCorreoHtml(
                usuario.getCorreo(),
                "Recuperación de contraseña",
                mensaje);
    }

    public boolean validarClaveRecuperacion(
            String correo,
            String clave) {

        Usuario usuario
                = usuarioRepository.findByCorreo(correo);

        if (usuario == null) {
            return false;
        }

        return clave.equals(
                usuario.getClaveRecuperacion());
    }

    private String demeClave() {

        String tira
                = "ABCDEFGHIJKLMNOPQRSTUXYZabcdefghijklmnopqrstuvwxyz0123456789";

        String clave = "";

        for (int i = 0; i < 40; i++) {

            clave += tira.charAt(
                    (int) (Math.random() * tira.length()));
        }

        return clave;
    }

    public void guardarNuevaPassword(
            String correo,
            String password,
            String confirmar)
            throws Exception {


        if (password == null || password.isBlank()) {

            throw new Exception(
                    "Debe ingresar una contraseña.");
        }

        if (!password.equals(confirmar)) {

            throw new Exception(
                    "Las contraseñas no coinciden.");
        }

        if (password.length() < 8) {

            throw new Exception(
                    "La contraseña debe tener al menos 8 caracteres.");
        }

        if (!password.matches(".*[A-Za-z].*")) {

            throw new Exception(
                    "La contraseña debe contener al menos una letra.");
        }

        if (!password.matches(".*[0-9].*")) {

            throw new Exception(
                    "La contraseña debe contener al menos un número.");
        }

        Usuario usuario
                = usuarioRepository.findByCorreo(correo);

        if (usuario == null) {

            throw new Exception(
                    "Usuario no encontrado.");
        }


        usuarioService.actualizarPassword(
                usuario,
                password);


        usuario.setClaveRecuperacion(null);

        usuarioRepository.save(usuario);
    }

}
