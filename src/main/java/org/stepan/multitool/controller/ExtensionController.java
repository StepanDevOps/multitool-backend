package org.stepan.multitool.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.ExtensionDto;
import org.stepan.multitool.service.ExtensionService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/extensions")
public class ExtensionController {

    private final ExtensionService extensionService;

    public ExtensionController(ExtensionService extensionService) {
        this.extensionService = extensionService;
    }

    @GetMapping
    public ResponseEntity<?> getExtensions(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int per_page,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "updated_at") String sort) {

        try {
            Page<ExtensionDto> extensions = extensionService.getAllExtensions(page, per_page, sort, search);

            Map<String, Object> response = new HashMap<>();
            response.put("data", extensions.getContent());
            response.put("pagination", Map.of(
                    "page", extensions.getNumber() + 1,
                    "per_page", extensions.getSize(),
                    "total", extensions.getTotalElements(),
                    "total_pages", extensions.getTotalPages()
            ));

            return ResponseEntity.ok(response);
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getExtension(@PathVariable Long id) {
        try {
            ExtensionDto extension = extensionService.getExtensionById(id);
            return ResponseEntity.ok(extension);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping
    public ResponseEntity<?> createExtension(
            Authentication authentication,
            @RequestBody Map<String, Object> request) {
        try {
            Long authorId = (Long) authentication.getPrincipal();
            String name = (String) request.get("name");
            String shortDescription = (String) request.get("shortDescription");
            String detailedDescription = (String) request.get("detailedDescription");
            @SuppressWarnings("unchecked")
            List<String> categories = (List<String>) request.get("categories");

            ExtensionDto extension = extensionService.createExtension(
                    authorId, name, shortDescription, detailedDescription, categories);

            return ResponseEntity.status(HttpStatus.CREATED).body(extension);
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{id}")
    public ResponseEntity<?> updateExtension(
            Authentication authentication,
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        try {
            Long userId = (Long) authentication.getPrincipal();

            String name = (String) request.get("name");
            String shortDescription = (String) request.get("shortDescription");
            String detailedDescription = (String) request.get("detailedDescription");
            @SuppressWarnings("unchecked")
            java.util.List<String> categories = (java.util.List<String>) request.get("categories");

            ExtensionDto updated = extensionService.updateExtension(userId, id, name, shortDescription, detailedDescription, categories);
            return ResponseEntity.ok(updated);
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}/meta")
    public ResponseEntity<?> getExtensionMeta(@PathVariable Long id) {
        try {
            ExtensionDto extension = extensionService.getExtensionById(id);
            Map<String, Object> meta = new HashMap<>();
            meta.put("id", extension.getId());
            meta.put("currentVersion", extension.getCurrentVersion());
            meta.put("downloadUrl", "/api/v1/extensions/" + id + "/download");
            meta.put("badge", extension.getBadge());
            return ResponseEntity.ok(meta);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}

