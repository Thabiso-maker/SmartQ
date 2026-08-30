package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Service;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ServiceDAO {

    public List<Service> listActive() {
        String sql = "SELECT * FROM Service WHERE isActive = TRUE ORDER BY serviceName";
        List<Service> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("ServiceDAO.listActive: " + e.getMessage());
        }
        return list;
    }

    public List<Service> listAll() {
        String sql = "SELECT * FROM Service ORDER BY serviceName";
        List<Service> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("ServiceDAO.listAll: " + e.getMessage());
        }
        return list;
    }

    public boolean create(Service s) {
        String sql = "INSERT INTO Service (serviceName, description, estimatedDuration, isActive, createdBy) "
                + "VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, s.getServiceName());
            ps.setString(2, s.getDescription());
            ps.setInt(3, s.getEstimatedDuration());
            ps.setBoolean(4, s.isActive());
            ps.setInt(5, s.getCreatedBy());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("ServiceDAO.create: " + e.getMessage());
            return false;
        }
    }

    private Service mapRow(ResultSet rs) throws SQLException {
        Service s = new Service();
        s.setServiceID(rs.getInt("serviceID"));
        s.setServiceName(rs.getString("serviceName"));
        s.setDescription(rs.getString("description"));
        s.setEstimatedDuration(rs.getInt("estimatedDuration"));
        s.setActive(rs.getBoolean("isActive"));
        s.setCreatedBy(rs.getInt("createdBy"));
        return s;
    }
}
