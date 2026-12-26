package com.example.Sale_system;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.security.CustomerUserDetailsService;
import com.example.Sale_system.service.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.UUID;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=${shop.test.url:jdbc:h2:mem:tests;MODE=PostgreSQL;DB_CLOSE_DELAY=-1}",
        "spring.datasource.username=${shop.test.user:sa}",
        "spring.datasource.password="
})
@AutoConfigureMockMvc
class SaleSystemApplicationTests {
    @Autowired MockMvc mvc;
    @Autowired UserService accounts;
    @Autowired CustomerUserDetailsService details;
    @Autowired ProductRepository products;
    @Autowired FavoriteRepository favorites;
    @Autowired OrderRepository orders;
    @Autowired CartService cart;
    @Autowired OrderService sales;
    @Autowired ProductService catalog;
    @Autowired SupportRequestRepository support;
    private User buyer;
    private Product phone;

    private User customer() {
        String login = UUID.randomUUID().toString();
        return accounts.register(login, "only-test", "Test", login + "@example.invalid", "000");
    }

    private RequestPostProcessor as(User u) { return user(details.loadUserByUsername(u.getUsername())); }

    private Product product(String category, String price) {
        Product p = new Product();
        p.setCategory(category);
        p.setPrice(new BigDecimal(price));
        p.setName("Test " + buyer.getUsername());
        return products.save(p);
    }

    @BeforeEach void setup() {
        buyer = customer();
        phone = product("phones", "0.10");
    }

    @Test void newCartIsEmptyAndCannotCheckout() {
        assertEquals(0, cart.summary(buyer.getId()).count());
        assertThrows(IllegalArgumentException.class, () -> cart.checkout(buyer.getId(), BigDecimal.ZERO, ""));
    }

    @Test void removalTargetsOneProductAndCountMeansUnits() {
        Long id = buyer.getId();
        cart.change(id, phone.getId(), "add");
        Product second = product("tablets", "0.20");
        cart.change(id, second.getId(), "add");
        assertEquals(3, cart.change(id, second.getId(), "increase").count());
        var result = cart.change(id, phone.getId(), "remove");
        assertEquals(2, result.count());
        assertEquals(second.getId(), result.lines().getFirst().getProduct().getId());
    }

    @Test void priceChangeRequiresConfirmationAndSnapshotSurvivesEdits() {
        Long id = buyer.getId();
        cart.change(id, phone.getId(), "add");
        cart.change(id, phone.getId(), "increase");
        cart.change(id, phone.getId(), "increase");
        assertThrows(IllegalArgumentException.class, () -> cart.checkout(id, BigDecimal.ONE, cart.summary(id).getContents()));
        assertEquals(3, cart.summary(id).count());
        var order = cart.checkout(id, new BigDecimal("0.30"), cart.summary(id).getContents());
        phone.setPrice(BigDecimal.TEN);
        products.save(phone);
        var saved = orders.findByIdAndUserId(order.getId(), id).orElseThrow();
        assertEquals(new BigDecimal("0.30"), saved.getOrderItems().getFirst().getTotalPrice());
        assertEquals(0, cart.summary(id).count());
    }

    @Test void simultaneousConfirmationsProduceOneOrder() throws Exception {
        Long id = buyer.getId();
        cart.change(id, phone.getId(), "add");
        var contents = cart.summary(id).getContents();
        var gate = new CyclicBarrier(2);
        Callable<Integer> checkout = () -> {
            gate.await(10, TimeUnit.SECONDS);
            try { cart.checkout(id, phone.getPrice(), contents); return 1; }
            catch (IllegalArgumentException empty) { return 0; }
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(checkout);
            var b = pool.submit(checkout);
            assertEquals(1, a.get(15, TimeUnit.SECONDS) + b.get(15, TimeUnit.SECONDS));
        }
        assertEquals(1, orders.findByUserIdOrderByOrderDateDesc(id).size());
    }

    @Test void identityComesFromPrincipalAndForeignDetailsAreHidden() throws Exception {
        User other = customer();
        cart.change(buyer.getId(), phone.getId(), "add");
        mvc.perform(post("/dashboard/orders/checkout").with(as(buyer)).with(csrf())
                .param("expectedTotal","0.10").param("contents", cart.summary(buyer.getId()).getContents()).param("userId", other.getId().toString()))
                .andExpect(status().is3xxRedirection());
        var order = orders.findByUserIdOrderByOrderDateDesc(buyer.getId()).getFirst();
        mvc.perform(get("/dashboard/orders/" + order.getId()).with(as(other))).andExpect(status().isNotFound());
        mvc.perform(get("/dashboard/orders").param("userIdStr", buyer.getId().toString()).with(as(other)))
                .andExpect(model().attribute("orders", java.util.List.of()));
    }

