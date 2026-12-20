package com.mysticalshop.catalog_service.service;

import com.mysticalshop.catalog_service.dto.request.ChangePriceRequest;
import com.mysticalshop.catalog_service.dto.request.CreateProductRequest;
import com.mysticalshop.catalog_service.dto.request.SearchRequest;
import com.mysticalshop.catalog_service.dto.request.UpdateProductDetailsRequest;
import com.mysticalshop.catalog_service.dto.response.ProductDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface CatalogService {

    ProductDto createProduct(CreateProductRequest request);

    Page<ProductDto> findAll(Pageable pageable);

    Page<ProductDto> findAllByCriteria(SearchRequest request, Pageable pageable);

    ProductDto getProductByArticle(String article);

    ProductDto changePrice(ChangePriceRequest request);

    ProductDto updateProductDetails(UpdateProductDetailsRequest request);

    ProductDto publish(Long id);

    ProductDto archive(Long id);

    void deleteProduct(Long id);
}
