package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.ClaseCurso;
import com.TrabajoFinal.Domain.Curso;
import com.TrabajoFinal.Repository.ClaseCursoRepository;
import com.TrabajoFinal.Repository.CursoRepository;
import com.TrabajoFinal.Repository.ReservaClaseRepository;
import java.time.LocalDateTime;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ClaseCursoService {

    private final ClaseCursoRepository claseCursoRepository;
    private final CursoRepository cursoRepository;
    private final ReservaClaseRepository reservaClaseRepository;

    //Este método obtiene las clases agendadas para el administrador.
    @Transactional(readOnly = true)
    public List<ClaseCurso> listar() {
        return claseCursoRepository.findAllByOrderByFechaHoraDesc();
    }

    //Este método busca la clase que se va a modificar.
    @Transactional(readOnly = true)
    public ClaseCurso buscar(Long idClase) {
        return claseCursoRepository.findById(idClase)
                .orElseThrow(() -> new IllegalArgumentException("La clase no existe."));
    }

    //Este método guarda la fecha, la hora y la cantidad de cupos de una clase.
    @Transactional
    public void guardar(Long idClase, Long idCurso, LocalDateTime fechaHora, Integer cupos) {
        if (fechaHora == null || !fechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("Seleccione una fecha y hora futuras.");
        }
        if (cupos == null || cupos < 1) {
            throw new IllegalArgumentException("Ingrese al menos un cupo.");
        }
        if (idCurso == null) {
            throw new IllegalArgumentException("Seleccione un curso.");
        }
        Curso curso = cursoRepository.findById(idCurso)
                .orElseThrow(() -> new IllegalArgumentException("El curso no existe."));
        if (curso.getEmpresa() == null) {
            throw new IllegalArgumentException("Seleccione un curso con empresa asignada.");
        }

        ClaseCurso clase = new ClaseCurso();
        if (idClase != null) {
            clase = buscar(idClase);
            if (!clase.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("La clase ya pasó.");
            }
            if ((!clase.getCurso().getIdCurso().equals(idCurso) || !clase.getCupos().equals(cupos))
                    && reservaClaseRepository.countByClase_IdClase(idClase) > 0) {
                throw new IllegalArgumentException("La clase tiene reservas. Puede modificar la fecha y la hora.");
            }
        }
        clase.setCurso(curso);
        clase.setIdEmpresa(curso.getEmpresa().getIdEmpresa());
        clase.setFechaHora(fechaHora);
        clase.setCupos(cupos);
        try {
            claseCursoRepository.saveAndFlush(clase);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException(
                    "No se pudo guardar. Revise si el curso ya tiene una clase a esa hora o si la clase recibió reservas.", e);
        }
    }

    //Este método elimina una clase si todavía no tiene reservas.
    @Transactional
    public void eliminar(Long idClase) {
        ClaseCurso clase = buscar(idClase);
        try {
            claseCursoRepository.delete(clase);
            claseCursoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("No se puede eliminar una clase con reservas.", e);
        }
    }
}
