package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Staff;
import za.ac.spu.smartq.util.PasswordUtil;

import java.sql.*;

public class StaffDAO {

    public Staff login(String username, String password) {
        String sql = "SELECT * FROM Staff WHERE username = ? AND status = 'Active'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    Staff s = mapRow(rs);
                    if (!PasswordUtil.verify(password, rs.getString("password"))) return null;
                    updateLastLogin(s.getStaffID());
                    return s;
                }
            }
        } catch (SQLException e) {
            System.err.println("StaffDAO.login: " + e.getMessage());
        }
        return null;
    }

    public Staff findByUsername(String username) {
        String sql = "SELECT * FROM Staff WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("StaffDAO.findByUsername: " + e.getMessage());
        }
        return null;
    }

    public boolean updatePassword(String username, String plainNewPassword) {
        String sql = "UPDATE Staff SET password = ? WHERE username = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(plainNewPassword));
            ps.setString(2, username);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("StaffDAO.updatePassword: " + e.getMessage());
            return false;
        }
    }

    private void updateLastLogin(int staffID) {
        String sql = "UPDATE Staff SET lastLogin = NOW() WHERE staffID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, staffID);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.err.println("StaffDAO.updateLastLogin: " + e.getMessage());
        }
    }

    private Staff mapRow(ResultSet rs) throws SQLException {
        Staff s = new Staff();
        s.setStaffID(rs.getInt("staffID"));
        s.setFirstName(rs.getString("firstName"));
        s.setLastName(rs.getString("lastName"));
        s.setRole(rs.getString("role"));
        s.setUsername(rs.getString("username"));
        s.setEmail(rs.getString("email"));
        s.setDepartment(rs.getString("department"));
        s.setStatus(rs.getString("status"));
        return s;
    }
}
