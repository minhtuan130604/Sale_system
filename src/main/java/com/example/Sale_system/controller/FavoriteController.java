package com.example.Sale_system.controller;

import com.example.Sale_system.model.FavoriteItem;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.security.CustomUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dashboard/favorites")
public class FavoriteController {
    private final FavoriteRepository favorites;
    private final ProductRepository products;
    private final UserRepository users;

    @GetMapping
    String list(@AuthenticationPrincipal CustomUserDetails user, Model model) {
        var saved = favorites.findByUserIdOrderByIdDesc(user.getId()).stream().map(FavoriteItem::getProduct).toList();
        model.addAttribute("products", saved);
        return "dashboard/favorites";
    }

    @Transactional
    @PostMapping("/save/{id}")
    @ResponseBody
    java.util.Map<String, Boolean> save(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long id,
                                        @RequestParam boolean active) {
        users.lockById(user.getId()).orElseThrow();
        boolean current = favorites.existsByUserIdAndProductId(user.getId(), id);
        if (current && !active) favorites.deleteByUserIdAndProductId(user.getId(), id);
        if (!current && active) favorites.save(new FavoriteItem(user.getId(), products.findById(id)
                .orElseThrow(() -> new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.NOT_FOUND))));
        return java.util.Map.of("active", active);
    }

    @Transactional
    @PostMapping("/{id}")
    String toggle(@AuthenticationPrincipal CustomUserDetails user, @PathVariable Long id,
                  @RequestParam(defaultValue = "false") boolean savedPage,
                  @ModelAttribute com.example.Sale_system.service.ProductService.Filter filter,
                  @RequestParam(defaultValue = "0") int page,
                  org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {
        users.lockById(user.getId()).orElseThrow();
        if (favorites.existsByUserIdAndProductId(user.getId(), id))
            favorites.deleteByUserIdAndProductId(user.getId(), id);
        else products.findById(id).ifPresent(p -> favorites.save(new FavoriteItem(user.getId(), p)));
        if (savedPage) return "redirect:/dashboard/favorites";
        redirect.addAttribute("keyword", filter.keyword()).addAttribute("category", filter.category())
                .addAttribute("minPrice", filter.minPrice()).addAttribute("maxPrice", filter.maxPrice())
                .addAttribute("sort", filter.sort()).addAttribute("page", page);
        return "redirect:/dashboard/products";
    }
}
