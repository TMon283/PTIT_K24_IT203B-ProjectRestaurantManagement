package ProjectRestaurantManagement.dao;

import ProjectRestaurantManagement.config.DBConnection;
import ProjectRestaurantManagement.entity.Table;
import ProjectRestaurantManagement.model.TableStatus;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TableDAO {

    private static Table mapRow(ResultSet rs) throws SQLException {
        Table t = new Table();
        t.setTableId(rs.getInt("table_id"));
        t.setTableNumber(rs.getString("table_number"));
        t.setZone(rs.getString("zone"));
        t.setStatus(TableStatus.valueOf(rs.getString("status")));
        t.setCapacity(rs.getInt("capacity"));
        return t;
    }

    public List<Table> findAll() throws SQLException {
        String sql = "SELECT table_id, table_number, zone, status, capacity FROM `tables` ORDER BY zone, table_number";
        List<Table> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Optional<Table> findById(int tableId) throws SQLException {
        String sql = "SELECT table_id, table_number, zone, status, capacity FROM `tables` WHERE table_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, tableId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Table> findByStatus(TableStatus status) throws SQLException {
        String sql = "SELECT table_id, table_number, zone, status, capacity FROM `tables` WHERE status = ? ORDER BY zone, table_number";
        List<Table> list = new ArrayList<>();
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status.name());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Table table) throws SQLException {
        String sql = "INSERT INTO `tables` (table_number, zone, status, capacity) VALUES (?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, table.getTableNumber());
            ps.setString(2, table.getZone());
            ps.setString(3, table.getStatus().name());
            ps.setInt(4, table.getCapacity());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        throw new SQLException("Không lấy được table_id sau khi insert.");
    }

    public boolean update(Table table) throws SQLException {
        String sql = "UPDATE `tables` SET table_number = ?, zone = ?, status = ?, capacity = ? WHERE table_id = ?";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, table.getTableNumber());
            ps.setString(2, table.getZone());
            ps.setString(3, table.getStatus().name());
            ps.setInt(4, table.getCapacity());
            ps.setInt(5, table.getTableId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean existsDuplicateTableNumberAndZone(String tableNumber, String zone) throws SQLException {
        if (tableNumber == null || zone == null) {
            return false;
        }
        String sql = "SELECT 1 FROM `tables` WHERE LOWER(TRIM(table_number)) = LOWER(TRIM(?)) "
                + "AND LOWER(TRIM(zone)) = LOWER(TRIM(?)) LIMIT 1";
        Connection conn = DBConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tableNumber);
            ps.setString(2, zone);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }
}
