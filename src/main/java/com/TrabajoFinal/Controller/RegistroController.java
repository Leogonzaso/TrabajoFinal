/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;

/**
 *
 * @author leogo
 */
import com.TrabajoFinal.Service.RegistroService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
public class RegistroController {

    private final RegistroService registroService;

    public RegistroController(RegistroService registroService) {
        this.registroService = registroService;
    }

    @GetMapping("/recuperar")
    public String recuperarForm() {
        return "registro/recuperar";
    }
    
    @PostMapping("/recuperar")
public String recuperarPassword(
        @RequestParam("correo") String correo,
        Model model) {

    try {

        registroService.recuperarPassword(correo);

        model.addAttribute(
                "titulo",
                "Recuperación de contraseña");

        model.addAttribute(
                "mensaje",
                "Se ha enviado un enlace al correo indicado.");

    } catch (Exception e) {

        model.addAttribute(
                "titulo",
                "Recuperación de contraseña");

        model.addAttribute(
                "mensaje",
                e.getMessage());
    }

    return "registro/recuperar";
}
    
    @GetMapping("/recuperar/{correo}/{clave}")
public String recuperar(
        Model model,
        @PathVariable String correo,
        @PathVariable String clave) {

    boolean valido =
            registroService.validarClaveRecuperacion(
                    correo,
                    clave);

    if (!valido) {

        model.addAttribute(
                "titulo",
                "Recuperación");

        model.addAttribute(
                "mensaje",
                "El enlace no es válido.");

        return "registro/recuperar";
    }

    model.addAttribute(
            "correo",
            correo);

    return "registro/cambiarPassword";
}

@PostMapping("/recuperar/guardar")
public String guardarPassword(
        @RequestParam String correo,
        @RequestParam String password,
        @RequestParam String confirmar,
        Model model) {

    try {

        registroService.guardarNuevaPassword(
                correo,
                password,
                confirmar);

        return "redirect:/login";

    } catch (Exception e) {

        model.addAttribute(
                "mensaje",
                e.getMessage());

        model.addAttribute(
                "correo",
                correo);

        return "registro/cambiarPassword";
    }
}


}
