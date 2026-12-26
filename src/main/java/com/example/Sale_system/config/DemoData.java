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
