package org.stepan.multitool.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.RatingDto;
import org.stepan.multitool.service.RatingService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/extensions/{extensionId}/ratings")
public class RatingController {

    private final RatingService ratingService;

    public RatingController(RatingService ratingService) {
        this.ratingService = ratingService;
    }

    @PostMapping
    public ResponseEntity<?> submitRating(
            Authentication authentication,
            @PathVariable Long extensionId,
            @RequestBody Map<String, Object> request) {

        Long userId = (Long) authentication.getPrincipal();

        try {
            Integer rating = (Integer) request.get("rating");
            String review = (String) request.get("review");

            RatingDto ratingDto = ratingService.submitRating(userId, extensionId, rating, review);
            return ResponseEntity.status(HttpStatus.CREATED).body(ratingDto);
        } catch (ValidationException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> getExtensionRatings(@PathVariable Long extensionId) {
        try {
            List<RatingDto> ratings = ratingService.getExtensionRatings(extensionId);
            Map<String, Object> response = new HashMap<>();
            response.put("data", ratings);
            return ResponseEntity.ok(response);
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @PatchMapping("/{ratingId}")
    public ResponseEntity<?> updateRating(
            Authentication authentication,
            @PathVariable Long extensionId,
            @PathVariable Long ratingId,
            @RequestBody Map<String, Object> request) {
        Long userId = (Long) authentication.getPrincipal();
        try {
            Integer rating = (Integer) request.get("rating");
            String review = (String) request.get("review");

            RatingDto updated = ratingService.updateRating(userId, extensionId, ratingId, rating, review);
            return ResponseEntity.ok(updated);
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{ratingId}")
    public ResponseEntity<?> deleteRating(
            Authentication authentication,
            @PathVariable Long extensionId,
            @PathVariable Long ratingId) {
        Long userId = (Long) authentication.getPrincipal();
        try {
            ratingService.deleteRating(userId, extensionId, ratingId);
            return ResponseEntity.noContent().build();
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
        } catch (ResourceNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
        }
    }
}

