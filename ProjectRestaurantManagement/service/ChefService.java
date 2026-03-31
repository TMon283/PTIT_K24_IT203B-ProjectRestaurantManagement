package ProjectRestaurantManagement.service;

import ProjectRestaurantManagement.dao.MenuItemDAO;
import ProjectRestaurantManagement.dao.OrderItemDAO;
import ProjectRestaurantManagement.entity.MenuItem;
import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.model.MenuItemType;
import ProjectRestaurantManagement.model.OrderItemStatus;

import java.sql.SQLException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ChefService {

    private final OrderItemDAO orderItemDAO = new OrderItemDAO();
    private final MenuItemDAO menuItemDAO = new MenuItemDAO();

    public Map<Integer, String> getMenuItemNamesById() throws SQLException {
        Map<Integer, String> map = new HashMap<>();
        for (MenuItem mi : menuItemDAO.findAll()) {
            map.put(mi.getItemId(), mi.getItemName());
        }
        return map;
    }

    public List<OrderItem> getKitchenQueueSorted() throws SQLException {
        return orderItemDAO.findChefKitchenQueueSorted();
    }

    public boolean advanceToNextStage(int orderItemId) throws SQLException {
        Optional<OrderItem> opt = orderItemDAO.findById(orderItemId);
        if (opt.isEmpty()) {
            System.out.println("Không tìm thấy món.");
            return false;
        }
        OrderItem oi = opt.get();
        Optional<MenuItem> miOpt = menuItemDAO.findById(oi.getItemId());
        if (miOpt.isEmpty()) {
            System.out.println("Không tìm thấy món trong thực đơn.");
            return false;
        }
        if (miOpt.get().getType() != MenuItemType.DISH) {
            System.out.println("Chỉ đầu bếp cập nhật trạng thái cho đồ ăn.");
            return false;
        }
        OrderItemStatus cur = oi.getStatus();
        if (cur == OrderItemStatus.SERVED) {
            System.out.println("Món đã SERVED, không đổi trạng thái.");
            return true;
        }
        OrderItemStatus next = null;
        for (OrderItemStatus candidate : OrderItemStatus.values()) {
            if (cur.canTransitionTo(candidate)) {
                next = candidate;
                break;
            }
        }
        if (next == null) {
            return false;
        }
        boolean updated = orderItemDAO.updateStatus(orderItemId, next);
        if (updated) {
            System.out.println("Đã chuyển trạng thái: " + cur + " → " + next + ".");
        }
        return updated;
    }
}
