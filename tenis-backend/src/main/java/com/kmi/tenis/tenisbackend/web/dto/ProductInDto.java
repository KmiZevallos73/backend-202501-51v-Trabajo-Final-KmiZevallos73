package com.kmi.tenis.tenisbackend.web.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductInDto(
        @NotBlank String name,
        @NotBlank String slug,
        @NotBlank String sku,
        @Size(max = 10000) String description,
        @NotNull @DecimalMin("0.0") BigDecimal price,
        @NotNull @Min(0) Integer stock,
        @NotNull Boolean active,
        @NotNull Long categoryId,
        @Size(max = 512) String imageUrl
) {}
