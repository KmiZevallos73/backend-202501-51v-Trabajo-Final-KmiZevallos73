package com.kmi.tenis.tenisbackend.web;

import com.kmi.tenis.tenisbackend.domain.Order;
import com.kmi.tenis.tenisbackend.service.CheckoutService;
import com.kmi.tenis.tenisbackend.web.dto.CheckoutDtos;
import com.kmi.tenis.tenisbackend.web.dto.OrderDto;
import com.kmi.tenis.tenisbackend.web.mapper.DtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/checkout")
@RequiredArgsConstructor
public class CheckoutRestController {

    private final CheckoutService service;

    @PostMapping
    public OrderDto crearOrden(@Valid @RequestBody CheckoutDtos.CheckoutReq req,
                               Authentication auth) {
        String actor = (auth != null) ? auth.getName() : "anonymous";
        Order o = service.checkout(req, actor);
        return DtoMapper.toDto(o);
    }
}
