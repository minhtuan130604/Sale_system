package com.example.Sale_system.controller;

import com.example.Sale_system.model.CatalogCategories;
import com.example.Sale_system.model.Product;
import com.example.Sale_system.repository.ProductRepository;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
@lombok.RequiredArgsConstructor
public class StoreView {
    private final ProductRepository products;

    public Map<String, Product> categoryTiles() {
        var selection = new LinkedHashMap<String, Product>();
        var covers = new HashMap<String, Product>();
        products.categoryCovers().forEach(p -> covers.put(p.getCategory(), p));
        CatalogCategories.LABELS.keySet().forEach(key -> {
            if (covers.containsKey(key)) selection.put(key, covers.get(key));
        });
        return selection;
    }

    @ModelAttribute("categories")
    Map<String,String> categories() {
        return CatalogCategories.LABELS;
    }

    public String rubles(BigDecimal price) {
        if (price == null) return "—";
        var symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("ru-RU"));
        var pattern = price.stripTrailingZeros().scale() > 0 ? "#,##0.00" : "#,##0";
        return new DecimalFormat(pattern, symbols).format(price) + " ₽";
    }
}
