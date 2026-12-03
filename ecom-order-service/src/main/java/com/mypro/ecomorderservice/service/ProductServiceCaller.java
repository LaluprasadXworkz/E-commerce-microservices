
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

    @CircuitBreaker(
            name = "productServiceCircuitBreaker",
            fallbackMethod = "productServiceFallback"
    )
    @Retry(name = "productServiceRetry")
    public ProductDto getProductById(Long productId) {

        log.info("Fetching product details. Product ID: {}", productId);

        return productClient.getProductById(productId);
    }

    public ProductDto productServiceFallback(
            Long productId,
            Throwable ex) {

        log.error(
                "Product Service unavailable. Product ID: {}",
                productId,
                ex
        );

        throw new ProductServiceUnavailableException(
                "Product Service is temporarily unavailable",
                ex
        );
    }
}
