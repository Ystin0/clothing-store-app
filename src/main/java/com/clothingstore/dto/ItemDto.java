package com.clothingstore.dto;

import com.clothingstore.model.enums.Category;
import com.clothingstore.model.enums.ItemStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record ItemDto(
        Long id,
        Long brandId,
        String brandName,
        String name,
        Category category,
        String size,
        String color,
        BigDecimal price,
        Integer quantity,
        ItemStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}