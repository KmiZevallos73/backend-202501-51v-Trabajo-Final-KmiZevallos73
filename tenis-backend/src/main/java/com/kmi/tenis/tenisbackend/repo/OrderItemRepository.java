package com.kmi.tenis.tenisbackend.repo;

import com.kmi.tenis.tenisbackend.domain.OrderItem;
import com.kmi.tenis.tenisbackend.domain.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {
    List<OrderItem> findByOrder(Order order);
}
