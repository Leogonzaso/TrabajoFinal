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
import com.TrabajoFinal.Domain.Equipo;
import com.TrabajoFinal.Dto.FiltroInventario;
import com.TrabajoFinal.Dto.ReporteInventario;
import com.TrabajoFinal.Repository.ClaseCursoRepository;
import com.TrabajoFinal.Repository.EquipoRepository;
import com.TrabajoFinal.Service.CursoService;
import com.TrabajoFinal.Service.ExportService;
import com.TrabajoFinal.Service.ReporteInventarioService;
import java.io.IOException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

@Controller
@RequestMapping("/admin")
public class AdminController {

    @Autowired
    private MessageSource messageSource;

    @Autowired
    private EmpresaService empresaService;

    @Autowired
    private UsuarioService usuarioService;

    @Autowired
    private EquipoRepository equipoRepository;
    
    @Autowired
    private ReporteInventarioService inventarioService;
    
    @Autowired
    private ExportService exportService;


    @Autowired
    private CursoService cursoService;

    @Autowired
    private ClaseCursoRepository claseCursoRepository;

    //Este método carga el saludo, los totales y las próximas clases del administrador.
    @GetMapping("/inicio")
    public String inicio(Model model, Authentication authentication) {
        Usuario usuario = usuarioService.obtenerPorCorreo(authentication.getName());
        if (usuario != null && usuario.getNombre() != null && !usuario.getNombre().isBlank()) {
            model.addAttribute("nombreAdministrador", usuario.getNombre());
        }

        LocalDateTime ahora = LocalDateTime.now();
        model.addAttribute("activePage", "inicio");
        model.addAttribute("totalEmpresas", empresaService.listar().size());
        model.addAttribute("totalUsuarios", usuarioService.listar().size());
        model.addAttribute("totalEquipos", equipoRepository.count());
        model.addAttribute("totalCursos", cursoService.getCursos().size());
        model.addAttribute("totalClasesProximas", claseCursoRepository.countByFechaHoraAfter(ahora));
        model.addAttribute("proximasClases",
                claseCursoRepository.findTop5ByFechaHoraAfterOrderByFechaHoraAscIdClaseAsc(ahora));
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
                    "empresa.guardada");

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
                    "empresa.estadoActualizado");

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/empresas";
    }

    //Este método muestra el listado de usuarios y permite filtrarlo por empresa.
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

    //Este método abre el formulario de un usuario nuevo.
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

    //Este método carga los datos del usuario para modificarlos.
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

    //Este método recibe los datos del formulario y muestra el resultado del guardado.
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
                    "usuario.guardado");

        } catch (IllegalArgumentException e) {

            redirect.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/usuarios";
    }

    @GetMapping("/equipos")
    public String equipos(Model model) {

        model.addAttribute(
                "activePage",
                "equipos");

        model.addAttribute(
                "equipo",
                new Equipo());

        model.addAttribute(
                "equipos",
                equipoRepository.findAll());

        model.addAttribute(
                "empresas",
                empresaService.listar());

        return "admin/equipos";
    }

    @GetMapping("/equipos/editar/{id}")
    public String editarEquipo(
            @PathVariable Long id,
            Model model,
            RedirectAttributes redirect) {

        try {

            Equipo equipo = equipoRepository
                    .findById(id)
                    .orElseThrow();

            model.addAttribute(
                    "activePage",
                    "equipos");

            model.addAttribute(
                    "equipo",
                    equipo);

            model.addAttribute(
                    "equipos",
                    equipoRepository.findAll());

            model.addAttribute(
                    "empresas",
                    empresaService.listar());

            return "admin/equipos";

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    "equipos.error.noExiste");

            return "redirect:/admin/equipos";
        }
    }

    @PostMapping("/equipos/inactivar/{id}")
    public String inactivarEquipo(
            @PathVariable Long id,
            RedirectAttributes redirect) {

        try {

            Equipo equipo = equipoRepository
                    .findById(id)
                    .orElseThrow();

            equipo.setEstado("INACTIVO");

            equipoRepository.save(equipo);

            redirect.addFlashAttribute(
                    "exito",
                    "equipos.inactivado");

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    "equipos.error.inactivar");
        }

        return "redirect:/admin/equipos";
    }

    @PostMapping("/equipos/guardar")
    public String guardarEquipo(
            @ModelAttribute Equipo equipo,
            RedirectAttributes redirect) {

        try {

            if (equipo.getEstado() == null) {
                equipo.setEstado("ACTIVO");
            }

            if (equipo.getIdEquipo() == null) {

                if (equipoRepository.existsByIdentificador(
                        equipo.getIdentificador())) {

                    redirect.addFlashAttribute(
                            "error",
                            "equipos.error.identificador");

                    return "redirect:/admin/equipos";
                }

                if (equipoRepository.existsByNumeroSerie(
                        equipo.getNumeroSerie())) {

                    redirect.addFlashAttribute(
                            "error",
                            "equipos.error.serie");

                    return "redirect:/admin/equipos";
                }
            }

            equipoRepository.save(equipo);

            redirect.addFlashAttribute(
                    "exito",
                    "equipos.guardado");

        } catch (Exception e) {

            redirect.addFlashAttribute(
                    "error",
                    "equipos.error.guardar");
        }

        return "redirect:/admin/equipos";
    }

    //    @GetMapping("/cursos")
//    public String cursos(Model model) {
//
//        model.addAttribute("activePage", "cursos");
//
//        return "admin/cursos";
//    }
    

//    @GetMapping("/inventario")
//    public String inventario(Model model) {
//
//        model.addAttribute("activePage", "inventario");
//
//        return "general/inventario";
//    }
//
//    @GetMapping("/cuenta")
//    public String cuenta(Model model) {
//
//        model.addAttribute("activePage", "cuenta");
//
//        return "general/cuenta";
//    }
    @GetMapping("/inventario")
public String inventario(@ModelAttribute("filtro") FiltroInventario filtro,
                         Model model) {

    ReporteInventario reporte = inventarioService.generar(filtro);

    model.addAttribute("activePage", "inventario");
    model.addAttribute("reporte", reporte);
    model.addAttribute("categorias", inventarioService.categorias());
    model.addAttribute("ubicaciones", inventarioService.ubicaciones());

    return "supervisor/reporte-inventario";
}

@GetMapping("/inventario/exportar/pdf")
public ResponseEntity<byte[]> exportarPdf(@ModelAttribute FiltroInventario filtro, Locale locale) {
    byte[] archivo = exportService.pdf(inventarioService.generar(filtro));
    return descarga(archivo,
            messageSource.getMessage("supervisor.inventario.archivo", null, locale) + "-" + LocalDate.now() + ".pdf",
            MediaType.APPLICATION_PDF);
}

@GetMapping("/inventario/exportar/excel")
public ResponseEntity<byte[]> exportarExcel(@ModelAttribute FiltroInventario filtro, Locale locale)
        throws IOException {

    byte[] archivo = exportService.excel(inventarioService.generar(filtro));

    return descarga(
            archivo,
            messageSource.getMessage("supervisor.inventario.archivo", null, locale) + "-" + LocalDate.now() + ".xlsx",
            MediaType.parseMediaType(
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
}private ResponseEntity<byte[]> descarga(byte[] archivo,
        String nombre,
        MediaType tipo) {

    return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION,
                    "attachment; filename=\"" + nombre + "\"")
            .contentType(tipo)
            .body(archivo);
}



}
