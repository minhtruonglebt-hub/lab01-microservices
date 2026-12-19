package com.example.productservice.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record ProductRequest(
        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự")
        String name,
        @Size(max = 2000, message = "Mô tả tối đa 2000 ký tự")
        String description,
        @NotNull(message = "Giá bán không được để trống")
        @DecimalMin(value = "0.01", message = "Giá bán phải lớn hơn 0")
        BigDecimal price,
        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 0, message = "Số lượng phải lớn hơn hoặc bằng 0")
        Integer quantity,
        Boolean active,
        @NotNull(message = "Loại sản phẩm không được để trống")
        Long categoryId,
        @NotNull(message = "Thương hiệu không được để trống")
        Long brandId
) {}
