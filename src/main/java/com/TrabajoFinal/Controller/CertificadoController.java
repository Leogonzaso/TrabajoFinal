/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;


import com.TrabajoFinal.Domain.Certificado;
import com.TrabajoFinal.Domain.Medicion;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.CertificadoRepository;
import com.TrabajoFinal.Repository.MedicionRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tecnico/certificados")
public class CertificadoController {
    
 @Autowired
    private MedicionRepository medicionRepository;

    @Autowired
    private CertificadoRepository certificadoRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

// Genera el certificado de la medición cuando aún no existe o fue rechazado.
@GetMapping("/crear/{idMedicion}")
public String crearCertificado(
        @PathVariable Long idMedicion,
        Authentication auth) {

    Medicion medicion = medicionRepository
            .findById(idMedicion)
            .orElse(null);

    if (medicion == null) {
        return "redirect:/tecnico/certificados";
    }
    
    Optional<Certificado> existente =
        certificadoRepository
                .findTopByMedicion_IdMedicionOrderByIdCertificadoDesc(idMedicion);

if (existente.isPresent()) {

    String estado = existente.get().getEstado();

    if (!Certificado.RECHAZADO.equals(estado)) {
        return "redirect:/tecnico/certificados";
    }
}

    Usuario usuario = usuarioRepository
            .findByCorreo(auth.getName());

    Certificado certificado = new Certificado();

    certificado.setEmpresa(medicion.getEmpresa());

    certificado.setMedicion(medicion);

    certificado.setUsuarioCreador(usuario);

    long consecutivo = certificadoRepository.count() + 1;
    certificado.setCodigoCertificado(
        String.format("CERT-%03d", consecutivo));

    certificado.setTipoCertificado(
            "Buen Funcionamiento");

    certificado.setFechaEmision(
            LocalDate.now());

    certificado.setFechaVencimiento(
            LocalDate.now().plusYears(1));

    certificado.setFechaCreacion(
            LocalDateTime.now());

    certificado.setEstado(
            Certificado.PENDIENTE);

    certificadoRepository.save(certificado);

    return "redirect:/tecnico/certificados";
}
}


