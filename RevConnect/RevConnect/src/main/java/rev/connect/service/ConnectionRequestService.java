package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.dao.ConnectionRequestDAO;

import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionRequestService {

    private static final Logger logger = LogManager.getLogger(ConnectionRequestService.class);

    private final ConnectionRequestDAO requestDAO;
    private final ConnectionService connectionService;
    private final rev.connect.dao.UserDAO userDAO;
    private final NotificationService notificationService;

    public ConnectionRequestService(ConnectionRequestDAO requestDAO,
            ConnectionService connectionService,
            rev.connect.dao.UserDAO userDAO,
            NotificationService notificationService) {
        this.requestDAO = requestDAO;
        this.connectionService = connectionService;
        this.userDAO = userDAO;
        this.notificationService = notificationService;
    }

    public ConnectionRequestService() {
        this(new ConnectionRequestDAO(), new ConnectionService(), new rev.connect.dao.UserDAO(),
                new NotificationService());
    }

    public boolean sendRequest(int senderId, int receiverId) {
        logger.info("Send connection request from {} to {}", senderId, receiverId);

        if (senderId == receiverId) {
            throw new IllegalArgumentException("Cannot send request to yourself");
        }

        if (userDAO.getUserById(receiverId) == null) {
            logger.warn("Attempted connection request to non-existent user {}", receiverId);
            throw new RuntimeException("Receiver not found");
        }

        if (requestDAO.isRequestExists(senderId, receiverId)) {
            logger.warn("Duplicate request blocked");
            return false;
        }

        boolean result = requestDAO.sendRequest(senderId, receiverId);
        if (result) {
            notificationService.notifyConnectionRequest(senderId, receiverId);
        }
        return result;
    }

    public boolean acceptRequest(int requestId, int senderId, int receiverId) {
        logger.info("Accepting requestId={} between {} and {}", requestId, senderId, receiverId);

        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);

            boolean updated = requestDAO.updateStatus(conn, requestId, "ACCEPTED");
            boolean connected = connectionService.createConnection(conn, senderId, receiverId);

            if (updated && connected) {
                conn.commit();
                logger.info("Connection established successfully");
                return true;
            }

            conn.rollback();
            logger.warn("Transaction rolled back");
            return false;

        } catch (SQLException e) {
            logger.error("Accept request failed", e);
            throw new RuntimeException("Failed to accept request", e);
        }
    }

    public boolean rejectRequest(int requestId) {
        logger.info("Rejecting requestId={}", requestId);
        return requestDAO.updateStatus(requestId, "REJECTED");
    }
}
