package com.example.productservice.controller;

import com.example.productservice.dto.ProductImageRequest;
import com.example.productservice.dto.ProductImageResponse;
import com.example.productservice.service.ProductImageService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api")
public class ProductImageController {
    private final ProductImageService service;

    public ProductImageController(ProductImageService service) { this.service = service; }

    @GetMapping("/products/{productId}/images")
    public List<ProductImageResponse> getByProduct(@PathVariable Long productId) {
        return service.getByProduct(productId);
    }

    @PostMapping("/products/{productId}/images")
    public ResponseEntity<ProductImageResponse> create(@PathVariable Long productId,
                                                       @Valid @RequestBody ProductImageRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(productId, request));
    }

    @PutMapping("/product-images/{id}")
    public ProductImageResponse update(@PathVariable Long id, @Valid @RequestBody ProductImageRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/product-images/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
