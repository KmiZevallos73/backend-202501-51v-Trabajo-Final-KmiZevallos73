package com.kmi.tenis.tenisfrontend.web;

import com.kmi.tenis.tenisfrontend.dto.PageResponse;
import com.kmi.tenis.tenisfrontend.dto.ProductDto;
import com.kmi.tenis.tenisfrontend.service.CatalogClient;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequiredArgsConstructor
public class HomeController {

    private final CatalogClient catalog;

    // HOME con banner
    @GetMapping("/")
    public String home(Model model) {
        // Traemos 8 productos para la sección de “Últimos productos”
        PageResponse<ProductDto> resp = catalog.list(null, null, 0, 8);
        model.addAttribute("featured", resp.content());
        return "home";
    }

    @GetMapping({"/productos"})
    public String productos(@RequestParam(required = false) String q,
                            @RequestParam(required = false, name = "categoria") String categoriaStr,
                            @RequestParam(defaultValue = "0") int page,
                            @RequestParam(defaultValue = "12") int size,
                            Model model) {

        // Normalizamos categoria
        Long categoria = null;
        if (categoriaStr != null && !categoriaStr.isBlank()
                && !"null".equalsIgnoreCase(categoriaStr)) {
            try {
                categoria = Long.valueOf(categoriaStr);
            } catch (NumberFormatException ignored) {
            }
        }

        PageResponse<ProductDto> resp = catalog.list(q, categoria, page, size);

        model.addAttribute("page", resp);
        model.addAttribute("products", resp.content());
        model.addAttribute("q", q);
        model.addAttribute("categoria", categoriaStr);

        return "productos";
    }
}
