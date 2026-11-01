/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.TrabajoFinal.Repository;
import com.TrabajoFinal.Domain.Medicion;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 *
 * @author leogo
 */
public interface MedicionRepository
        extends JpaRepository<Medicion, Long> {

}
