package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Dto.ImagenSubida;
import com.TrabajoFinal.Repository.UsuarioRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Lógica de "Mi perfil": cada usuario edita sus propios datos,
 * su contraseña y su foto. Funciona igual para todos los roles.
 */
@Service
public class PerfilService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final ImagenService imagenService;

    public PerfilService(UsuarioRepository usuarioRepository,
            PasswordEncoder passwordEncoder,
            ImagenService imagenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.imagenService = imagenService;
    }

    // Busca al usuario logueado por su correo (el "username" del login)
    @Transactional(readOnly = true)
    public Usuario buscar(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo);
        if (usuario == null) {
            throw new IllegalArgumentException("Usuario no encontrado.");
        }
        return usuario;
    }

    // Actualiza nombre y apellidos. El correo, el rol y la empresa no se tocan aquí.
    @Transactional
    public void actualizarDatos(String correo, String nombre, String apellidos) {
        if (nombre == null || nombre.isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio.");
        }
        if (nombre.trim().length() > 100) {
            throw new IllegalArgumentException("El nombre puede tener hasta 100 caracteres.");
        }
        if (apellidos != null && apellidos.trim().length() > 100) {
            throw new IllegalArgumentException("Los apellidos pueden tener hasta 100 caracteres.");
        }

        Usuario usuario = buscar(correo);
        usuario.setNombre(nombre.trim());
        usuario.setApellidos(apellidos == null || apellidos.isBlank() ? null : apellidos.trim());
        usuarioRepository.save(usuario);
    }

    // Cambia la contraseña validando primero la actual
    @Transactional
    public void cambiarPassword(String correo, String actual, String nueva, String confirmar) {
        Usuario usuario = buscar(correo);

        // matches() compara contra lo guardado en BD (bcrypt o texto plano de los usuarios de prueba)
        if (actual == null || !passwordEncoder.matches(actual, usuario.getPassword())) {
            throw new IllegalArgumentException("La contraseña actual no es correcta.");
        }
        if (nueva == null || nueva.length() < 8
                || !nueva.matches(".*[A-Za-z].*") || !nueva.matches(".*[0-9].*")) {
            throw new IllegalArgumentException(
                    "La nueva contraseña debe tener al menos 8 caracteres, letras y números.");
        }
        if (!nueva.equals(confirmar)) {
            throw new IllegalArgumentException("La confirmación no coincide con la nueva contraseña.");
        }

        // encode() la guarda cifrada con bcrypt, igual que en el registro de usuarios
        usuario.setPassword(passwordEncoder.encode(nueva));
        usuarioRepository.save(usuario);
    }

    // Sube la foto a Firebase y guarda la URL en el usuario
    @Transactional
    public ImagenSubida cambiarFoto(String correo, MultipartFile foto) {
        Usuario usuario = buscar(correo);
        ImagenSubida subida = imagenService.subir(foto, "usuarios", usuario.getIdUsuario());
        usuario.setImagen(subida.getUrl());
        usuarioRepository.save(usuario);
        return subida;
    }

    @Transactional
    public void quitarFoto(String correo) {
        Usuario usuario = buscar(correo);
        usuario.setImagen(null);
        usuarioRepository.save(usuario);
    }
}
