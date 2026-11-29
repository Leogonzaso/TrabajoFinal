package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.Curso;
import com.TrabajoFinal.Service.CursoService;
import com.TrabajoFinal.Service.EmpresaService;
import com.TrabajoFinal.Service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequiredArgsConstructor
@RequestMapping("/admin/cursos")
public class CursoController {

    private final CursoService cursoService;
    private final EmpresaService empresaService;
    private final UsuarioService usuarioService;

    @GetMapping
    public String listado(Model model) {
        var cursos = cursoService.getCursos();
        model.addAttribute("cursos", cursos);
        model.addAttribute("totalCursos", cursos.size());
        model.addAttribute("empresas", empresaService.listar());
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("activePage", "cursos");
        return "admin/cursos";
    }

    @PostMapping("/guardar")
    public String guardar(Curso curso, RedirectAttributes redirectAttributes) {
        if (curso.getDescripcion() == null || curso.getDescripcion().isBlank()
                || curso.getVigenciaMeses() == null || curso.getVigenciaMeses() < 1) {
            redirectAttributes.addFlashAttribute("error", "Complete la descripción y una vigencia mayor a 0.");
        } else {
            cursoService.save(curso);
            redirectAttributes.addFlashAttribute("exito", "Curso guardado correctamente.");
        }
        return "redirect:/admin/cursos";
    }

    @GetMapping("/modificar/{idCurso}")
    public String modificar(@PathVariable Long idCurso, Model model, RedirectAttributes redirectAttributes) {
        var curso = cursoService.getCurso(idCurso);
        if (curso.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "El curso no existe.");
            return "redirect:/admin/cursos";
        }
        model.addAttribute("curso", curso.get());
        model.addAttribute("empresas", empresaService.listar());
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("activePage", "cursos");
        return "admin/curso-modifica";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long idCurso, RedirectAttributes redirectAttributes) {
        try {
            cursoService.delete(idCurso);
            redirectAttributes.addFlashAttribute("exito", "Curso eliminado correctamente.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/cursos";
    }
}
