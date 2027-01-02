package ru.yandex.practicum.product.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.entity.Product;

import java.util.List;

public interface ProductRepository extends JpaRepository<Product, Long> {

    /** Поиск всех активных товаров
     * @return список товаров
     */
    List<Product> findByActive(Boolean active);

    /** Поиск по частичному совпадению названия товара без учета регистра
     * @param productName полное или частичное название товара
     * @return список товаров
     */
    List<Product> findByNameContainingIgnoreCase(String productName);

    /** Поиск товаров в каталоге по категории
     * @param category категория
     * @return список товаров
     */
    List<Product> findByCategory(Category category);
}
