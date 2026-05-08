package org.stepan.multitool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.InstalledExtensionDto;
import org.stepan.multitool.model.entity.Extension;
import org.stepan.multitool.model.entity.InstalledExtension;
import org.stepan.multitool.repository.ExtensionRepository;
import org.stepan.multitool.repository.InstalledExtensionRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class InstalledExtensionService {

    private final InstalledExtensionRepository installedExtensionRepository;
    private final ExtensionRepository extensionRepository;

    public InstalledExtensionService(InstalledExtensionRepository installedExtensionRepository,
                                     ExtensionRepository extensionRepository) {
        this.installedExtensionRepository = installedExtensionRepository;
        this.extensionRepository = extensionRepository;
    }

    public List<InstalledExtensionDto> getInstalledExtensions(Long userId) {
        return installedExtensionRepository.findByUserId(userId).stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    public InstalledExtensionDto installExtension(Long userId, Long extensionId, String installedVersion) {
        // Check if extension exists
        Extension extension = extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));

        // Check if already installed
        if (installedExtensionRepository.existsByUserIdAndExtensionId(userId, extensionId)) {
            throw new ValidationException("Extension already installed");
        }

        InstalledExtension installed = InstalledExtension.builder()
                .userId(userId)
                .extensionId(extensionId)
                .installedVersion(installedVersion)
                .isEnabled(true)
                .build();

        installed = installedExtensionRepository.save(installed);
        
        // Update downloads counter
        extension.setDownloads(extension.getDownloads() + 1);
        extensionRepository.save(extension);
        
        log.info("Extension installed: userId={}, extensionId={}", userId, extensionId);
        return mapToDto(installed);
    }

    public InstalledExtensionDto updateInstalledExtension(Long userId, Long installedId, Boolean isEnabled, String installedVersion) {
        InstalledExtension installed = installedExtensionRepository.findById(installedId)
                .orElseThrow(() -> new ResourceNotFoundException("Installed extension not found"));

        if (!installed.getUserId().equals(userId)) {
            throw new ValidationException("Not your extension");
        }

        if (isEnabled != null) {
            installed.setIsEnabled(isEnabled);
        }
        if (installedVersion != null && !installedVersion.isBlank()) {
            installed.setInstalledVersion(installedVersion);
        }

        installed = installedExtensionRepository.save(installed);
        log.info("Installed extension updated: id={}", installedId);
        return mapToDto(installed);
    }

    public void uninstallExtension(Long userId, Long installedId) {
        InstalledExtension installed = installedExtensionRepository.findById(installedId)
                .orElseThrow(() -> new ResourceNotFoundException("Installed extension not found"));

        if (!installed.getUserId().equals(userId)) {
            throw new ValidationException("Not your extension");
        }

        installedExtensionRepository.deleteById(installedId);
        
        // Update downloads counter
        Extension extension = extensionRepository.findById(installed.getExtensionId()).orElse(null);
        if (extension != null && extension.getDownloads() > 0) {
            extension.setDownloads(extension.getDownloads() - 1);
            extensionRepository.save(extension);
        }
        
        log.info("Extension uninstalled: id={}", installedId);
    }

    private InstalledExtensionDto mapToDto(InstalledExtension installed) {
        Extension extension = extensionRepository.findById(installed.getExtensionId()).orElse(null);
        
        String extensionName = extension != null ? extension.getName() : "Unknown";
        String currentAvailableVersion = extension != null ? extension.getVersion() : null;
        
        boolean needsUpdate = currentAvailableVersion != null && !currentAvailableVersion.equals(installed.getInstalledVersion());

        return InstalledExtensionDto.builder()
                .id(installed.getId())
                .extensionId(installed.getExtensionId())
                .extensionName(extensionName)
                .installedVersion(installed.getInstalledVersion())
                .currentAvailableVersion(currentAvailableVersion)
                .installedAt(installed.getInstalledAt())
                .isEnabled(installed.getIsEnabled())
                .needsUpdate(needsUpdate)
                .build();
    }
}

