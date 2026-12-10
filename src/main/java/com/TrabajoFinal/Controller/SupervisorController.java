package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Dto.FiltroInventario;
import com.TrabajoFinal.Dto.ReporteInventario;
import com.TrabajoFinal.Dto.VigenciaParticipante;
import com.TrabajoFinal.Repository.CursoRepository;
import com.TrabajoFinal.Repository.EmpresaRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import com.TrabajoFinal.Service.CursoConsultaService;
import com.TrabajoFinal.Service.ExportService;
import com.TrabajoFinal.Service.ReporteInventarioService;
import com.TrabajoFinal.Service.RevisionCertificadoService;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

/**
 * Módulo Supervisor.
 *  - Resumen
 *  - HU-011 Revisión (aprobación / rechazo) de certificados
 *  - HU-017 Reporte de inventario con exportación PDF / Excel
 *  - Consulta de cursos y vencimientos (solo lectura)
 */
@Controller
@RequestMapping("/supervisor")
public class SupervisorController {

    @Autowired
    private MessageSource mensajes;

    // Services con la lógica de cada pantalla del supervisor
    @Autowired
    private RevisionCertificadoService revisionService;

    @Autowired
    private ReporteInventarioService inventarioService;

    @Autowired
    private ExportService exportService;

    @Autowired
    private CursoConsultaService cursoService;

    // Repositorios que se usan solo para llenar los combos de filtros
    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private CursoRepository cursoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    /** Nombre del supervisor logueado, disponible en todas las vistas del módulo. */
    @ModelAttribute("nombreUsuario")
    public String nombreUsuario(Authentication auth) {
        if (auth == null) {
            return "Supervisor";
        }
        // auth.getName() devuelve el correo con el que se hizo login,
        // con eso buscamos el usuario para mostrar su nombre real
        Usuario u = usuarioRepository.findByCorreo(auth.getName());
        return u != null && u.getNombre() != null ? u.getNombre() : auth.getName();
    }

    /* ============================ RESUMEN ============================ */

    @GetMapping("/inicio")
    public String inicio(Model model) {
        // Se traen todos los participantes (sin filtros) para contar
        // cuántos cursos están por vencer y cuántos ya vencieron
        List<VigenciaParticipante> vigencias = cursoService.listar(null, null, null);

        // activePage sirve para que el sidebar marque la opción en amarillo

        model.addAttribute("activePage", "inicio");
        model.addAttribute("pendientes", revisionService.contar(Certificado.PENDIENTE));
        model.addAttribute("aprobados", revisionService.contar(Certificado.APROBADO));
        model.addAttribute("rechazados", revisionService.contar(Certificado.RECHAZADO));
        model.addAttribute("ultimosPendientes", revisionService.ultimosPendientes());
        model.addAttribute("productosCriticos", inventarioService.productosCriticos());
        model.addAttribute("cursosPorVencer", cursoService.contar(vigencias, "POR_VENCER"));
        model.addAttribute("cursosVencidos", cursoService.contar(vigencias, "VENCIDO"));
        model.addAttribute("hoy", LocalDate.now());
        return "supervisor/inicio";
    }

    /* ===================== HU-011 REVISAR CERTIFICADOS ===================== */

    @GetMapping("/revision")
    public String revision(@RequestParam(required = false) String estado,
            @RequestParam(required = false) Long empresa,
            Model model) {

        // estado y empresa vienen del URL (?estado=PENDIENTE&empresa=1),
        // si no vienen llegan en null y se muestran todos
        model.addAttribute("activePage", "revision");
        model.addAttribute("certificados", revisionService.listar(estado, empresa));
        model.addAttribute("empresas", empresaRepository.findAllByOrderByNombreAsc());
        // Se devuelven los filtros elegidos para que la vista los deje seleccionados
        model.addAttribute("estadoSel", estado == null ? "" : estado);
        model.addAttribute("empresaSel", empresa);
        // Contadores que salen en las pestañas
        model.addAttribute("pendientes", revisionService.contar(Certificado.PENDIENTE));
        model.addAttribute("aprobados", revisionService.contar(Certificado.APROBADO));
        model.addAttribute("rechazados", revisionService.contar(Certificado.RECHAZADO));
        return "supervisor/revision";
    }

    @GetMapping("/revision/{id}")
    public String revisionDetalle(@PathVariable Long id, Model model,
            RedirectAttributes redirect) {
        try {
            Certificado certificado = revisionService.buscar(id);
            model.addAttribute("activePage", "revision");
            model.addAttribute("certificado", certificado);
            model.addAttribute("medicion", certificado.getMedicion());
            // Mensajes y campos que se salen del rango, para pintarlos en rojo
            model.addAttribute("alertas", revisionService.alertasMedicion(certificado.getMedicion()));
            model.addAttribute("fueraRango", revisionService.camposFueraDeRango(certificado.getMedicion()));
            // Datos de auditoría: quién revisó y los cambios de estado
            model.addAttribute("aprobaciones", revisionService.aprobaciones(id));
            model.addAttribute("historial", revisionService.historial(id));
            return "supervisor/revision-detalle";
        } catch (IllegalArgumentException e) {
            // Si el id no existe se regresa a la lista con el mensaje de error
            redirect.addFlashAttribute("error", e.getMessage());
            return "redirect:/supervisor/revision";
        }
    }

