package com.kmi.tenis.tenisbackend.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.kmi.tenis.tenisbackend.domain.*;
import com.kmi.tenis.tenisbackend.repo.*;
import com.kmi.tenis.tenisbackend.web.dto.CheckoutDtos;
import com.kmi.tenis.tenisbackend.web.error.InsufficientStockException;
import com.kmi.tenis.tenisbackend.web.error.NotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CheckoutService {

    private final UserRepository userRepo;
    private final ProductRepository productRepo;
    private final OrderRepository orderRepo;
    private final OrderItemRepository itemRepo;
    private final AuditLogRepository auditRepo;
    private final ObjectMapper mapper = new ObjectMapper();

    @Transactional
    public Order checkout(CheckoutDtos.CheckoutReq req, String actorUsername) {
        // 1) Usuario
        User user = userRepo.findById(req.userId())
                .orElseThrow(() -> new NotFoundException("Usuario no encontrado: " + req.userId()));

        // 2) Crear orden base
        Order order = Order.builder()
                .user(user)
                .status(Order.Status.CREATED)
                .totalAmount(BigDecimal.ZERO)
                .build();
        order = orderRepo.save(order);

        BigDecimal total = BigDecimal.ZERO;

        // 3) Por cada ítem, validar stock, descontar y crear order_item
        for (CheckoutDtos.ItemReq it : req.items()) {
            Product p = productRepo.findById(it.productId())
                    .orElseThrow(() -> new NotFoundException("Producto no encontrado: " + it.productId()));

            if (p.getStock() < it.quantity()) {
                throw new InsufficientStockException("Stock insuficiente para '" + p.getName()
                        + "'. Disponible: " + p.getStock() + ", solicitado: " + it.quantity());
            }

            p.setStock(p.getStock() - it.quantity());
            productRepo.save(p);

            BigDecimal subtotal = p.getPrice().multiply(BigDecimal.valueOf(it.quantity()));
            OrderItem oi = OrderItem.builder()
                    .order(order).product(p)
                    .quantity(it.quantity())
                    .unitPrice(p.getPrice())
                    .subtotal(subtotal)
                    .build();
            itemRepo.save(oi);

            order.getItems().add(oi);
            total = total.add(subtotal);
        }

        // 4) Totalizar y guardar
        order.setTotalAmount(total);
        order = orderRepo.save(order);

        // 5) Auditoría
        try {
            Map<String, Object> payload = new HashMap<>();
            payload.put("orderId", order.getId());
            payload.put("userId", user.getId());
            payload.put("items", req.items());
            payload.put("total", order.getTotalAmount());

            auditRepo.save(AuditLog.builder()
                    .actorUser(actorUsername != null ? actorUsername : "system")
                    .action("ORDER_CREATED")
                    .entityType("Order")
                    .entityId(order.getId())
                    .details(mapper.writeValueAsString(payload))
                    .build());
        } catch (Exception ignored) {}

        return order;
    }
}
