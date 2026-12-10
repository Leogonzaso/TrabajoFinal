package com.TrabajoFinal.Controller;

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

    //Este método muestra el listado y el formulario para agregar cursos.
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

    //Este método recibe los datos del formulario y solicita guardar el curso.
    @PostMapping("/guardar")
    public String guardar(@RequestParam(required = false) Long idCurso,
            @RequestParam(required = false) String descripcion,
            @RequestParam(required = false) Integer vigenciaMeses,
            @RequestParam(name = "empresa.idEmpresa", required = false) Long idEmpresa,
            @RequestParam(name = "responsable.idUsuario", required = false) Long idResponsable,
            RedirectAttributes redirectAttributes) {
        try {
            cursoService.save(idCurso, descripcion, vigenciaMeses, idEmpresa, idResponsable);
            redirectAttributes.addFlashAttribute("exito", "curso.guardado");
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            if (idCurso != null && cursoService.getCurso(idCurso).isPresent()) {
                return "redirect:/admin/cursos/modificar/" + idCurso;
            }
        }
        return "redirect:/admin/cursos";
    }

    //Este método carga el curso seleccionado para mostrar sus datos.
    @GetMapping("/modificar/{idCurso}")
    public String modificar(@PathVariable Long idCurso, Model model, RedirectAttributes redirectAttributes) {
        var curso = cursoService.getCurso(idCurso);
        if (curso.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "curso.error.noExiste");
            return "redirect:/admin/cursos";
        }
        model.addAttribute("curso", curso.get());
        model.addAttribute("empresas", empresaService.listar());
        model.addAttribute("usuarios", usuarioService.listar());
        model.addAttribute("activePage", "cursos");
        return "admin/curso-modifica";
    }

    //Este método solicita eliminar el curso seleccionado.
    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Long idCurso, RedirectAttributes redirectAttributes) {
        try {
            cursoService.delete(idCurso);
            redirectAttributes.addFlashAttribute("exito", "curso.eliminado");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            redirectAttributes.addFlashAttribute("idCursoError", idCurso.toString());
        }
        return "redirect:/admin/cursos";
    }
}
