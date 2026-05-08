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
public class InstalledExtensionDto {

    private Long id;
    private Long extensionId;
    private String extensionName;
    private String installedVersion;
    private String currentAvailableVersion;
    private LocalDateTime installedAt;
    private Boolean isEnabled;
    private Boolean needsUpdate;
}

