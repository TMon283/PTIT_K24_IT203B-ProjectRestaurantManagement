package ProjectRestaurantManagement.service;

import ProjectRestaurantManagement.dao.MenuItemDAO;
import ProjectRestaurantManagement.dao.OrderDAO;
import ProjectRestaurantManagement.dao.OrderItemDAO;
import ProjectRestaurantManagement.dao.TableDAO;
import ProjectRestaurantManagement.dao.UserDAO;
import ProjectRestaurantManagement.entity.MenuItem;
import ProjectRestaurantManagement.entity.Order;
import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.entity.Table;
import ProjectRestaurantManagement.entity.User;
import ProjectRestaurantManagement.model.MenuItemType;
import ProjectRestaurantManagement.model.OrderItemStatus;
import ProjectRestaurantManagement.model.OrderStatus;
import ProjectRestaurantManagement.model.TableStatus;
import ProjectRestaurantManagement.model.UserRole;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ManagerService {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final TableDAO tableDAO = new TableDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final UserDAO userDAO = new UserDAO();

    public List<MenuItem> getAllMenuItems() throws SQLException {
        return menuItemDAO.findAll();
    }

    public Optional<MenuItem> getMenuItemById(int id) throws SQLException {
        return menuItemDAO.findById(id);
    }

    public Optional<MenuItem> createMenuItem(String name, BigDecimal price, MenuItemType type, Integer drinkStock)
            throws SQLException {
        if (name == null || name.trim().isEmpty()) {
            return Optional.empty();
        }
        
        String trimmedName = name.trim();
        if (menuItemDAO.existsDuplicateName(trimmedName)) {
            return Optional.empty();
        }
        
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            return Optional.empty();
        }
        
        if (type == MenuItemType.DRINK) {
            if (drinkStock == null || drinkStock < 0) {
                return Optional.empty();
            }
        }
        
        MenuItem item = new MenuItem();
        item.setItemName(trimmedName);
        item.setPrice(price);
        item.setType(type);
        if (type == MenuItemType.DRINK) {
            item.setStock(drinkStock);
        } else {
            item.setStock(null);
        }
        int id = menuItemDAO.insert(item);
        item.setItemId(id);
        return Optional.of(item);
    }

    public Optional<MenuItem> getLastCreatedMenuItem() throws SQLException {
        List<MenuItem> items = menuItemDAO.findAll();
        if (items.isEmpty()) {
            return Optional.empty();
        }
        return items.stream()
                .max((a, b) -> Integer.compare(a.getItemId(), b.getItemId()));
    }

    public boolean updateMenuItemPrice(int itemId, BigDecimal newPrice) throws SQLException {
        if (newPrice == null || newPrice.compareTo(BigDecimal.ZERO) <= 0) {
            return false;
        }
        
        Optional<MenuItem> opt = menuItemDAO.findById(itemId);
        if (opt.isEmpty()) {
            return false;
        }
        
        MenuItem item = opt.get();
        item.setPrice(newPrice);
        return menuItemDAO.update(item);
    }

    public boolean updateMenuItemDrinkStock(int itemId, int newStock) throws SQLException {
        if (newStock < 0) {
            return false;
        }
        
        Optional<MenuItem> opt = menuItemDAO.findById(itemId);
        if (opt.isEmpty()) {
            return false;
        }
        
        MenuItem item = opt.get();
        if (item.getType() != MenuItemType.DRINK) {
            return false;
        }
        
        item.setStock(newStock);
        return menuItemDAO.update(item);
    }

    public boolean deleteMenuItem(int itemId) throws SQLException {
        Optional<MenuItem> opt = menuItemDAO.findById(itemId);
        if (opt.isEmpty()) {
            return false;
        }
        
        return menuItemDAO.delete(itemId);
    }

    public List<Table> getAllTables() throws SQLException {
        return tableDAO.findAll();
    }

    public Optional<Table> createTable(String tableNumber, String zone, int capacity) throws SQLException {
        if (tableNumber == null || tableNumber.isBlank() || zone == null || zone.isBlank()) {
            return Optional.empty();
        }
        
        String tn = tableNumber.trim();
        String zn = zone.trim();
        
        if (tableDAO.existsDuplicateTableNumberAndZone(tn, zn)) {
            return Optional.empty();
        }
        
        if (capacity <= 0) {
            return Optional.empty();
        }
        
        Table t = new Table();
        t.setTableNumber(tn);
        t.setZone(zn);
        t.setStatus(TableStatus.AVAILABLE);
        t.setCapacity(capacity);
        int id = tableDAO.insert(t);
        t.setTableId(id);
        return Optional.of(t);
    }

    public Optional<Table> getLastCreatedTable() throws SQLException {
        List<Table> tables = tableDAO.findAll();
        if (tables.isEmpty()) {
            return Optional.empty();
        }
        return tables.stream()
                .max((a, b) -> Integer.compare(a.getTableId(), b.getTableId()));
    }

    public boolean updateTableCapacity(int tableId, int capacity) throws SQLException {
        if (capacity <= 0) {
            return false;
        }
        
        Optional<Table> opt = tableDAO.findById(tableId);
        if (opt.isEmpty()) {
            return false;
        }
        
        Table t = opt.get();
        if (t.getStatus() == TableStatus.OCCUPIED) {
            return false;
        }
        
        t.setCapacity(capacity);
        return tableDAO.update(t);
    }

    public List<Order> findUnpaidOrders() throws SQLException {
        return orderDAO.findNonPaidOrders();
    }

    public Optional<Table> findTableById(int tableId) throws SQLException {
        return tableDAO.findById(tableId);
    }

    public int countOrderLines(int orderId) throws SQLException {
        return orderItemDAO.findByOrderId(orderId).size();
    }

    public boolean payOrderAndFreeTable(int orderId) throws SQLException {
        Optional<Order> opt = orderDAO.findById(orderId);
        if (opt.isEmpty()) {
            System.out.println("Không tìm thấy order.");
            return false;
        }
        Order order = opt.get();
        if (order.getStatus() == OrderStatus.PAID) {
            System.out.println("Order đã được thanh toán trước đó.");
            return false;
        }
        List<OrderItem> lines = orderItemDAO.findByOrderId(orderId);
        if (lines.isEmpty()) {
            System.out.println("Order chưa có món, không thể thanh toán.");
            return false;
        }
        for (OrderItem oi : lines) {
            if (oi.getStatus() != OrderItemStatus.SERVED) {
                System.out.println("Còn món chưa SERVED (dòng id=" + oi.getId() + ", trạng thái=" + oi.getStatus() + ").");
                return false;
            }
        }
        if (!orderDAO.updateStatus(orderId, OrderStatus.PAID)) {
            return false;
        }
        Optional<Table> tOpt = tableDAO.findById(order.getTableId());
        if (tOpt.isPresent()) {
            Table t = tOpt.get();
            t.setStatus(TableStatus.AVAILABLE);
            tableDAO.update(t);
        }
        return true;
    }

    public BigDecimal getRevenueOnDate(LocalDate date) throws SQLException {
        return orderDAO.sumRevenuePaidOrdersOnDate(date);
    }

    public List<User> listCustomers() throws SQLException {
        List<User> all = userDAO.findAll();
        List<User> customers = new ArrayList<>();
        for (User u : all) {
            if (u.getUserRole() == UserRole.CUSTOMER) {
                customers.add(u);
            }
        }
        return customers;
    }

    public boolean setCustomerBanned(int userId, boolean banned) throws SQLException {
        Optional<User> opt = userDAO.findById(userId);
        if (opt.isEmpty()) {
            System.out.println("Không tìm thấy user.");
            return false;
        }
        if (opt.get().getUserRole() != UserRole.CUSTOMER) {
            System.out.println("Chỉ áp dụng cho tài khoản Customer.");
            return false;
        }
        return userDAO.updateBan(userId, banned);
    }

    public Optional<User> findCustomerById(int userId) throws SQLException {
        Optional<User> opt = userDAO.findById(userId);
        if (opt.isPresent() && opt.get().getUserRole() == UserRole.CUSTOMER) {
            return opt;
        }
        return Optional.empty();
    }

    public boolean updateCustomerBan(int userId, boolean banned) throws SQLException {
        return setCustomerBanned(userId, banned);
    }

    public Optional<Order> findActiveOrderForTable(int tableId) throws SQLException {
        for (Order o : orderDAO.findByTableId(tableId)) {
            if (o.getStatus() != OrderStatus.PAID) {
                return Optional.of(o);
            }
        }
        return Optional.empty();
    }

    public List<OrderItem> getOrderLines(int orderId) throws SQLException {
        return orderItemDAO.findByOrderId(orderId);
    }

    public boolean approveOrderLine(int orderItemId) throws SQLException {
        Optional<OrderItem> optOi = orderItemDAO.findById(orderItemId);
        if (optOi.isEmpty()) {
            System.out.println("Không tìm thấy dòng món.");
            return false;
        }
        OrderItem oi = optOi.get();
        Optional<Order> optOrd = orderDAO.findById(oi.getOrderId());
        if (optOrd.isEmpty() || optOrd.get().getStatus() == OrderStatus.PAID) {
            System.out.println("Order không hợp lệ hoặc đã thanh toán.");
            return false;
        }
        Optional<MenuItem> optMi = menuItemDAO.findById(oi.getItemId());
        if (optMi.isEmpty()) {
            return false;
        }
        MenuItem mi = optMi.get();
        if (oi.getStatus() == OrderItemStatus.SERVED) {
            System.out.println("Dòng món đã SERVED.");
            return false;
        }
        if (mi.getType() == MenuItemType.DISH) {
            if (oi.getStatus() != OrderItemStatus.READY) {
                System.out.println("Chỉ duyệt đồ ăn khi đã nấu xong (trạng thái READY).");
                return false;
            }
            return orderItemDAO.updateStatus(orderItemId, OrderItemStatus.SERVED);
        }
        if (mi.getType() == MenuItemType.DRINK) {
            if (oi.getStatus() != OrderItemStatus.PENDING) {
                System.out.println("Đồ uống chỉ duyệt khi đang PENDING.");
                return false;
            }
            Integer st = mi.getStock();
            if (st == null) {
                System.out.println("Đồ uống chưa có tồn kho, không duyệt được.");
                return false;
            }
            if (st < oi.getQuantity()) {
                System.out.println("Không đủ tồn kho (cần " + oi.getQuantity() + ", còn " + st + ").");
                return false;
            }
            mi.setStock(st - oi.getQuantity());
            menuItemDAO.update(mi);
            return orderItemDAO.updateStatus(orderItemId, OrderItemStatus.SERVED);
        }
        return false;
    }

    public boolean rejectOrderLine(int orderItemId) throws SQLException {
        Optional<OrderItem> optOi = orderItemDAO.findById(orderItemId);
        if (optOi.isEmpty()) {
            System.out.println("Không tìm thấy dòng món.");
            return false;
        }
        OrderItem oi = optOi.get();
        if (oi.getStatus() == OrderItemStatus.SERVED) {
            System.out.println("Đã SERVED, không thể từ chối.");
            return false;
        }
        Optional<Order> optOrd = orderDAO.findById(oi.getOrderId());
        if (optOrd.isEmpty() || optOrd.get().getStatus() == OrderStatus.PAID) {
            System.out.println("Order không hợp lệ hoặc đã thanh toán.");
            return false;
        }
        return orderItemDAO.delete(orderItemId);
    }
}
