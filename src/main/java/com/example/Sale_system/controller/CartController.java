package com.example.Sale_system.controller;

import com.example.Sale_system.service.CartService;
import com.example.Sale_system.model.CartItem;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/dashboard")
public class CartController {

    @Autowired
    private CartService cartService;

    @GetMapping("/cart")
    public String showCart(Model model, HttpSession session) {

        try {
            Long userId = (Long) session.getAttribute("userId");

            if (userId != null) {
                model.addAttribute("cartItems", cartService.getCartItems(userId));
                model.addAttribute("totalPrice", cartService.getTotalPrice(userId));
                model.addAttribute("myUserID",userId);
            } else {
                Object cartData = session.getAttribute("cart");
                List<CartItem> cartItems = (cartData instanceof List) ? (List<CartItem>) cartData : List.of();

                double totalPrice = cartItems.stream()
                        .mapToDouble(CartItem::getTotalPrice)
                        .sum();

                model.addAttribute("cartItems", cartItems);
                model.addAttribute("totalPrice", totalPrice);
            }

            return "dashboard/cart";
        } catch (Exception e) {
            System.err.println("❌ Lỗi khi tải giỏ hàng: " + e.getMessage());
            return "error"; // 📌 Nếu có lỗi, điều hướng đến trang lỗi chung
        }
    }


    @PostMapping("/cart/add/{productId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> addToCart(@PathVariable Long productId,
                                                         HttpSession session) {
        try {
            Long userId = (Long) session.getAttribute("userId");
            cartService.addProductToCart(userId, productId, session);

            // Lấy số lượng mục trong giỏ hàng
            int cartCount = (userId != null)
                    ? cartService.getCartItems(userId).size()
                    : ((List<?>) session.getAttribute("cart")).size();

            return ResponseEntity.ok(Map.of(
                    "success", true,
                    "message", "Thêm sản phẩm thành công!",
                    "cartCount", cartCount
            ));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "success", false,
                    "message", e.getMessage()
            ));
        }
    }

    @GetMapping("/cart/count")
    @ResponseBody
    public ResponseEntity<Map<String, Integer>> getCartCount(HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        int count = 0;

        if (userId != null) {
            count = cartService.getCartItems(userId).size();
        } else {
            Object cartData = session.getAttribute("cart");
            count = (cartData instanceof List) ? ((List<?>) cartData).size() : 0;
        }

        return ResponseEntity.ok(Map.of("count", count));
    }

    @PostMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId,
                                 HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        if (productId == null) {
            return "error";  // Hoặc xử lý trường hợp lỗi
        }

        Long userId = (Long) session.getAttribute("userId");

        if (userId != null) {
            cartService.removeFromCart(userId, productId);
        } else {
            // Xử lý xóa từ session
            Object cartData = session.getAttribute("cart");
            if (cartData instanceof List) {
                List<CartItem> cartItems = (List<CartItem>) cartData;
                cartItems.removeIf(item -> item.getProduct().getId().equals(productId));
                session.setAttribute("cart", cartItems);
            }
        }

        redirectAttributes.addFlashAttribute("success", "Đã xóa sản phẩm khỏi giỏ hàng");
        return "redirect:/dashboard/cart";
    }



    @PostMapping("/cart/update/{productId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> updateQuantity(@PathVariable Long productId,
                                                              @RequestParam String action,
                                                              HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");

        // Kiểm tra session và trả về lỗi nếu người dùng chưa đăng nhập
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false, "message", "Người dùng chưa đăng nhập"));
        }

        // Kiểm tra xem action có hợp lệ không
        if (!action.equals("increase") && !action.equals("decrease")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Hành động không hợp lệ"));
        }

        try {
            // Cập nhật số lượng sản phẩm trong giỏ
            int newQuantity = cartService.updateCartItemQuantity(userId, productId, action);
            return ResponseEntity.ok(Map.of("success", true, "newQuantity", newQuantity));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "Lỗi khi cập nhật số lượng sản phẩm"));
        }
    }

}