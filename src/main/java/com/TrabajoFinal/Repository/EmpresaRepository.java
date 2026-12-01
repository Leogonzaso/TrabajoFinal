package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Empresa;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EmpresaRepository extends JpaRepository<Empresa, Long> {

    // Empresas en orden alfabético para los combos
    List<Empresa> findAllByOrderByNombreAsc();

}
