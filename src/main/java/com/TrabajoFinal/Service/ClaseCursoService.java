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
                .orElseThrow(() -> new IllegalArgumentException("admin.clases.error.noExiste"));
    }

    //Este método guarda la fecha, la hora y la cantidad de cupos de una clase.
    @Transactional
    public void guardar(Long idClase, Long idCurso, LocalDateTime fechaHora, Integer cupos) {
        if (fechaHora == null || !fechaHora.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException("admin.clases.error.fecha");
        }
        if (cupos == null || cupos < 1) {
            throw new IllegalArgumentException("admin.clases.error.cupos");
        }
        if (idCurso == null) {
            throw new IllegalArgumentException("admin.clases.error.curso");
        }
        Curso curso = cursoRepository.findById(idCurso)
                .orElseThrow(() -> new IllegalArgumentException("curso.error.noExiste"));
        if (curso.getEmpresa() == null) {
            throw new IllegalArgumentException("admin.clases.error.empresa");
        }

        ClaseCurso clase = new ClaseCurso();
        if (idClase != null) {
            clase = buscar(idClase);
            if (!clase.getFechaHora().isAfter(LocalDateTime.now())) {
                throw new IllegalArgumentException("admin.clases.error.pasada");
            }
            if ((!clase.getCurso().getIdCurso().equals(idCurso) || !clase.getCupos().equals(cupos))
                    && reservaClaseRepository.countByClase_IdClase(idClase) > 0) {
                throw new IllegalArgumentException("admin.clases.error.reservas");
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
                    "admin.clases.error.guardar", e);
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
            throw new IllegalArgumentException("admin.clases.error.eliminar", e);
        }
    }
}
