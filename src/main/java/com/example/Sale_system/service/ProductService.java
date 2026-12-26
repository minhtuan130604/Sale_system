package com.example.Sale_system.service;

import com.example.Sale_system.model.Product;
import com.example.Sale_system.repository.ProductRepository;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.util.*;

@Service
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository products;

    public record Filter(String keyword, String category, BigDecimal minPrice, BigDecimal maxPrice, String sort) {}

    public Page<Product> search(Filter f, int page) {
        Sort sort = switch (Objects.toString(f.sort(), "")) {
            case "asc" -> Sort.by("price");
            case "desc" -> Sort.by("price").descending();
            default -> Sort.unsorted();
        };
        return products.findAll((root, query, cb) -> {
            List<Predicate> filters = new ArrayList<>();
            if (f.category() != null && !f.category().isBlank()) filters.add(cb.equal(root.get("category"), f.category()));
            if (f.keyword() != null && !f.keyword().isBlank()) {
                String term = f.keyword().strip().toLowerCase(Locale.ROOT).replace("!", "!!").replace("%", "!%").replace("_", "!_");
                filters.add(cb.like(cb.lower(root.get("name")), "%" + term + "%", '!'));
            }
            if (f.minPrice() != null) filters.add(cb.ge(root.get("price"), f.minPrice()));
            if (f.maxPrice() != null) filters.add(cb.le(root.get("price"), f.maxPrice()));
            return cb.and(filters.toArray(Predicate[]::new));
        }, PageRequest.of(Math.max(0, page), 12, sort.and(Sort.by("id"))));
    }
}
