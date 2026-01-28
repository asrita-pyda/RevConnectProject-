package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    private static final Logger logger = LogManager.getLogger(UserDAO.class);

    public boolean createUser(User user) {
        String sql = "INSERT INTO user (email, username, password_hash, role, is_private) VALUES(?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, user.getEmail().trim());
            ps.setString(2, user.getUsername().trim());
            ps.setString(3, user.getPasswordHash());
            ps.setString(4, user.getRole());
            ps.setBoolean(5, user.isPrivate());

            boolean created = ps.executeUpdate() > 0;
            logger.info("User created: email={}, username={}", user.getEmail(), user.getUsername());
            return created;

        } catch (SQLException e) {
            logger.error("Failed to create user {}", user.getEmail(), e);
            throw new RuntimeException("Failed to create user", e);
        }
    }

    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM user WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            boolean deleted = ps.executeUpdate() > 0;
            logger.info("User deleted: userId={}", userId);
            return deleted;

        } catch (SQLException e) {
            logger.error("Failed to delete user {}", userId, e);
            throw new RuntimeException(e);
        }
    }

    public User getUserById(int userId) {
        String sql = "SELECT * FROM user WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            if (rs.next())
                return mapUser(rs);

        } catch (SQLException e) {
            logger.error("Failed to fetch user {}", userId, e);
            throw new RuntimeException(e);
        }
        return null;
    }

    public User getUserByEmail(String email) {
        String sql = "SELECT * FROM user WHERE email=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, email.trim());
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return mapUser(rs);

        } catch (SQLException e) {
            logger.error("Failed to fetch user by email {}", email, e);
            throw new RuntimeException(e);
        }
        return null;
    }

    public boolean updatePrivacy(int userId, boolean isPrivate) {
        String sql = "UPDATE user SET is_private=? WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setBoolean(1, isPrivate);
            ps.setInt(2, userId);

            boolean updated = ps.executeUpdate() > 0;
            logger.info("Privacy updated for user {} -> {}", userId, isPrivate);
            return updated;

        } catch (SQLException e) {
            logger.error("Failed to update privacy for user {}", userId, e);
            throw new RuntimeException(e);
        }
    }

    public boolean toggleNotificationPreference(int userId, boolean enabled) {
        String sql = "UPDATE user SET notifications_enabled=? WHERE user_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, enabled);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Failed to update notification preference for user {}", userId, e);
            throw new RuntimeException(e);
        }
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT user_id, email, username, role, is_private, notifications_enabled, created_at, updated_at FROM user";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next())
                users.add(mapUser(rs));
            logger.debug("Fetched {} users", users.size());

        } catch (SQLException e) {
            logger.error("Failed to fetch users", e);
            throw new RuntimeException(e);
        }
        return users;
    }

    public List<User> searchUsers(String keyword) {
        String sql = "SELECT user_id, username, email, role, is_private, notifications_enabled, created_at, updated_at FROM user WHERE username LIKE ? OR email LIKE ?";
        List<User> users = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            String search = "%" + keyword.trim() + "%";
            ps.setString(1, search);
            ps.setString(2, search);

            ResultSet rs = ps.executeQuery();
            while (rs.next())
                users.add(mapUser(rs));

            logger.debug("Search '{}' returned {} users", keyword, users.size());

        } catch (SQLException e) {
            logger.error("Failed to search users with keyword {}", keyword, e);
            throw new RuntimeException(e);
        }
        return users;
    }

    private User mapUser(ResultSet rs) throws SQLException {
        User user = new User();
        user.setUserId(rs.getInt("user_id"));
        user.setEmail(rs.getString("email"));
        user.setUsername(rs.getString("username"));
        user.setRole(rs.getString("role"));
        try {
            user.setPrivate(rs.getBoolean("is_private"));
        } catch (SQLException e) {
            user.setPrivate(false);
        }
        try {
            user.setNotificationsEnabled(rs.getBoolean("notifications_enabled"));
        } catch (SQLException e) {
            user.setNotificationsEnabled(true);
        }
        user.setCreatedAt(rs.getTimestamp("created_at"));
        user.setUpdatedAt(rs.getTimestamp("updated_at"));

        if (columnExists(rs, "password_hash")) {
            user.setPasswordHash(rs.getString("password_hash"));
        }
        return user;
    }

    private boolean columnExists(ResultSet rs, String columnName) {
        try {
            rs.findColumn(columnName);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}
