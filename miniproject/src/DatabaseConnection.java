import java.sql.*;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/plantation_db";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        try {
            // Load MySQL driver
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public static void testConnection() {
    try (Connection conn = getConnection()) {
        if (conn != null) {
            System.out.println("✅ Test connection successful!");
        } else {
            System.out.println("❌ Test connection failed!");
        }
    } catch (Exception e) {
        e.printStackTrace();
    }
}

}