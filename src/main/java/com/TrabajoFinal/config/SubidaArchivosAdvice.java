package com.TrabajoFinal.config;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/**
 * Si alguien sube un archivo más grande que el límite de
 * application.properties, Spring lanza esta excepción antes de llegar al
 * controller. Aquí la atrapamos y regresamos a la página con un mensaje.
 */
@ControllerAdvice
public class SubidaArchivosAdvice {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String archivoMuyGrande(HttpServletRequest request, RedirectAttributes redirect) {
        redirect.addFlashAttribute("error", "La imagen no puede pesar más de 5 MB.");
        // Volvemos a la misma sección desde donde se subió la imagen
        String uri = request.getRequestURI();
        if (uri.contains("/admin/catalogo")) {
            return "redirect:/admin/catalogo";
        }
        return "redirect:/perfil";
    }
}
