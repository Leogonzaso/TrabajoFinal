package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Dto.ImagenSubida;
import com.TrabajoFinal.Service.CatalogoService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Admin: catálogo de productos y servicios con sus imágenes.
 * Las rutas /admin/** ya están protegidas para el rol ADMIN en SecurityConfig.
 */
@Controller
@RequestMapping("/admin/catalogo")
public class CatalogoController {

    private final CatalogoService catalogoService;

    public CatalogoController(CatalogoService catalogoService) {
        this.catalogoService = catalogoService;
    }

    @GetMapping
    public String catalogo(@RequestParam(required = false) String tipo, Model model) {
        model.addAttribute("activePage", "catalogo");
        model.addAttribute("items", catalogoService.listar(tipo));
        model.addAttribute("tipoSel", tipo == null ? "" : tipo);
        return "admin/catalogo";
    }

    // Recibe la imagen del formulario (enctype="multipart/form-data")
    @PostMapping("/{id}/imagen")
    public String subirImagen(@PathVariable Long id,
            @RequestParam("imagen") MultipartFile imagen,
            @RequestParam(required = false) String tipo,
            RedirectAttributes redirect) {
        try {
            ImagenSubida subida = catalogoService.cambiarImagen(id, imagen);
            redirect.addFlashAttribute("exito", subida.isEnFirebase()
                    ? "Imagen subida a Firebase correctamente."
                    : "Imagen guardada en el servidor (Firebase no respondió, se usó el respaldo local).");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectCatalogo(tipo);
    }

    @PostMapping("/{id}/imagen/quitar")
    public String quitarImagen(@PathVariable Long id,
            @RequestParam(required = false) String tipo,
            RedirectAttributes redirect) {
        try {
            catalogoService.quitarImagen(id);
            redirect.addFlashAttribute("exito", "Se quitó la imagen del producto.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return redirectCatalogo(tipo);
    }

    // Vuelve al catálogo manteniendo el filtro que estaba seleccionado
    // (solo se aceptan los tipos conocidos para no armar URLs raras)
    private String redirectCatalogo(String tipo) {
        if ("PRODUCTO".equals(tipo) || "SERVICIO".equals(tipo) || "CURSO".equals(tipo)) {
            return "redirect:/admin/catalogo?tipo=" + tipo;
        }
        return "redirect:/admin/catalogo";
    }
}
