package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.MessageDAO;
import rev.connect.model.Message;

import java.util.List;

public class MessageService {

    private static final Logger logger = LogManager.getLogger(MessageService.class);

    private final MessageDAO dao = new MessageDAO();
    private final rev.connect.dao.UserDAO userDAO = new rev.connect.dao.UserDAO();

    public boolean sendMessage(int senderId, int receiverId, String content) {

        logger.info("User {} sending message to {}", senderId, receiverId);

        if (content == null || content.isBlank()) {
            logger.warn("Empty message blocked from user {}", senderId);
            throw new IllegalArgumentException("Message cannot be empty");
        }

        if (userDAO.getUserById(receiverId) == null) {
            logger.warn("Attempted to send message to non-existent user {}", receiverId);
            throw new RuntimeException("Receiver not found");
        }

        Message m = new Message();
        m.setSenderId(senderId);
        m.setReceiverId(receiverId);
        m.setContent(content);

        boolean result = dao.sendMessage(m);
        logger.info("Message send result={} ({} -> {})", result, senderId, receiverId);
        return result;
    }

    public List<Message> getConversation(int userId, int otherUserId) {
        logger.info("Fetching conversation between {} and {}", userId, otherUserId);
        return dao.getConversation(userId, otherUserId);
    }

    public boolean markAsRead(int receiverId, int senderId) {
        logger.info("Marking messages as read (sender={}, receiver={})", senderId, receiverId);
        return dao.markAsRead(receiverId, senderId);
    }
}
