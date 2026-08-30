package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.ServiceCounter;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceCounterDAO {

    public List<ServiceCounter> listAll() {
        String sql = "SELECT * FROM ServiceCounter ORDER BY counterNumber";
        List<ServiceCounter> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("ServiceCounterDAO.listAll: " + e.getMessage());
        }
        return list;
    }

    public boolean updateStatus(int counterID, String status) {
        String sql = "UPDATE ServiceCounter SET status = ? WHERE counterID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, counterID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ServiceCounterDAO.updateStatus: " + e.getMessage());
            return false;
        }
    }

    public boolean reassignService(int counterID, int serviceID) {
        String sql = "UPDATE ServiceCounter SET serviceID = ? WHERE counterID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceID);
            ps.setInt(2, counterID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ServiceCounterDAO.reassignService: " + e.getMessage());
            return false;
        }
    }

    private ServiceCounter mapRow(ResultSet rs) throws SQLException {
        ServiceCounter c = new ServiceCounter();
        c.setCounterID(rs.getInt("counterID"));
        c.setCounterNumber(rs.getInt("counterNumber"));
        c.setServiceID(rs.getInt("serviceID"));
        c.setStaffID(rs.getInt("staffID"));
        c.setStatus(rs.getString("status"));
        c.setLocation(rs.getString("location"));
        return c;
    }
}
