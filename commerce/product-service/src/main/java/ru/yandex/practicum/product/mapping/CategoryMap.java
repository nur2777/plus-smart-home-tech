package ru.yandex.practicum.product.mapping;

import lombok.experimental.UtilityClass;
import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;
import ru.yandex.practicum.product.entity.Category;

@UtilityClass
public class CategoryMap {

    public static Category CreateCategoryRequestToCategory(CreateCategoryRequest createCategoryRequest) {
        Category category = new Category();

        if (createCategoryRequest.name() != null) {
            category.setName(createCategoryRequest.name());
        }
        if (createCategoryRequest.description() != null) {
            category.setDescription(createCategoryRequest.description());
        }

        return category;
    }

    public static CategoryDto categoryToCategoryDto(Category category) {
        return CategoryDto.builder()
                .id(category.getId())
                .name(category.getName())
                .description(category.getDescription())
                .build();
    }
}
