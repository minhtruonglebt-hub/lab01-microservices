package com.example.productservice.dto;

import java.math.BigDecimal;
import java.util.List;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer quantity,
        Boolean active,
        Long categoryId,
        String categoryName,
        Long brandId,
        String brandName,
        List<String> images
) {}
