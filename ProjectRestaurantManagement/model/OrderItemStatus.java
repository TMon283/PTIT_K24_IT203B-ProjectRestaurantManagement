package ProjectRestaurantManagement.model;

public enum OrderItemStatus {
    PENDING,
    COOKING,
    READY,
    SERVED;

    public boolean canTransitionTo(OrderItemStatus next) {
        if (next == null) return false;
        return switch (this) {
            case PENDING -> next == COOKING;
            case COOKING -> next == READY;
            case READY -> false;
            case SERVED -> false;
        };
    }
}

