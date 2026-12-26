package com.example.Sale_system.controller;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.security.CustomUserDetails;
import com.example.Sale_system.service.ProductService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import java.time.LocalDateTime;
import java.util.List;

@Controller
@RequiredArgsConstructor
@RequestMapping("/dashboard/products")
public class ProductController {
    private final ProductService catalog;
    private final ProductRepository products;
    private final ReviewRepository reviews;
    private final FavoriteRepository favorites;

    @GetMapping
    String catalog(@ModelAttribute("filter") ProductService.Filter filter, @RequestParam(defaultValue="0") int page,
                   @AuthenticationPrincipal CustomUserDetails user, Model model) {
        var result = catalog.search(filter, page);
        model.addAttribute("result", result);

        model.addAttribute("products", result.getContent());
        model.addAttribute("saved", user == null ? List.of() : favorites.findByUserIdOrderByIdDesc(user.getId()).stream()
                .map(item -> item.getProduct().getId()).toList());
        return "dashboard/products";
    }

    @GetMapping("/filter")
    @ResponseBody
    List<Product> filter(@ModelAttribute ProductService.Filter filter, @RequestParam(defaultValue="0") int page) {
        return catalog.search(filter, page).getContent();
    }

    private Product get(Long id) {
        return products.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @GetMapping("/{id}")
    String details(@PathVariable Long id, Model model, @AuthenticationPrincipal CustomUserDetails user) {
        model.addAttribute("liked", user != null && favorites.existsByUserIdAndProductId(user.getId(), id));
        model.addAttribute("product", get(id));
        model.addAttribute("reviews", reviews.findByProductId(id));
        return "dashboard/product";
    }

    @GetMapping("/{id}/reviews")
    @ResponseBody
    List<Review> reviews(@PathVariable Long id) { return reviews.findByProductId(id); }

    @PostMapping("/{id}/reviews")
    String review(@PathVariable Long id, @RequestParam int rating, @RequestParam String comment,
                  @AuthenticationPrincipal CustomUserDetails user) {
        if (rating < 1 || rating > 5 || comment.isBlank() || comment.length() > 1000)
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        reviews.save(new Review(get(id), user.getUsername(), rating, comment.strip(), LocalDateTime.now()));
        return "redirect:/dashboard/products/" + id;
    }
}
