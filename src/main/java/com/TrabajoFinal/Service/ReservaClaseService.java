package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.ClaseCurso;
import com.TrabajoFinal.Domain.ReservaClase;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.ClaseCursoRepository;
import com.TrabajoFinal.Repository.ReservaClaseRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservaClaseService {

    private final ClaseCursoRepository claseCursoRepository;
    private final ReservaClaseRepository reservaClaseRepository;
    private final UsuarioRepository usuarioRepository;

    //Este método lista las próximas clases para la empresa del cliente.
    @Transactional(readOnly = true)
    public List<ClaseCurso> listarClases(Usuario usuario, LocalDateTime ahora) {
        if (usuario == null || !usuario.isActivo() || usuario.getEmpresa() == null) {
            return List.of();
        }
        return claseCursoRepository.findByIdEmpresaAndFechaHoraAfterOrderByFechaHoraAsc(
                usuario.getEmpresa().getIdEmpresa(), ahora);
    }

    //Este método lista las próximas reservaciones del cliente.
    @Transactional(readOnly = true)
    public List<ReservaClase> listarReservas(Usuario usuario, LocalDateTime ahora) {
        if (usuario == null || !usuario.isActivo()) {
            return List.of();
        }
        return reservaClaseRepository
                .findByUsuario_IdUsuarioAndClase_FechaHoraAfterOrderByClase_FechaHoraAsc(usuario.getIdUsuario(), ahora);
    }

    //Este método calcula los cupos que aún puede reservar el cliente.
    @Transactional(readOnly = true)
    public int cuposDisponibles(ClaseCurso clase) {
        return Math.max(0, clase.getCupos() - reservaClaseRepository.countByClase_IdClase(clase.getIdClase()));
    }

    //Este método asigna un cupo libre al usuario de la sesión.
    @Transactional
    public void reservar(Long idClase, String correo) {
        Usuario usuario = buscarClienteActivo(correo);
        ClaseCurso clase = claseCursoRepository.findById(idClase)
                .orElseThrow(() -> new IllegalArgumentException("La clase no está disponible."));
        if (usuario.getEmpresa() == null || !clase.getIdEmpresa().equals(usuario.getEmpresa().getIdEmpresa())
                || !clase.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("La clase no está disponible.");
        }

        int numeroCupo = 1;
        for (ReservaClase ocupada : reservaClaseRepository.findByClase_IdClaseOrderByNumeroCupoAsc(idClase)) {
            if (ocupada.getUsuario().getIdUsuario().equals(usuario.getIdUsuario())) {
                throw new IllegalArgumentException("Ya tiene una reserva para esta clase.");
            }
            if (ocupada.getNumeroCupo() == numeroCupo) {
                numeroCupo++;
            }
        }
        if (numeroCupo > clase.getCupos()) {
            throw new IllegalArgumentException("La clase no tiene cupos disponibles.");
        }

        ReservaClase reserva = new ReservaClase();
        reserva.setClase(clase);
        reserva.setUsuario(usuario);
        reserva.setIdCurso(clase.getCurso().getIdCurso());
        reserva.setCuposClase(clase.getCupos());
        reserva.setNumeroCupo(numeroCupo);
        try {
            reservaClaseRepository.saveAndFlush(reserva);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("La disponibilidad cambió. Revise los cupos e intente de nuevo.", e);
        }
    }

    //Este método libera un cupo de una reserva propia antes de la clase.
    @Transactional
    public void cancelar(Long idReserva, String correo) {
        Usuario usuario = buscarClienteActivo(correo);
        ReservaClase reserva = reservaClaseRepository.findByIdReservaAndUsuario_IdUsuario(idReserva, usuario.getIdUsuario())
                .orElseThrow(() -> new IllegalArgumentException("La reserva no existe."));
        ClaseCurso clase = reserva.getClase();
        if (!clase.getFechaHora().isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Esta reserva ya no se puede cancelar.");
        }
        try {
            reservaClaseRepository.delete(reserva);
            reservaClaseRepository.flush();
        } catch (OptimisticLockingFailureException e) {
            throw new IllegalArgumentException("La reserva ya fue cancelada.", e);
        }
    }

    //Este método busca al cliente y comprueba si la cuenta sigue activa.
    private Usuario buscarClienteActivo(String correo) {
        Usuario usuario = usuarioRepository.findByCorreo(correo);
        if (usuario == null || !usuario.isActivo()) {
            throw new IllegalArgumentException("No se puede gestionar una reserva con esta cuenta.");
        }
        return usuario;
    }
}
