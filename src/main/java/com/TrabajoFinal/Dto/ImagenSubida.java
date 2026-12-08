package com.TrabajoFinal.Dto;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * Resultado de subir una imagen: la URL que se guarda en la BD
 * y si quedó en Firebase o en la carpeta local de respaldo.
 */
@Getter
@AllArgsConstructor
public class ImagenSubida {

    private final String url;

    private final boolean enFirebase;
}
