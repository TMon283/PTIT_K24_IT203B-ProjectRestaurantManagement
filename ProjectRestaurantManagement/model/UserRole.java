package ProjectRestaurantManagement.model;

public enum UserRole {
    CUSTOMER(1),
    CHEF(2),
    MANAGER(3);

    private final int code;

    UserRole(int code) {
        this.code = code;
    }

    public int getCode() {
        return code;
    }

    public static UserRole fromCode(int code) {
        for (UserRole r : values()) {
            if (r.code == code) return r;
        }
        throw new IllegalArgumentException("Invalid user_role: " + code);
    }
}

