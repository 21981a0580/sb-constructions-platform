package com.sbconstructions.service;

import com.sbconstructions.exception.ApiException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.*;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class FileStorageService {

    private static final Set<String> ALLOWED_EXTENSIONS = Set.of(
            "jpg", "jpeg", "png", "webp", "pdf", "dwg", "dxf", "docx", "xlsx"
    );

    private static final long MAX_BYTES = 20L * 1024 * 1024;
    private final Path rootDir;

    public FileStorageService(@Value("${app.storage.local-dir:./uploads}") String localDir) {
        this.rootDir = Paths.get(localDir).toAbsolutePath().normalize();
        try {
            Files.createDirectories(this.rootDir);
        } catch (IOException e) {
            throw new IllegalStateException("Could not initialize private upload directory", e);
        }
    }

    public StoredFile store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Uploaded file must not be empty");
        }
        if (file.getSize() > MAX_BYTES) {
            throw ApiException.badRequest("File exceeds maximum allowed size of 20MB");
        }

        String originalName = Paths.get(file.getOriginalFilename() == null ? "file" : file.getOriginalFilename())
                .getFileName().toString().replaceAll("[^a-zA-Z0-9._-]", "_");

        int dot = originalName.lastIndexOf('.');
        String ext = (dot >= 0 && dot < originalName.length() - 1)
                ? originalName.substring(dot + 1).toLowerCase(Locale.ROOT)
                : "";
        if (!ALLOWED_EXTENSIONS.contains(ext)) {
            throw ApiException.badRequest("Unsupported file type: ." + ext + ". Allowed: " + String.join(", ", ALLOWED_EXTENSIONS));
        }

        String storedName = UUID.randomUUID() + "." + ext;
        Path target = rootDir.resolve(storedName).normalize();
        if (!target.startsWith(rootDir)) {
            throw ApiException.badRequest("Invalid file path");
        }

        try {
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Failed to store file", e);
        }

        String contentType = file.getContentType() != null ? file.getContentType() : "application/octet-stream";
        return new StoredFile(originalName, storedName, contentType, file.getSize());
    }

    public Resource loadAsResource(String storedFileName) {
        try {
            Path target = rootDir.resolve(storedFileName).normalize();
            if (!target.startsWith(rootDir) || !Files.exists(target)) {
                throw ApiException.notFound("File not found in private storage");
            }
            return new UrlResource(target.toUri());
        } catch (ApiException e) {
            throw e;
        } catch (Exception e) {
            throw ApiException.notFound("Unable to read stored file");
        }
    }

    public record StoredFile(String originalFileName, String storedFileName, String contentType, long fileSize) {}
}
