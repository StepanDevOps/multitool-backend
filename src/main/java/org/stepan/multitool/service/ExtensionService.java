package org.stepan.multitool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.stepan.multitool.exception.ResourceNotFoundException;
import org.stepan.multitool.model.dto.CategoryDto;
import org.stepan.multitool.exception.ValidationException;
import org.stepan.multitool.model.dto.ExtensionDto;
import org.stepan.multitool.model.dto.ExtensionVersionDto;
import org.stepan.multitool.model.entity.Category;
import org.stepan.multitool.model.entity.Extension;
import org.stepan.multitool.model.entity.ExtensionVersion;
import org.stepan.multitool.model.entity.User;
import org.stepan.multitool.repository.CategoryRepository;
import org.stepan.multitool.repository.ExtensionRepository;
import org.stepan.multitool.repository.ExtensionVersionRepository;
import org.stepan.multitool.repository.UserRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ExtensionService {

    private final ExtensionRepository extensionRepository;
    private final ExtensionVersionRepository extensionVersionRepository;
    private final CategoryRepository categoryRepository;
    private final UserRepository userRepository;

    public ExtensionService(ExtensionRepository extensionRepository,
                           ExtensionVersionRepository extensionVersionRepository,
                           CategoryRepository categoryRepository,
                           UserRepository userRepository) {
        this.extensionRepository = extensionRepository;
        this.extensionVersionRepository = extensionVersionRepository;
        this.categoryRepository = categoryRepository;
        this.userRepository = userRepository;
    }

    public Page<ExtensionDto> getAllExtensions(int page, int perPage, String sort, String search) {
        Sort.Order order = parseSort(sort);
        Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(perPage, 100), Sort.by(order));

        Page<Extension> extensions;
        if (search != null && !search.isBlank()) {
            extensions = extensionRepository.searchByNameOrDescription(search, pageable);
        } else {
            extensions = extensionRepository.findAll(pageable);
        }

        return extensions.map(this::mapExtensionToDto);
    }

    public ExtensionDto getExtensionById(Long id) {
        Extension extension = extensionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));
        return mapExtensionToDto(extension);
    }

    public ExtensionDto createExtension(Long authorId, String name, String shortDescription, String detailedDescription, List<String> categoryNames) {
        Extension extension = Extension.builder()
                .name(name)
                .description(shortDescription)
                .detailedDescription(detailedDescription)
                .authorId(authorId)
                .version("0.0.0")
                .downloads(0L)
                .rating(0.0f)
                .build();

        // Add categories
        List<Category> categories = categoryNames.stream()
                .map(categoryName -> categoryRepository.findByName(categoryName)
                        .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + categoryName)))
                .collect(Collectors.toSet())
                .stream().toList();
        extension.setCategories(new java.util.HashSet<>(categories));

        extension = extensionRepository.save(extension);
        log.info("Extension created: {}", extension.getId());
        return mapExtensionToDto(extension);
    }

    public ExtensionVersionDto uploadVersion(Long extensionId, String version, String releaseNotes, String sha256, Long fileSize) {
        Extension extension = extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));

        ExtensionVersion extensionVersion = ExtensionVersion.builder()
                .extension(extension) // Передаем объект сущности
                .versionNumber(version)
                .releaseNotes(releaseNotes)
                .releasedAt(LocalDateTime.now())
                .fileSize(fileSize)
                .sha256(sha256)
                .build();

        extensionVersion = extensionVersionRepository.save(extensionVersion);

        extension.setVersion(version);
        extensionRepository.save(extension);

        log.info("Extension version uploaded: {} v{}", extensionId, version);
        return mapExtensionVersionToDto(extensionVersion);
    }

    public List<ExtensionVersionDto> getVersions(Long extensionId) {
        extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));

        return extensionVersionRepository.findByExtensionIdOrderByReleasedAtDesc(extensionId)
                .stream()
                .map(this::mapExtensionVersionToDto)
                .collect(Collectors.toList());
    }

    public ExtensionVersionDto getVersion(Long extensionId, String versionNumber) {
        ExtensionVersion version = extensionVersionRepository.findByExtensionIdAndVersionNumber(extensionId, versionNumber)
                .orElseThrow(() -> new ResourceNotFoundException("Version not found"));
        return mapExtensionVersionToDto(version);
    }

    public ExtensionDto updateExtension(Long userId, Long extensionId, String name, String shortDescription, String detailedDescription, java.util.List<String> categoryNames) {
        Extension extension = extensionRepository.findById(extensionId)
                .orElseThrow(() -> new ResourceNotFoundException("Extension not found"));

        if (!extension.getAuthorId().equals(userId)) {
            throw new ValidationException("Only the owner can update the extension");
        }

        boolean changed = false;
        if (name != null && !name.isBlank() && !name.equals(extension.getName())) {
            extension.setName(name);
            changed = true;
        }
        if (shortDescription != null && !shortDescription.isBlank() && !shortDescription.equals(extension.getDescription())) {
            extension.setDescription(shortDescription);
            changed = true;
        }
        if (detailedDescription != null && !detailedDescription.isBlank() && !detailedDescription.equals(extension.getDetailedDescription())) {
            extension.setDetailedDescription(detailedDescription);
            changed = true;
        }

        if (categoryNames != null) {
            java.util.List<Category> categories = categoryNames.stream()
                    .map(catName -> categoryRepository.findByName(catName)
                            .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + catName)))
                    .collect(java.util.stream.Collectors.toSet())
                    .stream().toList();
            extension.setCategories(new java.util.HashSet<>(categories));
            changed = true;
        }

        if (changed) {
            extension = extensionRepository.save(extension);
            log.info("Extension updated: {} by user {}", extensionId, userId);
        }

        return mapExtensionToDto(extension);
    }

    private ExtensionDto mapExtensionToDto(Extension extension) {
        List<CategoryDto> categoryDtos = extension.getCategories().stream()
                .map(cat -> CategoryDto.builder().id(cat.getId()).name(cat.getName()).build())
                .collect(Collectors.toList());

        String authorName = userRepository.findById(extension.getAuthorId())
                .map(User::getUsername)
                .orElse("Unknown");

        return ExtensionDto.builder()
                .id(extension.getId())
                .name(extension.getName())
                .shortDescription(extension.getDescription())
                .detailedDescription(extension.getDetailedDescription())
                .authorId(extension.getAuthorId())
                .authorName(authorName)
                .extensionPath(extension.getExtensionPath())
                .categories(categoryDtos)
                .currentVersion(extension.getVersion())
                .downloads(extension.getDownloads())
                .rating(extension.getRating())
                .releasedAt(extension.getCreatedAt())
                .updatedAt(extension.getUpdatedAt())
                .build();
    }

    private ExtensionVersionDto mapExtensionVersionToDto(ExtensionVersion version) {
        Long extId = version.getExtension().getId(); // Доступ через объект связи

        return ExtensionVersionDto.builder()
                .id(version.getId())
                .extensionId(extId)
                .version(version.getVersionNumber())
                .releaseNotes(version.getReleaseNotes())
                .releasedAt(version.getReleasedAt())
                .fileSize(version.getFileSize())
                .sha256(version.getSha256())
                .downloadUrl("/api/v1/extensions/" + extId + "/download?version=" + version.getVersionNumber())
                .build();
    }

    private Sort.Order parseSort(String sort) {
        if (sort == null || sort.isBlank()) {
            return new Sort.Order(Sort.Direction.DESC, "updatedAt");
        }

        if (sort.startsWith("-")) {
            return new Sort.Order(Sort.Direction.DESC, sort.substring(1));
        }

        return switch (sort) {
            case "rating" -> new Sort.Order(Sort.Direction.DESC, "rating");
            case "downloads" -> new Sort.Order(Sort.Direction.DESC, "downloads");
            case "updated_at" -> new Sort.Order(Sort.Direction.DESC, "updatedAt");
            case "name" -> new Sort.Order(Sort.Direction.ASC, "name");
            default -> new Sort.Order(Sort.Direction.DESC, "updatedAt");
        };
    }
}

