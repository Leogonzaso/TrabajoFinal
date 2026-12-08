package com.TrabajoFinal.Service;

import com.TrabajoFinal.Dto.ImagenSubida;
import com.TrabajoFinal.config.FirebaseStorageService;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/**
 * Sube las imágenes del sistema (productos y fotos de perfil).
 *
 * Primero intenta subirlas a Firebase Storage. Si Firebase falla
 * (por ejemplo, porque el bucket no está activado) y el respaldo local
 * está encendido, la guarda en la carpeta "uploads" del servidor para
 * que el sistema siga funcionando.
 */
@Service
public class ImagenService {

    private static final Logger log = LoggerFactory.getLogger(ImagenService.class);

    // Tamaño máximo permitido: 5 MB
    private static final long MAX_BYTES = 5L * 1024 * 1024;

    // Extensiones de imagen que aceptamos
    private static final Set<String> EXTENSIONES = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif");

    private final FirebaseStorageService firebaseStorageService;

    @Value("${imagenes.respaldo-local:true}")
    private boolean respaldoLocal;

    @Value("${imagenes.local.path:uploads}")
    private String carpetaLocal;

    public ImagenService(FirebaseStorageService firebaseStorageService) {
        this.firebaseStorageService = firebaseStorageService;
    }

    /**
     * Valida y sube la imagen.
     *
     * @param archivo imagen que viene del formulario
     * @param carpeta carpeta dentro del bucket: "productos" o "usuarios"
     * @param id      id del registro, se usa para el nombre del archivo
     */
    public ImagenSubida subir(MultipartFile archivo, String carpeta, Long id) {
        validar(archivo);

        // 1) Intentamos con Firebase (lo que vimos en clase)
        try {
            String url = firebaseStorageService.uploadImage(archivo, carpeta, id.intValue());
            return new ImagenSubida(url, true);
        } catch (Exception e) {
            log.warn("No se pudo subir la imagen a Firebase: {}", e.getMessage());
            if (!respaldoLocal) {
                throw new IllegalStateException(
                        "No se pudo subir la imagen a Firebase. Revise la configuración de Storage.");
            }
        }

        // 2) Respaldo: se guarda en la carpeta local del proyecto
        try {
            String nombre = "img" + String.format("%014d", id) + extension(archivo);
            Path destino = Paths.get(carpetaLocal, carpeta).toAbsolutePath();
            Files.createDirectories(destino);
            try (InputStream in = archivo.getInputStream()) {
                Files.copy(in, destino.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            }
            // El ?v= evita que el navegador muestre la imagen vieja guardada en caché
            String url = "/uploads/" + carpeta + "/" + nombre + "?v=" + System.currentTimeMillis();
            return new ImagenSubida(url, false);
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo guardar la imagen.");
        }
    }

    // Revisa que venga un archivo, que sea imagen y que no pase de 5 MB
    private void validar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new IllegalArgumentException("Debe seleccionar una imagen.");
        }
        if (archivo.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("La imagen no puede pesar más de 5 MB.");
        }
        String tipo = archivo.getContentType();
        if (tipo == null || !tipo.startsWith("image/") || !EXTENSIONES.contains(extension(archivo))) {
            throw new IllegalArgumentException("El archivo debe ser una imagen JPG, PNG, WEBP o GIF.");
        }
    }

    private String extension(MultipartFile archivo) {
        String nombre = archivo.getOriginalFilename();
        if (nombre == null || !nombre.contains(".")) {
            return "";
        }
        return nombre.substring(nombre.lastIndexOf('.')).toLowerCase();
    }
}
