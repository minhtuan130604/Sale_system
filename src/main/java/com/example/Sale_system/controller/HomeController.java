package com.example.Sale_system.controller;

import com.example.Sale_system.model.Product;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import java.util.*;

@Controller
@RequiredArgsConstructor
public class HomeController {
    private final ProductRepository products;
    private final FavoriteRepository favorites;

    @GetMapping("/")
    String home(Model model, @AuthenticationPrincipal CustomUserDetails user) {
        var selection = new LinkedHashMap<String, Product>();
        var recent = products.findAll(PageRequest.of(0, 8, Sort.by("id"))).getContent();
        for (String category : List.of("phones", "laptops", "headphones", "tablets", "accessories")) {
            products.findFirstByCategoryOrderById(category).ifPresent(p -> selection.put(category, p));
        }
        model.addAttribute("tiles", selection);
        model.addAttribute("hero", products.findFirstByNameIgnoreCase("iPhone 15 Pro").orElse(null));
        model.addAttribute("products", recent);
        model.addAttribute("saved", user == null ? List.of() : favorites.findByUserIdOrderByIdDesc(user.getId())
                .stream().map(f -> f.getProduct().getId()).toList());
        return "home";
    }
}
