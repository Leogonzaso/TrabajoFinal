package com.TrabajoFinal.Service;

import com.TrabajoFinal.Domain.Item;
import com.TrabajoFinal.Dto.ImagenSubida;
import com.TrabajoFinal.Repository.ItemRepository;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

/**
 * Catálogo de items (productos, servicios y cursos) con su imagen.
 */
@Service
public class CatalogoService {

    private final ItemRepository itemRepository;
    private final ImagenService imagenService;

    public CatalogoService(ItemRepository itemRepository, ImagenService imagenService) {
        this.itemRepository = itemRepository;
        this.imagenService = imagenService;
    }

    // Todos los items, o solo los de un tipo si viene el filtro
    @Transactional(readOnly = true)
    public List<Item> listar(String tipo) {
        List<Item> items = itemRepository.findAllByOrderByTipoItemAscNombreAsc();
        if (tipo == null || tipo.isBlank()) {
            return items;
        }
        return items.stream().filter(i -> tipo.equals(i.getTipoItem())).toList();
    }

    // Items activos que se muestran en el inicio del cliente
    @Transactional(readOnly = true)
    public List<Item> destacados() {
        return itemRepository.findByEstadoAndTipoItemInOrderByNombreAsc(
                "ACTIVO", List.of("PRODUCTO", "SERVICIO"));
    }

    // Sube la imagen a Firebase y guarda la URL en el item
    @Transactional
    public ImagenSubida cambiarImagen(Long idItem, MultipartFile archivo) {
        Item item = itemRepository.findById(idItem)
                .orElseThrow(() -> new IllegalArgumentException("catalogo.error.noExiste"));
        ImagenSubida subida = imagenService.subir(archivo, "productos", item.getIdItem());
        item.setImagen(subida.getUrl());
        itemRepository.save(item);
        return subida;
    }

    // Deja el item sin imagen (se mostrará el ícono por defecto)
    @Transactional
    public void quitarImagen(Long idItem) {
        Item item = itemRepository.findById(idItem)
                .orElseThrow(() -> new IllegalArgumentException("catalogo.error.noExiste"));
        item.setImagen(null);
        itemRepository.save(item);
    }
}
