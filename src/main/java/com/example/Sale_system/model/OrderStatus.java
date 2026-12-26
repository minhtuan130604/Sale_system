package com.example.Sale_system.model;

public enum OrderStatus {
    Pending("Ожидает подтверждения"), Processing("В обработке"), Shipped("Отправлен"),
    Completed("Завершён"), Cancelled("Отменён");

    public final String label;
    OrderStatus(String label) { this.label = label; }

    public static OrderStatus from(String value) {
        return switch (value) {
            case "Ожидание", "Ожидание подтверждения", "Chờ xác nhận" -> Pending;
            case "В обработке" -> Processing;
            case "Отправлено", "Đang giao" -> Shipped;
            case "Завершено", "Đã nhận" -> Completed;
            case "Отменено", "Đã hủy" -> Cancelled;
            default -> valueOf(value);
        };
    }

    public java.util.List<OrderStatus> next() {
        return switch (this) {
            case Pending -> java.util.List.of(Processing, Cancelled);
            case Processing -> java.util.List.of(Shipped, Cancelled);
            case Shipped -> java.util.List.of(Completed);
            default -> java.util.List.of();
        };
    }
}
