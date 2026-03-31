package ProjectRestaurantManagement.presentation;

import ProjectRestaurantManagement.entity.MenuItem;
import ProjectRestaurantManagement.entity.Order;
import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.entity.Table;
import ProjectRestaurantManagement.entity.User;
import ProjectRestaurantManagement.service.ManagerService;
import ProjectRestaurantManagement.model.MenuItemType;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.*;

public class ManagerUI {
    private final ManagerService managerService = new ManagerService();
    private final Scanner scanner;
    private final InputHelper inputHelper;
    private final DisplayHelper displayHelper;

    public ManagerUI(Scanner scanner) {
        this.scanner = scanner;
        this.inputHelper = new InputHelper(scanner);
        this.displayHelper = new DisplayHelper();
    }

    public void showMenu() {
        while (true) {
            displayHelper.showManagerMenu();
            String choice = scanner.nextLine();
            try {
                switch (choice) {
                    case "1" -> menuManagement();
                    case "2" -> tableManagement();
                    case "3" -> unpaidOrdersAndPay();
                    case "4" -> revenueByDate();
                    case "5" -> customerBanManagement();
                    case "6" -> approveItemsByTable();
                    case "0" -> { return; }
                    default -> System.out.println("Lựa chọn không hợp lệ.");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void menuManagement() throws SQLException {
        while (true) {
            displayHelper.showMenuManagement();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> listMenuItems();
                case "2" -> createMenuItem();
                case "3" -> updateMenuItemPrice();
                case "4" -> updateMenuItemDrinkStock();
                case "5" -> deleteMenuItem();
                case "0" -> { return; }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void listMenuItems() throws SQLException {
        List<MenuItem> items = managerService.getAllMenuItems();
        displayHelper.displayMenuItems(items);
    }

    private void createMenuItem() throws SQLException {
        while (true) {
            try {
                String name = inputHelper.readStringNotEmpty("Tên món: ");
                BigDecimal price = inputHelper.readPositiveDecimal("Giá: ");
                int typeChoice = inputHelper.readIntChoice("Loại (1=đồ ăn, 2=đồ uống): ", 1, 2);
                MenuItemType type = typeChoice == 2 ? MenuItemType.DRINK : MenuItemType.DISH;
                
                Integer stock = null;
                if (type == MenuItemType.DRINK) {
                    stock = inputHelper.readNonNegativeInt("Tồn kho: ");
                }
                
                Optional<MenuItem> item = managerService.createMenuItem(name, price, type, stock);
                if (item.isPresent()) {
                    System.out.println("Đã thêm món ID=" + item.get().getItemId());
                    break;
                } else {
                    if (name == null || name.trim().isEmpty()) {
                        System.err.println("Lỗi: Tên món không được để trống");
                    } else if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                        System.err.println("Lỗi: Giá món phải là số dương");
                    } else if (type == MenuItemType.DRINK && (stock == null || stock < 0)) {
                        System.err.println("Lỗi: Tồn kho đồ uống phải >= 0");
                    } else {
                        System.err.println("Lỗi: Tên món đã tồn tại");
                    }
                    System.out.println();
                    System.out.println("Vui lòng nhập lại thông tin món:");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại thông tin món:");
            }
        }
    }

    private void updateMenuItemPrice() throws SQLException {
        while (true) {
            try {
                int id = inputHelper.readPositiveInt("ID món: ");
                BigDecimal price = inputHelper.readPositiveDecimal("Giá mới: ");
                
                boolean success = managerService.updateMenuItemPrice(id, price);
                if (success) {
                    System.out.println("Đã cập nhật giá món thành công.");
                    break;
                } else {
                    if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
                        System.err.println("Lỗi: Giá món phải là số dương");
                    } else {
                        System.err.println("Lỗi: ID món không tồn tại");
                    }
                    System.out.println();
                    System.out.println("Vui lòng nhập lại thông tin cập nhật:");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại thông tin cập nhật:");
            }
        }
    }

    private void updateMenuItemDrinkStock() throws SQLException {
        while (true) {
            try {
                int id = inputHelper.readPositiveInt("ID món (đồ uống): ");
                int stock = inputHelper.readNonNegativeInt("Tồn kho mới: ");
                
                boolean success = managerService.updateMenuItemDrinkStock(id, stock);
                if (success) {
                    System.out.println("Đã cập nhật tồn kho.");
                    break;
                } else {
                    if (stock < 0) {
                        System.err.println("Lỗi: Tồn kho phải >= 0");
                    } else {
                        System.err.println("Lỗi: ID món không tồn tại hoặc món không phải đồ uống");
                    }
                    System.out.println();
                    System.out.println("Vui lòng nhập lại thông tin cập nhật:");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại thông tin cập nhật:");
            }
        }
    }

    private void deleteMenuItem() throws SQLException {
        while (true) {
            try {
                int id = inputHelper.readPositiveInt("ID món để xóa: ");
                
                boolean success = managerService.deleteMenuItem(id);
                if (success) {
                    System.out.println("Đã xóa món thành công.");
                    break;
                } else {
                    System.err.println("Lỗi: ID món không tồn tại");
                    System.out.println();
                    System.out.println("Vui lòng nhập lại ID món:");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại ID món:");
            }
        }
    }

    private void tableManagement() throws SQLException {
        while (true) {
            displayHelper.showTableManagement();
            String choice = scanner.nextLine();
            switch (choice) {
                case "1" -> listTables();
                case "2" -> createTable();
                case "3" -> updateTableCapacity();
                case "0" -> { return; }
                default -> System.out.println("Lựa chọn không hợp lệ.");
            }
        }
    }

    private void listTables() throws SQLException {
        List<Table> tables = managerService.getAllTables();
        displayHelper.displayTables(tables);
    }

    private void createTable() throws SQLException {
        while (true) {
            try {
                String tableNumber = inputHelper.readStringNotEmpty("Mã bàn (ví dụ A1): ");
                String zone = inputHelper.readStringNotEmpty("Zone (A/B/C): ");
                int capacity = inputHelper.readPositiveInt("Sức chứa: ");
                
                Optional<Table> t = managerService.createTable(tableNumber, zone, capacity);
                if (t.isPresent()) {
                    System.out.println("Đã thêm bàn ID=" + t.get().getTableId() + ".");
                    break;
                } else {
                    if (tableNumber == null || tableNumber.trim().isEmpty()) {
                        System.err.println("Lỗi: Mã bàn không được để trống");
                    } else if (zone == null || zone.trim().isEmpty()) {
                        System.err.println("Lỗi: Zone không được để trống");
                    } else if (capacity <= 0) {
                        System.err.println("Lỗi: Sức chứa phải > 0");
                    } else {
                        System.err.println("Lỗi: Đã có bàn trùng mã và zone");
                    }
                    System.out.println();
                    System.out.println("Vui lòng nhập lại thông tin bàn:");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại thông tin bàn:");
            }
        }
    }

    private void updateTableCapacity() throws SQLException {
        while (true) {
            try {
                int id = inputHelper.readExistingTableId("ID bàn: ", managerService);
                int capacity = inputHelper.readPositiveInt("Sức chứa mới: ");
                
                boolean success = managerService.updateTableCapacity(id, capacity);
                if (success) {
                    System.out.println("Cập nhật sức chứa thành công.");
                    break;
                } else {
                    if (capacity <= 0) {
                        System.err.println("Lỗi: Sức chứa phải là số dương");
                    } else {
                        System.err.println("Lỗi: ID bàn không tồn tại hoặc bàn đang OCCUPIED");
                    }
                    System.out.println();
                    System.out.println("Vui lòng nhập lại thông tin cập nhật:");
                }
            } catch (SQLException e) {
                System.err.println("Lỗi hệ thống: " + e.getMessage());
                System.out.println();
                System.out.println("Vui lòng nhập lại thông tin cập nhật:");
            }
        }
    }

    private void unpaidOrdersAndPay() throws SQLException {
        List<Order> orders = managerService.findUnpaidOrders();
        if (orders.isEmpty()) {
            System.out.println("Không có order chưa thanh toán.");
            return;
        }
        
        displayHelper.displayUnpaidOrders(orders, managerService);
        
        Integer orderId = inputHelper.readExistingOrderId("Nhập order_id để thanh toán (Enter để bỏ qua): ", managerService);
        if (orderId == null) return;
        
        boolean ok = managerService.payOrderAndFreeTable(orderId);
        if (ok) {
            System.out.println("Đã thanh toán order #" + orderId + " và cập nhật trạng thái bàn.");
        } else {
            System.out.println("Thanh toán không thành công.");
        }
    }

    private void approveItemsByTable() throws SQLException {
        System.out.println("--- Duyệt món theo bàn ---");
        int tableId = inputHelper.readExistingMenuItemId("Nhập table_id: ", managerService);
        Optional<Order> orderOpt = managerService.findActiveOrderForTable(tableId);
        if (orderOpt.isEmpty()) {
            System.out.println("Bàn không có order đang mở.");
            return;
        }
        
        Order order = orderOpt.get();
        Map<Integer, MenuItem> menuById = displayHelper.buildMenuMap(managerService.getAllMenuItems());

        while (true) {
            List<OrderItem> lines = managerService.getOrderLines(order.getOrderId());
            if (lines.isEmpty()) {
                System.out.println("Order trống.");
                return;
            }
            
            displayHelper.displayOrderItems(lines, menuById);
            int lineId = inputHelper.readNonNegativeInt("Nhập id món (0 = quay lại): ");
            if (lineId == 0) return;
            
            String act = inputHelper.readStringChoice("1 = duyệt phục vụ, 2 = từ chối: ", "1", "2");
            if ("1".equals(act)) {
                boolean ok = managerService.approveOrderLine(lineId);
                if (ok) System.out.println("Đã duyệt.");
            } else {
                boolean ok = managerService.rejectOrderLine(lineId);
                if (ok) System.out.println("Đã từ chối và xóa món.");
            }
        }
    }

    private void customerBanManagement() throws SQLException {
        List<User> customers = managerService.listCustomers();
        if (customers.isEmpty()) {
            System.out.println("Chưa có tài khoản khách.");
            return;
        }
        
        displayHelper.displayCustomers(customers);
        
        Integer userId = inputHelper.readExistingCustomerId("Nhập user_id để khóa/mở khóa (Enter để bỏ qua): ", managerService);
        if (userId == null) return;
        
        Optional<User> opt = managerService.findCustomerById(userId);
        if (opt.isEmpty()) {
            System.out.println("Không tìm thấy khách hàng có ID=" + userId);
            return;
        }
        
        User u = opt.get();
        boolean newStatus = !u.isBanned();
        boolean ok = managerService.updateCustomerBan(userId, newStatus);
        if (ok) {
            System.out.println("Đã " + (newStatus ? "mở khóa" : "khóa") + " tài khoản ID=" + userId);
        } else {
            System.out.println("Thao tác thất bại.");
        }
    }

    private void revenueByDate() throws SQLException {
        LocalDate d = inputHelper.readLocalDate("Nhập ngày (yyyy-MM-dd): ");
        BigDecimal rev = managerService.getRevenueOnDate(d);
        System.out.println("Doanh thu ngày " + d + ": " + rev);
    }
}

class InputHelper {
    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readStringNotEmpty(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                System.err.println("Giá trị không được để trống");
                System.out.println();
            } else {
                return input;
            }
        }
    }

    public BigDecimal readPositiveDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                BigDecimal value = new BigDecimal(input);
                if (value.compareTo(BigDecimal.ZERO) <= 0) {
                    System.err.println("Giá trị phải là số dương");
                    System.out.println();
                } else {
                    return value;
                }
            } catch (NumberFormatException e) {
                System.err.println("Giá trị phải là số hợp lệ");
                System.out.println();
            }
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value > 0) return value;
                System.err.println("Giá trị phải là số nguyên dương");
                System.out.println();
            } catch (NumberFormatException e) {
                System.err.println("Giá trị phải là số nguyên");
                System.out.println();
            }
        }
    }

    public int readNonNegativeInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                if (value >= 0) return value;
                System.err.println("Giá trị phải >= 0");
                System.out.println();
            } catch (NumberFormatException e) {
                System.err.println("Giá trị phải là số nguyên");
                System.out.println();
            }
        }
    }

    public int readIntChoice(String prompt, int... validChoices) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                int value = Integer.parseInt(input);
                for (int choice : validChoices) {
                    if (value == choice) return value;
                }
                System.err.println("Vui lòng chọn: " + Arrays.toString(validChoices));
                System.out.println();
            } catch (NumberFormatException e) {
                System.err.println("Giá trị phải là số nguyên");
                System.out.println();
            }
        }
    }

    public String readStringChoice(String prompt, String... validChoices) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            for (String choice : validChoices) {
                if (choice.equals(input)) return input;
            }
            System.err.println("Vui lòng chọn: " + Arrays.toString(validChoices));
            System.out.println();
        }
    }

    public LocalDate readLocalDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            try {
                return LocalDate.parse(input);
            } catch (Exception e) {
                System.err.println("Ngày không đúng định dạng (yyyy-MM-dd)");
                System.out.println();
            }
        }
    }

    public int readExistingMenuItemId(String prompt, ManagerService service) throws SQLException {
        while (true) {
            int id = readPositiveInt(prompt);
            try {
                service.getMenuItemById(id);
                return id;
            } catch (Exception e) {
                System.err.println("ID món không tồn tại, vui lòng nhập lại");
                System.out.println();
            }
        }
    }

    public int readExistingTableId(String prompt, ManagerService service) throws SQLException {
        while (true) {
            int id = readPositiveInt(prompt);
            if (service.findTableById(id).isPresent()) {
                return id;
            }
            System.err.println("ID bàn không tồn tại, vui lòng nhập lại");
            System.out.println();
        }
    }

    public Integer readExistingCustomerId(String prompt, ManagerService service) throws SQLException {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return null;
            
            try {
                int userId = Integer.parseInt(input);
                if (service.findCustomerById(userId).isPresent()) {
                    return userId;
                }
                System.err.println("User ID không tồn tại, vui lòng nhập lại");
                System.out.println();
            } catch (NumberFormatException e) {
                System.err.println("User ID phải là số nguyên");
                System.out.println();
            }
        }
    }

    public Integer readExistingOrderId(String prompt, ManagerService service) throws SQLException {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) return null;
            
            try {
                int orderId = Integer.parseInt(input);
                List<Order> unpaidOrders = service.findUnpaidOrders();
                boolean exists = unpaidOrders.stream().anyMatch(o -> o.getOrderId() == orderId);
                if (exists) {
                    return orderId;
                }
                System.err.println("Order ID không tồn tại hoặc đã thanh toán, vui lòng nhập lại");
                System.out.println();
            } catch (NumberFormatException e) {
                System.err.println("Order ID phải là số nguyên");
                System.out.println();
            }
        }
    }
}

