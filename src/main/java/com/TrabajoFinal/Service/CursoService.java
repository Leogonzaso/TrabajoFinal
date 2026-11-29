package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Curso;
import com.TrabajoFinal.Repository.CursoRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.TrabajoFinal.Domain.Empresa;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;

    @Transactional(readOnly = true)
    public List<Curso> getCursos() {
        return cursoRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Curso> getCurso(Long idCurso) {
        return cursoRepository.findById(idCurso);
    }
    @Transactional(readOnly = true)
    public List<Curso> getCursosPorEmpresa(Empresa empresa) {
        return cursoRepository.findByEmpresa(empresa);
    }

    @Transactional
    public void save(Curso curso) {
        cursoRepository.save(curso);
    }

    @Transactional
    public void delete(Long idCurso) {
        if (!cursoRepository.existsById(idCurso)) {
            throw new IllegalArgumentException("El curso con ID " + idCurso + " no existe.");
        }
        try {
            cursoRepository.deleteById(idCurso);
            cursoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el curso. Tiene participantes asociados.", e);
        }
    }
}