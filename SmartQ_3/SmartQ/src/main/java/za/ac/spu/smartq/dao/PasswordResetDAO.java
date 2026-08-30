package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;

import java.security.SecureRandom;
import java.sql.*;
import java.time.LocalDateTime;

public class PasswordResetDAO {

    private static final SecureRandom RANDOM = new SecureRandom();
    private static final int CODE_VALID_MINUTES = 15;

    /** Generates a 6-digit code, stores it, and returns it so the caller can send it via email/SMS. */
    public String generateCode(String accountType, String identifier) {
        String code = String.format("%06d", RANDOM.nextInt(1_000_000));
        String sql = "INSERT INTO password_reset_codes (account_type, identifier, code, expires_at, used) "
                + "VALUES (?, ?, ?, ?, FALSE)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountType);
            ps.setString(2, identifier);
            ps.setString(3, code);
            ps.setTimestamp(4, Timestamp.valueOf(LocalDateTime.now().plusMinutes(CODE_VALID_MINUTES)));
            ps.executeUpdate();
            return code;
        } catch (SQLException e) {
            System.err.println("PasswordResetDAO.generateCode: " + e.getMessage());
            return null;
        }
    }

    /** Checks the code is correct, unused, and not expired. Marks it used if valid. */
    public boolean verifyCode(String accountType, String identifier, String enteredCode) {
        String sql = "SELECT id, expires_at, used FROM password_reset_codes "
                + "WHERE account_type = ? AND identifier = ? AND code = ? "
                + "ORDER BY id DESC LIMIT 1";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, accountType);
            ps.setString(2, identifier);
            ps.setString(3, enteredCode);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return false;
                if (rs.getBoolean("used")) return false;
                if (rs.getTimestamp("expires_at").toLocalDateTime().isBefore(LocalDateTime.now())) return false;

                int id = rs.getInt("id");
                markUsed(conn, id);
                return true;
            }
        } catch (SQLException e) {
            System.err.println("PasswordResetDAO.verifyCode: " + e.getMessage());
            return false;
        }
    }

    private void markUsed(Connection conn, int id) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(
                "UPDATE password_reset_codes SET used = TRUE WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
