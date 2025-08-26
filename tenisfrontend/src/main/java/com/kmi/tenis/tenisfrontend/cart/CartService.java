package com.kmi.tenis.tenisfrontend.cart;

import com.kmi.tenis.tenisfrontend.dto.ProductDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class CartService {

    private final Map<Long, CartItem> items = new LinkedHashMap<>();

    public Map<Long, CartItem> items() { return items; }

    public void add(ProductDto p, int qty) {
        CartItem it = items.get(p.id());
        if (it == null) {
            items.put(p.id(), new CartItem(p.id(), p.name(), p.imageUrl(), p.price(), qty));
        } else {
            it.setQuantity(it.getQuantity() + qty);
        }
    }

    public void update(Long productId, int qty) {
        CartItem it = items.get(productId);
        if (it != null) it.setQuantity(qty);
    }

    public void remove(Long productId) {
        items.remove(productId);
    }

    public BigDecimal total() {
        return items.values().stream()
                .map(CartItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void clear() { items.clear(); }
}
