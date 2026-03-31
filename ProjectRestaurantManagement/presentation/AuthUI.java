package ProjectRestaurantManagement.presentation;

import ProjectRestaurantManagement.entity.User;
import ProjectRestaurantManagement.service.AuthService;

import java.util.Optional;
import java.util.Scanner;

public class AuthUI {
    private final AuthService authService = new AuthService();
    private final Scanner scanner;

    public AuthUI(Scanner scanner) {
        this.scanner = scanner;
    }

    public Optional<User> showAuthMenu() {
        while (true) {
            System.out.println("==============================");
            System.out.println("1. Đăng ký (Customer)");
            System.out.println("2. Đăng nhập");
            System.out.println("0. Thoát");
            System.out.print("Chọn: ");
            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> handleRegister();
                case "2" -> {
                    Optional<User> loggedIn = handleLogin();
                    if (loggedIn.isPresent()) {
                        return loggedIn;
                    }
                }
                case "0" -> {
                    return Optional.empty();
                }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void handleRegister() {
        System.out.println("--- Đăng ký Customer ---");
        
        String name = readValidatedName("Tên: ");
        String phone = readValidatedPhone("SĐT: ");
        String email = readValidatedEmail("Email: ");
        String password = readValidatedPassword("Mật khẩu: ");

        Optional<User> created = authService.registerCustomer(name, phone, email, password);
        if (created.isPresent()) {
            System.out.println("Đăng ký thành công. Bạn có thể đăng nhập.");
        }
    }

    private Optional<User> handleLogin() {
        System.out.println("--- Đăng nhập ---");
        
        String email = readValidatedEmail("Email: ");
        String password = readValidatedPassword("Mật khẩu: ");

        Optional<User> user = authService.login(email, password);
        if (user.isEmpty()) {
            return Optional.empty();
        }

        User u = user.get();
        System.out.println("Đăng nhập thành công. Xin chào, " + u.getUserName());
        return user;
    }

    private String readValidatedName(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                System.err.println("Tên không được để trống");
                System.out.println();
            } else {
                return input;
            }
        }
    }

    private String readValidatedPhone(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                System.err.println("SĐT không được để trống");
                System.out.println();
            } else if (!input.matches("^0\\d{9,10}$")) {
                System.err.println("SĐT phải bắt đầu bằng 0 và có 10-11 số");
                System.out.println();
            } else {
                return input;
            }
        }
    }

    private String readValidatedEmail(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            
            if (input.isEmpty()) {
                System.err.println("Email không được để trống");
                System.out.println();
            } else if (!input.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
                System.err.println("Email không đúng định dạng");
                System.out.println();
            } else {
                return input;
            }
        }
    }

    private String readValidatedPassword(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine();
            
            if (input.isEmpty()) {
                System.err.println("Mật khẩu không được để trống");
                System.out.println();
            } else if (input.length() < 6) {
                System.err.println("Mật khẩu phải có ít nhất 6 ký tự");
                System.out.println();
            } else {
                return input;
            }
        }
    }
}
