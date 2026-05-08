package org.stepan.multitool.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.ExtensionVersionDto;
import org.stepan.multitool.service.ExtensionService;
import org.stepan.multitool.service.FileStorageService;

import java.io.IOException;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/extensions")
public class VersionController {

    private final ExtensionService extensionService;
    private final FileStorageService fileStorageService;

    public VersionController(ExtensionService extensionService, FileStorageService fileStorageService) {
        this.extensionService = extensionService;
        this.fileStorageService = fileStorageService;
    }

    @GetMapping("/{id}/versions")
    public ResponseEntity<?> getVersions(@PathVariable Long id) {
        try {
            List<ExtensionVersionDto> versions = extensionService.getVersions(id);
            return ResponseEntity.ok(Map.of("data", versions));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/versions")
    public ResponseEntity<?> uploadVersion(
            Authentication authentication,
            @PathVariable Long id,
            @RequestParam String version,
            @RequestParam String releaseNotes,
            @RequestParam MultipartFile jarFile) {

        try {
            if (jarFile.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "JAR file is required"));
            }

            if (jarFile.getSize() > 100 * 1024 * 1024) { // 100 MB limit
                return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE)
                        .body(Map.of("error", "File too large (max 100 MB)"));
            }

            // Calculate SHA256
            String sha256 = calculateSha256(jarFile.getBytes());

            // Save file
            Path extensionPath = fileStorageService.getJarPath(id, version, "extension");
            fileStorageService.saveFile(jarFile.getBytes(), extensionPath);

            // Create version record
            ExtensionVersionDto versionDto = extensionService.uploadVersion(
                    id, version, releaseNotes, sha256, jarFile.getSize());

            return ResponseEntity.status(HttpStatus.CREATED).body(versionDto);
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            log.error("Error uploading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "File upload failed"));
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<?> downloadExtension(
            @PathVariable Long id,
            @RequestParam(required = false) String version) {

        try {
            ExtensionVersionDto versionDto;
            if (version == null || version.isBlank()) {
                List<ExtensionVersionDto> versions = extensionService.getVersions(id);
                if (versions.isEmpty()) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(Map.of("error", "No versions available"));
                }
                versionDto = versions.get(0);
            } else {
                versionDto = extensionService.getVersion(id, version);
            }

            Path filePath = fileStorageService.getJarPath(id, versionDto.getVersion(), "extension");
            byte[] fileContent = fileStorageService.readFile(filePath);

            return ResponseEntity.ok()
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"extension-" + versionDto.getVersion() + ".jar\"")
                    .header(HttpHeaders.CONTENT_TYPE, "application/octet-stream")
                    .header("X-File-SHA256", versionDto.getSha256())
                    .body(fileContent);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        } catch (IOException e) {
            log.error("Error downloading file", e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Download failed"));
        }
    }

    private String calculateSha256(byte[] data) throws NoSuchAlgorithmException {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        byte[] hash = digest.digest(data);
        StringBuilder hexString = new StringBuilder();
        for (byte b : hash) {
            String hex = Integer.toHexString(0xff & b);
            if (hex.length() == 1) hexString.append('0');
            hexString.append(hex);
        }
        return hexString.toString();
    }
}



