package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.Report;

import java.sql.*;

/**
 * Generates daily operational reports by aggregating live Queue data,
 * then persists the snapshot to the Report table for audit history.
 */
public class ReportDAO {

    public Report generateDailyReport(int adminID, Integer serviceID) {
        String aggSql = "SELECT COUNT(*) AS totalServed, COALESCE(AVG(actualWaitTime),0) AS avgWait, "
                + "HOUR(joinTime) AS hr, COUNT(*) AS hrCount "
                + "FROM Queue WHERE status = 'Completed' AND DATE(servedTime) = CURDATE() "
                + (serviceID != null ? "AND serviceID = ? " : "")
                + "GROUP BY HOUR(joinTime) ORDER BY hrCount DESC LIMIT 1";

        String totalsSql = "SELECT COUNT(*) AS totalServed, COALESCE(AVG(actualWaitTime),0) AS avgWait "
                + "FROM Queue WHERE status = 'Completed' AND DATE(servedTime) = CURDATE() "
                + (serviceID != null ? "AND serviceID = ?" : "");

        Report report = new Report();
        report.setGeneratedBy(adminID);
        report.setReportDate(java.time.LocalDate.now());
        report.setServiceID(serviceID);

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(totalsSql)) {
                if (serviceID != null) ps.setInt(1, serviceID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        report.setTotalServed(rs.getInt("totalServed"));
                        report.setAvgWaitTime(rs.getDouble("avgWait"));
                    }
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(aggSql)) {
                if (serviceID != null) ps.setInt(1, serviceID);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        int hr = rs.getInt("hr");
                        report.setPeakHour(java.time.LocalTime.of(hr, 0));
                    }
                }
            }

            String insertSql = "INSERT INTO Report (generatedBy, reportDate, totalServed, avgWaitTime, peakHour, serviceID) "
                    + "VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, report.getGeneratedBy());
                ps.setObject(2, report.getReportDate());
                ps.setInt(3, report.getTotalServed());
                ps.setDouble(4, report.getAvgWaitTime());
                if (report.getPeakHour() != null) ps.setObject(5, report.getPeakHour()); else ps.setNull(5, Types.TIME);
                if (serviceID != null) ps.setInt(6, serviceID); else ps.setNull(6, Types.INTEGER);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) report.setReportID(keys.getInt(1));
                }
            }
        } catch (SQLException e) {
            System.err.println("ReportDAO.generateDailyReport: " + e.getMessage());
        }
        return report;
    }
}
