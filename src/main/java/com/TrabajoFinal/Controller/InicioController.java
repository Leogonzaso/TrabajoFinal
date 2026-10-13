/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class InicioController {

 @GetMapping("/admin/inicio")
public String admin() {
    return "admin/inicio";
}

@GetMapping("/tecnico/inicio")
public String tecnico() {
    return "tecnico/inicio";
}

@GetMapping("/supervisor/inicio")
public String supervisor() {
    return "supervisor/inicio";
}

@GetMapping("/usuario/inicio")
public String usuario() {
    return "usuario/inicio";
}
}
