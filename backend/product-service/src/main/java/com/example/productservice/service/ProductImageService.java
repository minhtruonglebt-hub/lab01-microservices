package com.example.productservice.service;

import com.example.productservice.entity.ProductImage;
import com.example.productservice.dto.ProductImageRequest;
import com.example.productservice.dto.ProductImageResponse;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.ProductImageRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class ProductImageService {
    private final ProductImageRepository repository;
    private final ProductService productService;

    public ProductImageService(ProductImageRepository repository, ProductService productService) {
        this.repository = repository;
        this.productService = productService;
    }

    @Transactional(readOnly = true)
    public List<ProductImageResponse> getByProduct(Long productId) {
        productService.getEntityById(productId);
        return repository.findByProductId(productId).stream().map(this::toResponse).toList();
    }

    @Transactional
    public ProductImageResponse create(Long productId, ProductImageRequest request) {
        ProductImage image = new ProductImage();
        image.setProduct(productService.getEntityById(productId));
        apply(image, request);
        return toResponse(repository.save(image));
    }

    @Transactional
    public ProductImageResponse update(Long id, ProductImageRequest request) {
        ProductImage image = entity(id);
        apply(image, request);
        return toResponse(repository.save(image));
    }

    @Transactional
    public void delete(Long id) { repository.delete(entity(id)); }

    private ProductImage entity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ảnh id=" + id));
    }

    private void apply(ProductImage image, ProductImageRequest request) {
        image.setImageUrl(request.imageUrl().trim());
        if (request.primaryImage() != null) image.setPrimaryImage(request.primaryImage());
    }

    private ProductImageResponse toResponse(ProductImage image) {
        return new ProductImageResponse(image.getId(), image.getImageUrl(), image.getPrimaryImage());
    }
}
