package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Producto;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ProductoRepository extends JpaRepository<Producto, Long> {

    // JOIN FETCH trae el item en la misma consulta y evita hacer una consulta por cada producto
    @Query("SELECT p FROM Producto p JOIN FETCH p.item i ORDER BY i.nombre")
    List<Producto> findAllConItem();

    // Categorías sin repetir para el combo del filtro
    @Query("SELECT DISTINCT i.categoria FROM Producto p JOIN p.item i "
            + "WHERE i.categoria IS NOT NULL ORDER BY i.categoria")
    List<String> findCategorias();

    // Ubicaciones sin repetir para el combo del filtro
    @Query("SELECT DISTINCT p.ubicacion FROM Producto p "
            + "WHERE p.ubicacion IS NOT NULL ORDER BY p.ubicacion")
    List<String> findUbicaciones();
    //tecnico
    List<Producto> findByStockActualLessThanEqual(
        Integer stockActual);
    
}
