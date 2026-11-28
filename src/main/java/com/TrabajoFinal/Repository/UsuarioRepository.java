package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Usuario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {

    Usuario findByCorreo(String correo);

    List<Usuario> findAllByOrderByNombreAsc();

    List<Usuario> findByEmpresa_IdEmpresaOrderByNombreAsc(
            Long idEmpresa);

}
