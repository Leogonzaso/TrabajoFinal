package com.TrabajoFinal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;
import com.TrabajoFinal.Repository.UsuarioRepository;
import com.TrabajoFinal.Service.CertificadoService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import com.TrabajoFinal.Service.CursoConsultaService;
import com.TrabajoFinal.Service.CotizacionService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import com.TrabajoFinal.Service.CursoService;
import com.TrabajoFinal.Service.CatalogoService;
import com.TrabajoFinal.Domain.Certificado;
import java.util.Locale;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente")
public class ClienteController {

    private final CertificadoService certificadoService;
    private final UsuarioRepository usuarioRepository;
    private final CursoConsultaService cursoConsultaService;
    private final CotizacionService cotizacionService;
    private final CursoService cursoService;
    private final CatalogoService catalogoService;
    
    
    @GetMapping("/inicio")
    public String inicio(Model model, Authentication auth) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        var certificados = certificadoService.getCertificados(usuario.getEmpresa());
        var participantes = cursoConsultaService.listar(usuario.getEmpresa().getIdEmpresa(), null, null);
        model.addAttribute("usuario", usuario);
        model.addAttribute("totalCertificados", certificados.size());
        model.addAttribute("totalParticipantes", participantes.size());
        model.addAttribute("porVencer", cursoConsultaService.contar(participantes, "POR_VENCER"));
        // Productos y servicios activos con su imagen para la sección del inicio
        model.addAttribute("destacados", catalogoService.destacados());
        model.addAttribute("activePage", "inicio");
        return "cliente/inicio";
    }

//@GetMapping("/carrito")
//public String carrito(Model model) {

    //model.addAttribute("activePage", "carrito");

    //return "cliente/carrito";

//}
@GetMapping("/tramites")
public String tramites(Model model) {

    model.addAttribute("activePage", "tramites");

    return "cliente/tramites";
}

@GetMapping("/certificados")
public String certificados(Model model, Authentication auth) {
    var usuario = usuarioRepository.findByCorreo(auth.getName());
    var certificados = certificadoService.getCertificados(usuario.getEmpresa());
    model.addAttribute("certificados", certificados);
    model.addAttribute("totalCertificados", certificados.size());
    model.addAttribute("activePage", "certificados");
    
    return "cliente/certificados";
    
}

    @GetMapping("/cursos")
public String cursos(@RequestParam(required = false) Long idCurso,
        @RequestParam(required = false) String estado,
        Model model, Authentication auth) {
    var usuario = usuarioRepository.findByCorreo(auth.getName());
    var participantes = cursoConsultaService.listar(usuario.getEmpresa().getIdEmpresa(), idCurso, estado);
    model.addAttribute("participantes", participantes);
    model.addAttribute("totalParticipantes", participantes.size());
    model.addAttribute("cursosEmpresa", cursoService.getCursosPorEmpresa(usuario.getEmpresa()));
    model.addAttribute("idCursoSel", idCurso);
    model.addAttribute("estadoSel", estado);
    model.addAttribute("activePage", "cursos");
    return "cliente/cursos";
}
    @GetMapping("/certificados/{idCertificado}/pdf")
    public ResponseEntity<byte[]> certificadoPdf(@PathVariable Long idCertificado,
            Authentication auth, Locale locale) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        try {
            // 1. Buscar el certificado validando empresa y estado
            Certificado certificado = certificadoService.getCertificado(idCertificado, usuario.getEmpresa());

            // 2. Generar el PDF
            byte[] archivo = certificadoService.pdf(certificado, locale);

            // 3. Enviarlo al navegador
            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION,
                            "inline; filename=\"" + certificado.getCodigoCertificado() + ".pdf\"")
                    .contentType(MediaType.APPLICATION_PDF)
                    .body(archivo);

        } catch (IllegalArgumentException e) {
            // El certificado no existe, no es de su empresa o no está aprobado
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/cursos/reporte")
public String reporteCursos(@RequestParam(required = false) Long idCurso,
        @RequestParam(required = false) String estado,
        Model model, Authentication auth) {
    
    var usuario = usuarioRepository.findByCorreo(auth.getName());
    var participantes = cursoConsultaService.listar(usuario.getEmpresa().getIdEmpresa(), idCurso, estado);
    model.addAttribute("usuario", usuario);
    model.addAttribute("participantes", participantes);
    model.addAttribute("vigentes", cursoConsultaService.contar(participantes, "VIGENTE"));
    model.addAttribute("porVencer", cursoConsultaService.contar(participantes, "POR_VENCER"));
    model.addAttribute("vencidos", cursoConsultaService.contar(participantes, "VENCIDO"));
    model.addAttribute("fechaGenerado", java.time.LocalDate.now());
    return "cliente/reporte-historial";
}

// "Mi cuenta" ahora es la página de perfil compartida por todos los roles
@GetMapping("/cuenta")
public String cuenta(){
    return "redirect:/perfil";
}

    @GetMapping("/cotizaciones")
    public String cotizaciones(Model model, Authentication auth) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        var cotizaciones = cotizacionService.getCotizaciones(usuario.getEmpresa());
        model.addAttribute("cotizaciones", cotizaciones);
        model.addAttribute("totalCotizaciones", cotizaciones.size());
        model.addAttribute("servicios", cotizacionService.getServicios());
        model.addAttribute("activePage", "cotizaciones");
        return "cliente/cotizaciones";
    }

    @PostMapping("/cotizaciones/guardar")
    public String guardarCotizacion(@RequestParam Long idItem, @RequestParam Integer cantidad,
            Authentication auth, RedirectAttributes redirectAttributes) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        if (cantidad == null || cantidad < 1) {
            redirectAttributes.addFlashAttribute("error", "cliente.cotizaciones.cantidadInvalida");
        } else {
            try {
                cotizacionService.save(usuario.getEmpresa(), idItem, cantidad);
                redirectAttributes.addFlashAttribute("exito", "cliente.cotizaciones.solicitudEnviada");
            } catch (IllegalArgumentException e) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
            }
        }
        return "redirect:/cliente/cotizaciones";
    }

    @PostMapping("/cotizaciones/estado")
    public String cambiarEstadoCotizacion(@RequestParam Long idCotizacion, @RequestParam String estado,
            Authentication auth, RedirectAttributes redirectAttributes) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        if (estado.equals("ACEPTADA") || estado.equals("RECHAZADA")) {
            try {
                cotizacionService.cambiarEstado(idCotizacion, estado, usuario.getEmpresa());
                redirectAttributes.addFlashAttribute("exito", "cliente.cotizaciones.decisionGuardada");
            } catch (IllegalArgumentException e) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
            }
        } else {
            redirectAttributes.addFlashAttribute("error", "cliente.cotizaciones.estadoInvalido");
        }
        return "redirect:/cliente/cotizaciones";
    }

    @PostMapping("/cotizaciones/eliminar")
    public String eliminarCotizacion(@RequestParam Long idCotizacion,
            Authentication auth, RedirectAttributes redirectAttributes) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        try {
            cotizacionService.delete(idCotizacion, usuario.getEmpresa());
            redirectAttributes.addFlashAttribute("exito", "cliente.cotizaciones.cancelada");
        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/cliente/cotizaciones";
    }
}
