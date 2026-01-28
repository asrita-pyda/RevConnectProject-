package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.UserConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ConnectionDAO {

    private static final Logger logger = LogManager.getLogger(ConnectionDAO.class);

    public boolean createConnection(int user1, int user2) {
        try (Connection conn = DBConnection.getConnection()) {
            return createConnection(conn, user1, user2);
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create connection", e);
        }
    }

    public boolean createConnection(Connection conn, int user1, int user2) {

        String sql = """
                    INSERT INTO connection (requester_id, receiver_id, status)
                    VALUES (?, ?, 'ACCEPTED')
                """;

        logger.debug("Creating connection between user {} and user {}", user1, user2);

        try (PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, user1);
            ps.setInt(2, user2);

            boolean created = ps.executeUpdate() > 0;

            if (created) {
                logger.info("Connection created between user {} and {}", user1, user2);
            }

            return created;
        } catch (SQLException e) {
            logger.error("Failed to create connection between user {} and user {}", user1, user2, e);
            throw new RuntimeException("Failed to create connection", e);
        }
    }

    public List<UserConnection> getPendingRequests(int userId) {
        
        String sql = "SELECT * FROM connection_request WHERE receiver_id = ? AND status = 'PENDING'";

        logger.debug("Fetching pending connection requests for userId={}", userId);

        List<UserConnection> requests = new ArrayList<>();

        try (java.sql.Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                UserConnection c = new UserConnection();
                
                c.setConnectionId(rs.getInt("request_id"));
                c.setRequesterId(rs.getInt("sender_id"));
                c.setReceiverId(rs.getInt("receiver_id"));
                c.setStatus(rs.getString("status"));
                c.setCreatedAt(rs.getTimestamp("created_at"));
                requests.add(c);
            }

            logger.info("Found {} pending connection requests for userId={}", requests.size(), userId);

        } catch (SQLException e) {
            logger.error("Failed to fetch pending requests for userId={}", userId, e);
            throw new RuntimeException("Failed to fetch pending requests", e);
        }

        return requests;
    }

    public List<UserConnection> getConnections(int userId) {
        String sql = "SELECT * FROM connection WHERE (requester_id = ? OR receiver_id = ?) AND status = 'ACCEPTED'";
        List<UserConnection> connections = new ArrayList<>();
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                UserConnection c = new UserConnection();
                c.setConnectionId(rs.getInt("connection_id"));
                c.setRequesterId(rs.getInt("requester_id"));
                c.setReceiverId(rs.getInt("receiver_id"));
                c.setStatus(rs.getString("status"));
                c.setCreatedAt(rs.getTimestamp("created_at"));
                connections.add(c);
            }
        } catch (SQLException e) {
            logger.error("Failed to fetch connections for user {}", userId, e);
            throw new RuntimeException(e);
        }
        return connections;
    }

    public boolean removeConnection(int userId, int targetId) {
        
        String sql = "DELETE FROM connection WHERE (requester_id=? AND receiver_id=?) OR (requester_id=? AND receiver_id=?)";
        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ps.setInt(2, targetId);
            ps.setInt(3, targetId);
            ps.setInt(4, userId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Error removing connection between {} and {}", userId, targetId, e);
            throw new RuntimeException(e);
        }
    }
}
