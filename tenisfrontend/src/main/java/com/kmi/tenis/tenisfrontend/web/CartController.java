package com.kmi.tenis.tenisfrontend.web;

import com.kmi.tenis.tenisfrontend.cart.CartService;
import com.kmi.tenis.tenisfrontend.dto.CheckoutReq;
import com.kmi.tenis.tenisfrontend.dto.ProductDto;
import com.kmi.tenis.tenisfrontend.security.AuthContext;
import com.kmi.tenis.tenisfrontend.service.CatalogClient;
import com.kmi.tenis.tenisfrontend.service.CheckoutClient;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.util.UriUtils;

import java.nio.charset.StandardCharsets;

@Controller
@RequiredArgsConstructor
@RequestMapping("/carrito")
public class CartController {

    private final CartService cart;
    private final CatalogClient catalog;
    private final CheckoutClient checkoutClient;

    // Para validar si hay credenciales guardadas en sesión
    private final AuthContext authContext;

    // Leer userId guardado en sesión
    private final HttpSession httpSession;

    @GetMapping
    public String ver(Model model) {
        model.addAttribute("items", cart.items().values());
        model.addAttribute("total", cart.total());
        return "carrito";
    }

    @PostMapping("/agregar/{id}")
    public String agregar(@PathVariable Long id, @RequestParam(defaultValue = "1") int qty) {
        ProductDto p = catalog.getById(id);
        cart.add(p, Math.max(qty, 1));
        return "redirect:/carrito";
    }

    @PostMapping("/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @RequestParam int qty) {
        cart.update(id, Math.max(qty, 1));
        return "redirect:/carrito";
    }

    @PostMapping("/eliminar/{id}")
    public String eliminar(@PathVariable Long id) {
        cart.remove(id);
        return "redirect:/carrito";
    }

    @PostMapping("/checkout")
    public String checkout(Model model) {
        // 1) Proteger el checkout: si no hay login → ir a /login?next=/carrito
        if (!authContext.isLoggedIn()) {
            String next = UriUtils.encode("/carrito", StandardCharsets.UTF_8);
            return "redirect:/login?next=" + next;
        }

        // 2) Obtener el userId de sesión si se guardó durante el login
        Long userId = (Long) httpSession.getAttribute("auth.userId");
        if (userId == null) {
            String next = UriUtils.encode("/carrito", StandardCharsets.UTF_8);
            return "redirect:/login?next=" + next;
        }

        // 3) Construir el payload del checkout con los ítems del carrito
        var items = cart.items().values().stream()
                .map(ci -> new CheckoutReq.ItemReq(ci.getProductId(), ci.getQuantity()))
                .toList();

        var orden = checkoutClient.checkout(new CheckoutReq(userId, items));

        // 4) Limpiar carrito y mostrar resultado
        cart.clear();
        model.addAttribute("orden", orden);
        return "checkout_success";
    }
}
