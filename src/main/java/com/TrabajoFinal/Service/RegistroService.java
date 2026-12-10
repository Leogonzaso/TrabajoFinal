/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.UsuarioRepository;
import org.springframework.stereotype.Service;
import java.util.Locale;
import org.springframework.context.MessageSource;

/**
 *
 * @author leogo
 */
@Service
public class RegistroService {

    private final MessageSource mensajes;
    private final UsuarioRepository usuarioRepository;
    private final CorreoService correoService;
    private final UsuarioService usuarioService;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            UsuarioService usuarioService,
            CorreoService correoService, MessageSource mensajes) {
        this.mensajes = mensajes;

        this.usuarioRepository = usuarioRepository;
        this.usuarioService = usuarioService;
        this.correoService = correoService;
    }

    // Envía las instrucciones en el idioma seleccionado en la página.
    public void recuperarPassword(String correo, Locale idioma)
            throws Exception {

        Usuario usuario
                = usuarioRepository.findByCorreo(correo);

        if (usuario == null) {

            throw new IllegalArgumentException(
                    "recuperar.error.correo");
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
                + "<p>" + mensajes.getMessage("recuperar.correo.solicitud", null, idioma) + "</p>"
                + "<p>" + mensajes.getMessage("recuperar.correo.instruccion", null, idioma) + "</p>"
                + "<p>"
                + "<a href='" + enlace + "'>"
                + mensajes.getMessage("recuperar.boton", null, idioma)
                + "</a>"
                + "</p>"
                + "<p>" + mensajes.getMessage("recuperar.correo.aviso", null, idioma) + "</p>";

        correoService.enviarCorreoHtml(
                usuario.getCorreo(),
                mensajes.getMessage("recuperar.correo.asunto", null, idioma),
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

            throw new IllegalArgumentException(
                    "guardar.error.vacia");
        }

        if (!password.equals(confirmar)) {

            throw new IllegalArgumentException(
                    "guardar.error.confirmacion");
        }

        if (password.length() < 8) {

            throw new IllegalArgumentException(
                    "guardar.error.longitud");
        }

        if (!password.matches(".*[A-Za-z].*")) {

            throw new IllegalArgumentException(
                    "guardar.error.letra");
        }

        if (!password.matches(".*[0-9].*")) {

            throw new IllegalArgumentException(
                    "guardar.error.numero");
        }

        Usuario usuario
                = usuarioRepository.findByCorreo(correo);

        if (usuario == null) {

            throw new IllegalArgumentException(
                    "perfil.error.usuario");
        }


        usuarioService.actualizarPassword(
                usuario,
                password);


        usuario.setClaveRecuperacion(null);

        usuarioRepository.save(usuario);
    }

}
