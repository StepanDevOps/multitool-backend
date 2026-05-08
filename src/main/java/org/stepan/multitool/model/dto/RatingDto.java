package org.stepan.multitool.model.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RatingDto {

    private Long id;
    private Long userId;
    private Long extensionId;
    private Integer rating;
    private String review;
    private LocalDateTime createdAt;
}

