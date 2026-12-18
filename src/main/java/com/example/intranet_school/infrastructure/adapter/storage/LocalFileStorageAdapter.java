package com.example.intranet_school.infrastructure.adapter.storage;

import com.example.intranet_school.domain.ports.out.StoragePort;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Slf4j
@Component
public class LocalFileStorageAdapter implements StoragePort {

    private final Path uploadDir;

    public LocalFileStorageAdapter(@Value("${app.upload.dir:./uploads}") String uploadDirPath) {
        this.uploadDir = Paths.get(uploadDirPath).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.uploadDir);
        } catch (IOException e) {
            throw new UncheckedIOException("No se pudo crear el directorio de uploads: " + uploadDirPath, e);
        }
    }

    @Override
    public String store(String originalFilename, byte[] content) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = UUID.randomUUID() + extension;
        try {
            Files.write(uploadDir.resolve(filename), content);
            return filename;
        } catch (IOException e) {
            throw new UncheckedIOException("Error al guardar el archivo: " + filename, e);
        }
    }

    @Override
    public Resource load(String filename) {
        try {
            Path file = uploadDir.resolve(filename).normalize();
            Resource resource = new UrlResource(file.toUri());
            if (!resource.exists() || !resource.isReadable()) {
                throw new IllegalArgumentException("Archivo no encontrado: " + filename);
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Nombre de archivo inválido: " + filename);
        }
    }

    @Override
    public void delete(String filename) {
        try {
            Files.deleteIfExists(uploadDir.resolve(filename).normalize());
        } catch (IOException e) {
            log.warn("No se pudo eliminar el archivo: {}", filename);
        }
    }
}
