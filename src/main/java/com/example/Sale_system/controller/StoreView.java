package com.example.Sale_system.controller;

import com.example.Sale_system.model.CatalogCategories;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class StoreView {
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
