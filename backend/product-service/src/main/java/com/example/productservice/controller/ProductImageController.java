package com.example.productservice.controller;

import com.example.productservice.entity.ProductImage;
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

    public ProductImageController(ProductImageService service) {
        this.service = service;
    }

    @GetMapping("/products/{productId}/images")
    public List<ProductImage> getByProduct(@PathVariable Long productId) {
        return service.getByProduct(productId);
    }

    @PostMapping("/products/{productId}/images")
    public ResponseEntity<ProductImage> create(@PathVariable Long productId,
                                               @Valid @RequestBody ProductImage image) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(productId, image));
    }

    @PutMapping("/product-images/{id}")
    public ProductImage update(@PathVariable Long id, @Valid @RequestBody ProductImage image) {
        return service.update(id, image);
    }

    @DeleteMapping("/product-images/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
