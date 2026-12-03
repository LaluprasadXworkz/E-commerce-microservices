
package com.mypro.ecomorderservice.client;

import com.mypro.ecomorderservice.dto.ProductDto;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
        name = "ecom-product-service",
        path = "/api/products"
)
public interface ProductClient {

    @GetMapping("/{id}")
    ProductDto getProductById(
            @PathVariable("id") Long id
    );

    @PatchMapping("/{id}/stock")
    void deductStock(
            @PathVariable("id") Long id,
            @RequestParam("quantity") Long quantity
    );
}
