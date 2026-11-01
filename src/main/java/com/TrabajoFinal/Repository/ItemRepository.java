package com.TrabajoFinal.Repository;

import com.TrabajoFinal.Domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ItemRepository extends JpaRepository<Item, Long> {

    Item findByCodigo(String codigo);
}
