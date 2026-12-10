package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Curso;
import com.TrabajoFinal.Domain.Empresa;
import com.TrabajoFinal.Domain.Usuario;
import com.TrabajoFinal.Repository.ClaseCursoRepository;
import com.TrabajoFinal.Repository.CursoRepository;
import com.TrabajoFinal.Repository.EmpresaRepository;
import com.TrabajoFinal.Repository.UsuarioRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CursoService {

    private final CursoRepository cursoRepository;
    private final EmpresaRepository empresaRepository;
    private final UsuarioRepository usuarioRepository;
    private final ClaseCursoRepository claseCursoRepository;

    //Este método obtiene los cursos registrados.
    @Transactional(readOnly = true)
    public List<Curso> getCursos() {
        return cursoRepository.findAll();
    }

    //Este método busca el curso por su identificador.
    @Transactional(readOnly = true)
    public Optional<Curso> getCurso(Long idCurso) {
        return cursoRepository.findById(idCurso);
    }

    //Este método obtiene los cursos asignados a una empresa.
    @Transactional(readOnly = true)
    public List<Curso> getCursosPorEmpresa(Empresa empresa) {
        return cursoRepository.findByEmpresa(empresa);
    }

    //Este método valida las relaciones y guarda el curso nuevo o modificado.
    @Transactional
    public void save(Long idCurso, String descripcion, Integer vigenciaMeses, Long idEmpresa, Long idResponsable) {
        if (descripcion == null || descripcion.isBlank() || descripcion.trim().length() > 200) {
            throw new IllegalArgumentException("curso.error.descripcion");
        }
        if (vigenciaMeses == null || vigenciaMeses < 1) {
            throw new IllegalArgumentException("curso.error.vigencia");
        }
        if (idEmpresa == null || idResponsable == null) {
            throw new IllegalArgumentException("curso.error.empresaResponsable");
        }
        Empresa empresa = empresaRepository.findById(idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("empresa.error.noExiste"));
        Usuario responsable = usuarioRepository.findById(idResponsable)
                .orElseThrow(() -> new IllegalArgumentException("curso.error.responsable"));

        Curso curso = new Curso();
        if (idCurso != null) {
            curso = getCurso(idCurso).orElseThrow(() -> new IllegalArgumentException("curso.error.noExiste"));
            if (curso.getEmpresa() != null && !idEmpresa.equals(curso.getEmpresa().getIdEmpresa())
                    && claseCursoRepository.existsByCurso_IdCurso(idCurso)) {
                throw new IllegalArgumentException("curso.error.cambioEmpresa");
            }
        }
        curso.setDescripcion(descripcion.trim());
        curso.setVigenciaMeses(vigenciaMeses);
        curso.setEmpresa(empresa);
        curso.setResponsable(responsable);
        try {
            cursoRepository.saveAndFlush(curso);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("curso.error.guardar", e);
        }
    }

    //Este método elimina un curso si no tiene participantes o clases asociadas.
    @Transactional
    public void delete(Long idCurso) {
        if (!cursoRepository.existsById(idCurso)) {
            throw new IllegalArgumentException("curso.error.noExisteId");
        }
        try {
            cursoRepository.deleteById(idCurso);
            cursoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("curso.error.eliminar", e);
        }
    }
}
