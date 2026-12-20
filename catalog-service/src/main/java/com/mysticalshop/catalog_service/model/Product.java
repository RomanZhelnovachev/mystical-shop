package com.mysticalshop.catalog_service.model;

import com.mysticalshop.catalog_service.model.reference.ProductCategory;
import com.mysticalshop.catalog_service.model.reference.ProductStatus;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

@Entity
@Table(name = "products")
@Getter
@NoArgsConstructor()
@AllArgsConstructor
@Builder
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "product_seq")
    @SequenceGenerator(name = "product_seq", sequenceName = "product_seq", allocationSize = 10)
    private Long id;

    @Version
    @Column(nullable = false)
    private Long version;

    @NotBlank
    @Size(max = 64)
    @Column(name = "article", nullable = false, unique = true, length = 64)
    private String article;

    @NotBlank
    @Size(max = 200)
    @Column(name = "name", nullable = false, length = 200)
    private String name;

    @Size(max = 4000)
    @Column(name = "description", length = 4000)
    private String description;

    @NotNull
    @Size(max = 32)
    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false, length = 32)
    private ProductCategory category;

    @NotNull
    @DecimalMin("0.00")
    @Digits(integer = 10, fraction = 2)
    @Column(name = "price", nullable = false, precision = 12, scale = 2)
    private BigDecimal price;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "product_images",
            joinColumns = @JoinColumn(name = "product_id", nullable = false))
    @Column(name = "image_path", nullable = false, length = 2048)
    private Set<@NotBlank @Size(max = 2048) String> imagePaths = new HashSet<>();

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 32)
    private ProductStatus status = ProductStatus.DRAFT;

    @Column(name = "in_stock", nullable = false)
    private boolean inStock;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    public Product(
            String article,
            String name,
            String description,
            ProductCategory category,
            BigDecimal price,
            Set<String> imagePaths) {
        this.article = article;
        this.name = name;
        this.description = description;
        this.category = category;
        this.price = price;
        this.imagePaths = imagePaths == null ? new HashSet<>() : new HashSet<>(imagePaths);
        this.inStock = false;
    }

    public void updateDetails(
            String name,
            String description,
            ProductCategory category) {
        this.name = name;
        this.description = description;
        this.category = category;
    }

    public void changePrice(BigDecimal price) {
        this.price = price;
    }

    public Set<String> syncImages(Set<String> imagePaths) {
        return this.imagePaths = imagePaths == null ? new HashSet<>() : new HashSet<>(imagePaths);
    }

    public void changeStatus(ProductStatus status) {
        this.status = status;
    }

    public void updateStockAvailability(boolean inStock) {
        this.inStock = inStock;
    }
}
