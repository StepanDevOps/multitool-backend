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
public class ExtensionVersionDto {

    private Long id;
    private Long extensionId;
    private String version;
    private String releaseNotes;
    private LocalDateTime releasedAt;
    private Long fileSize;
    private String downloadUrl;
    private String sha256;
}

