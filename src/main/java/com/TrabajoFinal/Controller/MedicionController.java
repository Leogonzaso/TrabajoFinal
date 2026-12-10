/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;

import com.TrabajoFinal.Domain.Medicion;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.EmpresaRepository;
import com.TrabajoFinal.Repository.EquipoRepository;
import com.TrabajoFinal.Repository.MedicionRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 *
 * @author leogo
 */
@Controller
@RequestMapping("/tecnico/mediciones")
public class MedicionController {

    @Autowired
    private MedicionRepository medicionRepository;

    @Autowired
    private EmpresaRepository empresaRepository;
    @Autowired
    private UsuarioRepository usuarioRepository;
    @Autowired
    private EquipoRepository equipoRepository;

    // Prepara el formulario y muestra las mediciones registradas.
    @GetMapping(
            "")
    public String listado(Model model) {
     
       {

    model.addAttribute("activePage", "mediciones");

            model.addAttribute(
                    "medicion",
                    new Medicion());

            model.addAttribute(
                    "mediciones",
                    medicionRepository.findAll());

            model.addAttribute(
                    "empresas",
                    empresaRepository.findAllByOrderByNombreAsc());

            model.addAttribute(
                    "equipos",
                    equipoRepository.findAll());

            return "tecnico/mediciones";
        }
    }

    // Registra la medición con su fecha y técnico.
    @PostMapping(
            "/guardar")
    public String guardar(Medicion medicion) {

        medicion.setFechaMedicion(
                LocalDateTime.now());

        Usuario tecnico
                = usuarioRepository
                        .findById(2L)
                        .orElse(null);

        medicion.setTecnico(tecnico);

        medicionRepository.save(medicion);

        return "redirect:/tecnico/mediciones";
    }
}
