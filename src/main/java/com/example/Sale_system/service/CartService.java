package com.example.Sale_system.service;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class CartService {
    private final CartRepository carts;
    private final CartItemRepository items;
    private final ProductRepository products;
    private final UserRepository users;
    private final OrderRepository orders;

    public record Summary(List<CartItem> lines, int count, BigDecimal total) {
        public String getContents() {
            return lines.stream().map(line -> line.getProduct().getId() + ":" + line.getQuantity()
                    + ":" + line.getProduct().getPrice().stripTrailingZeros().toPlainString())
                    .collect(java.util.stream.Collectors.joining(","));
        }
    }

    @Transactional(readOnly = true)
    public Summary summary(Long userId) {
        List<CartItem> lines = items.findByCart_User_IdOrderById(userId);
        return new Summary(lines, lines.stream().mapToInt(CartItem::getQuantity).sum(),
                lines.stream().map(CartItem::getTotalPrice).reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    // One lock per account, including first add when no cart exists yet.
    private User lock(Long userId) {
        return users.lockById(userId).orElseThrow();
    }

    public Summary change(Long userId, Long productId, String action) {
        User user = lock(userId);
        CartItem line = summary(userId).lines().stream()
                .filter(i -> i.getProduct().getId().equals(productId)).findFirst().orElse(null);
        if (line == null) {
            if (!"add".equals(action)) throw new IllegalArgumentException("Товар уже удалён");
            Product product = products.findById(productId).orElseThrow(() -> new IllegalArgumentException("Товар недоступен"));
            if (product.getPrice() == null || product.getPrice().signum() < 0)
                throw new IllegalArgumentException("Цена недоступна");
            Cart cart = carts.findByUser(user).orElseGet(() -> carts.save(new Cart(user)));
            items.save(new CartItem(cart, product, 1));
        } else {
            switch (action) {
                case "add", "increase" -> {
                    if (line.getQuantity() >= 99) throw new IllegalArgumentException("Не более 99 шт.");
                    line.setQuantity(line.getQuantity() + 1);
                }
                case "decrease" -> line.setQuantity(Math.max(1, line.getQuantity() - 1));
                case "remove" -> items.delete(line);
                default -> throw new IllegalArgumentException("Неизвестное действие");
            }
        }
        return summary(userId);
    }

    public Order checkout(Long userId, BigDecimal expectedTotal, String contents) {
        User user = lock(userId);
        Summary cart = summary(userId);
        if (cart.lines().isEmpty()) throw new IllegalArgumentException("Корзина пуста");
        if (!cart.getContents().equals(contents))
            throw new IllegalArgumentException("Состав или цена изменились. Проверьте корзину ещё раз.");
        if (expectedTotal == null || cart.total().compareTo(expectedTotal) != 0)
            throw new IllegalArgumentException("Сумма изменилась. Проверьте корзину ещё раз.");
        Order order = new Order();
        order.setUser(user);
        order.setPaymentMethod("При получении");
        order.setTotalPrice(cart.total());
        for (CartItem line : cart.lines()) {
            Product product = line.getProduct();
            if (line.getQuantity() <= 0 || product.getPrice().signum() < 0)
                throw new IllegalArgumentException("Проверьте состав корзины");
            order.getOrderItems().add(new OrderItem(order, product.getId(), product.getName(),
                    line.getQuantity(), product.getPrice()));
        }
        orders.saveAndFlush(order);
        items.deleteAll(cart.lines());
        return order;
    }
}