    @Test void csrfAndAdminBoundary() throws Exception {
        mvc.perform(post("/dashboard/cart/add/" + phone.getId()).with(as(buyer))).andExpect(status().isForbidden());
        mvc.perform(get("/admin/orders").with(as(buyer))).andExpect(status().isForbidden());
        mvc.perform(get("/customers").with(as(buyer))).andExpect(status().isForbidden());
        mvc.perform(post("/dashboard/products").with(as(buyer)).with(csrf())).andExpect(status().isForbidden());
        mvc.perform(get("/admin/product/1/delete").with(user("admin").roles("ADMIN")))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test void savedItemsAndTicketsArePrivate() throws Exception {
        var other = customer();
        mvc.perform(post("/dashboard/favorites/" + phone.getId()).with(as(buyer)).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(favorites.existsByUserIdAndProductId(buyer.getId(), phone.getId()));
        assertFalse(favorites.existsByUserIdAndProductId(other.getId(), phone.getId()));
        mvc.perform(post("/dashboard/support").with(csrf()).with(as(buyer)).param("message","Help")
                .param("username", other.getUsername())).andExpect(status().is3xxRedirection());
        assertEquals(buyer.getUsername(), support.findByOwnerIdOrderByIdDesc(buyer.getId()).getFirst().getUsername());
        assertTrue(support.findByOwnerIdOrderByIdDesc(other.getId()).isEmpty());
    }

    @Test void catalogMatchesCategoryLabelAndLiteralSpecs() {
        var monitor = product("monitors", "155.00");
        monitor.setDescription("IPS 99% sRGB " + buyer.getUsername());
        products.save(monitor);
        var group = new ProductService.Filter("мониторы", null, null, null, "");
        assertTrue(catalog.search(group, 0).getContent().stream().anyMatch(p -> p.getId().equals(monitor.getId())));
        var viGroup = new ProductService.Filter("Màn hình", null, null, null, "");
        assertEquals(catalog.search(group, 0).map(Product::getId), catalog.search(viGroup, 0).map(Product::getId));
        var spec = new ProductService.Filter("99% sRGB " + buyer.getUsername(), null, null, null, "");
        assertEquals(1, catalog.search(spec, 0).getTotalElements());
        assertEquals(1, products.categoryCovers().stream().filter(p -> p.getCategory().equals("monitors")).count());
    }

    @Test void combinedSearchAndSort() {
        product("tablets", "0.15");
        product("phones", "0.30");
        Product target = product("phones", "0.20");
        var f = new ProductService.Filter(buyer.getUsername(), "phones", BigDecimal.ZERO, target.getPrice(), "desc");
        var results = catalog.search(f, 0);
        assertEquals(2, results.getTotalElements());
        assertEquals(target.getId(), results.getContent().getFirst().getId());
    }

    @Test void reportMatchesYearAndCompletedSalesOnly() {
        var period = YearMonth.of(2017, 7);
        for (int year : new int[]{2016, 2017}) {
            Order order = new Order();
            order.setUser(buyer);
            order.setOrderDate(YearMonth.of(year, 7).atDay(1).atStartOfDay());
            order.setTotalPrice(BigDecimal.TEN);
            order.setStatus("Completed");
            orders.save(order);
        }
        Order pending = new Order();
        pending.setOrderDate(period.atDay(2).atStartOfDay());
        pending.setUser(buyer);
        pending.setTotalPrice(BigDecimal.ONE);
        orders.save(pending);
        assertEquals(1, sales.report(period).count());
        assertEquals(new BigDecimal("10.00"), sales.report(period).revenue());
        assertThrows(IllegalArgumentException.class, () -> sales.updateOrderStatus(pending.getId(), OrderStatus.Completed));
        sales.updateOrderStatus(pending.getId(), OrderStatus.Cancelled);
        assertThrows(IllegalArgumentException.class, () -> sales.updateOrderStatus(pending.getId(), OrderStatus.Shipped));
    }

    @Test void publicBrowsingButNoAnonymousChanges() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk());
        mvc.perform(get("/dashboard/products")).andExpect(status().isOk());
        mvc.perform(get("/dashboard/products/" + phone.getId())).andExpect(status().isOk());
        mvc.perform(post("/dashboard/cart/quick/" + phone.getId()).with(csrf()))
                .andExpect(status().is3xxRedirection());
    }

    @Test void swappedItemsAtSamePriceMustBeConfirmedAgain() {
        Long id = buyer.getId();
        String contents = cart.change(id, phone.getId(), "add").getContents();
        cart.change(id, phone.getId(), "remove");
        cart.change(id, product("headphones", "0.10").getId(), "add");
        assertThrows(IllegalArgumentException.class, () -> cart.checkout(id, phone.getPrice(), contents));
        assertEquals(1, cart.summary(id).count());
    }

    @Test void repeatedFavoriteSaveIsIdempotent() throws Exception {
        for (int i = 0; i < 2; i++)
            mvc.perform(post("/dashboard/favorites/save/" + phone.getId()).with(as(buyer))
                .with(csrf()).param("active","true")).andExpect(status().isOk());
        assertEquals(1, favorites.findByUserIdOrderByIdDesc(buyer.getId()).size());
    }
}
