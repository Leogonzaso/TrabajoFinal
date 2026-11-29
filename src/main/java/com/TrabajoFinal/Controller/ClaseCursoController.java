package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.ClaseCurso;
import com.TrabajoFinal.Service.ClaseCursoService;
import com.TrabajoFinal.Service.CursoService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/clases")
public class ClaseCursoController {

    private final ClaseCursoService claseCursoService;
    private final CursoService cursoService;

    //Este método muestra la agenda de clases.
    @GetMapping
    public String listado(Model model) {
        model.addAttribute("clases", claseCursoService.listar());
        model.addAttribute("activePage", "clases");
        return "admin/clases";
    }

    //Este método prepara el formulario para agendar una clase.
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false) Long idCurso, Model model) {
        ClaseCurso clase = new ClaseCurso();
        if (idCurso != null) {
            clase.setCurso(cursoService.getCurso(idCurso).orElse(null));
        }
        return mostrarFormulario(clase, model);
    }

    //Este método carga la clase para modificarla.
    @GetMapping("/modificar/{idClase}")
    public String modificar(@PathVariable Long idClase, Model model, RedirectAttributes redirect) {
        try {
            return mostrarFormulario(claseCursoService.buscar(idClase), model);
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/admin/clases";
        }
    }

    //Este método guarda la clase o muestra los datos ingresados para corregirlos.
    @PostMapping("/guardar")
    public String guardar(@ModelAttribute("clase") ClaseCurso clase, BindingResult resultado,
            @RequestParam(required = false) Long idCurso, Model model, RedirectAttributes redirect) {
        if (resultado.hasErrors()) {
            model.addAttribute("error", "Revise la fecha, la hora y los cupos.");
        } else {
            try {
                claseCursoService.guardar(clase.getIdClase(), idCurso, clase.getFechaHora(), clase.getCupos());
                redirect.addFlashAttribute("exito", "Clase guardada correctamente.");
                return "redirect:/admin/clases";
            } catch (IllegalArgumentException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        clase.setCurso(idCurso == null ? null : cursoService.getCurso(idCurso).orElse(null));
        return mostrarFormulario(clase, model);
    }

    //Este método solicita eliminar la clase seleccionada.
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long idClase, RedirectAttributes redirect) {
        try {
            claseCursoService.eliminar(idClase);
            redirect.addFlashAttribute("exito", "Clase eliminada correctamente.");
        } catch (IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/clases";
    }

    //Este método carga los cursos que se pueden elegir en el formulario.
    private String mostrarFormulario(ClaseCurso clase, Model model) {
        model.addAttribute("clase", clase);
        model.addAttribute("cursos", cursoService.getCursos());
        model.addAttribute("activePage", "clases");
        return "admin/clase-form";
    }
}
