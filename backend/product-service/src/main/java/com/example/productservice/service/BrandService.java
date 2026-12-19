package com.example.productservice.service;

import com.example.productservice.entity.Brand;
import com.example.productservice.dto.BrandRequest;
import com.example.productservice.dto.BrandResponse;
import com.example.productservice.exception.ResourceNotFoundException;
import com.example.productservice.repository.BrandRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class BrandService {
    private final BrandRepository repository;

    public BrandService(BrandRepository repository) { this.repository = repository; }

    @Transactional(readOnly = true)
    public List<BrandResponse> getAll() {
        return repository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BrandResponse getById(Long id) { return toResponse(entity(id)); }

    @Transactional
    public BrandResponse create(BrandRequest request) {
        if (repository.existsByNameIgnoreCase(request.name().trim())) {
            throw new IllegalStateException("Tên thương hiệu đã tồn tại: " + request.name());
        }
        Brand row = new Brand();
        apply(row, request);
        return toResponse(repository.save(row));
    }

    @Transactional
    public BrandResponse update(Long id, BrandRequest request) {
        Brand row = entity(id);
        apply(row, request);
        return toResponse(repository.save(row));
    }

    @Transactional
    public void delete(Long id) { repository.delete(entity(id)); }

    private Brand entity(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy thương hiệu id=" + id));
    }

    private void apply(Brand row, BrandRequest request) {
        row.setName(request.name().trim());
        row.setDescription(request.description());
    }

    private BrandResponse toResponse(Brand row) {
        return new BrandResponse(row.getId(), row.getName(), row.getDescription());
    }
}
