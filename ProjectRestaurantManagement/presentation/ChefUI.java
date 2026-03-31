package ProjectRestaurantManagement.presentation;

import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.service.ChefService;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ChefUI {

    private final ChefService chefService = new ChefService();
    private final Scanner scanner;

    public ChefUI(Scanner scanner) {
        this.scanner = scanner;
    }

    public void showMenu() {
        while (true) {
            System.out.println("===== CHEF =====");
            System.out.println("1. Xem hàng chờ đồ ăn (PENDING / COOKING)");
            System.out.println("2. Chuyển trạng thái món (bước kế tiếp)");
            System.out.println("0. Đăng xuất");
            System.out.print("Chọn: ");
            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1" -> viewQueue();
                    case "2" -> advanceItem();
                    case "0" -> {
                        return;
                    }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
    }

    private void viewQueue() throws SQLException {
        List<OrderItem> queue = chefService.getKitchenQueueSorted();
        if (queue.isEmpty()) {
            System.out.println("Không có món nào đang chờ xử lý.");
            return;
        }
        Map<Integer, String> names = chefService.getMenuItemNamesById();
        System.out.println("id | order_id | tên món                | SL | trạng thái");
        System.out.println("-----------------------------------------------------------");
        for (OrderItem oi : queue) {
            String name = names.getOrDefault(oi.getItemId(), "item#" + oi.getItemId());
            if (name.length() > 22) {
                name = name.substring(0, 21) + "…";
            }
            System.out.printf("%2d | %8d | %-22s | %2d | %s%n",
                    oi.getId(), oi.getOrderId(), name, oi.getQuantity(), oi.getStatus());
        }
    }

    private void advanceItem() throws SQLException {
        int id = readPositiveInt("Nhập id món (order_items.id, xem ở mục 1): ");
        boolean ok = chefService.advanceToNextStage(id);
        if (!ok) {
            System.out.println("Không cập nhật được.");
        }
    }

    private int readPositiveInt(String prompt) {
        int number;
        while (true) {
            System.out.println(prompt);
            try {
                String strNumber = scanner.nextLine();
                if (strNumber == null || strNumber.isEmpty()) {
                    System.err.println("Bạn phải nhập dữ liệu");
                    System.out.println();
                } else {
                    number = Integer.parseInt(strNumber.trim());
                    if (number <= 0) {
                        System.err.println("Bạn phải nhập số nguyên dương");
                        System.out.println();
                    } else {
                        break;
                    }
                }
            } catch (Exception e) {
                System.err.println("Bạn phải nhập vào số");
                System.out.println();
            }
        }
        return number;
    }
}
