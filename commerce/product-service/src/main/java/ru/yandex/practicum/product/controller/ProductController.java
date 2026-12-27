package ru.yandex.practicum.product.controller;

import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;

import java.util.Collection;

/**
 * Интерфейс для контроллера по работе с каталогом товаров
 */
public interface ProductController {

    /** Эндпоинт для получения всех активных товаров
     * @return список всех активных товаров
     */
    Collection<ProductDto> getProducts();

    /** Эндпоинт для создания нового товара в каталоге
     * @param createProductRequest данные о новом товаре
     * @return объект созданного товара
     */
    ProductDto createNewProduct(CreateProductRequest createProductRequest);

    /** Эндпоинт для получения товара по идентификатору
     * @param productId идентификатор товара
     * @return товар
     */
    ProductDto getProductById(Long productId);

    /** Эндпоинт для обновления данных о товаре
     * @param id идентификатор товара
     * @param updateProductRequest обновлённые данные о товаре
     * @return измененный товар
     */
    ProductDto updateProduct(Long id, UpdateProductRequest updateProductRequest);

    /** Эндпоинт для поиска товара по названию
     * @param query название товара
     * @return список найденных товаров
     */
    Collection<ProductDto> searchProductByName(String query);

    /** Эндпоинт для поиска товара по категории
     * @param categoryId идентификатор категории
     * @return список найденных товаров
     */
    Collection<ProductDto> getProductByCategory(Long categoryId);
}
