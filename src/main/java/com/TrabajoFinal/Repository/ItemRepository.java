package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Item findByCodigo(String codigo);
    public List<Item> findByTipoItemAndEstado(String tipoItem, String estado);
}
