package com.example.DesarrolloWeb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;

@Service
public class ArchivoService {

    @Value("${app.upload.dir:uploads}")
    private String directorioUploads;

    public String guardarImagen(MultipartFile archivo) throws IOException {
        if (archivo.isEmpty()) {
            throw new RuntimeException("No se ha seleccionado ningún archivo");
        }
        // Validar tipo (opcional)
        String contentType = archivo.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("Solo se permiten archivos de imagen");
        }
        // Crear directorio si no existe
        Path rutaDirectorio = Paths.get(directorioUploads);
        if (!Files.exists(rutaDirectorio)) {
            Files.createDirectories(rutaDirectorio);
        }
        // Generar nombre único
        String extension = obtenerExtension(archivo.getOriginalFilename());
        String nombreArchivo = UUID.randomUUID().toString() + "." + extension;
        Path rutaCompleta = rutaDirectorio.resolve(nombreArchivo);
        Files.copy(archivo.getInputStream(), rutaCompleta, StandardCopyOption.REPLACE_EXISTING);
        // Devolver ruta relativa para guardar en BD
        return "/uploads/" + nombreArchivo;
    }

    public void eliminarImagen(String rutaRelativa) {
        if (rutaRelativa == null || rutaRelativa.isBlank()) return;
        try {
            Path rutaCompleta = Paths.get(directorioUploads).resolve(Paths.get(rutaRelativa).getFileName());
            Files.deleteIfExists(rutaCompleta);
        } catch (IOException e) {
            // solo registrar, no interrumpir flujo
            e.printStackTrace();
        }
    }

    private String obtenerExtension(String nombreArchivo) {
        if (nombreArchivo == null || !nombreArchivo.contains(".")) return "jpg";
        return nombreArchivo.substring(nombreArchivo.lastIndexOf(".") + 1);
    }
}