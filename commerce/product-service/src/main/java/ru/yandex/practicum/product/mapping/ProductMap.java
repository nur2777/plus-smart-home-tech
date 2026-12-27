package ru.yandex.practicum.product.mapping;

import ru.yandex.practicum.product.dto.CategoryDto;
import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.entity.Category;
import ru.yandex.practicum.product.entity.Product;

public class ProductMap {

    public static ProductDto productDtoFromProduct(Product product) {
        Category category = product.getCategory();
        return ProductDto.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .price(product.getPrice())
                .category(CategoryMap.categoryToCategoryDto(category))
                .imageUrl(product.getImageUrl())
                .active(product.getActive())
                .build();
    }

    public static Product productFromCreateProductRequest(CreateProductRequest createProductRequest) {
        Product product = new Product();
        product.setName(createProductRequest.name());
        product.setDescription(createProductRequest.description());
        product.setPrice(createProductRequest.price());
        product.setImageUrl(createProductRequest.imageUrl());
        return product;
    }
}
