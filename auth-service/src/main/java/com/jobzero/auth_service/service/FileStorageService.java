package com.jobzero.auth_service.service;

import org.apache.tika.Tika;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;

@Service
public class FileStorageService {
    private final Path fileStorageLocation = Paths.get("secure-uploads").toAbsolutePath().normalize();
    private final Tika tika = new Tika();

    public FileStorageService() {
        try {
            Files.createDirectories(this.fileStorageLocation);
        } catch (Exception ex) {
            throw new RuntimeException("Could not create the directory where the uploaded files will be stored.", ex);
        }
    }

    public String storeFile(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) return null;

        String mimeType = tika.detect(file.getInputStream());
        if (!mimeType.equals("image/jpeg") && !mimeType.equals("image/png")) {
            throw new SecurityException("Invalid file type detected. Only JPEG and PNG are allowed.");
        }

        String originalFilename = file.getOriginalFilename();
        if (originalFilename != null && originalFilename.contains("..")) {
            throw new SecurityException("Path traversal attempt detected.");
        }

        String fileExtension = mimeType.equals("image/png") ? ".png" : ".jpg";
        String secureFileName = UUID.randomUUID().toString() + fileExtension;
        Path targetLocation = this.fileStorageLocation.resolve(secureFileName);

        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        return secureFileName;
    }
}