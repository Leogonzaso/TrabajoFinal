package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Curso;
import com.TrabajoFinal.Domain.Empresa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CursoRepository extends JpaRepository<Curso, Long> {

    //Este método busca los cursos de la empresa seleccionada.
    public List<Curso> findByEmpresa(Empresa empresa);
}
