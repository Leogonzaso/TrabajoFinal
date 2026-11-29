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
                        "Usuario no encontrado."));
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
                    "El nombre del usuario es obligatorio.");
        }

        String apellidos = datos.getApellidos();
        if (apellidos != null) {
            apellidos = apellidos.trim();
            if (apellidos.length() > 100) {
                throw new IllegalArgumentException(
                        "Los apellidos pueden tener hasta 100 caracteres.");
            }
        }

        if (datos.getCorreo() == null
                || datos.getCorreo().isBlank()) {

            throw new IllegalArgumentException(
                    "El correo electronico es obligatorio.");
        }

        String correo = datos.getCorreo()
                .trim()
                .toLowerCase();

        if (!correo.matches(
                "^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {

            throw new IllegalArgumentException(
                    "El correo electronico no es valido.");
        }

        if (idEmpresa == null || idRol == null) {

            throw new IllegalArgumentException(
                    "Debe seleccionar una empresa y un rol.");
        }

        Empresa empresa = empresaRepository
                .findById(idEmpresa)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "La empresa no existe."));

        Rol rol = rolRepository
                .findById(idRol)
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "El rol no existe."));

        if (!"ACTIVA".equals(empresa.getEstado())) {

            throw new IllegalArgumentException(
                    "No se pueden asignar usuarios "
                    + "a una empresa inactiva.");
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
                    "Ya existe un usuario con ese correo.");
        }

        if (usuario.getIdUsuario() != null
                && correoAdministrador != null
                && usuario.getCorreo()
                        .equalsIgnoreCase(correoAdministrador)) {

            if (!"ADMIN".equals(rol.getNombre())) {
                throw new IllegalArgumentException(
                        "No puede quitarse su propio rol ADMIN.");
            }

            if (!datos.isActivo()) {
                throw new IllegalArgumentException(
                        "No puede desactivar su propia cuenta.");
            }
        }

        if (nuevaPassword != null
                && !nuevaPassword.isBlank()) {

            if (nuevaPassword.length() < 8
                    || !nuevaPassword.matches(".*[A-Za-z].*")
                    || !nuevaPassword.matches(".*[0-9].*")) {

                throw new IllegalArgumentException(
                        "La contrasena debe tener al menos "
                        + "8 caracteres, letras y numeros.");
            }

            BCryptPasswordEncoder cifrador
                    = new BCryptPasswordEncoder();

            usuario.setPassword(
                    "{bcrypt}" + cifrador.encode(nuevaPassword));

        } else if (usuario.getIdUsuario() == null) {

            throw new IllegalArgumentException(
                    "La contrasena es obligatoria "
                    + "para usuarios nuevos.");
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
