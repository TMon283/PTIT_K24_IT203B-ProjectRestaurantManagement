package ProjectRestaurantManagement.dao;

import ProjectRestaurantManagement.config.DBConnection;
import ProjectRestaurantManagement.entity.OrderItem;
import ProjectRestaurantManagement.model.OrderItemStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderItemDAO {
    public static final class TopSellerRow {
        private final int itemId;
        private final String itemName;
        private final long totalQuantity;

        public TopSellerRow(int itemId, String itemName, long totalQuantity) {
            this.itemId = itemId;
            this.itemName = itemName;
            this.totalQuantity = totalQuantity;
        }

        public int getItemId() {
            return itemId;
        }

        public String getItemName() {
            return itemName;
        }

        public long getTotalQuantity() {
            return totalQuantity;
        }
    }

    private static OrderItem mapRow(ResultSet rs) throws SQLException {
        OrderItem oi = new OrderItem();
        oi.setId(rs.getInt("id"));
        oi.setOrderId(rs.getInt("order_id"));
        oi.setItemId(rs.getInt("item_id"));
        oi.setQuantity(rs.getInt("quantity"));
        oi.setStatus(OrderItemStatus.valueOf(rs.getString("status")));
        return oi;
    }

    public long insert(OrderItem item) throws SQLException {
        String sql = "INSERT INTO order_items (order_id, item_id, quantity, status) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, item.getOrderId());
            ps.setInt(2, item.getItemId());
            ps.setInt(3, item.getQuantity());
            ps.setString(4, item.getStatus() != null ? item.getStatus().name() : OrderItemStatus.PENDING.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getLong(1);
                }
            }
        }
        throw new SQLException("Không lấy được id sau khi insert order_items.");
    }

    public Optional<OrderItem> findById(int id) throws SQLException {
        String sql = "SELECT id, order_id, item_id, quantity, status FROM order_items WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<OrderItem> findByOrderId(int orderId) throws SQLException {
        String sql = "SELECT id, order_id, item_id, quantity, status FROM order_items WHERE order_id = ? ORDER BY id";
        List<OrderItem> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<OrderItem> findChefKitchenQueueSorted() throws SQLException {
        String sql = "SELECT oi.id, oi.order_id, oi.item_id, oi.quantity, oi.status "
                + "FROM order_items oi "
                + "JOIN orders o ON o.order_id = oi.order_id "
                + "JOIN menu_items mi ON mi.item_id = oi.item_id "
                + "WHERE mi.type = 'DISH' "
                + "AND oi.status IN ('PENDING','COOKING') "
                + "AND o.status <> 'PAID' "
                + "ORDER BY o.created_at ASC, oi.id ASC";
        List<OrderItem> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public boolean updateStatus(int id, OrderItemStatus status) throws SQLException {
        String sql = "UPDATE order_items SET status = ? WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM order_items WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
