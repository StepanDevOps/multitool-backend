package org.stepan.multitool.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.stepan.multitool.model.dto.CategoryDto;
import org.stepan.multitool.repository.CategoryRepository;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public CategoryService(CategoryRepository categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<CategoryDto> getAllCategories() {
        return categoryRepository.findAll().stream()
                .map(cat -> CategoryDto.builder().id(cat.getId()).name(cat.getName()).build())
                .collect(Collectors.toList());
    }
}

