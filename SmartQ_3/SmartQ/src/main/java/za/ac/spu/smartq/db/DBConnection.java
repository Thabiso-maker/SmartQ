package za.ac.spu.smartq.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Central JDBC connection manager for SmartQ.
 * Requires mysql-connector-j on the classpath at runtime.
 * Download: https://dev.mysql.com/downloads/connector/j/
 */
public class DBConnection {

    private static final String URL =
        "jdbc:mysql://127.0.0.1:3306/smartq?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Africa/Johannesburg";
    private static final String USER = "smartq_app";
    private static final String PASSWORD = "SmartQ2026!";

    private static Connection connection;

    private DBConnection() {
    }

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } catch (ClassNotFoundException e) {
                throw new SQLException(
                        "MySQL JDBC driver not found on classpath. "
                                + "Add mysql-connector-j-*.jar to your build path.", e);
            }
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }
}
