package com.kmi.tenis.tenisfrontend.service;

import com.kmi.tenis.tenisfrontend.dto.CheckoutReq;
import com.kmi.tenis.tenisfrontend.dto.OrderDto;
import com.kmi.tenis.tenisfrontend.security.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

@Service
@RequiredArgsConstructor
public class CheckoutClient {

    private final WebClient backendWebClient;
    private final AuthContext authContext;

    public OrderDto checkout(CheckoutReq req) {
        return backendWebClient.post()
                .uri("/api/checkout")
                .headers(authContext::applyAuthHeader)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(OrderDto.class)
                .block();
    }

}
