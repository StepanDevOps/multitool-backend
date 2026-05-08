package org.stepan.multitool.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.InstalledExtensionDto;
import org.stepan.multitool.service.InstalledExtensionService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/users/{userId}/installed-extensions")
public class InstalledExtensionController {

    private final InstalledExtensionService installedExtensionService;

    public InstalledExtensionController(InstalledExtensionService installedExtensionService) {
        this.installedExtensionService = installedExtensionService;
    }

    @GetMapping
    public ResponseEntity<?> getInstalledExtensions(
            Authentication authentication,
            @PathVariable Long userId) {

        Long currentUserId = (Long) authentication.getPrincipal();
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        try {
            List<InstalledExtensionDto> installed = installedExtensionService.getInstalledExtensions(userId);
            Map<String, Object> response = new HashMap<>();
            response.put("data", installed);
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> installExtension(
            Authentication authentication,
            @PathVariable Long userId,
            @RequestBody Map<String, Object> request) {

        Long currentUserId = (Long) authentication.getPrincipal();
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        try {
            Long extensionId = Long.valueOf(request.get("extensionId").toString());
            String installedVersion = (String) request.get("installedVersion");

            InstalledExtensionDto installed = installedExtensionService.installExtension(
                    userId, extensionId, installedVersion);

            return ResponseEntity.status(HttpStatus.CREATED).body(installed);
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{installedId}")
    public ResponseEntity<?> uninstallExtension(
            Authentication authentication,
            @PathVariable Long userId,
            @PathVariable Long installedId) {

        Long currentUserId = (Long) authentication.getPrincipal();
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        try {
            installedExtensionService.uninstallExtension(userId, installedId);
            return ResponseEntity.noContent().build();
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{installedId}")
    public ResponseEntity<?> updateInstalledExtension(
            Authentication authentication,
            @PathVariable Long userId,
            @PathVariable Long installedId,
            @RequestBody Map<String, Object> request) {

        Long currentUserId = (Long) authentication.getPrincipal();
        if (!currentUserId.equals(userId)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Access denied"));
        }

        try {
            Boolean isEnabled = (Boolean) request.get("isEnabled");
            String installedVersion = (String) request.get("installedVersion");

            InstalledExtensionDto updated = installedExtensionService.updateInstalledExtension(
                    userId, installedId, isEnabled, installedVersion);

            return ResponseEntity.ok(updated);
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}