class DisplayHelper {
    public void showManagerMenu() {
        System.out.println("\n=== MENU QUẢN LÝ ===");
        System.out.println("1. Quản lý món ăn");
        System.out.println("2. Quản lý bàn ăn");
        System.out.println("3. Xem order chưa thanh toán");
        System.out.println("4. Doanh thu theo ngày");
        System.out.println("5. Quản lý khách hàng");
        System.out.println("6. Duyệt món theo bàn");
        System.out.println("0. Đăng xuất");
        System.out.print("Chọn: ");
    }

    public void showMenuManagement() {
        System.out.println("\n--- Quản lý món ăn ---");
        System.out.println("1. Xem danh sách món");
        System.out.println("2. Thêm món mới");
        System.out.println("3. Cập nhật giá món");
        System.out.println("4. Cập nhật số lượng tồn kho");
        System.out.println("5. Xóa món");
        System.out.println("0. Quay lại");
        System.out.print("Chọn: ");
    }

    public void showTableManagement() {
        System.out.println("\n--- Quản lý bàn ăn ---");
        System.out.println("1. Xem danh sách bàn");
        System.out.println("2. Thêm bàn mới");
        System.out.println("3. Cập nhật sức chứa bàn");
        System.out.println("0. Quay lại");
        System.out.print("Chọn: ");
    }

