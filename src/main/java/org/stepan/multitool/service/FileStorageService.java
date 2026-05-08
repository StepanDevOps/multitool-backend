package org.stepan.multitool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.stepan.multitool.exception.ResourceNotFoundException;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Slf4j
@Service
public class FileStorageService {

    @Value("${app.upload.dir:/var/lib/multitool/extensions}")
    private String uploadDir;

    public String getUploadDir() {
        return uploadDir;
    }

    public void createUploadDirIfNotExists() {
        File dir = new File(uploadDir);
        if (!dir.exists()) {
            boolean created = dir.mkdirs();
            if (created) {
                log.info("Upload directory created: {}", uploadDir);
            } else {
                log.warn("Failed to create upload directory: {}", uploadDir);
            }
        }
    }

    public Path getExtensionPath(Long extensionId, String version) {
        return Paths.get(uploadDir, "ext_" + extensionId, version);
    }

    public Path getJarPath(Long extensionId, String version, String extensionName) {
        return getExtensionPath(extensionId, version).resolve(extensionName + "-" + version + ".jar");
    }

    public void saveFile(byte[] content, Path path) throws IOException {
        Files.createDirectories(path.getParent());
        Files.write(path, content);
        log.info("File saved: {}", path);
    }

    public byte[] readFile(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("File not found: " + path);
        }
        return Files.readAllBytes(path);
    }

    public boolean deleteFile(Path path) {
        try {
            if (Files.exists(path)) {
                Files.delete(path);
                log.info("File deleted: {}", path);
                return true;
            }
            return false;
        } catch (IOException e) {
            log.error("Failed to delete file: {}", path, e);
            return false;
        }
    }

    public long getFileSize(Path path) throws IOException {
        if (!Files.exists(path)) {
            throw new ResourceNotFoundException("File not found: " + path);
        }
        return Files.size(path);
    }
}

