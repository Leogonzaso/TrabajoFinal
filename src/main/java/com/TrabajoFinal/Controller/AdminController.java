package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Service.EmpresaService;
import com.TrabajoFinal.Service.UsuarioService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private EmpresaService empresaService;

    @Autowired
    private UsuarioService usuarioService;

    @GetMapping("/inicio")
    public String inicio(Model model) {

        model.addAttribute("activePage", "inicio");

        return "admin/inicio";
    }


    @GetMapping("/empresas")
    public String empresas(Model model) {

        model.addAttribute("activePage", "empresas");
        model.addAttribute("empresas", empresaService.listar());

        return "admin/empresas";
    }

    @GetMapping("/empresas/nueva")
    public String nuevaEmpresa(Model model) {

        model.addAttribute("activePage", "empresas");
        model.addAttribute("empresa", new Empresa());

        return "admin/empresa-form";
    }

    @GetMapping("/empresas/editar/{id}")
    public String editarEmpresa(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {

        try {

            Empresa empresa = empresaService.buscar(id);

            model.addAttribute("activePage", "empresas");
            model.addAttribute("empresa", empresa);

            return "admin/empresa-form";

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/admin/empresas";
        }
    }

    @PostMapping("/empresas/guardar")
    public String guardarEmpresa(
            @ModelAttribute Empresa empresa,
            RedirectAttributes redirect) {

        try {

            empresaService.guardar(empresa);

            redirect.addFlashAttribute(
                    "exito",
                    "Empresa guardada correctamente.");

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/empresas";
    }

    @PostMapping("/empresas/estado/{id}")
    public String cambiarEstadoEmpresa(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            empresaService.cambiarEstado(id);

            redirect.addFlashAttribute(
                    "exito",
                    "Estado de la empresa actualizado.");

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/empresas";
    }

    @GetMapping("/usuarios")
    public String usuarios(
            @RequestParam(
                    value = "idEmpresa",
                    required = false) Long idEmpresa,
            Model model) {

        model.addAttribute("activePage", "usuarios");

        if (idEmpresa == null) {

            model.addAttribute(
                    "usuarios",
                    usuarioService.listar());

        } else {

            model.addAttribute(
                    "usuarios",
                    usuarioService.listarPorEmpresa(idEmpresa));
        }

        model.addAttribute(
                "empresas",
                usuarioService.listarEmpresas());

        model.addAttribute(
                "idEmpresaSeleccionada",
                idEmpresa);

        return "admin/usuarios";
    }

    @GetMapping("/usuarios/nuevo")
    public String nuevoUsuario(Model model) {

        model.addAttribute("activePage", "usuarios");
        model.addAttribute("usuario", new Usuario());

        model.addAttribute(
                "empresas",
                usuarioService.listarEmpresas());

        model.addAttribute(
                "roles",
                usuarioService.listarRoles());

        return "admin/usuario-form";
    }

    @GetMapping("/usuarios/editar/{id}")
    public String editarUsuario(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {

        try {

            Usuario usuario = usuarioService.buscar(id);

            model.addAttribute("activePage", "usuarios");
            model.addAttribute("usuario", usuario);

            model.addAttribute(
                    "empresas",
                    usuarioService.listarEmpresas());

            model.addAttribute(
                    "roles",
                    usuarioService.listarRoles());

            if (usuario.getEmpresa() != null) {

                model.addAttribute(
                        "idEmpresaSeleccionada",
                        usuario.getEmpresa().getIdEmpresa());
            }

            if (usuario.getRol() != null) {

                model.addAttribute(
                        "idRolSeleccionado",
                        usuario.getRol().getIdRol());
            }

            return "admin/usuario-form";

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());

            return "redirect:/admin/usuarios";
        }
    }

    @PostMapping("/usuarios/guardar")
    public String guardarUsuario(
            @ModelAttribute Usuario usuario,
            @RequestParam(
                    value = "idEmpresa",
                    required = false) Long idEmpresa,
            @RequestParam(
                    value = "idRol",
                    required = false) Long idRol,
            @RequestParam(
                    value = "nuevaPassword",
                    required = false) String nuevaPassword,
            Authentication autenticacion,
            RedirectAttributes redirect) {

        try {

            usuarioService.guardar(
                    usuario,
                    idEmpresa,
                    idRol,
                    nuevaPassword,
                    autenticacion.getName());

            redirect.addFlashAttribute(
                    "exito",
                    "Usuario guardado correctamente.");

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @GetMapping("/certificados")
    public String certificados(Model model) {

        model.addAttribute("activePage", "certificados");

        return "admin/certificados";
    }


    @GetMapping("/cursos")
    public String cursos(Model model) {

        model.addAttribute("activePage", "cursos");

        return "admin/cursos";
    }


    @GetMapping("/inventario")
    public String inventario(Model model) {

        model.addAttribute("activePage", "inventario");

        return "general/inventario";
    }


    @GetMapping("/cuenta")
    public String cuenta(Model model) {

        model.addAttribute("activePage", "cuenta");

        return "general/cuenta";
    }

}
