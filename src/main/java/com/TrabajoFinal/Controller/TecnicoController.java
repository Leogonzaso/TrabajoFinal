/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;

/**
 *
 * @author leogo
 */
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/tecnico")
public class TecnicoController {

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

    @GetMapping("/mediciones")
    public String usuarios(Model model) {

        model.addAttribute("activePage", "mediciones");

        return "tecnico/mediciones";
    }

    @GetMapping("/certificados")
    public String certificados(Model model) {

        model.addAttribute("activePage", "certificados");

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
