package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.ConnectionDAO;
import rev.connect.model.UserConnection;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

public class ConnectionService {

    private static final Logger logger = LogManager.getLogger(ConnectionService.class);

    private final ConnectionDAO connectionDAO;

    
    public ConnectionService(ConnectionDAO connectionDAO) {
        this.connectionDAO = connectionDAO;
    }

    
    public ConnectionService() {
        this(new ConnectionDAO());
    }

    public List<UserConnection> getPendingRequests(int userId) {
        logger.info("Fetching pending connection requests for userId={}", userId);
        return connectionDAO.getPendingRequests(userId);
    }

    public boolean createConnection(Connection conn, int user1, int user2) throws SQLException {
        logger.info("Service creating connection {} <-> {}", user1, user2);
        return connectionDAO.createConnection(conn, user1, user2);
    }

    
    public boolean createConnection(int user1, int user2) {
        logger.info("Service creating standalone connection {} <-> {}", user1, user2);
        return connectionDAO.createConnection(user1, user2);
    }

    public List<UserConnection> getConnections(int userId) {
        return connectionDAO.getConnections(userId);
    }

    public boolean removeConnection(int userId, int targetId) {
        return connectionDAO.removeConnection(userId, targetId);
    }
}
