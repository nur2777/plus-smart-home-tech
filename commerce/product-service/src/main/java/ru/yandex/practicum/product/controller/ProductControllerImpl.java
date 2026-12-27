package ru.yandex.practicum.product.controller;

import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import ru.yandex.practicum.product.dto.CreateProductRequest;
import ru.yandex.practicum.product.dto.ProductDto;
import ru.yandex.practicum.product.dto.UpdateProductRequest;
import ru.yandex.practicum.product.service.ProductService;

import java.util.Collection;
import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductControllerImpl implements ProductController {
    private final ProductService productService;

    @Autowired
    public ProductControllerImpl(ProductService productService) {
        this.productService = productService;
    }

    @Override
    @GetMapping
    public Collection<ProductDto> getProducts() {
        return productService.getProducts();
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto createNewProduct(@Valid @RequestBody CreateProductRequest createProductRequest) {
        return productService.createNewProduct(createProductRequest);
    }

    @Override
    @GetMapping("/{id}")
    public ProductDto getProductById(@Valid @PathVariable Long id) {
        return productService.getProductById(id);
    }

    @Override
    @PatchMapping("/{id}")
    public ProductDto updateProduct(@Valid @PathVariable Long id,
                                    @Valid @RequestBody UpdateProductRequest updateProductRequest) {
        return productService.updateProduct(id,updateProductRequest);
    }

    @Override
    @GetMapping("/search")
    public Collection<ProductDto> searchProductByName(@Valid @RequestParam String query) {
        return productService.searchProductByName(query);
    }

    @Override
    @GetMapping("/category/{categoryId}")
    public Collection<ProductDto> getProductByCategory(@Valid @PathVariable Long categoryId) {
        return productService.getProductByCategory(categoryId);
    }
}
