package com.kmi.tenis.tenisbackend.service;

import com.kmi.tenis.tenisbackend.domain.Product;
import com.kmi.tenis.tenisbackend.repo.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    public Page<Product> buscar(String q, Long categoriaId, BigDecimal min, BigDecimal max,
                                int page, int size) {
        Specification<Product> spec = Specification.where(ProductSpecifications.nameLike(q))
                .and(ProductSpecifications.categoryId(categoriaId))
                .and(ProductSpecifications.priceMin(min))
                .and(ProductSpecifications.priceMax(max));

        Pageable pageable = PageRequest.of(page, size, Sort.by("name").ascending());
        return productRepository.findAll(spec, pageable);
    }

    public Product obtenerPorId(Long id) {
        return productRepository.findById(id).orElseThrow(() ->
                new RuntimeException("Producto no encontrado: " + id));
    }

    public Product guardar(Product p) {
        return productRepository.save(p);
    }

    public void eliminar(Long id) {
        productRepository.deleteById(id);
    }
}
