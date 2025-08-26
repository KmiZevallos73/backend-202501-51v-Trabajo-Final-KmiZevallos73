package com.kmi.tenis.tenisfrontend.dto;

import java.util.List;

public record CheckoutReq(Long userId, List<ItemReq> items) {
    public record ItemReq(Long productId, int quantity) {}
}
