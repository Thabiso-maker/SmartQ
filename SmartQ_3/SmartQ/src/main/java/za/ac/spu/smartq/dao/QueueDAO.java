package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Queue;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Handles the live queue: joining, priority ordering, serving, and status updates.
 * Priority rule (from Functional Requirements): urgent/priority cases are served
 * ahead of regular ones; within the same priority tier, first-come-first-served
 * (ordered by joinTime) applies.
 */
public class QueueDAO {

    /** Joins a user to the queue for a service. Returns the new queue entry, or null on failure. */
    public Queue joinQueue(int userID, int serviceID, boolean priority, String notes) {
        String nextNumSql = "SELECT COALESCE(MAX(queueNumber), 0) + 1 AS nextNum FROM Queue "
                + "WHERE serviceID = ? AND DATE(joinTime) = CURDATE()";
        String peopleAheadSql = "SELECT COUNT(*) AS cnt FROM Queue "
                + "WHERE serviceID = ? AND status IN ('Waiting','Notified')";
        String durationSql = "SELECT estimatedDuration FROM Service WHERE serviceID = ?";
        String insertSql = "INSERT INTO Queue (userID, serviceID, queueNumber, estimatedWaitTime, status, isPriority, notes) "
                + "VALUES (?, ?, ?, ?, 'Waiting', ?, ?)";

        try (Connection conn = DBConnection.getConnection()) {
            int nextNum;
            try (PreparedStatement ps = conn.prepareStatement(nextNumSql)) {
                ps.setInt(1, serviceID);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    nextNum = rs.getInt("nextNum");
                }
            }

            int peopleAhead;
            try (PreparedStatement ps = conn.prepareStatement(peopleAheadSql)) {
                ps.setInt(1, serviceID);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    peopleAhead = rs.getInt("cnt");
                }
            }

