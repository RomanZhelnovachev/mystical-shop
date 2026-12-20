package com.mysticalshop.catalog_service.repository;

import com.mysticalshop.catalog_service.model.Product;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsByArticle(String article);

    Optional<Product> findByArticle(String article);
}