    public void displayMenuItems(List<MenuItem> items) {
        if (items.isEmpty()) {
            System.out.println("Chưa có món nào.");
            return;
        }
        
        System.out.println("\n┌──────────────────────────────────────────────────────────────┐");
        System.out.println("│                          THỰC ĐƠN                            │");
        System.out.println("├──────┬──────────────────────┬──────────┬──────────┬──────────┤");
        System.out.println("│  ID  │        Tên món       │   Giá    │   Loại   │ Tồn kho  │");
        System.out.println("├──────┼──────────────────────┼──────────┼──────────┼──────────┤");
        for (MenuItem item : items) {
            String name = truncate(item.getItemName(), 20);
            System.out.printf("│ %4d │ %-20s │ %8s │ %-8s │ %8s │%n",
                item.getItemId(), name,
                item.getPrice() != null ? item.getPrice().toString() : "0",
                item.getTypeLabelVi(), item.getStockLabelVi());
        }
        System.out.println("└──────┴──────────────────────┴──────────┴──────────┴──────────┘");
    }

    public void displayTables(List<Table> tables) {
        if (tables.isEmpty()) {
            System.out.println("Chưa có bàn nào.");
            return;
        }
        
        System.out.println("\n┌────────────────────────────────────────────────┐");
        System.out.println("│                 DANH SÁCH BÀN ĂN               │");
        System.out.println("├──────┬──────────┬──────┬────────────┬──────────┤");
        System.out.println("│  ID  │  Mã bàn  │ Zone │ Trạng thái │ Sức chứa │");
        System.out.println("├──────┼──────────┼──────┼────────────┼──────────┤");
        for (Table t : tables) {
            System.out.printf("│ %4d │ %-8s │ %-4s │ %-10s │ %8d │%n",
                t.getTableId(), t.getTableNumber(), t.getZone(), t.getStatus(), t.getCapacity());
        }
        System.out.println("└──────┴──────────┴──────┴────────────┴──────────┘");
    }

