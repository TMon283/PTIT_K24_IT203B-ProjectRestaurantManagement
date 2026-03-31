package ProjectRestaurantManagement.entity;

import ProjectRestaurantManagement.model.OrderStatus;

import java.time.LocalDateTime;

public class Order {
    private int orderId;
    private int tableId;
    private int customerId;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public Order() {
    }

    public Order(int orderId, int tableId, int customerId, OrderStatus status, LocalDateTime createdAt) {
        this.orderId = orderId;
        this.tableId = tableId;
        this.customerId = customerId;
        this.status = status;
        this.createdAt = createdAt;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getTableId() {
        return tableId;
    }

    public void setTableId(int tableId) {
        this.tableId = tableId;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return String.format("%-6d | %-7d | %-10d | %-9s | %-19s",
                orderId,
                tableId,
                customerId,
                status,
                createdAt == null ? "" : createdAt.toString());
    }
}

