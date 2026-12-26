package com.example.Sale_system.model;

import java.util.*;

public final class CatalogCategories {
    private CatalogCategories() {}
    public static final Map<String,String> LABELS;
    public static final Map<String,String> VI = Map.ofEntries(
            Map.entry("phones","điện thoại"), Map.entry("laptops","laptop"),
            Map.entry("tablets","máy tính bảng"), Map.entry("headphones","tai nghe"),
            Map.entry("watches","đồng hồ thông minh"), Map.entry("speakers","loa"),
            Map.entry("monitors","màn hình"), Map.entry("gaming","gaming"),
            Map.entry("cameras","máy ảnh"), Map.entry("keyboards","bàn phím"),
            Map.entry("mice","chuột"), Map.entry("accessories","phụ kiện"));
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
