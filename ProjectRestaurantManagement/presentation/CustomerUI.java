package ProjectRestaurantManagement.presentation;

import ProjectRestaurantManagement.entity.MenuItem;
import ProjectRestaurantManagement.entity.Order;
import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.entity.Table;
import ProjectRestaurantManagement.entity.User;
import ProjectRestaurantManagement.service.CustomerService;
import ProjectRestaurantManagement.model.OrderItemStatus;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;

public class CustomerUI {

    private final CustomerService customerService = new CustomerService();
    private final Scanner scanner;
    private final User customer;
    private Order currentOrder;

    public CustomerUI(Scanner scanner, User customer) {
        this.scanner = scanner;
        this.customer = customer;
    }

    public void showMenu() {
        tryRestoreActiveOrder();

        while (true) {
            System.out.println("===== CUSTOMER MENU =====");
            System.out.println("1. Xem thực đơn");
            System.out.println("2. Chọn bàn & tạo order mới");
            System.out.println("3. Thêm món vào order hiện tại");
            System.out.println("4. Xem chi tiết order hiện tại");
            System.out.println("5. Hủy món trong order");
            System.out.println("0. Đăng xuất");
            System.out.print("Chọn: ");
            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1" -> viewMenu();
                    case "2" -> chooseTableAndCreateOrder();
                    case "3" -> addItemToCurrentOrder();
                    case "4" -> viewCurrentOrderItems();
                    case "5" -> cancelOrderItem();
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

    private void tryRestoreActiveOrder() {
        try {
            Optional<Order> active = customerService.getLatestActiveOrder(customer.getUserId());
            if (active.isPresent()) {
                currentOrder = active.get();
                Optional<Table> t = customerService.getTableById(currentOrder.getTableId());
                if (t.isPresent()) {
                    System.out.println("Khôi phục order đang hoạt động: #" + currentOrder.getOrderId()
                            + " - bàn " + t.get().getTableNumber() + " (status=" + t.get().getStatus() + ")");
                } else {
                    System.out.println("Khôi phục order đang hoạt động: #" + currentOrder.getOrderId()
                            + " - tableId=" + currentOrder.getTableId());
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void viewMenu() throws SQLException {
        List<MenuItem> items = customerService.getMenu();
        if (items.isEmpty()) {
            System.out.println("Hiện chưa có món nào trong thực đơn.");
            return;
        }
        System.out.println("ID    | Tên món                |          Giá | Loại       | Tồn kho");
        System.out.println("------------------------------------------------------------------------");
        for (MenuItem item : items) {
            System.out.println(item.toMenuTableRow());
        }
    }

    private void chooseTableAndCreateOrder() throws SQLException {
        Optional<Order> active = customerService.getLatestActiveOrder(customer.getUserId());
        if (active.isPresent()) {
            currentOrder = active.get();
            Optional<Table> t = customerService.getTableById(currentOrder.getTableId());
            if (t.isPresent()) {
                System.out.println("Bạn đã có order chưa thanh toán: #" + currentOrder.getOrderId()
                        + " - bàn " + t.get().getTableNumber() + ". Không tạo order mới.");
            } else {
                System.out.println("Bạn đã có order chưa thanh toán: #" + currentOrder.getOrderId()
                        + ". Không tạo order mới.");
            }
            return;
        }

        List<Table> tables = customerService.getAvailableTables();
        if (tables.isEmpty()) {
            System.out.println("Không còn bàn trống (AVAILABLE).");
            return;
        }
        System.out.println("Các bàn trống:");
        for (Table t : tables) {
            System.out.println(t.getTableId() + " - " + t.getTableNumber() + " - Zone " + t.getZone()
                    + " - capacity=" + t.getCapacity());
        }
        int tableId = readPositiveInt("Nhập ID bàn bạn muốn chọn: ");
        Optional<Order> optOrder = customerService.createOrderForTable(customer, tableId);
        if (optOrder.isEmpty()) {
            System.out.println("Không tạo được order cho bàn này.");
        } else {
            currentOrder = optOrder.get();
            System.out.println("Đã tạo order #" + currentOrder.getOrderId() + " cho bàn " + tableId + ". Bàn đã chuyển sang trạng thái OCCUPIED.");
        }
    }

    private void addItemToCurrentOrder() throws SQLException {
        if (currentOrder == null) {
            System.out.println("Bạn chưa có order nào. Hãy chọn bàn trước.");
            return;
        }
        int itemId = readPositiveInt("Nhập ID món: ");
        int quantity = readPositiveInt("Nhập số lượng: ");
        boolean ok = customerService.addItemToOrder(currentOrder.getOrderId(), itemId, quantity);
        if (!ok) {
            System.out.println("Thêm món thất bại.");
        } else {
            System.out.println("Đã thêm món vào order.");
        }
    }

    private void viewCurrentOrderItems() throws SQLException {
        if (currentOrder == null) {
            System.out.println("Bạn chưa có order nào.");
            return;
        }
        List<OrderItem> items = customerService.getOrderItems(currentOrder.getOrderId());
        if (items.isEmpty()) {
            System.out.println("Order hiện chưa có món nào.");
            return;
        }
        Map<Integer, String> itemNameById = new HashMap<>();
        for (MenuItem mi : customerService.getMenu()) {
            itemNameById.put(mi.getItemId(), mi.getItemName());
        }

        System.out.println("Các món trong order #" + currentOrder.getOrderId() + ":");
        System.out.println("Tên món              | SL   | Trạng thái");
        System.out.println("------------------------------------------");
        for (OrderItem oi : items) {
            String name = itemNameById.getOrDefault(oi.getItemId(), "item#" + oi.getItemId());
            System.out.println(String.format("%-20s | %-4d | %-10s",
                    safe(name, 20),
                    oi.getQuantity(),
                    oi.getStatus()));
        }
    }

    private static String safe(String s, int maxLen) {
        if (s == null) return "";
        if (s.length() <= maxLen) return s;
        return s.substring(0, Math.max(0, maxLen - 1)) + "…";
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

    private void cancelOrderItem() throws SQLException {
        if (currentOrder == null) {
            System.out.println("Bạn chưa có order nào đang hoạt động.");
            return;
        }

        List<OrderItem> items = customerService.getOrderItems(currentOrder.getOrderId());
        if (items.isEmpty()) {
            System.out.println("Order của bạn không có món nào để hủy.");
            return;
        }

        Map<Integer, String> itemNameById = new HashMap<>();
        for (MenuItem mi : customerService.getMenu()) {
            itemNameById.put(mi.getItemId(), mi.getItemName());
        }

        System.out.println("Các món có thể hủy trong order #" + currentOrder.getOrderId() + ":");
        System.out.println("ID | Tên món              | SL   | Trạng thái");
        System.out.println("------------------------------------------");
        boolean hasPendingItems = false;
        for (OrderItem oi : items) {
            String name = itemNameById.getOrDefault(oi.getItemId(), "item#" + oi.getItemId());
            if (oi.getStatus() == OrderItemStatus.PENDING) {
                System.out.println(String.format("%-3d| %-20s | %-4d | %-10s",
                        oi.getId(),
                        safe(name, 20),
                        oi.getQuantity(),
                        oi.getStatus()));
                hasPendingItems = true;
            }
        }
        
        if (!hasPendingItems) {
            System.out.println("Không có món nào ở trạng thái PENDING để hủy.");
            return;
        }

        while (true) {
            try {
                int orderItemId = readPositiveInt("Nhập ID món muốn hủy: ");
                
                boolean success = customerService.cancelOrderItem(orderItemId);
                if (success) {
                    System.out.println("Đã hủy món thành công.");
                    break;
                } else {
                    System.out.println();
                    System.out.println("Vui lòng nhập lại ID món:");
                }
            } catch (Exception e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại ID món:");
            }
        }
    }
}
