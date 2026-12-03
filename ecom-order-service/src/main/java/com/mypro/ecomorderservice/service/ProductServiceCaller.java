package com.mypro.ecomorderservice.service;

import com.mypro.ecomorderservice.client.ProductClient;
import com.mypro.ecomorderservice.dto.ProductDto;
import com.mypro.ecomorderservice.exception.ProductServiceUnavailableException;

import io.github.resilience4j.retry.annotation.Retry;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceCaller {

    private final ProductClient productClient;

    @Retry(name = "productServiceRetry")
    @CircuitBreaker(
            name = "productServiceCircuitBreaker",
            fallbackMethod = "productServiceFallback"
    )
    public ProductDto getProductById(Long productId) {

        log.info("Calling Product Service for product ID: {}", productId);

        return productClient.getProductById(productId);
    }

    public ProductDto productServiceFallback(
            Long productId, Throwable ex) {

        log.error("Product Service call failed. Product ID: {}", productId, ex);

        throw new ProductServiceUnavailableException(
                "Product Service is temporarily unavailable", ex);
    }
}