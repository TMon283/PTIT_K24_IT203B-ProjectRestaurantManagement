package ProjectRestaurantManagement.entity;

import ProjectRestaurantManagement.model.UserRole;

public class User {
    private int userId;
    private String userName;
    private String phone;
    private String email;
    private String passwordHash;
    private UserRole userRole;
    private boolean isBanned;

    public User() {
    }

    public User(int userId, String userName, String phone, String email, String passwordHash, UserRole userRole, boolean isBanned) {
        this.userId = userId;
        this.userName = userName;
        this.phone = phone;
        this.email = email;
        this.passwordHash = passwordHash;
        this.userRole = userRole;
        this.isBanned = isBanned;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public UserRole getUserRole() {
        return userRole;
    }

    public void setUserRole(UserRole userRole) {
        this.userRole = userRole;
    }

    public boolean isBanned() {
        return isBanned;
    }

    public void setBanned(boolean banned) {
        isBanned = banned;
    }

    @Override
    public String toString() {
        return String.format("%-5d | %-15s | %-12s | %-22s | %-8s | %-7s",
                userId,
                userName,
                phone,
                email,
                userRole,
                isBanned ? "BANNED" : "ACTIVE");
    }

}

