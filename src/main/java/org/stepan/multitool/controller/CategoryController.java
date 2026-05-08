package org.stepan.multitool.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.stepan.multitool.model.dto.CategoryDto;
import org.stepan.multitool.service.CategoryService;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public ResponseEntity<?> getCategories() {
        List<CategoryDto> categories = categoryService.getAllCategories();
        Map<String, Object> response = new HashMap<>();
        response.put("data", categories);
        return ResponseEntity.ok(response);
    }
}

