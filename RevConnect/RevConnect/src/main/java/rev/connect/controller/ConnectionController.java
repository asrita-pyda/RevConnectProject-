package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.UserConnection;
import rev.connect.model.User;
import rev.connect.service.ConnectionService;

import java.util.List;

import java.util.Scanner;

public class ConnectionController {

    private static final Logger logger = LogManager.getLogger(ConnectionController.class);
    private final ConnectionService connectionService;
    private final Scanner scanner;

    
    public ConnectionController(ConnectionService connectionService, Scanner scanner) {
        this.connectionService = connectionService;
        this.scanner = scanner;
    }

    
    public ConnectionController() {
        this(new ConnectionService(), new Scanner(System.in));
    }

    public void viewPendingRequests(User user) {
        List<UserConnection> requests = connectionService.getPendingRequests(user.getUserId());

        if (requests.isEmpty()) {
            logger.info("No pending connection requests");
            return;
        }

        logger.info("=== Pending Connection Requests ===");
        for (UserConnection c : requests) {
            logger.info("Request ID: {} | From User ID: {}", c.getConnectionId(), c.getRequesterId());
        }
    }

    public void viewConnections(User user) {
        List<UserConnection> connections = connectionService.getConnections(user.getUserId());
        if (connections.isEmpty()) {
            logger.info("No connections found");
            return;
        }

        logger.info("=== My Connections ===");
        for (UserConnection c : connections) {
            int otherId = (c.getRequesterId() == user.getUserId()) ? c.getReceiverId() : c.getRequesterId();
            logger.info("Connection ID: {} | Connected with User ID: {}", c.getConnectionId(), otherId);
        }
    }

    public void removeConnection(User user) {
        logger.info("Enter User ID to remove connection with: ");
        try {
            int targetId = Integer.parseInt(scanner.nextLine().trim());
            if (connectionService.removeConnection(user.getUserId(), targetId)) {
                logger.info("Connection removed successfully.");
            } else {
                logger.warn("Failed to remove connection or connection not found.");
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid User ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not remove connection: {}", e.getMessage());
        }
    }
}
