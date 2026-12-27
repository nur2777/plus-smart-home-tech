package ru.yandex.practicum.product.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.entity.Product;
import ru.yandex.practicum.product.exception.NotFoundException;
import ru.yandex.practicum.product.exception.ValidationException;
import ru.yandex.practicum.product.mapping.ProductMap;
import ru.yandex.practicum.product.repository.CategoryRepository;
import ru.yandex.practicum.product.repository.ProductRepository;

import java.util.Collection;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ProductServiceImpl implements ProductService{
    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;

    @Override
    public Collection<ProductDto> getProducts() {
        List<Product> products = productRepository.findByActive(true);
        if (products.isEmpty()) {
            throw new NotFoundException("Активные товары в каталоге отсутствуют!");
        }
        return products.stream()
                .map(ProductMap::productDtoFromProduct)
                .toList();
    }

    @Override
    @Transactional
    public ProductDto createNewProduct(CreateProductRequest createProductRequest) {
        if (createProductRequest == null) {
            throw new ValidationException("Не указаны данные создаваемого товара");
        }
        if (createProductRequest.categoryId() == null) {
            throw new ValidationException("Не указана категория создаваемого товара");
        }
        Category category = categoryRepository.findById(createProductRequest.categoryId())
                .orElseThrow(() -> new NotFoundException("Категория с id " + createProductRequest.categoryId() + " не найдена при создании товара"));
        Product product = ProductMap.productFromCreateProductRequest(createProductRequest);
        product.setCategory(category);
        product.setActive(true);
        return ProductMap.productDtoFromProduct(productRepository.save(product));
    }

    @Override
    public ProductDto getProductById(Long productId) {
        Product product = productCheck(productId);
        return ProductMap.productDtoFromProduct(product);
    }

    @Override
    @Transactional
    public ProductDto updateProduct(Long productId, UpdateProductRequest updateProductRequest) {
        Product product = productCheck(productId);
        if (updateProductRequest == null) {
            throw new ValidationException("Не указаны обновляемые данные товара");
        }
        if (updateProductRequest.categoryId() != null) {
            Category category = categoryCheck(updateProductRequest.categoryId());
            product.setCategory(category);
        }
        if (updateProductRequest.name() != null && !updateProductRequest.name().isBlank()) {
            product.setName(updateProductRequest.name());
        }
        if (updateProductRequest.description() != null) {
            product.setDescription(updateProductRequest.description());
        }
        if (updateProductRequest.price() != null) {
            product.setPrice(updateProductRequest.price());
        }
        if (updateProductRequest.imageUrl() != null) {
            product.setImageUrl(updateProductRequest.imageUrl());
        }
        if (updateProductRequest.active() != null) {
            product.setActive(updateProductRequest.active());
        }
        return ProductMap.productDtoFromProduct(productRepository.save(product));
    }

    @Override
    public Collection<ProductDto> searchProductByName(String productName) {
        if (productName == null || productName.isBlank()) {
            throw new ValidationException("Не указана данные для поиска в названии товара");
        }
        List<Product> products = productRepository.findByNameContainingIgnoreCase(productName);
        if (products.isEmpty()) {
            throw new NotFoundException("Товары в каталоге c подстрокой " + productName + " отсутствуют!");
        }
        return products.stream()
                .map(ProductMap::productDtoFromProduct)
                .toList();
    }

    @Override
    public Collection<ProductDto> getProductByCategory(Long categoryId) {
        Category category = categoryCheck(categoryId);
        List<Product> products = productRepository.findByCategory(category);
        if (products.isEmpty()) {
            throw new NotFoundException("Товары в каталоге c категорией " + category.getName() + " отсутствуют!");
        }
        return products.stream()
                .map(ProductMap::productDtoFromProduct)
                .toList();
    }

    /** Метод проверяет идентификатор и существование товара в каталоге
     * @param productId - идентификатор пользователя
     * @return объект товара
     */
    private Product productCheck(Long productId) {
        Utils.idIsNullCheck(productId,"Идентификатор товара productId");
        return productRepository.findById(productId)
                .orElseThrow(() -> new NotFoundException("Товар с идентификатором " + productId + " не найден в каталоге"));
    }

    /** Метод проверяет идентификатор и существование категории
     * @param categoryId - идентификатор категории
     * @return объект товара
     */
    private Category categoryCheck(Long categoryId) {
        Utils.idIsNullCheck(categoryId,"Идентификатор категории categoryId");
        return categoryRepository.findById(categoryId)
                .orElseThrow(() -> new NotFoundException("Категория с идентификатором " + categoryId + " не найдена"));
    }
}
