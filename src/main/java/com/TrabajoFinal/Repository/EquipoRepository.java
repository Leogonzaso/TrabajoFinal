/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Equipo;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 *
 * @author leogo
 */
public interface EquipoRepository
        extends JpaRepository<Equipo, Long> {

    boolean existsByIdentificador(String identificador);

    boolean existsByNumeroSerie(String numeroSerie);
    //buscar equipo
    List<Equipo> findByEmpresa_IdEmpresa(Long idEmpresa);
}