    @PostMapping("/revision/{id}/aprobar")
    public String aprobar(@PathVariable Long id,
            @RequestParam(required = false) String comentario,
            Authentication auth, RedirectAttributes redirect, Locale locale) {
        try {
            // Se manda el correo del supervisor logueado para guardarlo en la auditoría
            Certificado c = revisionService.aprobar(id, comentario, auth.getName());
            redirect.addFlashAttribute("exito",
                    mensajes.getMessage("supervisor.revision.aprobacionExitosa", new Object[]{c.getCodigoCertificado()}, locale));
        } catch (IllegalStateException | IllegalArgumentException e) {
            // Por ejemplo si el certificado ya había sido revisado antes
            redirect.addFlashAttribute("error", e.getMessage());
        }
        // Se usa redirect (patrón PRG) para que al refrescar la página
        // no se vuelva a enviar el formulario
        return "redirect:/supervisor/revision/" + id;
    }

    @PostMapping("/revision/{id}/rechazar")
    public String rechazar(@PathVariable Long id,
            @RequestParam(required = false) String comentario,
            Authentication auth, RedirectAttributes redirect, Locale locale) {
        try {
            // El service valida que venga el motivo del rechazo
            Certificado c = revisionService.rechazar(id, comentario, auth.getName());
            redirect.addFlashAttribute("exito",
                    mensajes.getMessage("supervisor.revision.rechazoExitoso", new Object[]{c.getCodigoCertificado()}, locale));
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/supervisor/revision/" + id;
    }

    /* ===================== HU-017 REPORTE DE INVENTARIO ===================== */

    @GetMapping("/inventario")
    public String inventario(@ModelAttribute("filtro") FiltroInventario filtro, Model model) {
        // Spring llena el objeto filtro solito con los parámetros del formulario
        // (categoria, ubicacion, nivel, desde, hasta)
        ReporteInventario reporte = inventarioService.generar(filtro);

        model.addAttribute("activePage", "inventario");
        model.addAttribute("reporte", reporte);
        // Opciones de los combos de filtro
        model.addAttribute("categorias", inventarioService.categorias());
        model.addAttribute("ubicaciones", inventarioService.ubicaciones());
        return "supervisor/reporte-inventario";
    }

    @GetMapping("/inventario/exportar/pdf")
    public ResponseEntity<byte[]> exportarPdf(@ModelAttribute FiltroInventario filtro, Locale locale) {
        // Se genera el mismo reporte con los mismos filtros y se convierte a PDF
        byte[] archivo = exportService.pdf(inventarioService.generar(filtro));
        return descarga(archivo, mensajes.getMessage("supervisor.inventario.archivo", null, locale) + "-" + LocalDate.now() + ".pdf",
                MediaType.APPLICATION_PDF);
    }

    @GetMapping("/inventario/exportar/excel")
    public ResponseEntity<byte[]> exportarExcel(@ModelAttribute FiltroInventario filtro, Locale locale)
            throws IOException {
        // Igual que el PDF pero en formato Excel (.xlsx)
        byte[] archivo = exportService.excel(inventarioService.generar(filtro));
        return descarga(archivo, mensajes.getMessage("supervisor.inventario.archivo", null, locale) + "-" + LocalDate.now() + ".xlsx",
                MediaType.parseMediaType(
                        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"));
    }

    private ResponseEntity<byte[]> descarga(byte[] archivo, String nombre, MediaType tipo) {
        // Content-Disposition attachment hace que el navegador descargue
        // el archivo en vez de intentar abrirlo
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + nombre + "\"")
                .contentType(tipo)
                .body(archivo);
    }

    /* =================== CURSOS Y VENCIMIENTOS (lectura) =================== */

    @GetMapping("/cursos")
    public String cursos(@RequestParam(required = false) Long empresa,
            @RequestParam(required = false) Long curso,
            @RequestParam(required = false) String estado,
            Model model) {

        // "todos" es sin filtro de estado, se usa para los contadores de arriba.
        // "lista" sí lleva el filtro de estado y es lo que se muestra en la tabla
        List<VigenciaParticipante> todos = cursoService.listar(empresa, curso, null);
        List<VigenciaParticipante> lista = cursoService.listar(empresa, curso, estado);

        model.addAttribute("activePage", "cursos");
        model.addAttribute("participantes", lista);
        model.addAttribute("totalParticipantes", todos.size());
        model.addAttribute("vigentes", cursoService.contar(todos, "VIGENTE"));
        model.addAttribute("porVencer", cursoService.contar(todos, "POR_VENCER"));
        model.addAttribute("vencidos", cursoService.contar(todos, "VENCIDO"));
        model.addAttribute("empresas", empresaRepository.findAllByOrderByNombreAsc());
        model.addAttribute("cursos", cursoRepository.findAll());
        model.addAttribute("empresaSel", empresa);
        model.addAttribute("cursoSel", curso);
        model.addAttribute("estadoSel", estado == null ? "" : estado);
        return "supervisor/cursos";
    }

    /* ============================ MI CUENTA ============================ */

    // "Mi cuenta" ahora es la página de perfil compartida por todos los roles
    @GetMapping("/cuenta")
    public String cuenta() {
        return "redirect:/perfil";
    }
}
