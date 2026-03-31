package ProjectRestaurantManagement.dao;

import ProjectRestaurantManagement.config.DBConnection;
import ProjectRestaurantManagement.entity.MenuItem;
import ProjectRestaurantManagement.model.MenuItemType;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MenuItemDAO {

    private static MenuItem mapRow(ResultSet rs) throws SQLException {
        MenuItem m = new MenuItem();
        m.setItemId(rs.getInt("item_id"));
        m.setItemName(rs.getString("item_name"));
        m.setPrice(rs.getBigDecimal("price"));
        m.setType(MenuItemType.valueOf(rs.getString("type")));
        Object stockObj = rs.getObject("stock");
        m.setStock(stockObj == null ? null : ((Number) stockObj).intValue());
        return m;
    }

    public List<MenuItem> findAll() throws SQLException {
        String sql = "SELECT item_id, item_name, price, type, stock FROM menu_items ORDER BY item_id";
        List<MenuItem> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Optional<MenuItem> findById(int itemId) throws SQLException {
        String sql = "SELECT item_id, item_name, price, type, stock FROM menu_items WHERE item_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public int insert(MenuItem item) throws SQLException {
        String sql = "INSERT INTO menu_items (item_name, price, type, stock) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, item.getItemName());
            ps.setBigDecimal(2, item.getPrice() != null ? item.getPrice() : BigDecimal.ZERO);
            ps.setString(3, item.getType().name());
            if (item.getType() == MenuItemType.DRINK) {
                ps.setObject(4, item.getStock());
            } else {
                ps.setObject(4, null);
            }
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Không lấy được item_id sau khi insert.");
    }

    public boolean update(MenuItem item) throws SQLException {
        String sql = "UPDATE menu_items SET item_name = ?, price = ?, type = ?, stock = ? WHERE item_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, item.getItemName());
            ps.setBigDecimal(2, item.getPrice());
            ps.setString(3, item.getType().name());
            if (item.getType() == MenuItemType.DRINK) {
                ps.setObject(4, item.getStock());
            } else {
                ps.setObject(4, null);
            }
            ps.setInt(5, item.getItemId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int itemId) throws SQLException {
        String sql = "DELETE FROM menu_items WHERE item_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, itemId);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsDuplicateName(String name) throws SQLException {
        if (name == null) {
            return false;
        }
        String sql = "SELECT 1 FROM menu_items WHERE LOWER(TRIM(item_name)) = LOWER(TRIM(?)) LIMIT 1";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
