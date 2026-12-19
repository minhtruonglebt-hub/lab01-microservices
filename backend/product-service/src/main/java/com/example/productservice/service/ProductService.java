package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.entity.ProductImage;
import com.example.productservice.dto.ProductRequest;
import com.example.productservice.dto.ProductResponse;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final BrandRepository brandRepository;

    public ProductService(ProductRepository repository,
                          CategoryRepository categoryRepository,
                          BrandRepository brandRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.brandRepository = brandRepository;
    }

    /** Lấy danh sách, có thể tìm theo tên và/hoặc lọc theo loại. */
    @Transactional(readOnly = true)
    public List<ProductResponse> getAll(String keyword, Long categoryId) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        List<Product> products;
        if (hasKeyword && categoryId != null) {
            products = repository.findByNameContainingIgnoreCaseAndCategoryId(keyword.trim(), categoryId);
        } else if (hasKeyword) {
            products = repository.findByNameContainingIgnoreCase(keyword.trim());
        } else if (categoryId != null) {
            products = repository.findByCategoryId(categoryId);
        } else {
            products = repository.findAll();
        }
        return products.stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return toResponse(getEntityById(id));
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        Product product = new Product();
        apply(product, request);
        return toResponse(repository.save(product));
    }

    @Transactional
    public ProductResponse update(Long id, ProductRequest request) {
        Product product = getEntityById(id);
        apply(product, request);
        return toResponse(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(getEntityById(id));
    }

    @Transactional(readOnly = true)
    public Product getEntityById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm id=" + id));
    }

    private void apply(Product product, ProductRequest request) {
        product.setName(request.name().trim());
        product.setDescription(request.description());
        product.setPrice(request.price());
        product.setQuantity(request.quantity());
        product.setActive(request.active() == null ? true : request.active());
        product.setCategory(categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại sản phẩm id=" + request.categoryId())));
        product.setBrand(brandRepository.findById(request.brandId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu id=" + request.brandId())));
    }

    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getQuantity(),
                product.getActive(),
                product.getCategory() == null ? null : product.getCategory().getId(),
                product.getCategory() == null ? null : product.getCategory().getName(),
                product.getBrand() == null ? null : product.getBrand().getId(),
                product.getBrand() == null ? null : product.getBrand().getName(),
                product.getImages().stream().map(ProductImage::getImageUrl).toList()
        );
    }

    /** Kiểm tra category/brand gửi lên có tồn tại trong DB không. */
}
