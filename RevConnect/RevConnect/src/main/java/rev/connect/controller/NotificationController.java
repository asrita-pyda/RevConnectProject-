package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.Notification;
import rev.connect.service.NotificationService;

import java.util.List;
import java.util.Scanner;

public class NotificationController {

    private static final Logger logger = LogManager.getLogger(NotificationController.class);

    private final NotificationService service;
    private final Scanner sc;

    public NotificationController(NotificationService service, Scanner scanner) {
        this.service = service;
        this.sc = scanner;
    }

    public NotificationController() {
        this(new NotificationService(), new Scanner(System.in));
    }

    public void showNotifications(int userId) {
        List<Notification> list = service.getAllNotifications(userId);

        if (list.isEmpty()) {
            logger.info("No notifications for user ID {}", userId);
            return;
        }

        logger.info("=== Notifications ===");
        for (Notification n : list) {
            logger.info("{} | {} | Read: {}",
                    n.getNotificationId(),
                    service.buildMessage(n),
                    n.isRead());
        }
    }

    public void markNotificationAsRead(int userId) {
        List<Notification> notifications = service.getAllNotifications(userId);

        if (notifications.isEmpty()) {
            logger.info("No notifications found");
            return;
        }

        logger.info("=== Your Notifications ===");
        for (Notification n : notifications) {
            logger.info("ID: {} | Type: {} | Read: {}", n.getNotificationId(), n.getType(), n.isRead());
        }

        try {
            logger.info("Enter notification ID to mark as read: ");
            int id = Integer.parseInt(sc.nextLine().trim());

            if (service.markAsRead(id)) {
                logger.info("Notification ID {} marked as read", id);
            } else {
                logger.warn("Notification ID {} not found or already read", id);
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid Notification ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not mark as read: {}", e.getMessage());
        }
    }

    public void showUnreadNotifications(int userId) {
        List<Notification> notifications = service.getUnreadNotifications(userId);
        if (notifications.isEmpty()) {
            logger.info("You have no unread notifications.");
        } else {
            logger.info("Unread Notifications:");
            for (Notification n : notifications) {
                logger.info("ID: {}, Type: {}, Ref: {}", n.getNotificationId(), n.getType(), n.getReferenceId());
            }
            logger.info("Total unread notifications: {}", notifications.size());
        }
    }

    public void configurePreferences(int userId) {
        logger.info("Enable Notifications? (true/false): ");
        try {
            boolean enable = Boolean.parseBoolean(sc.nextLine().trim());
            if (service.toggleNotifications(userId, enable)) {
                logger.info("Notification preference updated: {}", enable ? "Enabled" : "Disabled");
            } else {
                logger.warn("Failed to update preference.");
            }
        } catch (Exception e) {
            logger.warn("Invalid input. Please enter true or false.");
        }
    }
}
