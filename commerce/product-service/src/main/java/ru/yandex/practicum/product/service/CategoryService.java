package ru.yandex.practicum.product.service;

import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateCategoryRequest;

import java.util.Collection;

/**
 * Интерфейс реализует логику CRUD-операций для сущности Категория
 */
public interface CategoryService {

    /** Метод добавления новой категории
     * @param createCategoryRequest данные для создания
     * @return объект созданной категории
     */
    CategoryDto addNewCategory(CreateCategoryRequest createCategoryRequest);

    /** Метод получения всех категорий
     * @return список категорий
     */
    Collection<CategoryDto> getCategories();

    /** Метод получения категории по идентификатору
     * @param catId идентификатор категории
     * @return объект категория
     */
    CategoryDto getCategoryById(Long catId);
}