    public void displayUnpaidOrders(List<Order> orders, ManagerService service) throws SQLException {
        System.out.println("\n┌──────────────────────────────────────────────────────────────────────┐");
        System.out.println("│                           ORDER CHƯA THANH TOÁN                      │");
        System.out.println("├────────┬──────────┬──────────┬──────────┬──────────┬─────────────────┤");
        System.out.println("│  ID    │   Bàn    │  KH ID   │Trạng thái│  Số món  │     Ngày tạo    │");
        System.out.println("├────────┼──────────┼──────────┼──────────┼──────────┼─────────────────┤");
        for (Order o : orders) {
            String tableNo = service.findTableById(o.getTableId())
                .map(Table::getTableNumber).orElse("?");
            int n = service.countOrderLines(o.getOrderId());
            System.out.printf("│ %6d │ %-8s │ %8d │ %-10s │ %8d │ %15s │%n",
                o.getOrderId(), tableNo, o.getCustomerId(), o.getStatus(), n, o.getCreatedAt());
        }
        System.out.println("└────────┴──────────┴──────────┴──────────┴──────────┴─────────────────┘");
    }

    public void displayCustomers(List<User> customers) {
        System.out.println("\n┌──────────────────────────────────────────────────────────────────────┐");
        System.out.println("│                         DANH SÁCH KHÁCH HÀNG                         │");
        System.out.println("├──────┬────────────────────┬────────────────────┬──────────┬──────────┤");
        System.out.println("│  ID  │        Tên         │       Email        │   SĐT    │Trạng thái│");
        System.out.println("├──────┼────────────────────┼────────────────────┼──────────┼──────────┤");
        for (User u : customers) {
            String name = truncate(u.getUserName(), 16);
            String email = truncate(u.getEmail(), 16);
            System.out.printf("│ %4d │ %-16s │ %-16s │ %-10s │ %-10s │%n",
                u.getUserId(), name, email, u.getPhone(), u.isBanned() ? "BANNED" : "ACTIVE");
        }
        System.out.println("└──────┴────────────────────┴────────────────────┴──────────┴──────────┘");
    }

    public void displayOrderItems(List<OrderItem> lines, Map<Integer, MenuItem> menuById) {
        System.out.println("\n--- Các món trong order ---");
        System.out.printf("%7s | %-20s | %-5s | %2s | %s%n", "ID", "Tên món", "Loại", "SL", "Trạng thái");
        System.out.println("──────────────────────────────────────────────────────");
        for (OrderItem oi : lines) {
            MenuItem mi = menuById.get(oi.getItemId());
            String name = mi != null ? truncate(mi.getItemName(), 20) : ("#" + oi.getItemId());
            String type = mi != null ? mi.getType().name() : "?";
            System.out.printf("%7d | %-20s | %-5s | %2d | %s%n",
                oi.getId(), name, type, oi.getQuantity(), oi.getStatus());
        }
    }

    public Map<Integer, MenuItem> buildMenuMap(List<MenuItem> menuItems) {
        Map<Integer, MenuItem> map = new HashMap<>();
        for (MenuItem m : menuItems) {
            map.put(m.getItemId(), m);
        }
        return map;
    }

    private String truncate(String str, int maxLength) {
        if (str.length() <= maxLength) return str;
        return str.substring(0, maxLength - 1) + "…";
    }
}
