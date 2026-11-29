package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.util.List;
import java.time.LocalDateTime;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    //Este método carga una cuenta activa y comprueba si está bloqueada.
    @Override
    public UserDetails loadUserByUsername(String correo)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByCorreo(correo);

        if (usuario == null || !usuario.isActivo()) {
            throw new UsernameNotFoundException(
                    "Usuario no encontrado");
        }
        //usuario bloqueado no puede ingresar
        if (usuario.getBloqueoHasta() != null
                && usuario.getBloqueoHasta().isAfter(LocalDateTime.now())) {

            throw new UsernameNotFoundException(
                    "Cuenta bloqueada temporalmente. Intente nuevamente más tarde.");
        }

        return new User(
                usuario.getCorreo(),
                usuario.getPassword(),
                List.of(
                        new SimpleGrantedAuthority(
                                "ROLE_" + usuario.getRol().getNombre()
                        )
                )
        );
    }
}
