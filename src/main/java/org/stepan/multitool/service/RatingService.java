package org.stepan.multitool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.RatingDto;
import org.stepan.multitool.model.entity.Extension;
import org.stepan.multitool.model.entity.Rating;
import org.stepan.multitool.repository.ExtensionRepository;
import org.stepan.multitool.repository.RatingRepository;
import org.stepan.multitool.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class RatingService {

    private final RatingRepository ratingRepository;
    private final ExtensionRepository extensionRepository;
    private final UserRepository userRepository; // НОВАЯ ЗАВИСИМОСТЬ

    public RatingService(RatingRepository ratingRepository, ExtensionRepository extensionRepository, UserRepository userRepository) {
        this.ratingRepository = ratingRepository;
        this.extensionRepository = extensionRepository;
        this.userRepository = userRepository;
    }

    public RatingDto submitRating(Long userId, Long extensionId, Integer rating, String review) {
        // Validate rating
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be between 1 and 5");
        }

        // Check if extension exists
        Extension extension = extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));

        // Check if already rated
        if (ratingRepository.existsByUser_IdAndExtension_Id(userId, extensionId)) {
            throw new ValidationException("You have already rated this extension");
        }

        Rating ratingEntity = Rating.builder()
                .user(userRepository.getReferenceById(userId)) // ЗАМЕНА: вместо .userId(userId)
                .extension(extension)
                .rating(rating)
                .review(review)
                .build();

        ratingEntity = ratingRepository.save(ratingEntity);
        
        // Update extension rating
        updateExtensionRating(extensionId);
        
        log.info("Rating submitted: userId={}, extensionId={}, rating={}", userId, extensionId, rating);
        return mapToDto(ratingEntity);
    }

    public List<RatingDto> getExtensionRatings(Long extensionId) {
        extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));

        return ratingRepository.findByExtension_Id(extensionId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public RatingDto updateRating(Long userId, Long extensionId, Long ratingId, Integer newRating, String newReview) {
        Rating ratingEntity = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found"));

        if (ratingEntity.getExtension() == null || !ratingEntity.getExtension().getId().equals(extensionId)) {
            throw new ResourceNotFoundException("Rating not found for this extension");
        }

        if (ratingEntity.getUser() == null || !ratingEntity.getUser().getId().equals(userId)) {
            throw new ValidationException("You can edit only your own rating");
        }

        if (newRating != null) {
            if (newRating < 1 || newRating > 5) {
                throw new ValidationException("Rating must be between 1 and 5");
            }
            ratingEntity.setRating(newRating);
        }
        if (newReview != null) {
            ratingEntity.setReview(newReview);
        }

        ratingEntity = ratingRepository.save(ratingEntity);
        updateExtensionRating(extensionId);
        log.info("Rating updated: {} by user {}", ratingId, userId);
        return mapToDto(ratingEntity);
    }

    public void deleteRating(Long userId, Long extensionId, Long ratingId) {
        Rating ratingEntity = ratingRepository.findById(ratingId)
                .orElseThrow(() -> new ResourceNotFoundException("Rating not found"));

        if (ratingEntity.getExtension() == null || !ratingEntity.getExtension().getId().equals(extensionId)) {
            throw new ResourceNotFoundException("Rating not found for this extension");
        }

        if (ratingEntity.getUser() == null || !ratingEntity.getUser().getId().equals(userId)) {
            throw new ValidationException("You can delete only your own rating");
        }

        ratingRepository.delete(ratingEntity);
        updateExtensionRating(extensionId);
        log.info("Rating deleted: {} by user {}", ratingId, userId);
    }

    private void updateExtensionRating(Long extensionId) {
        Extension extension = extensionRepository.findById(extensionId).orElse(null);
        if (extension == null) return;

        List<Rating> ratings = ratingRepository.findByExtension_Id(extensionId);
        if (ratings.isEmpty()) {
            extension.setRating(0.0f);
        } else {
            float average = (float) ratings.stream()
                    .mapToInt(Rating::getRating)
                    .average()
                    .orElse(0);
            extension.setRating(average);
        }
        extensionRepository.save(extension);
    }

    private RatingDto mapToDto(Rating rating) {
        return RatingDto.builder()
                .id(rating.getId())
                .userId(rating.getUser().getId())
                .extensionId(rating.getExtension().getId())
                .rating(rating.getRating())
                .review(rating.getReview())
                .createdAt(rating.getCreatedAt())
                .build();
    }
}

