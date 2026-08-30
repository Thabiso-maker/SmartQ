package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Admin;
import za.ac.spu.smartq.util.PasswordUtil;

import java.sql.*;

public class AdminDAO {

    public Admin login(String username, String password) {
        String sql = "SELECT * FROM Admin WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && PasswordUtil.verify(password, rs.getString("password"))) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("AdminDAO.login: " + e.getMessage());
        }
        return null;
    }

    public Admin findByUsername(String username) {
        String sql = "SELECT * FROM Admin WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("AdminDAO.findByUsername: " + e.getMessage());
        }
        return null;
    }

    public boolean updatePassword(String username, String plainNewPassword) {
        String sql = "UPDATE Admin SET password = ? WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(plainNewPassword));
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("AdminDAO.updatePassword: " + e.getMessage());
            return false;
        }
    }

    private Admin mapRow(ResultSet rs) throws SQLException {
        Admin a = new Admin();
        a.setAdminID(rs.getInt("adminID"));
        a.setFirstName(rs.getString("firstName"));
        a.setLastName(rs.getString("lastName"));
        a.setUsername(rs.getString("username"));
        a.setEmail(rs.getString("email"));
        return a;
    }
}
