package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.AuditLog;

import java.sql.*;

public class AuditLogDAO {

    public void log(int userID, String userRole, String action, String description) {
        String sql = "INSERT INTO AuditLog (userID, userRole, action, description) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            ps.setString(2, userRole);
            ps.setString(3, action);
            ps.setString(4, description);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("AuditLogDAO.log: " + e.getMessage());
        }
    }
}
