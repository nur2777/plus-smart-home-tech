package ru.yandex.practicum.product.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.service.CategoryService;

import java.util.Collection;

@RestController
@RequestMapping("/api/categories")
public class CategoryControllerImpl implements CategoryController{

    private final CategoryService categoryService;

    @Autowired
    public CategoryControllerImpl(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CategoryDto addNewCategory(@Valid @RequestBody CreateCategoryRequest createCategoryRequest) {
        return categoryService.addNewCategory(createCategoryRequest);
    }

    @Override
    @GetMapping
    public Collection<CategoryDto> getCategories() {
        return categoryService.getCategories();
    }

    @Override
    @GetMapping("/{id}")
    public CategoryDto getCategoryById(@Valid @PathVariable Long id) {
        return categoryService.getCategoryById(id);
    }
}
