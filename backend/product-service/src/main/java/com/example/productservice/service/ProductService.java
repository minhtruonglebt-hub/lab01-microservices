package com.example.productservice.service;

import com.example.productservice.entity.Product;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.BrandRepository;
import com.example.productservice.repository.CategoryRepository;
import com.example.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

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
    public List<Product> getAll(String keyword, Long categoryId) {
        boolean hasKeyword = keyword != null && !keyword.isBlank();
        if (hasKeyword && categoryId != null) {
            return repository.findByNameContainingIgnoreCaseAndCategoryId(keyword.trim(), categoryId);
        }
        if (hasKeyword) {
            return repository.findByNameContainingIgnoreCase(keyword.trim());
        }
        if (categoryId != null) {
            return repository.findByCategoryId(categoryId);
        }
        return repository.findAll();
    }

    public Product getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm id=" + id));
    }

    public Product create(Product product) {
        product.setId(null);
        resolveRelations(product);
        return repository.save(product);
    }

    public Product update(Long id, Product data) {
        Product p = getById(id);
        p.setName(data.getName());
        p.setDescription(data.getDescription());
        p.setPrice(data.getPrice());
        p.setQuantity(data.getQuantity());
        if (data.getActive() != null) {
            p.setActive(data.getActive());
        }
        p.setCategory(data.getCategory());
        p.setBrand(data.getBrand());
        resolveRelations(p);
        return repository.save(p);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }

    /** Kiểm tra category/brand gửi lên có tồn tại trong DB không. */
    private void resolveRelations(Product p) {
        if (p.getCategory() != null) {
            Long cid = p.getCategory().getId();
            if (cid == null) {
                throw new IllegalArgumentException("category phải có id");
            }
            p.setCategory(categoryRepository.findById(cid)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại sản phẩm id=" + cid)));
        }
        if (p.getBrand() != null) {
            Long bid = p.getBrand().getId();
            if (bid == null) {
                throw new IllegalArgumentException("brand phải có id");
            }
            p.setBrand(brandRepository.findById(bid)
                    .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu id=" + bid)));
        }
    }
}
