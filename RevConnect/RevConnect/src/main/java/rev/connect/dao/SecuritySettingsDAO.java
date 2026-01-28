package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.SecuritySettings;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class SecuritySettingsDAO {

    private static final Logger logger = LogManager.getLogger(SecuritySettingsDAO.class);

    public boolean save(SecuritySettings s) {
        String sql = "INSERT INTO security_settings (user_id, security_question, security_answer_hash, password_hint) VALUES (?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE security_question=VALUES(security_question), security_answer_hash=VALUES(security_answer_hash), password_hint=VALUES(password_hint)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, s.getUserId());
            ps.setString(2, s.getSecurityQuestion());
            ps.setString(3, s.getSecurityAnswerHash());
            ps.setString(4, s.getPasswordHint());

            boolean saved = ps.executeUpdate() > 0;
            logger.info("Security settings saved/updated for user {}", s.getUserId());
            return saved;

        } catch (SQLException e) {
            logger.error("Failed to save/update security settings for user {}", s.getUserId(), e);
            throw new RuntimeException("Failed to save security settings", e);
        }
    }

    public boolean forceUpdatePassword(int userId, String newHash) {
        String sql = "UPDATE user SET password_hash=? WHERE user_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, newHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Failed to force update password for user {}", userId, e);
            throw new RuntimeException(e);
        }
    }

    public SecuritySettings getSecuritySettings(int userId) {
        String sql = "SELECT * FROM security_settings WHERE user_id=?";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (java.sql.ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    SecuritySettings s = new SecuritySettings();
                    s.setUserId(rs.getInt("user_id"));
                    s.setSecurityQuestion(rs.getString("security_question"));
                    s.setSecurityAnswerHash(rs.getString("security_answer_hash"));
                    s.setPasswordHint(rs.getString("password_hint"));
                    return s;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to get security settings for user {}", userId, e);
        }
        return null;
    }
}