            int duration = 15;
            try (PreparedStatement ps = conn.prepareStatement(durationSql)) {
                ps.setInt(1, serviceID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) duration = rs.getInt("estimatedDuration");
                }
            }

            int estimatedWait = peopleAhead * duration;

            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, userID);
                ps.setInt(2, serviceID);
                ps.setInt(3, nextNum);
                ps.setInt(4, estimatedWait);
                ps.setBoolean(5, priority);
                ps.setString(6, notes);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return findById(keys.getInt(1));
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("QueueDAO.joinQueue: " + e.getMessage());
        }
        return null;
    }

    /** Currently-serving tickets across all counters (for the Waiting Room Display screen). */
    public List<Queue> listBeingServed() {
        String sql = "SELECT q.*, CONCAT(u.firstName,' ',u.lastName) AS userFullName, s.serviceName, c.counterNumber "
                + "FROM Queue q JOIN User u ON q.userID = u.userID JOIN Service s ON q.serviceID = s.serviceID "
                + "LEFT JOIN ServiceCounter c ON q.counterID = c.counterID "
                + "WHERE q.status = 'BeingServed' ORDER BY q.servedTime DESC";
        List<Queue> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) {
            System.err.println("QueueDAO.listBeingServed: " + e.getMessage());
        }
        return list;
    }

    /** Recently completed tickets, most recent first (for the "Recent Calls" panel). */
    public List<Queue> listRecentlyCompleted(int limit) {
        String sql = "SELECT q.*, CONCAT(u.firstName,' ',u.lastName) AS userFullName, s.serviceName, c.counterNumber "
                + "FROM Queue q JOIN User u ON q.userID = u.userID JOIN Service s ON q.serviceID = s.serviceID "
                + "LEFT JOIN ServiceCounter c ON q.counterID = c.counterID "
                + "WHERE q.status = 'Completed' ORDER BY q.servedTime DESC LIMIT ?";
        List<Queue> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, limit);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("QueueDAO.listRecentlyCompleted: " + e.getMessage());
        }
        return list;
    }

    public Queue findById(int queueID) {
        String sql = "SELECT q.*, CONCAT(u.firstName,' ',u.lastName) AS userFullName, s.serviceName "
                + "FROM Queue q JOIN User u ON q.userID = u.userID JOIN Service s ON q.serviceID = s.serviceID "
                + "WHERE q.queueID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, queueID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("QueueDAO.findById: " + e.getMessage());
        }
        return null;
    }

    /** Returns the customer's current active queue entry (Waiting/Notified/BeingServed), if any. */
    public Queue findActiveForUser(int userID) {
        String sql = "SELECT q.*, CONCAT(u.firstName,' ',u.lastName) AS userFullName, s.serviceName "
                + "FROM Queue q JOIN User u ON q.userID = u.userID JOIN Service s ON q.serviceID = s.serviceID "
                + "WHERE q.userID = ? AND q.status IN ('Waiting','Notified','BeingServed') "
                + "ORDER BY q.joinTime DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("QueueDAO.findActiveForUser: " + e.getMessage());
        }
        return null;
    }

    /** Number of people ahead of this queue entry for the same service (priority-aware). */
    public int countAhead(Queue q) {
        String sql = "SELECT COUNT(*) AS cnt FROM Queue "
                + "WHERE serviceID = ? AND status IN ('Waiting','Notified') "
                + "AND ( (isPriority = TRUE AND ? = FALSE) "
                + "      OR (isPriority = ? AND joinTime < ?) )";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, q.getServiceID());
            ps.setBoolean(2, q.isPriority());
            ps.setBoolean(3, q.isPriority());
            ps.setTimestamp(4, Timestamp.valueOf(q.getJoinTime()));
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt("cnt");
            }
        } catch (SQLException e) {
            System.err.println("QueueDAO.countAhead: " + e.getMessage());
            return 0;
        }
    }

    /** Full live queue for the staff dashboard: priority first, then by join time (all services or one). */
    public List<Queue> listActive(Integer serviceID) {
        StringBuilder sql = new StringBuilder(
                "SELECT q.*, CONCAT(u.firstName,' ',u.lastName) AS userFullName, s.serviceName "
                        + "FROM Queue q JOIN User u ON q.userID = u.userID JOIN Service s ON q.serviceID = s.serviceID "
                        + "WHERE q.status IN ('Waiting','Notified') ");
        if (serviceID != null) sql.append("AND q.serviceID = ? ");
        sql.append("ORDER BY q.isPriority DESC, q.joinTime ASC");

        List<Queue> list = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            if (serviceID != null) ps.setInt(1, serviceID);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) list.add(mapRow(rs));
            }
        } catch (SQLException e) {
            System.err.println("QueueDAO.listActive: " + e.getMessage());
        }
        return list;
    }

    /** Serve the next customer in line (highest priority, then earliest joinTime). */
    public Queue serveNext(int staffID, Integer counterID, Integer serviceID) {
        List<Queue> active = listActive(serviceID);
        if (active.isEmpty()) return null;
        Queue next = active.get(0);
        markStatus(next.getQueueID(), "BeingServed", staffID, counterID);
        return findById(next.getQueueID());
    }

    public boolean markStatus(int queueID, String status, Integer staffID, Integer counterID) {
        String sql = "UPDATE Queue SET status = ?, staffID = COALESCE(?, staffID), counterID = COALESCE(?, counterID), "
                + "servedTime = CASE WHEN ? = 'Completed' THEN NOW() ELSE servedTime END, "
                + "actualWaitTime = CASE WHEN ? = 'Completed' THEN TIMESTAMPDIFF(MINUTE, joinTime, NOW()) ELSE actualWaitTime END "
                + "WHERE queueID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            if (staffID != null) ps.setInt(2, staffID); else ps.setNull(2, Types.INTEGER);
            if (counterID != null) ps.setInt(3, counterID); else ps.setNull(3, Types.INTEGER);
            ps.setString(4, status);
            ps.setString(5, status);
            ps.setInt(6, queueID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QueueDAO.markStatus: " + e.getMessage());
            return false;
        }
    }

    public boolean cancel(int queueID) {
        return markStatus(queueID, "Cancelled", null, null);
    }

    public boolean flagPriority(int queueID) {
        String sql = "UPDATE Queue SET isPriority = TRUE WHERE queueID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, queueID);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("QueueDAO.flagPriority: " + e.getMessage());
            return false;
        }
    }

    private Queue mapRow(ResultSet rs) throws SQLException {
        Queue q = new Queue();
        q.setQueueID(rs.getInt("queueID"));
        q.setUserID(rs.getInt("userID"));
        q.setServiceID(rs.getInt("serviceID"));
        q.setQueueNumber(rs.getInt("queueNumber"));
        q.setEstimatedWaitTime((Integer) rs.getObject("estimatedWaitTime"));
        q.setActualWaitTime((Integer) rs.getObject("actualWaitTime"));
        q.setStatus(rs.getString("status"));
        Timestamp jt = rs.getTimestamp("joinTime");
        if (jt != null) q.setJoinTime(jt.toLocalDateTime());
        Timestamp st = rs.getTimestamp("servedTime");
        if (st != null) q.setServedTime(st.toLocalDateTime());
        q.setStaffID((Integer) rs.getObject("staffID"));
        q.setCounterID((Integer) rs.getObject("counterID"));
        q.setPriority(rs.getBoolean("isPriority"));
        q.setNotes(rs.getString("notes"));
        q.setUserFullName(rs.getString("userFullName"));
        q.setServiceName(rs.getString("serviceName"));
        try {
            q.setCounterNumber((Integer) rs.getObject("counterNumber"));
        } catch (SQLException ignore) {
            // counterNumber not present in this result set (queries that don't join ServiceCounter)
        }
        return q;
    }
}
