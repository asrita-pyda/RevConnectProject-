package rev.connect.dao;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ConnectionRequestDAO {

    private static final Logger logger = LogManager.getLogger(ConnectionRequestDAO.class);

    public boolean isRequestExists(int senderId, int receiverId) {

        String sql = """
            SELECT 1
            FROM connection_request
            WHERE sender_id = ?
              AND receiver_id = ?
              AND status = 'PENDING'
        """;

        logger.debug("Checking if connection request exists: sender={}, receiver={}",
                senderId, receiverId);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);

            boolean exists = ps.executeQuery().next();

            logger.debug("Connection request exists: {}", exists);
            return exists;

        } catch (SQLException e) {
            logger.error("Failed to check request existence: sender={}, receiver={}",
                    senderId, receiverId, e);
            throw new RuntimeException("Failed to check request existence", e);
        }
    }


    public boolean sendRequest(int senderId, int receiverId) {

        String sql = """
            INSERT INTO connection_request (sender_id, receiver_id)
            VALUES (?, ?)
        """;

        logger.debug("Sending connection request: sender={}, receiver={}",
                senderId, receiverId);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);

            boolean sent = ps.executeUpdate() > 0;

            if (sent) {
                logger.info("Connection request sent successfully: sender={}, receiver={}",
                        senderId, receiverId);
            }

            return sent;

        } catch (SQLException e) {
            logger.error("Failed to send connection request: sender={}, receiver={}",
                    senderId, receiverId, e);
            throw new RuntimeException("Failed to send connection request", e);
        }
    }


    public boolean updateStatus(int requestId, String status) {

        String sql = "UPDATE connection_request SET status=? WHERE request_id=?";

        logger.debug("Updating connection request status: requestId={}, status={}",
                requestId, status);

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, requestId);

            boolean updated = ps.executeUpdate() > 0;

            if (updated) {
                logger.info("Connection request {} updated to status={}", requestId, status);
            }

            return updated;

        } catch (SQLException e) {
            logger.error("Failed to update request status: requestId={}, status={}",
                    requestId, status, e);
            throw new RuntimeException("Failed to update request status", e);
        }
    }


    public boolean updateStatus(Connection conn, int requestId, String status)
            throws SQLException {

        String sql = "UPDATE connection_request SET status=? WHERE request_id=?";

        logger.debug("Transactional update of requestId={} to status={}", requestId, status);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, status);
            ps.setInt(2, requestId);

            boolean updated = ps.executeUpdate() > 0;

            if (updated) {
                logger.info("Transactional request update successful: requestId={}, status={}",
                        requestId, status);
            }

            return updated;
        }
    }
}
