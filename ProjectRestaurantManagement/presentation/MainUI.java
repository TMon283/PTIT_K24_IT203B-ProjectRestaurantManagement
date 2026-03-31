package ProjectRestaurantManagement.presentation;

import ProjectRestaurantManagement.entity.User;
import java.util.Optional;
import java.util.Scanner;

public class MainUI {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        AuthUI authUI = new AuthUI(scanner);

        Optional<User> optUser = authUI.showAuthMenu();
        if (optUser.isEmpty()) {
            System.out.println("Tạm biệt.");
            return;
        }

        User user = optUser.get();
        switch (user.getUserRole()) {
            case MANAGER -> new ManagerUI(scanner).showMenu();
            case CHEF -> new ChefUI(scanner).showMenu();
            case CUSTOMER -> new CustomerUI(scanner, user).showMenu();
            default -> System.out.println("Role không hợp lệ.");
        }

        scanner.close();
    }
}
