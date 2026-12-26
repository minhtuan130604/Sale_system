package com.example.Sale_system.model;

import java.util.*;

public final class CatalogCategories {
    private CatalogCategories() {}
    public static final Map<String,String> LABELS;
    static {
        var labels = new LinkedHashMap<String, String>();
        labels.put("phones", "Смартфоны");
        labels.put("laptops", "Ноутбуки");
        labels.put("tablets", "Планшеты");
        labels.put("headphones", "Наушники");
        labels.put("watches", "Смарт-часы");
        labels.put("speakers", "Колонки");
        labels.put("monitors", "Мониторы");
        labels.put("gaming", "Гейминг");
        labels.put("cameras", "Камеры");
        labels.put("keyboards", "Клавиатуры");
        labels.put("mice", "Мыши");
        labels.put("accessories", "Аксессуары");
        LABELS = Collections.unmodifiableMap(labels);
    }
}
