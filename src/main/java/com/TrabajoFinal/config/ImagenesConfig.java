package com.TrabajoFinal.config;

import java.nio.file.Paths;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Publica la carpeta local "uploads" en la ruta /uploads/** para poder
 * mostrar las imágenes que se guardaron con el respaldo local.
 * (Las que están en Firebase se muestran directo con su URL.)
 */
@Configuration
public class ImagenesConfig implements WebMvcConfigurer {

    @Value("${imagenes.local.path:uploads}")
    private String carpetaLocal;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String ruta = Paths.get(carpetaLocal).toAbsolutePath().toUri().toString();
        registry.addResourceHandler("/uploads/**").addResourceLocations(ruta);
    }
}
