package com.example.productservice.service;

import com.example.productservice.entity.Category;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.CategoryRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    public List<Category> getAll() {
        return repository.findAll();
    }

    public Category getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy loại sản phẩm id=" + id));
    }

    public Category create(Category category) {
        if (repository.existsByNameIgnoreCase(category.getName())) {
            throw new IllegalStateException("Loại sản phẩm đã tồn tại: " + category.getName());
        }
        category.setId(null);
        return repository.save(category);
    }

    public Category update(Long id, Category data) {
        Category c = getById(id);
        c.setName(data.getName());
        c.setDescription(data.getDescription());
        return repository.save(c);
    }

    public void delete(Long id) {
        repository.delete(getById(id));
    }
}
