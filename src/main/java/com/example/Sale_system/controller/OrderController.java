package com.example.Sale_system.controller;

import com.example.Sale_system.repository.OrderRepository;
import com.example.Sale_system.security.CustomUserDetails;
import com.example.Sale_system.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.math.BigDecimal;

@Controller
@RequestMapping("/dashboard/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderRepository orders;
    private final CartService cart;

    @GetMapping
    String history(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("orders", orders.findByUserIdOrderByOrderDateDesc(user.getId()));
        return "dashboard/orders";
    }

    @GetMapping("/{id}")
    String details(@PathVariable Long id, @AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("order", orders.findByIdAndUserId(id, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND)));
        return "dashboard/order-details";
    }

    @PostMapping("/checkout")
    String checkout(@AuthenticationPrincipal CustomUserDetails user, @RequestParam BigDecimal expectedTotal, @RequestParam String contents,
                    RedirectAttributes flash) {
        try {
            Long id = cart.checkout(user.getId(), expectedTotal, contents).getId();
            flash.addFlashAttribute("created", true);
            return "redirect:/dashboard/orders/" + id;
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
            return "redirect:/dashboard/cart";
        }
    }
}
