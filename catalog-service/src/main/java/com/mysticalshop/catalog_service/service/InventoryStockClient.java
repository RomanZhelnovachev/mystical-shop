package com.mysticalshop.catalog_service.service;

import com.mysticalshop.inventory.v1.CheckStockRequest;
import com.mysticalshop.inventory.v1.InventoryServiceGrpc;
import com.github.benmanes.caffeine.cache.Cache;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.grpc.StatusRuntimeException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class InventoryStockClient {

    private static final long REQUEST_TIMEOUT_SECONDS = 2;

    private final InventoryServiceGrpc.InventoryServiceBlockingStub inventoryStub;
    private final CircuitBreaker circuitBreaker;
    private final Cache<String, Boolean> stockCache;
    private final boolean fallbackInStock;

    public InventoryStockClient(
            InventoryServiceGrpc.InventoryServiceBlockingStub inventoryStub,
            CircuitBreaker inventoryCircuitBreaker,
            Cache<String, Boolean> inventoryStockCache,
            @Value("${inventory.fallback.in-stock:false}") boolean fallbackInStock) {
        this.inventoryStub = inventoryStub;
        this.circuitBreaker = inventoryCircuitBreaker;
        this.stockCache = inventoryStockCache;
        this.fallbackInStock = fallbackInStock;
    }

    public boolean isInStock(String article) {
        try {
            var inStock = circuitBreaker.executeSupplier(() -> checkStock(article));
            stockCache.put(article, inStock);
            return inStock;
        } catch (StatusRuntimeException | CallNotPermittedException exception) {
            var cachedValue = stockCache.getIfPresent(article);
            if (cachedValue != null) {
                log.warn("Складской сервис недоступен; использовано кешированное наличие продукта {}", article);
                return cachedValue;
            }

            log.warn("Складской сервис недоступен и кеш для продукта {} пуст; используется fallback inStock={}",
                    article, fallbackInStock, exception);
            return fallbackInStock;
        }
    }

    private boolean checkStock(String article) {
        var response = inventoryStub
                .withDeadlineAfter(REQUEST_TIMEOUT_SECONDS, TimeUnit.SECONDS)
                .checkStock(CheckStockRequest.newBuilder().setArticle(article).build());
        return response.getQuantity() > 0;
    }
}
