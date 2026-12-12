package com.mypro.ecomproductservice.controller;

import com.mypro.ecomproductservice.dto.ProductDto;
import com.mypro.ecomproductservice.service.ProductService;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
@Validated
public class ProductController {

    private final ProductService productService;

    @Autowired
    private Environment environment;

    @PostMapping
    public ResponseEntity<ProductDto> saveProduct(@RequestBody ProductDto productDto) {
        ProductDto savedProduct = productService.saveProduct(productDto);
        return new ResponseEntity<>(savedProduct, HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductDto> getProductById(@PathVariable Long id) {
        System.out.println("Request received by Product Service on port: " + environment.getProperty("local.server.port"));
        return ResponseEntity.ok(productService.getProductById(id));
    }

    @GetMapping
    public ResponseEntity<List<ProductDto>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductDto> updateProduct(@PathVariable Long id, @RequestBody ProductDto productDto) {
        return ResponseEntity.ok(productService.updateProduct(id, productDto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock")
    public ResponseEntity<Void> deductStock(@PathVariable Long id, @RequestParam("quantity") @Min(value = 1, message = "Quantity must be at least 1") Long quantity) {
        productService.deductStock(id, quantity);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/{id}/stock/restore")
    public ResponseEntity<Void> restoreStock(@PathVariable Long id, @RequestParam("quantity") @Min(value = 1, message = "Quantity must be at least 1") Long quantity) {
        productService.restoreStock(id, quantity);
        return ResponseEntity.noContent().build();
    }
}