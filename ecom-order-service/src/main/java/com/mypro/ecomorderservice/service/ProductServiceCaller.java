package com.mypro.ecomorderservice.service;

import com.mypro.ecomorderservice.client.ProductClient;
import com.mypro.ecomorderservice.dto.ProductDto;

import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class ProductServiceCaller {

    private final ProductClient productClient;

    @Retry(name = "productServiceRetry")
    public ProductDto getProductById(Long productId) {

        log.info("Calling Product Service for product ID: {}", productId);

        return productClient.getProductById(productId);
    }
}