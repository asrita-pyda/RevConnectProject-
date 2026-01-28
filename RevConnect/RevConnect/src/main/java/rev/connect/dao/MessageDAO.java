package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MessageDAO {

    private static final Logger logger = LogManager.getLogger(MessageDAO.class);

    public boolean sendMessage(Message m) {
        String sql = "INSERT INTO message (sender_id, receiver_id, content) VALUES (?,?,?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, m.getSenderId());
            ps.setInt(2, m.getReceiverId());
            ps.setString(3, m.getContent());

            boolean result = ps.executeUpdate() > 0;
            logger.info("Message sent from user {} to user {}", m.getSenderId(), m.getReceiverId());
            return result;

        } catch (SQLException e) {
            logger.error("Failed to send message from {} to {}", m.getSenderId(), m.getReceiverId(), e);
            throw new RuntimeException("Failed to send message", e);
        }
    }

    public List<Message> getConversation(int user1, int user2) {
        String sql = """
                    SELECT * FROM message
                    WHERE (sender_id=? AND receiver_id=?)
                       OR (sender_id=? AND receiver_id=?)
                    ORDER BY created_at ASC
                """;

        List<Message> messages = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, user1);
            ps.setInt(2, user2);
            ps.setInt(3, user2);
            ps.setInt(4, user1);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Message m = new Message();
                m.setMessageId(rs.getInt("message_id"));
                m.setSenderId(rs.getInt("sender_id"));
                m.setReceiverId(rs.getInt("receiver_id"));
                m.setContent(rs.getString("content"));
                m.setRead(rs.getBoolean("is_read"));
                m.setCreatedAt(rs.getTimestamp("created_at"));
                messages.add(m);
            }

            logger.debug("Fetched {} messages between user {} and user {}", messages.size(), user1, user2);

        } catch (SQLException e) {
            logger.error("Failed to fetch conversation between user {} and user {}", user1, user2, e);
            throw new RuntimeException("Failed to fetch conversation", e);
        }

        return messages;
    }

    public boolean markAsRead(int receiverId, int senderId) {
        String sql = """
                    UPDATE message
                    SET is_read = true
                    WHERE receiver_id = ?
                      AND sender_id = ?
                      AND is_read = false
                """;

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, receiverId);
            ps.setInt(2, senderId);

            boolean result = ps.executeUpdate() > 0;
            logger.info("Marked messages as read: sender {} -> receiver {}", senderId, receiverId);
            return result;

        } catch (SQLException e) {
            logger.error(
                    "Failed to mark messages as read (receiverId={}, senderId={})",
                    receiverId, senderId, e);
            throw new RuntimeException(
                    "Failed to mark messages as read (receiverId=" + receiverId +
                            ", senderId=" + senderId + ")",
                    e);
        }
    }
}
