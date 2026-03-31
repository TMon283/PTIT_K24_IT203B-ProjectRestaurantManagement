package ProjectRestaurantManagement.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DBConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/restaurant_management";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "mona32006";

    private static Connection connection;

    private DBConnection() {}

    public static Connection getConnection() {
        if (connection == null) {
            try {
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            } catch (SQLException e) {
                System.err.println("Lỗi kết nối Database: " + e.getMessage());
            }
        }
        return connection;
    }
}
