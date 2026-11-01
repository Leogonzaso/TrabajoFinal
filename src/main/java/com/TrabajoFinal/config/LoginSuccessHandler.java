package com.TrabajoFinal.Config;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

@Component
public class LoginSuccessHandler
        implements AuthenticationSuccessHandler {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        String correo = authentication.getName();

        Usuario usuario =
                usuarioRepository.findByCorreo(correo);

        if (usuario != null) {

            usuario.setIntentosFallidos(0);

            usuario.setBloqueoHasta(null);

            usuarioRepository.save(usuario);
        }

        response.sendRedirect("/redirect");
    }
}