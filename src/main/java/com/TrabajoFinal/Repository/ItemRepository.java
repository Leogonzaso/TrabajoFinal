package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Item findByCodigo(String codigo);
    public List<Item> findByTipoItemAndEstado(String tipoItem, String estado);

    // Catálogo completo para el admin, ordenado por tipo y nombre
    List<Item> findAllByOrderByTipoItemAscNombreAsc();

    // Items activos de ciertos tipos (para el inicio del cliente)
    List<Item> findByEstadoAndTipoItemInOrderByNombreAsc(String estado, List<String> tipos);
}
