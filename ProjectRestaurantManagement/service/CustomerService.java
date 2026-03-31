package ProjectRestaurantManagement.service;

import ProjectRestaurantManagement.dao.MenuItemDAO;
import ProjectRestaurantManagement.dao.OrderDAO;
import ProjectRestaurantManagement.dao.OrderItemDAO;
import ProjectRestaurantManagement.dao.TableDAO;
import ProjectRestaurantManagement.entity.MenuItem;
import ProjectRestaurantManagement.entity.Order;
import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.entity.Table;
import ProjectRestaurantManagement.entity.User;
import ProjectRestaurantManagement.model.MenuItemType;
import ProjectRestaurantManagement.model.OrderItemStatus;
import ProjectRestaurantManagement.model.OrderStatus;
import ProjectRestaurantManagement.model.TableStatus;

import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class CustomerService {

    private final MenuItemDAO menuItemDAO = new MenuItemDAO();
    private final TableDAO tableDAO = new TableDAO();
    private final OrderDAO orderDAO = new OrderDAO();
    private final OrderItemDAO orderItemDAO = new OrderItemDAO();

    public List<MenuItem> getMenu() throws SQLException {
        return menuItemDAO.findAll();
    }

    public List<Table> getAvailableTables() throws SQLException {
        return tableDAO.findByStatus(TableStatus.AVAILABLE);
    }

    public Optional<Order> getLatestActiveOrder(int customerId) throws SQLException {
        for (Order o : orderDAO.findByCustomerId(customerId)) {
            if (o.getStatus() != OrderStatus.PAID) {
                return Optional.of(o);
            }
        }
        return Optional.empty();
    }

    public Optional<Table> getTableById(int tableId) throws SQLException {
        return tableDAO.findById(tableId);
    }

    public Optional<Order> createOrderForTable(User customer, int tableId) throws SQLException {
        Optional<Order> existing = getLatestActiveOrder(customer.getUserId());
        if (existing.isPresent()) {
            return existing;
        }

        Optional<Table> optTable = tableDAO.findById(tableId);
        if (optTable.isEmpty()) {
            System.out.println("Không tìm thấy bàn.");
            return Optional.empty();
        }
        Table t = optTable.get();
        if (t.getStatus() != TableStatus.AVAILABLE) {
            System.out.println("Bàn đã có khách hoặc không khả dụng.");
            return Optional.empty();
        }

        Order order = new Order();
        order.setTableId(tableId);
        order.setCustomerId(customer.getUserId());
        order.setStatus(OrderStatus.PENDING);
        int orderId = orderDAO.insert(order);
        order.setOrderId(orderId);

        t.setStatus(TableStatus.OCCUPIED);
        tableDAO.update(t);

        return Optional.of(order);
    }

    public boolean addItemToOrder(int orderId, int itemId, int quantity) throws SQLException {
        if (quantity <= 0) {
            System.out.println("Số lượng phải > 0");
            return false;
        }
        if (orderDAO.findById(orderId).isEmpty()) {
            System.out.println("Order không tồn tại.");
            return false;
        }
        Optional<MenuItem> optItem = menuItemDAO.findById(itemId);
        if (optItem.isEmpty()) {
            System.out.println("Món không tồn tại.");
            return false;
        }
        MenuItem menuItem = optItem.get();
        if (menuItem.getType() == MenuItemType.DRINK && menuItem.getStock() != null) {
            if (menuItem.getStock() < quantity) {
                System.out.println("Không đủ tồn kho đồ uống. Hiện còn: " + menuItem.getStock());
                return false;
            }
        }
        OrderItem oi = new OrderItem();
        oi.setOrderId(orderId);
        oi.setItemId(itemId);
        oi.setQuantity(quantity);
        oi.setStatus(OrderItemStatus.PENDING);
        orderItemDAO.insert(oi);
        return true;
    }

    public List<OrderItem> getOrderItems(int orderId) throws SQLException {
        return orderItemDAO.findByOrderId(orderId);
    }

    public boolean cancelOrderItem(int orderItemId) throws SQLException {
        Optional<OrderItem> optOrderItem = orderItemDAO.findById(orderItemId);
        if (optOrderItem.isEmpty()) {
            System.out.println("Không tìm thấy món ăn.");
            return false;
        }
        
        OrderItem orderItem = optOrderItem.get();
        
        if (orderItem.getStatus() != OrderItemStatus.PENDING) {
            System.out.println("Chỉ có thể hủy món khi đang ở trạng thái PENDING.");
            return false;
        }
        
        Optional<Order> optOrder = orderDAO.findById(orderItem.getOrderId());
        if (optOrder.isEmpty() || optOrder.get().getStatus() == OrderStatus.PAID) {
            System.out.println("Order không hợp lệ hoặc đã thanh toán.");
            return false;
        }
        
        return orderItemDAO.delete(orderItemId);
    }
}
