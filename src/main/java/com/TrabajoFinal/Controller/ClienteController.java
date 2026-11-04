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

@Controller
@RequiredArgsConstructor
@RequestMapping("/cliente")
public class ClienteController {

    private final CertificadoService certificadoService;
    private final UsuarioRepository usuarioRepository;
    private final CursoConsultaService cursoConsultaService;
    
    @GetMapping("/inicio")
    public String inicio(Model model, Authentication auth) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        var certificados = certificadoService.getCertificados(usuario.getEmpresa());
        var participantes = cursoConsultaService.listar(usuario.getEmpresa().getIdEmpresa(), null, null);
        model.addAttribute("usuario", usuario);
        model.addAttribute("totalCertificados", certificados.size());
        model.addAttribute("totalParticipantes", participantes.size());
        model.addAttribute("porVencer", cursoConsultaService.contar(participantes, "POR_VENCER"));
        model.addAttribute("activePage", "inicio");
        return "cliente/inicio";
    }

@GetMapping("/carrito")
public String carrito(Model model) {

    model.addAttribute("activePage", "carrito");

    return "cliente/carrito";

}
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
    public String cursos(Model model, Authentication auth) {
        var usuario = usuarioRepository.findByCorreo(auth.getName());
        var participantes = cursoConsultaService.listar(usuario.getEmpresa().getIdEmpresa(), null, null);
        model.addAttribute("participantes", participantes);
        model.addAttribute("totalParticipantes", participantes.size());
        model.addAttribute("activePage", "cursos");
        return "cliente/cursos";
}


@GetMapping("/reservas")
public String reservas(Model model) {

    model.addAttribute("activePage", "reservas");

    return "cliente/reservas";
}

@GetMapping("/cuenta")
public String cuenta(Model model){

    model.addAttribute("activePage", "cuenta");

    return "general/cuenta";
}


}