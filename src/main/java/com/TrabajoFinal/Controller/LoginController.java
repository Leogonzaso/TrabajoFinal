package com.TrabajoFinal.Controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LoginController {

    @GetMapping("/login")
    public String login() {
        return "login/login";
    }

    @GetMapping("/redirect")
    public String redirect(Authentication auth) {

        System.out.println("ENTRO A REDIRECT");

        auth.getAuthorities().forEach(a
                -> System.out.println("ROL: " + a.getAuthority()));

        if (auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))) {

            return "redirect:/admin/inicio";
        }

        if (auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_TECNICO"))) {

            return "redirect:/tecnico/inicio";
        }

        if (auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_SUPERVISOR"))) {

            return "redirect:/supervisor/inicio";
        }

        return "redirect:/usuario/inicio";
    }
}
