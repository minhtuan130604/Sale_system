package com.example.Sale_system.controller;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.*;
import org.springframework.web.bind.annotation.*;

@ControllerAdvice
public class StoreView {
    @ModelAttribute("categories")
    Map<String,String> categories() {
        var labels = new LinkedHashMap<String, String>();
        labels.put("phones", "Смартфоны");
        labels.put("laptops", "Ноутбуки");
        labels.put("tablets", "Планшеты");
        labels.put("headphones", "Наушники");
        labels.put("accessories", "Аксессуары");
        return labels;
    }

    public String rubles(BigDecimal price) {
        if (price == null) return "—";
        var symbols = DecimalFormatSymbols.getInstance(Locale.forLanguageTag("ru-RU"));
        var pattern = price.stripTrailingZeros().scale() > 0 ? "#,##0.00" : "#,##0";
        return new DecimalFormat(pattern, symbols).format(price) + " ₽";
    }
}
