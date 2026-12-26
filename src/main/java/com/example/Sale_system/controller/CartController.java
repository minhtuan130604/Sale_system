package com.example.Sale_system.controller;

import com.example.Sale_system.service.CartService;
import com.example.Sale_system.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/dashboard/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cart;

    @GetMapping
    String show(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        model.addAttribute("cart", cart.summary(user.getId()));
        return "dashboard/cart";
    }

    @PostMapping("/quick/{id}")
    @ResponseBody
    java.util.Map<String, Object> quick(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long id) {
        try {
            return java.util.Map.of("count", cart.change(user.getId(), id, "add").count());
        } catch (IllegalArgumentException ex) {
            return java.util.Map.of("error", ex.getMessage());
        }
    }

    @GetMapping("/count")
    @ResponseBody
    java.util.Map<String, Integer> count(@AuthenticationPrincipal CustomUserDetails user) {
        return java.util.Map.of("count", cart.summary(user.getId()).count());
    }

    @PostMapping("/{action:add|increase|decrease|remove}/{id}")
    String change(@AuthenticationPrincipal CustomUserDetails user, @PathVariable String action,
                  @PathVariable Long id, RedirectAttributes flash) {
        try {
            cart.change(user.getId(), id, action);
        } catch (IllegalArgumentException ex) {
            flash.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/dashboard/cart";
    }
}
