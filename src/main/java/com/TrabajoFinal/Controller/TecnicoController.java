/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;

/**
 *
 * @author leogo
 */
import com.TrabajoFinal.Repository.CertificadoRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import com.TrabajoFinal.Repository.MedicionRepository;
import org.springframework.beans.factory.annotation.Autowired;

@Controller
@RequestMapping("/tecnico")
public class TecnicoController {

    @Autowired
    private CertificadoRepository certificadoRepository;
    @Autowired
    private MedicionRepository medicionRepository;

    @GetMapping("/inicio")
    public String inicio(Model model) {

        model.addAttribute("activePage", "inicio");

        return "tecnico/inicio";
    }

    @GetMapping("/cursos")
    public String empresas(Model model) {

        model.addAttribute("activePage", "cursos");

        return "tecnico/cursos";
    }

    @GetMapping("/certificados")
    public String certificados(Model model) {

        model.addAttribute("activePage", "certificados");

        model.addAttribute(
                "mediciones",
                medicionRepository.findAll());

        model.addAttribute(
                "certificadoRepository",
                certificadoRepository);

        return "tecnico/certificados";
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
