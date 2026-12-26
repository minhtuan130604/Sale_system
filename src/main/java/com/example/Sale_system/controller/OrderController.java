package com.example.Sale_system.controller;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.*;
import com.example.Sale_system.security.CustomUserDetails;
import com.example.Sale_system.service.CartService;
import com.example.Sale_system.service.OrderService;
import jakarta.servlet.http.HttpSession;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;


import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/dashboard/orders")
public class OrderController {

    @Autowired
    private OrderService orderService;
    @Autowired
    private CartRepository cartRepository;
    @Autowired
    private OrderRepository orderRepository;
    @Autowired
    private CartItemRepository cartItemRepository;
    @Autowired
    private CartService cartService;
    @Autowired
    private UserRepository userRepository;




    @GetMapping
    public String showOrders(Model model, @RequestParam(required = false) String userIdStr) {
        if (userIdStr == null || userIdStr.isEmpty()) {
            model.addAttribute("errorMessage", "Không có userId!");
            model.addAttribute("orders", new ArrayList<>()); // đảm bảo không null
            return "dashboard/orders";
        }

        Long userId;
        try {
            userId = Long.parseLong(userIdStr);
        } catch (NumberFormatException e) {
            model.addAttribute("errorMessage", "UserId không hợp lệ!");
            model.addAttribute("orders", new ArrayList<>()); // đảm bảo không null
            return "dashboard/orders";
        }

        List<Order> orders = orderService.getOrdersByUser(userId);
        if (orders == null) {
            orders = new ArrayList<>();
        }
        model.addAttribute("orders", orders);
        return "dashboard/orders";
    }



    @GetMapping("/{id}")
    public String showOrderDetails(@PathVariable Long id, Model model) {
        Order order = orderService.getOrderById(id).orElseThrow(() -> new RuntimeException("Không tìm thấy đơn hàng!"));
        model.addAttribute("order", order);
        return "dashboard/order-details";
    }

    @PostMapping("/checkout")
    @Transactional
    @ResponseBody
    public ResponseEntity<Map<String, Object>> checkout(@RequestParam Long userId) {
        try {
            System.out.println("🔍 Xác nhận thanh toán cho userId: " + userId);

            // Lấy user và giỏ hàng từ DB
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy User!"));
            Cart cart = cartRepository.findByUser(user)
                    .orElseThrow(() -> new RuntimeException("❌ Không tìm thấy giỏ hàng!"));

            List<CartItem> cartItems = cartItemRepository.findByCartId(cart.getId());

            if (cartItems.isEmpty()) {
                System.out.println("❌ Giỏ hàng trống!");
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body(Map.of("success", false, "message", "❌ Giỏ hàng không có sản phẩm!"));
            }

            // Tính tổng tiền
            double totalPrice = cartItems.stream()
                    .mapToDouble(item -> item.getProduct().getPrice() * item.getQuantity())
                    .sum();

            Order order = new Order();
            order.setUser(user);
            order.setStatus("Ожидание подтверждения");
            order.setTotalPrice(totalPrice);
            order.setOrderDate(LocalDateTime.now());

            // Tạo list OrderItem từ CartItem
            List<OrderItem> orderItems = cartItems.stream().map(cartItem -> {
                OrderItem orderItem = new OrderItem();
                orderItem.setOrder(order);
                orderItem.setProductId(cartItem.getProduct().getId());
                orderItem.setProductName(cartItem.getProduct().getName());
                orderItem.setQuantity(cartItem.getQuantity());
                orderItem.setPrice(cartItem.getProduct().getPrice());
                return orderItem;
            }).toList();


            order.setOrderItems(orderItems);

            orderRepository.save(order);

            // Xóa giỏ hàng và cartItems
            cartItemRepository.deleteByCartId(cart.getId());
            cartRepository.delete(cart);

            System.out.println("✅ Đơn hàng đã lưu & giỏ hàng đã xóa!");

            return ResponseEntity.ok(Map.of("success", true, "message", "🎉 Заказ подтвержден!"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("success", false, "message", "❌ Lỗi khi thanh toán: " + e.getMessage()));
        }
    }

    @GetMapping("/dashboard/orders")
    public String viewOrderHistory(Model model, HttpSession session) {
        Long userId = (Long) session.getAttribute("userId");
        System.out.println("🧠 Session userId: " + userId);

        if (userId == null) {
            System.out.println("🚫 Không có userId trong session, redirect login");
            return "redirect:/login";
        }

        List<Order> orders = orderService.getOrdersByUser(userId);

        for (Order o : orders) {
            System.out.println("📦 Order ID: " + o.getId());
            if (o.getUser() == null) {
                System.out.println("⚠️ User is NULL for order ID: " + o.getId());
            } else {
                System.out.println("✅ User: " + o.getUser().getName());
            }
            System.out.println("🛒 Tổng sản phẩm: " + o.getOrderItems().size());
            for (OrderItem item : o.getOrderItems()) {
                System.out.println("🔹 " + item.getProductName() + " (×" + item.getQuantity() + ")");
            }
        }

        System.out.println("🔍 Tổng số đơn hàng hiển thị: " + orders.size());

        model.addAttribute("orders", orders); // ✅ Sửa tại đây
        return "dashboard/orders";
    }





    public Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()
                && authentication.getPrincipal() instanceof CustomUserDetails) {
            return ((CustomUserDetails) authentication.getPrincipal()).getId();
        }
        return null;
    }

    @GetMapping("/revenue")
    public String viewRevenue(Model model) {
        List<RevenueDTO> monthlyRevenue = orderService.getMonthlyRevenue();
        List<RevenueDTO> weeklyRevenue = orderService.getWeeklyRevenue();

        List<String> monthlyLabels = monthlyRevenue.stream()
                .map(RevenueDTO::getLabel)
                .collect(Collectors.toList());
        List<Double> monthlyData = monthlyRevenue.stream()
                .map(RevenueDTO::getRevenue)
                .collect(Collectors.toList());

        List<String> weeklyLabels = weeklyRevenue.stream()
                .map(RevenueDTO::getLabel)
                .collect(Collectors.toList());
        List<Double> weeklyData = weeklyRevenue.stream()
                .map(RevenueDTO::getRevenue)
                .collect(Collectors.toList());

        model.addAttribute("monthlyLabels", monthlyLabels);
        model.addAttribute("monthlyData", monthlyData);
        model.addAttribute("weeklyLabels", weeklyLabels);
        model.addAttribute("weeklyData", weeklyData);

        return "revenue-report";
    }


}

