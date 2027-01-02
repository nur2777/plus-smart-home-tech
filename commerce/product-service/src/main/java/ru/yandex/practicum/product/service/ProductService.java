package ru.yandex.practicum.product.service;

import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;

import java.util.Collection;

/**
 * Интерфейс реализует логику действий с каталогом товаров
 */
public interface ProductService {

    /** Метод реализует операцию получить все товары
     * @return список всех активных товаров
     */
    Collection<ProductDto> getProducts();

    /** Метод реализует создание нового товара в каталоге
     * @param createProductRequest данные о новом товаре
     * @return объект созданного товара
     */
    ProductDto createNewProduct(CreateProductRequest createProductRequest);

    /** Метод реализует получение товара по идентификатору
     * @param productId идентификатор товара
     * @return товар
     */
    ProductDto getProductById(Long productId);

    /** Метод обновляет данные о товаре
     * @param productId идентификатор товара
     * @param updateProductRequest обновлённые данные о товаре
     * @return измененный товар
     */
    ProductDto updateProduct(Long productId, UpdateProductRequest updateProductRequest);

    /** Метод реализует поиск товара по названию, возможно частичное совпадение
     * @param productName полное или частично название товара
     * @return список найденных товаров
     */
    Collection<ProductDto> searchProductByName(String productName);

    /** Метод реализует поиск товара по категории
     * @param categoryId идентификатор категории
     * @return список найденных товаров
     */
    Collection<ProductDto> getProductByCategory(Long categoryId);
}
