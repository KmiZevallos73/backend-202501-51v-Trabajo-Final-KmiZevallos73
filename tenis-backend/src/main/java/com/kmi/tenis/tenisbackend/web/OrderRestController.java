package com.kmi.tenis.tenisbackend.web;

import com.kmi.tenis.tenisbackend.domain.Order;
import com.kmi.tenis.tenisbackend.domain.User;
import com.kmi.tenis.tenisbackend.repo.OrderRepository;
import com.kmi.tenis.tenisbackend.repo.UserRepository;
import com.kmi.tenis.tenisbackend.web.dto.OrderDto;
import com.kmi.tenis.tenisbackend.web.error.NotFoundException;
import com.kmi.tenis.tenisbackend.web.mapper.DtoMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@RequiredArgsConstructor
public class OrderRestController {

    private final OrderRepository orderRepo;
    private final UserRepository userRepo;

    @GetMapping("/{id}")
    public OrderDto obtener(@PathVariable Long id) {
        Order o = orderRepo.findById(id).orElseThrow(() -> new NotFoundException("Orden no encontrada: " + id));
        return DtoMapper.toDto(o);
    }

    @GetMapping("/usuario/{userId}")
    public List<OrderDto> listarPorUsuario(@PathVariable Long userId) {
        User u = userRepo.findById(userId).orElseThrow(() -> new NotFoundException("Usuario no encontrado: " + userId));
        return orderRepo.findByUser(u).stream().map(DtoMapper::toDto).toList();
    }
}
