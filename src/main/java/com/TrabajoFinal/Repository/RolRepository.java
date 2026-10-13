/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Rol;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolRepository
        extends JpaRepository<Rol, Long> {
}