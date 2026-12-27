package ru.yandex.practicum.product.service;

import jakarta.validation.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.exception.NotFoundException;
import ru.yandex.practicum.product.mapping.CategoryMap;
import ru.yandex.practicum.product.repository.CategoryRepository;

import java.util.Collection;
import java.util.List;

@Slf4j
@RequiredArgsConstructor
@Transactional(readOnly = true)
@Service
public class CategoryServiceImpl implements CategoryService {
    private final CategoryRepository categoryRepository;

    @Override
    @Transactional
    public CategoryDto addNewCategory(CreateCategoryRequest createCategoryRequest) {
        Category category = CategoryMap.CreateCategoryRequestToCategory(createCategoryRequest);
        return CategoryMap.categoryToCategoryDto(categoryRepository.save(category));
    }

    @Override
    public Collection<CategoryDto> getCategories() {
        List<Category> categories = categoryRepository.findAll();
        if (categories.isEmpty()) {
            throw new NotFoundException("Категории отсутствуют!");
        }
        return categories.stream()
                .map(CategoryMap::categoryToCategoryDto)
                .toList();
    }

    @Override
    public CategoryDto getCategoryById(Long catId) {
        if (catId == null) {
            throw new ValidationException("Ошибка при запросе данных о категории. Не указан идентификатор категории!");
        }
        Category category = categoryRepository.findById(catId)
                .orElseThrow(() -> new NotFoundException("Категория с id " + catId + " не найдена "));
        return CategoryMap.categoryToCategoryDto(category);
    }
}
