package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Appointment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class AppointmentDAO {

    public boolean isSlotTaken(int serviceID, java.time.LocalDate date, java.time.LocalTime time) {
        String sql = "SELECT appointmentID FROM Appointment WHERE serviceID = ? AND appointmentDate = ? "
                + "AND appointmentTime = ? AND status <> 'Cancelled'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, serviceID);
            ps.setObject(2, date);
            ps.setObject(3, time);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("AppointmentDAO.isSlotTaken: " + e.getMessage());
            return false;
        }
    }

    public boolean book(Appointment a) {
        String sql = "INSERT INTO Appointment (userID, serviceID, appointmentDate, appointmentTime, status, notes) "
                + "VALUES (?, ?, ?, ?, 'Pending', ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, a.getUserID());
            ps.setInt(2, a.getServiceID());
            ps.setObject(3, a.getAppointmentDate());
            ps.setObject(4, a.getAppointmentTime());
            ps.setString(5, a.getNotes());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("AppointmentDAO.book: " + e.getMessage());
            return false;
        }
    }

    public List<Appointment> listForUser(int userID) {
        String sql = "SELECT * FROM Appointment WHERE userID = ? ORDER BY appointmentDate, appointmentTime";
        List<Appointment> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("AppointmentDAO.listForUser: " + e.getMessage());
        }
        return list;
    }

    private Appointment mapRow(ResultSet rs) throws SQLException {
        Appointment a = new Appointment();
        a.setAppointmentID(rs.getInt("appointmentID"));
        a.setUserID(rs.getInt("userID"));
        a.setServiceID(rs.getInt("serviceID"));
        Date d = rs.getDate("appointmentDate");
        if (d != null) a.setAppointmentDate(d.toLocalDate());
        Time t = rs.getTime("appointmentTime");
        if (t != null) a.setAppointmentTime(t.toLocalTime());
        a.setStatus(rs.getString("status"));
        a.setNotes(rs.getString("notes"));
        return a;
    }
}
