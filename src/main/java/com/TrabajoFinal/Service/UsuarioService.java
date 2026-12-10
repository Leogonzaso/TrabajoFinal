package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Domain.Rol;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.EmpresaRepository;
import com.TrabajoFinal.Repository.RolRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioService {

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private EmpresaRepository empresaRepository;

    @Autowired
    private RolRepository rolRepository;

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return usuarioRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Usuario> listarPorEmpresa(Long idEmpresa) {
        return usuarioRepository
                .findByEmpresa_IdEmpresaOrderByNombreAsc(idEmpresa);
    }

    @Transactional(readOnly = true)
    public Usuario buscar(Long id) {
        return usuarioRepository.findById(id).orElseThrow(
                () -> new IllegalArgumentException(
                        "usuario.error.noExiste"));
    }

    @Transactional(readOnly = true)
    public List<Empresa> listarEmpresas() {
        return empresaRepository.findAllByOrderByNombreAsc();
    }

    @Transactional(readOnly = true)
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }

    //Este método registra o actualiza los datos y el estado de un usuario.
    @Transactional
    public void guardar(
            Usuario datos,
            Long idEmpresa,
            Long idRol,
            String nuevaPassword,
            String correoAdministrador) {

        if (datos.getNombre() == null
                || datos.getNombre().isBlank()) {

            throw new IllegalArgumentException(
                    "usuario.error.nombre");
        }

        String apellidos = datos.getApellidos();
        if (apellidos != null) {
            apellidos = apellidos.trim();
            if (apellidos.length() > 100) {
                throw new IllegalArgumentException(
                        "usuario.error.apellidos");
            }
        }

        if (datos.getCorreo() == null
                || datos.getCorreo().isBlank()) {

            throw new IllegalArgumentException(
                    "usuario.error.correoObligatorio");
        }

        String correo = datos.getCorreo()
                .trim()
                .toLowerCase();

        if (!correo.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "usuario.error.correoInvalido");
        }

        if (idEmpresa == null || idRol == null) {

            throw new IllegalArgumentException(
                    "usuario.error.empresaRol");
        }

        Empresa empresa = empresaRepository
                .findById(idEmpresa)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "empresa.error.noExiste"));

        Rol rol = rolRepository
                .findById(idRol)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "usuario.error.rol"));

        if (!"ACTIVA".equals(empresa.getEstado())) {

            throw new IllegalArgumentException(
                    "usuario.error.empresaInactiva");
        }

        Usuario usuario;

        if (datos.getIdUsuario() == null) {
            usuario = new Usuario();
        } else {
            usuario = buscar(datos.getIdUsuario());
        }

        Usuario existente = usuarioRepository
                .findByCorreo(correo);

        if (existente != null
                && !existente.getIdUsuario()
                        .equals(usuario.getIdUsuario())) {

            throw new IllegalArgumentException(
                    "usuario.error.correoDuplicado");
        }

        if (usuario.getIdUsuario() != null
                && correoAdministrador != null
                && usuario.getCorreo()
                        .equalsIgnoreCase(correoAdministrador)) {

            if (!"ADMIN".equals(rol.getNombre())) {
                throw new IllegalArgumentException(
                        "usuario.error.rolPropio");
            }

            if (!datos.isActivo()) {
                throw new IllegalArgumentException(
                        "usuario.error.cuentaPropia");
            }
        }

        if (nuevaPassword != null
                && !nuevaPassword.isBlank()) {

            if (nuevaPassword.length() < 8
                    || !nuevaPassword.matches(".*[A-Za-z].*")
                    || !nuevaPassword.matches(".*[0-9].*")) {

                throw new IllegalArgumentException(
                        "usuario.password.requisitos");
            }

            BCryptPasswordEncoder cifrador
                    = new BCryptPasswordEncoder();

            usuario.setPassword(
                    "{bcrypt}" + cifrador.encode(nuevaPassword));

        } else if (usuario.getIdUsuario() == null) {

            throw new IllegalArgumentException(
                    "usuario.error.passwordObligatoria");
        }

        usuario.setNombre(datos.getNombre().trim());
        usuario.setApellidos(apellidos);
        usuario.setCorreo(correo);
        usuario.setEmpresa(empresa);
        usuario.setRol(rol);
        usuario.setActivo(datos.isActivo());

        usuarioRepository.save(usuario);
    }

    public Usuario obtenerPorCorreo(String correo) {
        return usuarioRepository.findByCorreo(correo);
    }
//        se utiliza para recuperar contrasena
    @Transactional
    public void actualizarPassword(
            Usuario usuario,
            String nuevaPassword) {

        BCryptPasswordEncoder cifrador
                = new BCryptPasswordEncoder();

        usuario.setPassword(
                "{bcrypt}" + cifrador.encode(nuevaPassword));

        usuarioRepository.save(usuario);
    }

}
