/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.ui.Model;

@Controller
@RequestMapping("/cliente")
public class ClienteController {

@GetMapping("/inicio")
public String inicio(Model model) {

    model.addAttribute("activePage", "inicio");

    return "cliente/inicio";

}

@GetMapping("/carrito")
public String carrito(Model model) {

    model.addAttribute("activePage", "carrito");

    return "cliente/carrito";

}

}