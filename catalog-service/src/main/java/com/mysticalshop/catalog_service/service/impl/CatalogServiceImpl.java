package com.mysticalshop.catalog_service.service.impl;

import com.mysticalshop.catalog_service.ProductMapper;
import com.mysticalshop.catalog_service.dto.request.ChangePriceRequest;
import com.mysticalshop.catalog_service.dto.request.CreateProductRequest;
import com.mysticalshop.catalog_service.dto.request.SearchRequest;
import com.mysticalshop.catalog_service.dto.request.UpdateProductDetailsRequest;
import com.mysticalshop.catalog_service.dto.response.ProductDto;
import com.mysticalshop.catalog_service.exception.CatalogException;
import com.mysticalshop.catalog_service.model.Product;
import com.mysticalshop.catalog_service.model.reference.ProductStatus;
import com.mysticalshop.catalog_service.repository.ProductRepository;
import com.mysticalshop.catalog_service.service.CatalogService;
import com.mysticalshop.catalog_service.service.InventoryStockClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Service
@RequiredArgsConstructor
@Slf4j
public class CatalogServiceImpl implements CatalogService {

    private final ProductRepository repository;
    private final ProductMapper mapper;
    private final InventoryStockClient inventoryStockClient;

    @Override
    public ProductDto createProduct(CreateProductRequest request) {
        if (repository.existsByArticle(request.article())) {
            throw new CatalogException(HttpStatus.CONFLICT, "PRODUCT_EXISTS",
                    "Продукт с артикулом " + request.article() + " уже существует");
        }
        var product = repository.save(buildProduct(request));
        log.info("Создан продукт с артикулом {}", product.getArticle());
        return mapper.toProductDto(product);
    }

    @Override
    public Page<ProductDto> findAll(Pageable pageable) {
        return null;
    }

    @Override
    public Page<ProductDto> findAllByCriteria(SearchRequest request,
                                              Pageable pageable) {
        return null;
    }

    @Override
    public ProductDto getProductByArticle(String article) {
        return null;
    }

    @Override
    public ProductDto changePrice(ChangePriceRequest request) {
        return null;
    }

    @Override
    public ProductDto updateProductDetails(UpdateProductDetailsRequest request) {
        return null;
    }

    @Override
    public ProductDto publish(Long id) {
        return null;
    }

    @Override
    public ProductDto archive(Long id) {
        return null;
    }

    @Override
    public void deleteProduct(Long id) {

    }

    private Product buildProduct(CreateProductRequest request) {
        var inStock = inventoryStockClient.isInStock(request.article());
        return Product.builder()
                .article(request.article())
                .name(request.name())
                .description(request.description())
                .category(request.category())
                .price(request.price())
                .imagePaths(request.imagePaths() == null ? new HashSet<>() : request.imagePaths())
                .status(ProductStatus.DRAFT)
                .inStock(inStock)
                .build();
    }
}
