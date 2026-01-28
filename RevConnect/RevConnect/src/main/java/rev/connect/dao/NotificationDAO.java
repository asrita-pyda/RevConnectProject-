package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Notification;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class NotificationDAO {

    private static final Logger logger = LogManager.getLogger(NotificationDAO.class);

    public boolean createNotification(Notification n) {
        String sql = "INSERT INTO notification (user_id, type, reference_id) VALUES (?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, n.getUserId());
            ps.setString(2, n.getType());
            ps.setInt(3, n.getReferenceId());

            boolean result = ps.executeUpdate() > 0;
            logger.info("Notification created for user {} | type={}", n.getUserId(), n.getType());
            return result;

        } catch (SQLException e) {
            logger.error("Failed to create notification for user {}", n.getUserId(), e);
            throw new RuntimeException("Failed to create notification", e);
        }
    }

    public List<Notification> getAllNotifications(int userId) {
        String sql = "SELECT * FROM notification WHERE user_id = ? ORDER BY created_at DESC";
        List<Notification> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Notification n = new Notification();
                n.setNotificationId(rs.getInt("notification_id"));
                n.setUserId(rs.getInt("user_id"));
                n.setType(rs.getString("type"));
                n.setReferenceId(rs.getInt("reference_id"));
                n.setRead(rs.getBoolean("is_read"));
                n.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(n);
            }

            logger.debug("Fetched {} notifications for user {}", list.size(), userId);

        } catch (SQLException e) {
            logger.error("Failed to fetch notifications for user {}", userId, e);
            throw new RuntimeException("Failed to fetch notifications", e);
        }
        return list;
    }

    public List<Notification> getUnreadNotifications(int userId) {
        String sql = "SELECT * FROM notification WHERE user_id=? AND is_read=false ORDER BY created_at DESC";
        List<Notification> list = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Notification n = new Notification();
                n.setNotificationId(rs.getInt("notification_id"));
                n.setUserId(rs.getInt("user_id"));
                n.setType(rs.getString("type"));
                n.setReferenceId(rs.getInt("reference_id"));
                n.setRead(rs.getBoolean("is_read"));
                n.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(n);
            }

            logger.debug("Fetched {} unread notifications for user {}", list.size(), userId);

        } catch (SQLException e) {
            logger.error("Failed to fetch unread notifications for user {}", userId, e);
            throw new RuntimeException("Failed to fetch unread notifications", e);
        }

        return list;
    }

    public boolean markAsRead(int notificationId) {
        String sql = "UPDATE notification SET is_read = true WHERE notification_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, notificationId);
            boolean result = ps.executeUpdate() > 0;
            logger.info("Marked notification {} as read", notificationId);
            return result;

        } catch (SQLException e) {
            logger.error("Failed to mark notification {} as read", notificationId, e);
            throw new RuntimeException("Failed to mark notification as read", e);
        }
    }

    public boolean shouldNotifyUser(int userId) {
        String sql = "SELECT notifications_enabled FROM user WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {

                boolean result = rs.next() && rs.getBoolean("notifications_enabled");
                logger.debug("shouldNotifyUser {} = {}", userId, result);
                return result;
            }

        } catch (SQLException e) {

            logger.warn("Failed to check notification preference (assuming TRUE) for user {}", userId);
            return true;
        }
    }

    public int getPostOwnerForLike(int postId) {
        String sql = "SELECT user_id FROM post WHERE post_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                int owner = rs.next() ? rs.getInt("user_id") : -1;
                logger.debug("Post {} owner = {}", postId, owner);
                return owner;
            }

        } catch (SQLException e) {
            logger.error("Failed to get post owner for like, postId={}", postId, e);
            throw new RuntimeException("Failed to get post owner for like", e);
        }
    }

    public int getPostOwnerForComment(int commentId) {
        String sql = """
                    SELECT p.user_id
                    FROM comment c
                    JOIN post p ON c.post_id = p.post_id
                    WHERE c.comment_id = ?
                """;

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            try (ResultSet rs = ps.executeQuery()) {
                int owner = rs.next() ? rs.getInt("user_id") : -1;
                logger.debug("Comment {} post owner = {}", commentId, owner);
                return owner;
            }

        } catch (SQLException e) {
            logger.error("Failed to get post owner for comment, commentId={}", commentId, e);
            throw new RuntimeException("Failed to get post owner for comment", e);
        }
    }

}
