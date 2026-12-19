package com.example.productservice.service;

import com.example.productservice.entity.Category;
import com.example.productservice.dto.CategoryRequest;
import com.example.productservice.dto.CategoryResponse;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.CategoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class CategoryService {
    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<CategoryResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public CategoryResponse getById(Long id) { return toResponse(entity(id)); }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalStateException("Tên loại sản phẩm đã tồn tại: " + request.name());
        }
        Category row = new Category();
        apply(row, request);
        return toResponse(repository.save(row));
    }

    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category row = entity(id);
        apply(row, request);
        return toResponse(repository.save(row));
    }

    @Transactional
    public void delete(Long id) { repository.delete(entity(id)); }

    private Category entity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại sản phẩm id=" + id));
    }

    private void apply(Category row, CategoryRequest request) {
        row.setName(request.name().trim());
        row.setDescription(request.description());
    }

    private CategoryResponse toResponse(Category row) {
        return new CategoryResponse(row.getId(), row.getName(), row.getDescription());
    }
}
