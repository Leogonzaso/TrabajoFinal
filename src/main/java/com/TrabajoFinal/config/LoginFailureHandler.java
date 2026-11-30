package com.TrabajoFinal.Config;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.UsuarioRepository;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.stereotype.Component;

@Component
public class LoginFailureHandler
        implements AuthenticationFailureHandler {

    @Autowired
    private UsuarioRepository usuarioRepository;

    //Este método registra intentos de ingreso fallidos de cuentas activas.
    @Override
    public void onAuthenticationFailure(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException exception)
            throws IOException, ServletException {

        System.out.println("FAILURE HANDLER EJECUTADO");

        String correo = request.getParameter("username");

        System.out.println("CORREO: " + correo);

        Usuario usuario =
                usuarioRepository.findByCorreo(correo);

        if (usuario != null && usuario.isActivo()) {

            Integer intentos =
                    usuario.getIntentosFallidos();

            if (intentos == null) {
                intentos = 0;
            }

            intentos++;

            usuario.setIntentosFallidos(intentos);

            if (intentos >= 3) {

                usuario.setBloqueoHasta(
                        LocalDateTime.now().plusMinutes(10));

                usuario.setIntentosFallidos(0);

                usuarioRepository.save(usuario);

                System.out.println(
                        "USUARIO BLOQUEADO POR 10 MINUTOS");

                response.sendRedirect(
                        request.getContextPath()
                        + "/login?bloqueado");

                return;
            }

            usuarioRepository.save(usuario);
        }


        response.sendRedirect(
                request.getContextPath()
                + "/login?error");
    }
}
