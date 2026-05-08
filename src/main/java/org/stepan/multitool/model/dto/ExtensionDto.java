package org.stepan.multitool.model.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExtensionDto {

    private Long id;
    private String name;
    private String shortDescription;
    private String detailedDescription;
    private Long authorId;
    private String authorName;
    private String extensionPath;
    private List<CategoryDto> categories;
    private String currentVersion;
    private Long downloads;
    private Float rating;
    private String badge;
    private LocalDateTime releasedAt;
    private LocalDateTime updatedAt;
}

