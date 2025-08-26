package com.kmi.tenis.tenisbackend.web.dto;

import java.math.BigDecimal;

public record ProductDto(
        Long id,
        String name,
        String slug,
        String sku,
        BigDecimal price,
        Integer stock,
        Boolean active,
        Long categoryId,
        String categoryName,
        String imageUrl
) {}
