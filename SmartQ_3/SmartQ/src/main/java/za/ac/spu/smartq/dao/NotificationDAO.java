package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    public boolean send(Notification n) {
        String sql = "INSERT INTO Notification (userID, message, notificationType, channel) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, n.getUserID());
            ps.setString(2, n.getMessage());
            ps.setString(3, n.getNotificationType());
            ps.setString(4, n.getChannel());
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("NotificationDAO.send: " + e.getMessage());
            return false;
        }
    }

    public List<Notification> listForUser(int userID) {
        String sql = "SELECT * FROM Notification WHERE userID = ? ORDER BY sentTime DESC";
        List<Notification> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("NotificationDAO.listForUser: " + e.getMessage());
        }
        return list;
    }

    public boolean markAllRead(int userID) {
        String sql = "UPDATE Notification SET isRead = TRUE WHERE userID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            return ps.executeUpdate() >= 0;
        } catch (SQLException e) {
            System.err.println("NotificationDAO.markAllRead: " + e.getMessage());
            return false;
        }
    }

    private Notification mapRow(ResultSet rs) throws SQLException {
        Notification n = new Notification();
        n.setNotificationID(rs.getInt("notificationID"));
        n.setUserID(rs.getInt("userID"));
        n.setMessage(rs.getString("message"));
        n.setNotificationType(rs.getString("notificationType"));
        Timestamp ts = rs.getTimestamp("sentTime");
        if (ts != null) n.setSentTime(ts.toLocalDateTime());
        n.setRead(rs.getBoolean("isRead"));
        n.setChannel(rs.getString("channel"));
        return n;
    }
}
