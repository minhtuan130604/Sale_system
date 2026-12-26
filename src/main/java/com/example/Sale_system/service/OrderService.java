package com.example.Sale_system.service;

import com.example.Sale_system.model.*;
import com.example.Sale_system.repository.OrderItemRepository;
import com.example.Sale_system.repository.OrderRepository;
import com.example.Sale_system.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;


@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private UserRepository userRepository;




    @Autowired
    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    // Lấy tất cả đơn hàng
    public List<Order> getAllOrders() {
        return orderRepository.findAllWithUser();
    }



    // Phương thức cập nhật đơn hàng
    public Order updateOrder(Long id, Order updatedOrder) {
        return orderRepository.findById(id).map(order -> {
            order.setStatus(updatedOrder.getStatus());
            order.setDeliveryDate(updatedOrder.getDeliveryDate());
            order.setCompleted(updatedOrder.isCompleted());
            return orderRepository.save(order);
        }).orElseThrow(() -> new RuntimeException("Đơn hàng không tồn tại"));
    }


    public Optional<Order> getOrderById(Long id) {
        return orderRepository.findById(id);
    }


    public List<Order> getOrdersByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
        return orderRepository.findByUser(user);
    }

    // Tạo đơn hàng mới với phương thức thanh toán
    public Order createOrder(Order order, String paymentMethod) {
        if (order == null || paymentMethod == null || paymentMethod.isEmpty()) {
            throw new IllegalArgumentException("Thông tin đơn hàng hoặc phương thức thanh toán không hợp lệ!");
        }

        order.setStatus("Chờ xác nhận");
        order.setOrderDate(java.time.LocalDateTime.now());
        order.setPaymentMethod(paymentMethod);

        return orderRepository.save(order);
    }

    // Xóa đơn hàng
    public void deleteOrder(Long id) {
        if (!orderRepository.existsById(id)) {
            throw new RuntimeException("Đơn hàng không tồn tại!");
        }
        orderRepository.deleteById(id);
    }

    // Cập nhật trạng thái đơn hàng
    public void updateOrderStatus(Long id, String newStatus) {
        Optional<Order> optionalOrder = orderRepository.findById(id);
        if (optionalOrder.isPresent()) {
            Order order = optionalOrder.get();
            order.setStatus(newStatus);

            switch (newStatus) {
                case "Đã nhận":
                    order.setDeliveryDate(java.time.LocalDateTime.now());
                    order.setCompleted(true);
                    break;
                case "Đang giao":
                    order.setDeliveryDate(java.time.LocalDateTime.now().plusDays(3));
                    break;
                default:
                    break;
            }

            orderRepository.save(order);
        } else {
            throw new RuntimeException("Đơn hàng không tồn tại!");
        }
    }


    // Lấy lịch sử đơn hàng đã mua
    public List<Order> getOrderHistory(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy user!"));
        return orderRepository.findByUser(user).stream()
                .filter(Order::isCompleted)
                .collect(Collectors.toList());
    }


    public long countAllOrders() {
        return orderRepository.count();
    }

    public long countTotalProductsSold() {
        return orderRepository.findAll().stream()
                .flatMap(order -> order.getOrderItems().stream())
                .mapToLong(OrderItem::getQuantity)
                .sum();
    }

    public List<ProductSalesDTO> getTopSellingProducts() {
        return orderRepository.findAll().stream()
                .flatMap(order -> order.getOrderItems().stream())
                .collect(Collectors.groupingBy(OrderItem::getProductName, Collectors.summingInt(OrderItem::getQuantity)))
                .entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(entry -> new ProductSalesDTO(entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }


    // 📌 Thống kê doanh thu theo tháng
    public double calculateMonthlyRevenue() {
        return orderRepository.calculateRevenueForCurrentMonth();
    }


    public List<RevenueDTO> getMonthlyRevenue() {
        List<Object[]> results = orderRepository.findMonthlyRevenue();
        List<RevenueDTO> revenues = new ArrayList<>();
        for (Object[] result : results) {
            Integer year = (Integer) result[0];
            Integer month = (Integer) result[1];
            Double revenue = (Double) result[2];
            String label = year + "-" + String.format("%02d", month);
            revenues.add(new RevenueDTO(label, revenue));
        }
        return revenues;
    }

    public List<RevenueDTO> getWeeklyRevenue() {
        List<Object[]> results = orderRepository.findWeeklyRevenue();
        List<RevenueDTO> revenues = new ArrayList<>();
        for (Object[] result : results) {
            Integer year = (Integer) result[0];
            Integer week = (Integer) result[1];
            Double revenue = (Double) result[2];
            String label = year + "-W" + String.format("%02d", week);
            revenues.add(new RevenueDTO(label, revenue));
        }
        return revenues;
    }

}


