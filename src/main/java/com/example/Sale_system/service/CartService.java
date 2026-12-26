package com.example.Sale_system.service;

import com.example.Sale_system.model.Cart;
import com.example.Sale_system.model.CartItem;
import com.example.Sale_system.model.Product;
import com.example.Sale_system.model.User;
import com.example.Sale_system.repository.CartItemRepository;
import com.example.Sale_system.repository.CartRepository;
import com.example.Sale_system.repository.ProductRepository;
import com.example.Sale_system.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;


import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartRepository cartRepository;

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private UserRepository userRepository;

    // Thêm sản phẩm vào giỏ hàng
    @Transactional
    public void addProductToCart(Long userId, Long productId, HttpSession session) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("❌ Продукт не существует"));

        if (userId == null) {
            Object cartData = session.getAttribute("cart");
            List<CartItem> cartItems = (cartData instanceof List) ? (List<CartItem>) cartData : new ArrayList<>();

            CartItem existingItem = cartItems.stream()
                    .filter(item -> item.getProduct().getId().equals(productId))
                    .findFirst()
                    .orElse(null);

            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + 1);
            } else {
                existingItem = new CartItem(null, product, 1);
                cartItems.add(existingItem);
            }

            session.setAttribute("cart", cartItems);
        } else {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
            Cart cart = cartRepository.findByUser(user).orElse(null);

            if (cart == null) {
                cart = new Cart(user);
                cartRepository.save(cart);
                System.out.println("✅ Новая корзина создана для userId: " + userId);
            }

            CartItem existingItem = cartItemRepository.findByCartId(cart.getId()).stream()
                    .filter(item -> item.getProduct().getId().equals(productId))
                    .findFirst()
                    .orElse(null);

            if (existingItem != null) {
                existingItem.setQuantity(existingItem.getQuantity() + 1);
                System.out.println("🔄 Обновить количество продукта: " + existingItem.getQuantity());
            } else {
                existingItem = new CartItem(cart, product, 1);
                cartItemRepository.save(existingItem);
                System.out.println("✅ Новый товар добавлен в корзину!");
            }

            cartItemRepository.save(existingItem);
            System.out.println("📦 Проверьте корзину еще раз после добавления товаров.: "
                    + cartItemRepository.findByCartId(cart.getId()).size() + " продукт");
        }
    }





    // Lấy tất cả sản phẩm trong giỏ hàng của người dùng
    public List<CartItem> getCartItems(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));

        if (cart == null) return List.of();

        List<CartItem> items = cartItemRepository.findByCartId(cart.getId());

        items.forEach(item -> System.out.println("📦 DB Cart - Product ID: " + item.getProduct().getId() + " - Quantity: " + item.getQuantity()));

        return items;
    }

    public int updateCartItemQuantity(Long userId, Long productId, String action) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));

        if (cart == null) return 1;

        CartItem item = cartItemRepository.findByCartId(cart.getId()).stream()
                .filter(i -> i.getProduct().getId().equals(productId))
                .findFirst()
                .orElse(null);

        if (item == null) return 1;

        if ("increase".equals(action)) {
            item.setQuantity(item.getQuantity() + 1);
        } else if ("decrease".equals(action) && item.getQuantity() > 1) {
            item.setQuantity(item.getQuantity() - 1);
        }

        cartItemRepository.save(item);
        return item.getQuantity();
    }


    // Xóa sản phẩm khỏi giỏ hàng
    public void removeFromCart(Long userId, Long productId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));

        if (cart != null) {
            cartItemRepository.deleteByCartId(cart.getId());
        }
    }


    public void initializeCartIfNotExists(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));

        if (cart == null) {
            cart = new Cart(user);
            cartRepository.save(cart);
            System.out.println("✅ Новая корзина создана для userId: " + userId);
        } else {
            System.out.println("🛠 Корзина покупок уже существует для userId: " + userId);
        }
    }



    // Tính tổng tiền
    public double getTotalPrice(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));

        if (cart == null) {
            return 0.0;
        }
        return cartItemRepository.findByCartId(cart.getId())
                .stream()
                .mapToDouble(CartItem::getTotalPrice)
                .sum();
    }

    // Xóa toàn bộ giỏ hàng của người dùng
    public void clearCart(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
        Cart cart = cartRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));
        if (cart != null) {
            cartItemRepository.deleteByCartId(cart.getId());
        }
    }
}
