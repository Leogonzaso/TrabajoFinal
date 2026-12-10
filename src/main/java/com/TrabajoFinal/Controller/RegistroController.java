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
import java.util.Locale;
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

    // Muestra el formulario en el idioma de la sesión.
    @GetMapping("/recuperar")
    public String recuperarForm() {
        return "registro/recuperar";
    }

    // Solicita el enlace de recuperación y muestra el resultado en el formulario.
    @PostMapping("/recuperar")
    public String recuperarPassword(@RequestParam String correo, Locale idioma, Model model) {
        try {
            registroService.recuperarPassword(correo, idioma);
            model.addAttribute("mensaje", "recuperar.enviado");
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensaje", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("mensaje", "recuperar.error.envio");
        }
        return "registro/recuperar";
    }

    // Conserva el enlace válido cuando el usuario cambia de idioma.
    @GetMapping("/recuperar/{correo}/{clave}")
    public String recuperar(Model model, @PathVariable String correo, @PathVariable String clave) {
        if (!registroService.validarClaveRecuperacion(correo, clave)) {
            model.addAttribute("mensaje", "recuperar.error.enlace");
            return "registro/recuperar";
        }
        model.addAttribute("correo", correo);
        model.addAttribute("clave", clave);
        return "registro/cambiarPassword";
    }

    // Guarda la contraseña y conserva los datos del enlace si hay que corregir el formulario.
    @PostMapping("/recuperar/guardar")
    public String guardarPassword(@RequestParam String correo, @RequestParam String clave,
            @RequestParam String password, @RequestParam String confirmar, Model model) {
        if (!registroService.validarClaveRecuperacion(correo, clave)) {
            model.addAttribute("mensaje", "recuperar.error.enlace");
            return "registro/recuperar";
        }
        try {
            registroService.guardarNuevaPassword(correo, password, confirmar);
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("mensaje", e.getMessage());
        } catch (Exception e) {
            model.addAttribute("mensaje", "guardar.error.solicitud");
        }
        model.addAttribute("correo", correo);
        model.addAttribute("clave", clave);
        return "registro/cambiarPassword";
    }
}
