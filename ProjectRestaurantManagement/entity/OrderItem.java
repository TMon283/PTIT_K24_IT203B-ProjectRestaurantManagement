package ProjectRestaurantManagement.entity;

import ProjectRestaurantManagement.model.OrderItemStatus;

public class OrderItem {
    private int id;
    private int orderId;
    private int itemId;
    private int quantity;
    private OrderItemStatus status;
    public OrderItem() {
    }

    public OrderItem(int id, int orderId, int itemId, int quantity, OrderItemStatus status) {
        this.id = id;
        this.orderId = orderId;
        this.itemId = itemId;
        this.quantity = quantity;
        this.status = status;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getItemId() {
        return itemId;
    }

    public void setItemId(int itemId) {
        this.itemId = itemId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public OrderItemStatus getStatus() {
        return status;
    }

    public void setStatus(OrderItemStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return String.format("%-6d | %-7d | %-7d | %-5d | %-8s",
                id,
                orderId,
                itemId,
                quantity,
                status);
    }
}

