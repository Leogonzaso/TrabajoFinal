package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Dto.ImagenSubida;
import com.TrabajoFinal.Service.PerfilService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Página "Mi perfil" para cualquier usuario logueado (admin, técnico,
 * supervisor o cliente). /perfil no está en ninguna regla de rol, así que
 * cae en anyRequest().authenticated() de SecurityConfig.
 */
@Controller
@RequestMapping("/perfil")
public class PerfilController {

    private final PerfilService perfilService;

    public PerfilController(PerfilService perfilService) {
        this.perfilService = perfilService;
    }

    @GetMapping
    public String perfil(Authentication auth, Model model) {
        Usuario usuario = perfilService.buscar(auth.getName());
        model.addAttribute("usuario", usuario);
        model.addAttribute("activePage", "cuenta");
        // Cada rol tiene su propio menú lateral
        model.addAttribute("sidebar", sidebarSegunRol(usuario));
        return "general/perfil";
    }

    @PostMapping("/datos")
    public String guardarDatos(@RequestParam String nombre,
            @RequestParam(required = false) String apellidos,
            Authentication auth, RedirectAttributes redirect) {
        try {
            perfilService.actualizarDatos(auth.getName(), nombre, apellidos);
            redirect.addFlashAttribute("exito", "Tus datos se guardaron correctamente.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/password")
    public String cambiarPassword(@RequestParam String actual,
            @RequestParam String nueva,
            @RequestParam String confirmar,
            Authentication auth, RedirectAttributes redirect) {
        try {
            perfilService.cambiarPassword(auth.getName(), actual, nueva, confirmar);
            redirect.addFlashAttribute("exito", "Tu contraseña se actualizó.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/foto")
    public String cambiarFoto(@RequestParam("foto") MultipartFile foto,
            Authentication auth, RedirectAttributes redirect) {
        try {
            ImagenSubida subida = perfilService.cambiarFoto(auth.getName(), foto);
            redirect.addFlashAttribute("exito", subida.isEnFirebase()
                    ? "Tu foto se subió a Firebase."
                    : "Tu foto se guardó en el servidor (Firebase no respondió, se usó el respaldo local).");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/perfil";
    }

    @PostMapping("/foto/quitar")
    public String quitarFoto(Authentication auth, RedirectAttributes redirect) {
        perfilService.quitarFoto(auth.getName());
        redirect.addFlashAttribute("exito", "Se quitó tu foto de perfil.");
        return "redirect:/perfil";
    }

    // Devuelve el fragmento del menú que corresponde al rol del usuario
    private String sidebarSegunRol(Usuario usuario) {
        String rol = usuario.getRol() != null ? usuario.getRol().getNombre() : "";
        switch (rol) {
            case "ADMIN":
                return "menus/sidebar-admin";
            case "TECNICO":
                return "menus/sidebar-tecnico";
            case "SUPERVISOR":
                return "menus/sidebar-supervisor";
            default:
                return "menus/sidebar-cliente";
        }
    }
}
