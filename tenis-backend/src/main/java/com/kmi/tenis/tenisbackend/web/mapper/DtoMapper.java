package com.kmi.tenis.tenisbackend.web.mapper;

import com.kmi.tenis.tenisbackend.domain.Category;
import com.kmi.tenis.tenisbackend.domain.Order;
import com.kmi.tenis.tenisbackend.domain.OrderItem;
import com.kmi.tenis.tenisbackend.domain.Product;
import com.kmi.tenis.tenisbackend.web.dto.OrderDto;
import com.kmi.tenis.tenisbackend.web.dto.OrderItemDto;
import com.kmi.tenis.tenisbackend.web.dto.ProductDto;
import com.kmi.tenis.tenisbackend.web.dto.ProductInDto;

import java.util.List;

public final class DtoMapper {
    private DtoMapper() {}

    // ===== Product -> DTO de salida =====
    public static ProductDto toDto(Product p) {
        return new ProductDto(
                p.getId(),
                p.getName(),
                p.getSlug(),
                p.getSku(),
                p.getPrice(),
                p.getStock(),
                p.getActive(),
                p.getCategory() != null ? p.getCategory().getId() : null,
                p.getCategory() != null ? p.getCategory().getName() : null,
                p.getImageUrl() // <--- NUEVO: imageUrl en salida
        );
    }

    // ===== OrderItem -> DTO =====
    public static OrderItemDto toDto(OrderItem it) {
        return new OrderItemDto(
                it.getProduct().getId(),
                it.getProduct().getName(),
                it.getQuantity(),
                it.getUnitPrice(),
                it.getSubtotal(),
                it.getProduct().getImageUrl()
        );
    }

    // ===== Order -> DTO =====
    public static OrderDto toDto(Order o) {
        List<OrderItemDto> items = o.getItems().stream().map(DtoMapper::toDto).toList();
        return new OrderDto(
                o.getId(),
                o.getStatus().name(),
                o.getTotalAmount(),
                o.getCreatedAt(),
                items
        );
    }

    // ===== DTO de entrada -> Entidad nueva =====
    public static Product fromDto(ProductInDto dto, Category category) {
        return Product.builder()
                .name(dto.name())
                .slug(dto.slug())
                .sku(dto.sku())
                .description(dto.description())
                .price(dto.price())
                .stock(dto.stock())
                .active(dto.active())
                .category(category)
                .imageUrl(dto.imageUrl()) // <--- NUEVO: imageUrl en creación
                .build();
    }

    // ===== Actualizar entidad existente desde DTO de entrada =====
    public static void updateEntity(Product entity, ProductInDto dto, Category category) {
        entity.setName(dto.name());
        entity.setSlug(dto.slug());
        entity.setSku(dto.sku());
        entity.setDescription(dto.description());
        entity.setPrice(dto.price());
        entity.setStock(dto.stock());
        entity.setActive(dto.active());
        entity.setCategory(category);
        entity.setImageUrl(dto.imageUrl()); // <--- NUEVO: imageUrl en actualización
    }
}
