package com.kmi.tenis.tenisbackend.web;

import com.kmi.tenis.tenisbackend.domain.Category;
import com.kmi.tenis.tenisbackend.domain.Product;
import com.kmi.tenis.tenisbackend.service.CategoryService;
import com.kmi.tenis.tenisbackend.service.ProductService;
import com.kmi.tenis.tenisbackend.web.dto.ProductDto;
import com.kmi.tenis.tenisbackend.web.dto.ProductInDto;
import com.kmi.tenis.tenisbackend.web.mapper.DtoMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductRestController {

    private final ProductService productService;
    private final CategoryService categoryService;

    // GET con filtros + paginación (devuelve DTOs)
    @GetMapping
    public Page<ProductDto> listar(
            @RequestParam(required = false) String q,
            @RequestParam(required = false, name = "categoria") Long categoryId,
            @RequestParam(required = false) BigDecimal min,
            @RequestParam(required = false) BigDecimal max,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {

        Page<Product> pg = productService.buscar(q, categoryId, min, max, page, size);
        List<ProductDto> dtos = pg.getContent().stream().map(DtoMapper::toDto).toList();
        return new PageImpl<>(dtos, pg.getPageable(), pg.getTotalElements());
    }

    // GET producto por id (devuelve DTO)
    @GetMapping("/{id}")
    public ProductDto obtener(@PathVariable Long id) {
        Product p = productService.obtenerPorId(id);
        return DtoMapper.toDto(p);
    }

    // POST crear producto (entrada: ProductInDto; salida: ProductDto)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ProductDto crear(@Valid @RequestBody ProductInDto dto) {
        Category category = categoryService.obtenerPorId(dto.categoryId());
        Product nuevo = DtoMapper.fromDto(dto, category);
        Product guardado = productService.guardar(nuevo);
        return DtoMapper.toDto(guardado);
    }

    // PUT actualizar producto (entrada: ProductInDto; salida: ProductDto)
    @PutMapping("/{id}")
    public ProductDto actualizar(@PathVariable Long id, @Valid @RequestBody ProductInDto dto) {
        Product existente = productService.obtenerPorId(id);
        Category category = categoryService.obtenerPorId(dto.categoryId());
        DtoMapper.updateEntity(existente, dto, category);
        Product actualizado = productService.guardar(existente);
        return DtoMapper.toDto(actualizado);
    }

    // DELETE eliminar producto
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@PathVariable Long id) {
        productService.eliminar(id);
    }
}
