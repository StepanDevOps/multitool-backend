package org.stepan.multitool.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.stepan.multitool.service.FileStorageService;

@Configuration
public class AppConfig implements WebMvcConfigurer {

    private final FileStorageService fileStorageService;

    public AppConfig(FileStorageService fileStorageService) {
        this.fileStorageService = fileStorageService;
        // Initialize upload directory
        this.fileStorageService.createUploadDirIfNotExists();
    }
}

