package za.ac.spu.smartq.dao;

import za.ac.spu.smartq.db.DBConnection;
import za.ac.spu.smartq.model.User;
import za.ac.spu.smartq.util.PasswordUtil;

import java.sql.*;

public class UserDAO {

    /** Registers a new user. Password is hashed before storage. Returns the generated userID, or -1 on failure. */
    public int register(User user) {
        String sql = "INSERT INTO User (firstName, lastName, idNumber, email, phoneNumber, password, serviceType) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, user.getFirstName());
            ps.setString(2, user.getLastName());
            ps.setString(3, user.getIdNumber());
            ps.setString(4, user.getEmail());
            ps.setString(5, user.getPhoneNumber());
            ps.setString(6, PasswordUtil.hash(user.getPassword()));
            ps.setString(7, user.getServiceType());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) return keys.getInt(1);
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.register: " + e.getMessage());
        }
        return -1;
    }

    /** Verifies login credentials against the stored salted hash. Returns the User on success, null on failure. */
    public User login(String email, String password) {
        String sql = "SELECT * FROM User WHERE email = ? AND status = 'Active'";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    User u = mapRow(rs);
                    if (PasswordUtil.verify(password, u.getPassword())) return u;
                }
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.login: " + e.getMessage());
        }
        return null;
    }

    public boolean emailExists(String email) {
        String sql = "SELECT userID FROM User WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.emailExists: " + e.getMessage());
            return false;
        }
    }

    public User findByEmail(String email) {
        String sql = "SELECT * FROM User WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findByEmail: " + e.getMessage());
        }
        return null;
    }

    public User findById(int userID) {
        String sql = "SELECT * FROM User WHERE userID = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userID);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return mapRow(rs);
            }
        } catch (SQLException e) {
            System.err.println("UserDAO.findById: " + e.getMessage());
        }
        return null;
    }

    public boolean updatePassword(String email, String plainNewPassword) {
        String sql = "UPDATE User SET password = ? WHERE email = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, PasswordUtil.hash(plainNewPassword));
            ps.setString(2, email);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("UserDAO.updatePassword: " + e.getMessage());
            return false;
        }
    }

    private User mapRow(ResultSet rs) throws SQLException {
        User u = new User();
        u.setUserID(rs.getInt("userID"));
        u.setFirstName(rs.getString("firstName"));
        u.setLastName(rs.getString("lastName"));
        u.setIdNumber(rs.getString("idNumber"));
        u.setEmail(rs.getString("email"));
        u.setPhoneNumber(rs.getString("phoneNumber"));
        u.setPassword(rs.getString("password"));
        u.setServiceType(rs.getString("serviceType"));
        Date reg = rs.getDate("registrationDate");
        if (reg != null) u.setRegistrationDate(reg.toLocalDate());
        u.setStatus(rs.getString("status"));
        return u;
    }
}
