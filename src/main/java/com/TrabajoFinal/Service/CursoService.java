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
            throw new IllegalArgumentException("Ingrese una descripción de hasta 200 caracteres.");
        }
        if (vigenciaMeses == null || vigenciaMeses < 1) {
            throw new IllegalArgumentException("Ingrese una vigencia mayor a cero.");
        }
        if (idEmpresa == null || idResponsable == null) {
            throw new IllegalArgumentException("Seleccione una empresa y un responsable.");
        }
        Empresa empresa = empresaRepository.findById(idEmpresa)
                .orElseThrow(() -> new IllegalArgumentException("La empresa no existe."));
        Usuario responsable = usuarioRepository.findById(idResponsable)
                .orElseThrow(() -> new IllegalArgumentException("El responsable no existe."));

        Curso curso = new Curso();
        if (idCurso != null) {
            curso = getCurso(idCurso).orElseThrow(() -> new IllegalArgumentException("El curso no existe."));
            if (curso.getEmpresa() != null && !idEmpresa.equals(curso.getEmpresa().getIdEmpresa())
                    && claseCursoRepository.existsByCurso_IdCurso(idCurso)) {
                throw new IllegalArgumentException("No se puede cambiar la empresa de un curso con clases agendadas.");
            }
        }
        curso.setDescripcion(descripcion.trim());
        curso.setVigenciaMeses(vigenciaMeses);
        curso.setEmpresa(empresa);
        curso.setResponsable(responsable);
        try {
            cursoRepository.saveAndFlush(curso);
        } catch (DataIntegrityViolationException e) {
            throw new IllegalArgumentException("No se pudo guardar el curso. Revise los datos y las clases agendadas.", e);
        }
    }

    //Este método elimina un curso si no tiene participantes o clases asociadas.
    @Transactional
    public void delete(Long idCurso) {
        if (!cursoRepository.existsById(idCurso)) {
            throw new IllegalArgumentException("El curso con ID " + idCurso + " no existe.");
        }
        try {
            cursoRepository.deleteById(idCurso);
            cursoRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se puede eliminar el curso. Tiene participantes o clases asociadas.", e);
        }
    }
}
