package ru.yandex.practicum.product.controller;

import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;

import java.util.Collection;

/**
 * Интерфейс для контроллера по работе с категориями
 */
public interface CategoryController {

    /** Эндпоинт добавления новой категории
     * @param createCategoryRequest данные новой категории
     * @return объект созданной категории
     */
    CategoryDto addNewCategory(CreateCategoryRequest createCategoryRequest);

    /** Эндпоинт получения всех категорий
     * @return список всех категорий
     */
    Collection<CategoryDto> getCategories();

    /** Эндпоинт поиска категории по идентификатору
     * @param catId идентификатор категории
     * @return объект категории
     */
    CategoryDto getCategoryById(Long catId);
}
