package com.example.Sale_system.config;

import com.example.Sale_system.model.Product;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import javax.sql.DataSource;
import java.math.BigDecimal;

@Component
@Profile("demo")
@RequiredArgsConstructor
public class DemoData implements CommandLineRunner {
    private final DataSource db;
    private final UserService accounts;
    private final UserRepository users;
    private final ProductRepository products;

    @Override @Transactional
    public void run(String... args) throws Exception {
        try (var connection = db.getConnection()) {
            if (!connection.getMetaData().getURL().startsWith("jdbc:h2:mem:"))
                throw new IllegalStateException("Demo requires an in-memory database");
        }
        accounts.register("buyer", "local-demo", "Алексей", "buyer@example.invalid", "000");
        var admin = accounts.register("admin", "local-demo", "Администратор", "admin@example.invalid", "001");
        admin.setRole("ROLE_ADMIN");
        users.save(admin);
        product("Apple iPhone 15", "128 ГБ · Чёрный", "phones", 64990, "phone.jpeg");
        product("AirPods Pro 2", "USB-C · Белый", "headphones", 21990, "buds.jpg");
        product("ASUS ROG Zephyrus G16", "16 ГБ / 512 ГБ · RTX 4060", "laptops", 139990, "rog.jpg");
        product("Galaxy Tab S9 FE", "10,9″ · 128 ГБ · Wi-Fi", "tablets", 37990, "tab.avif");
        product("iPhone 15 Pro", "256 ГБ · Титан", "phones", 97990, "pro.jpg");
        product("Lenovo Legion", "16 ГБ / 1 ТБ · Серый", "laptops", 112990, "legion.jpg");
        product("Galaxy S25 Ultra", "256 ГБ · Серебристый", "phones", 104990, "galaxy.webp");
        product("iPhone 13 Pro", "128 ГБ · Голубой", "phones", 52990, "blue.jpg");
        product("AeroBook 14", "16 ГБ / 512 ГБ · Синий", "laptops", 74990, "item-01.webp");
        product("Luma Air 13", "16 ГБ / 1 ТБ · Серебро", "laptops", 89990, "item-02.webp");
        product("Vista Pad 11", "11″ · 128 ГБ · Лаванда", "tablets", 29990, "item-03.webp");
        product("Vista Pad Plus", "12,4″ · 256 ГБ · Золото", "tablets", 45990, "item-04.webp");
        product("Vista Mini", "8,3″ · 64 ГБ · Графит", "tablets", 19990, "item-05.webp");
        product("Wave Studio", "Шумоподавление · 40 ч", "headphones", 17990, "item-06.webp");
        product("Wave Lite", "Bluetooth · 30 ч · Кремовый", "headphones", 8990, "item-07.webp");
        product("Pulse Buds", "Внутриканальные · До 24 ч с кейсом", "headphones", 5490, "item-08.webp");
        product("Orbit Classic", "AMOLED · 44 мм · Чёрный", "watches", 14990, "item-09.webp");
        product("Orbit Fit", "GPS · 40 мм · Розовый", "watches", 8490, "item-10.webp");
        product("Trail Sport", "GPS · 46 мм · Оранжевый", "watches", 18990, "item-11.webp");
        product("Echo Tube", "30 Вт · Bluetooth · Синий", "speakers", 7490, "item-12.webp");
        product("Beat Mini", "10 Вт · До 8 ч · Красный", "speakers", 3290, "item-13.webp");
        product("Home Sphere", "25 Вт · Wi-Fi · Белый", "speakers", 10990, "item-14.webp");
        product("Nova Play 27", "27″ · QHD · 180 Гц", "monitors", 28990, "item-15.webp");
        product("Nova Studio 27", "27″ · 4K IPS · USB-C", "monitors", 42990, "item-16.webp");
        product("Horizon Ultra 34", "34″ · 3440 × 1440 · 165 Гц", "monitors", 49990, "item-17.webp");
        product("Геймпад Axis S", "Bluetooth · Белый", "gaming", 4990, "item-18.webp");
        product("Геймпад Axis Pro", "USB-C · Вибрация · Чёрный", "gaming", 6490, "item-19.webp");
        product("Консоль Play Go", "7″ · 128 ГБ · Wi-Fi", "gaming", 32990, "item-20.webp");
        product("Focus M6", "Беззеркальная · 24 Мп · 4K", "cameras", 79990, "item-21.webp");
        product("Focus Retro", "Компактная · 20 Мп · Серебро", "cameras", 42990, "item-22.webp");
        product("Экшн-камера Trek 4K", "4K 60 кадр/с · Стабилизация", "cameras", 16990, "item-23.webp");
        product("Keycraft Mini", "Механическая · 75% · USB-C", "keyboards", 6990, "item-24.webp");
        product("Keycraft RGB", "Полноразмерная · Подсветка RGB", "keyboards", 9490, "item-25.webp");
        product("Slate Slim", "Беспроводная · Серебро", "keyboards", 3990, "item-26.webp");
        product("Contour Pro", "Эргономичная · 4000 DPI", "mice", 5990, "item-27.webp");
        product("Pebble Air", "Bluetooth · Белый", "mice", 1990, "item-28.webp");
        product("Sprint Violet", "Игровая · 12 000 DPI", "mice", 4490, "item-29.webp");
        product("Зарядное устройство Volt", "USB-C · 30 Вт · Белый", "accessories", 1690, "item-30.webp");
        product("Внешний аккумулятор Power", "10 000 мА·ч · 20 Вт", "accessories", 2990, "item-31.webp");
        product("USB-хаб Link", "USB-C · HDMI · Серебро", "accessories", 3490, "item-32.webp");
    }

    private void product(String name, String description, String category, int price, String image) {
        Product p = new Product();
        p.setName(name);
        p.setDescription(description);
        p.setCategory(category);
        p.setPrice(BigDecimal.valueOf(price));
        p.setImageUrl("/assets/demo/" + image);
        products.save(p);
    }
}
