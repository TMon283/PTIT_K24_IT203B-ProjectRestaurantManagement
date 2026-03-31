package ProjectRestaurantManagement.dao;

import ProjectRestaurantManagement.config.DBConnection;
import ProjectRestaurantManagement.entity.Order;
import ProjectRestaurantManagement.model.OrderStatus;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class OrderDAO {

    private static Order mapRow(ResultSet rs) throws SQLException {
        Order o = new Order();
        o.setOrderId(rs.getInt("order_id"));
        o.setTableId(rs.getInt("table_id"));
        o.setCustomerId(rs.getInt("customer_id"));
        o.setStatus(OrderStatus.valueOf(rs.getString("status")));
        java.sql.Timestamp ts = rs.getTimestamp("created_at");
        o.setCreatedAt(ts != null ? ts.toLocalDateTime() : null);
        return o;
    }

    public int insert(Order order) throws SQLException {
        String sql = "INSERT INTO orders (table_id, customer_id, status) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, order.getTableId());
            ps.setInt(2, order.getCustomerId());
            ps.setString(3, order.getStatus() != null ? order.getStatus().name() : OrderStatus.PENDING.name());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Không lấy được order_id sau khi insert.");
    }

    public Optional<Order> findById(int orderId) throws SQLException {
        String sql = "SELECT order_id, table_id, customer_id, status, created_at FROM orders WHERE order_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Order> findByCustomerId(int customerId) throws SQLException {
        String sql = "SELECT order_id, table_id, customer_id, status, created_at FROM orders WHERE customer_id = ? ORDER BY created_at DESC";
        return queryList(sql, customerId);
    }

    public List<Order> findByTableId(int tableId) throws SQLException {
        String sql = "SELECT order_id, table_id, customer_id, status, created_at FROM orders WHERE table_id = ? ORDER BY created_at DESC";
        return queryList(sql, tableId);
    }

    private List<Order> queryList(String sql, int idParam) throws SQLException {
        List<Order> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idParam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public boolean updateStatus(int orderId, OrderStatus status) throws SQLException {
        String sql = "UPDATE orders SET status = ? WHERE order_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            ps.setInt(2, orderId);
            return ps.executeUpdate() > 0;
        }
    }

    public List<Order> findNonPaidOrders() throws SQLException {
        String sql = "SELECT order_id, table_id, customer_id, status, created_at FROM orders "
                + "WHERE status <> 'PAID' ORDER BY created_at ASC";
        List<Order> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public BigDecimal sumRevenuePaidOrdersOnDate(LocalDate date) throws SQLException {
        String sql = "SELECT COALESCE(SUM(oi.quantity * mi.price), 0) AS revenue "
                + "FROM order_items oi "
                + "JOIN orders o ON o.order_id = oi.order_id "
                + "JOIN menu_items mi ON mi.item_id = oi.item_id "
                + "WHERE o.status = 'PAID' AND DATE(o.created_at) = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("revenue");
                }
            }
        }
        return BigDecimal.ZERO;
    }
}
