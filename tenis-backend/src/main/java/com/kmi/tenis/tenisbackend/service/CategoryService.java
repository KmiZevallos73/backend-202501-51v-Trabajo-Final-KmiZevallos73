package com.kmi.tenis.tenisbackend.service;

import com.kmi.tenis.tenisbackend.domain.Category;
import com.kmi.tenis.tenisbackend.repo.CategoryRepository;
import com.kmi.tenis.tenisbackend.web.error.NotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CategoryService {

    private final CategoryRepository categoryRepository;

    public Category obtenerPorId(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Categoría no encontrada: " + id));
    }
}
