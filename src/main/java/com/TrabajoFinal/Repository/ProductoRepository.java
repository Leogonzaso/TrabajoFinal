package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    @Query("SELECT p FROM Producto p JOIN FETCH p.item i ORDER BY i.nombre")
    List<Producto> findAllConItem();

    @Query("SELECT DISTINCT i.categoria FROM Producto p JOIN p.item i "
            + "WHERE i.categoria IS NOT NULL ORDER BY i.categoria")
    List<String> findCategorias();

    @Query("SELECT DISTINCT p.ubicacion FROM Producto p "
            + "WHERE p.ubicacion IS NOT NULL ORDER BY p.ubicacion")
    List<String> findUbicaciones();
    //tecnico
    List<Producto> findByStockActualLessThanEqual(
        Integer stockActual);
    
}
