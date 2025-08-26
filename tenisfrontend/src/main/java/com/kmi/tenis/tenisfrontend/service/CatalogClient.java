package com.kmi.tenis.tenisfrontend.service;

import com.kmi.tenis.tenisfrontend.dto.PageResponse;
import com.kmi.tenis.tenisfrontend.dto.ProductDto;
import com.kmi.tenis.tenisfrontend.security.AuthContext;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class CatalogClient {

    private final WebClient backendWebClient;
    private final AuthContext authContext;

    public PageResponse<ProductDto> list(String q, Long categoria, Integer page, Integer size) {
        try {
            return backendWebClient.get()
                    .uri(uri -> uri.path("/api/productos")
                            .queryParamIfPresent("q", Optional.ofNullable(q))
                            .queryParamIfPresent("categoria", Optional.ofNullable(categoria))
                            .queryParamIfPresent("page", Optional.ofNullable(page))
                            .queryParamIfPresent("size", Optional.ofNullable(size))
                            .build())
                    .headers(authContext::applyAuthHeader)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<PageResponse<ProductDto>>() {})
                    .block();
        } catch (Exception ex) {
            int s = (size != null ? size : 12);
            return new PageResponse<>(List.of(), 0, s, 0, 0);
        }
    }

    public ProductDto getById(Long id) {
        try {
            return backendWebClient.get()
                    .uri("/api/productos/{id}", id)
                    .headers(authContext::applyAuthHeader)
                    .retrieve()
                    .bodyToMono(ProductDto.class)
                    .block();
        } catch (Exception ex) {
            return null;
        }
    }
}
