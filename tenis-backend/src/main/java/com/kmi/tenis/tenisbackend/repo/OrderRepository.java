package com.kmi.tenis.tenisbackend.repo;

import com.kmi.tenis.tenisbackend.domain.Order;
import com.kmi.tenis.tenisbackend.domain.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findByUser(User user);
}
