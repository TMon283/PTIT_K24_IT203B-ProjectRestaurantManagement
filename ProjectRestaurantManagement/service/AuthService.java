package ProjectRestaurantManagement.service;

import ProjectRestaurantManagement.config.PasswordHasher;
import ProjectRestaurantManagement.dao.UserDAO;
import ProjectRestaurantManagement.entity.User;
import ProjectRestaurantManagement.model.UserRole;

import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AuthService {

    private final UserDAO userDAO = new UserDAO();

    public Optional<User> registerCustomer(String name, String phone, String email, String password) {
        try {
            List<String> errors = new ArrayList<>();
            
            if (name == null || name.trim().isEmpty()) {
                errors.add("Tên không được để trống");
            }
            
            if (phone == null || phone.trim().isEmpty()) {
                errors.add("SĐT không được để trống");
            } else if (!phone.trim().matches("^0\\d{9,10}$")) {
                errors.add("SĐT phải bắt đầu bằng 0 và có 10-11 số");
            } else if (userDAO.existsByPhone(phone.trim())) {
                errors.add("Số điện thoại đã tồn tại");
            }
            
            if (email == null || email.trim().isEmpty()) {
                errors.add("Email không được để trống");
            } else if (!email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                errors.add("Email không đúng định dạng");
            } else if (userDAO.existsByEmail(email.trim())) {
                errors.add("Email đã tồn tại");
            }
            
            if (password == null || password.isEmpty()) {
                errors.add("Mật khẩu không được để trống");
            } else if (password.length() < 6) {
                errors.add("Mật khẩu phải có ít nhất 6 ký tự");
            }
            
            if (!errors.isEmpty()) {
                System.err.println("Lỗi đăng ký: " + String.join(", ", errors));
                return Optional.empty();
            }
            
            User u = new User();
            u.setUserName(name.trim());
            u.setPhone(phone.trim());
            u.setEmail(email.trim());
            u.setPasswordHash(PasswordHasher.hash(password)); 
            u.setUserRole(UserRole.CUSTOMER);
            u.setBanned(false);
            int id = userDAO.insert(u);
            u.setUserId(id);
            return Optional.of(u);
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }

    public Optional<User> login(String email, String password) {
        try {
            if (email == null || email.trim().isEmpty()) {
                System.err.println("Email không được để trống");
                return Optional.empty();
            } else if (!email.trim().matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                System.err.println("Email không đúng định dạng");
                return Optional.empty();
            }
            
            if (password == null || password.isEmpty()) {
                System.err.println("Mật khẩu không được để trống");
                return Optional.empty();
            }
            
            Optional<User> opt = userDAO.findByEmail(email.trim());
            if (opt.isEmpty()) {
                System.err.println("Email không tồn tại");
                return Optional.empty();
            }
            
            User u = opt.get();
            if (u.isBanned()) {
                System.out.println("Tài khoản đã bị khóa, vui lòng liên hệ quản lý.");
                return Optional.empty();
            }
            
            if (!PasswordHasher.matches(password, u.getPasswordHash())) {
                System.err.println("Mật khẩu không chính xác");
                return Optional.empty();
            }
            
            return Optional.of(u);
        } catch (SQLException e) {
            e.printStackTrace();
            return Optional.empty();
        }
    }
}
