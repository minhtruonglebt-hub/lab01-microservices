package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.ProductImageRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductImageService {

    private final ProductImageRepository repository;
    private final ProductService productService;

    public ProductImageService(ProductImageRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    public List<ProductImage> getByProduct(Long productId) {
        productService.getById(productId); // 404 nếu sản phẩm không tồn tại
        return repository.findByProductId(productId);
    }

    public ProductImage create(Long productId, ProductImage image) {
        Product product = productService.getById(productId);
        image.setId(null);
        image.setProduct(product);
        return repository.save(image);
    }

    public ProductImage update(Long id, ProductImage data) {
        ProductImage img = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ảnh id=" + id));
        img.setImageUrl(data.getImageUrl());
        if (data.getPrimaryImage() != null) {
            img.setPrimaryImage(data.getPrimaryImage());
        }
        return repository.save(img);
    }

    public void delete(Long id) {
        ProductImage img = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ảnh id=" + id));
        repository.delete(img);
    }
}
