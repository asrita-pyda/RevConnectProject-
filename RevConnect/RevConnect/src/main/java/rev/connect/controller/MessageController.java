package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.Message;
import rev.connect.service.MessageService;

import java.util.List;
import java.util.Scanner;

public class MessageController {

    private static final Logger logger = LogManager.getLogger(MessageController.class);

    private final MessageService service;
    private final Scanner sc;

    public MessageController(MessageService service, Scanner scanner) {
        this.service = service;
        this.sc = scanner;
    }

    public MessageController() {
        this(new MessageService(), new Scanner(System.in));
    }

    public void sendMessage(int senderId) {
        try {
            logger.info("Receiver ID: ");
            int receiverId = Integer.parseInt(sc.nextLine().trim());

            logger.info("Message: ");
            String content = sc.nextLine().trim();
            if (content.isEmpty()) {
                logger.warn("Cannot send empty message");
                return;
            }

            if (service.sendMessage(senderId, receiverId, content)) {
                logger.info("Message sent successfully from user {} to user {}", senderId, receiverId);
            } else {
                logger.warn("Failed to send message from user {} to user {}", senderId, receiverId);
            }

        } catch (NumberFormatException e) {
            logger.warn("Invalid User ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not send message: {}", e.getMessage());
        }
    }

    public void viewConversation(int userId) {
        try {
            logger.info("Chat with user ID: ");
            int otherUser = Integer.parseInt(sc.nextLine().trim());

            List<Message> messages = service.getConversation(userId, otherUser);

            if (messages.isEmpty()) {
                logger.info("No messages yet between user {} and user {}", userId, otherUser);
                return;
            }

            logger.info("=== Conversation ===");
            for (Message m : messages) {
                String sender = m.getSenderId() == userId ? "You" : "User " + m.getSenderId();
                logger.info("{}: {} | Read: {}", sender, m.getContent(), m.isRead());
            }

            service.markAsRead(userId, otherUser);

        } catch (NumberFormatException e) {
            logger.warn("Invalid User ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not retrieve conversation: {}", e.getMessage());
        }
    }
}
