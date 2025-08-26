package com.kmi.tenis.tenisbackend.web.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public class CheckoutDtos {

    public record ItemReq(
            @NotNull Long productId,
            @Min(1) int quantity
    ) {}

    public record CheckoutReq(
            @NotNull Long userId,
            @NotNull List<ItemReq> items
    ) {}
}
