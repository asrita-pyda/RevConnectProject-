package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.User;
import rev.connect.service.ConnectionRequestService;

import java.util.Scanner;

public class ConnectionRequestController {

    private static final Logger logger = LogManager.getLogger(ConnectionRequestController.class);
    private final ConnectionRequestService service;
    private final Scanner scanner;

    public ConnectionRequestController(ConnectionRequestService service, Scanner scanner) {
        this.service = service;
        this.scanner = scanner;
    }

    public ConnectionRequestController() {
        this(new ConnectionRequestService(), new Scanner(System.in));
    }

    public void sendRequest(User user) {
        try {
            logger.info("Enter User ID to connect: ");
            int receiverId = Integer.parseInt(scanner.nextLine().trim());

            boolean sent = service.sendRequest(user.getUserId(), receiverId);

            if (sent) {
                logger.info("Connection request sent");
            } else {
                logger.warn("Request already exists");
            }

        } catch (NumberFormatException e) {
            logger.warn("Invalid User ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not send connection request: {}", e.getMessage());
        }
    }

    public void acceptRequest(User user) {
        try {
            logger.info("Enter Request ID: ");
            int requestId = Integer.parseInt(scanner.nextLine().trim());

            logger.info("Enter Sender ID: ");
            int senderId = Integer.parseInt(scanner.nextLine().trim());

            boolean accepted = service.acceptRequest(requestId, senderId, user.getUserId());

            if (accepted) {
                logger.info("Connection accepted");
            } else {
                logger.warn("Failed to accept connection");
            }

        } catch (NumberFormatException e) {
            logger.warn("Invalid input. Please enter valid numeric IDs.");
        } catch (RuntimeException e) {
            logger.warn("Could not accept connection: {}", e.getMessage());
        }
    }

    public void rejectRequest() {
        try {
            logger.info("Enter Request ID: ");
            int requestId = Integer.parseInt(scanner.nextLine().trim());

            if (service.rejectRequest(requestId)) {
                logger.info("Connection rejected");
            } else {
                logger.warn("Request not found");
            }

        } catch (NumberFormatException e) {
            logger.warn("Invalid Request ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not reject connection: {}", e.getMessage());
        }
    }
}
