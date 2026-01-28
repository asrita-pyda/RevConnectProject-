package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.NotificationDAO;
import rev.connect.model.Notification;

import java.util.List;

public class NotificationService {

    private static final Logger logger = LogManager.getLogger(NotificationService.class);

    private final NotificationDAO dao = new NotificationDAO();

    public List<Notification> getUnreadNotifications(int userId) {
        logger.info("Fetching unread notifications for user {}", userId);
        return dao.getUnreadNotifications(userId);
    }

    public List<Notification> getAllNotifications(int userId) {
        logger.info("Fetching all notifications for user {}", userId);
        return dao.getAllNotifications(userId);
    }

    public boolean markAsRead(int notificationId) {
        logger.info("Marking notification {} as read", notificationId);
        return dao.markAsRead(notificationId);
    }

    public String buildMessage(Notification n) {
        return switch (n.getType()) {
            case "LIKE" -> "Someone liked your post (Post ID: " + n.getReferenceId() + ")";
            case "COMMENT" -> "Someone commented on your post (Post ID: " + n.getReferenceId() + ")";
            case "FOLLOW" -> "You have a new follower";
            case "CONNECTION" -> "You received a connection update";
            case "SHARE" -> "Your post was shared (Post ID: " + n.getReferenceId() + ")";
            default -> "New notification";
        };
    }

    public boolean shouldNotifyUser(int userId) {
        return dao.shouldNotifyUser(userId);
    }

    public boolean toggleNotifications(int userId, boolean enable) {

        rev.connect.dao.UserDAO userDAO = new rev.connect.dao.UserDAO();
        return userDAO.toggleNotificationPreference(userId, enable);
    }

    public void notify(int userId, String type, int referenceId) {

        logger.info("Attempting to notify user {} (type={}, ref={})", userId, type, referenceId);

        if (!dao.shouldNotifyUser(userId)) {
            logger.info("Notifications disabled for user {}", userId);
            return;
        }

        Notification n = new Notification();
        n.setUserId(userId);
        n.setType(type);
        n.setReferenceId(referenceId);

        dao.createNotification(n);
        logger.info("Notification created: userId={}, type={}, ref={}", userId, type, referenceId);
    }

    public void notifyLike(int postId, int likerId) {
        int ownerId = dao.getPostOwnerForLike(postId);
        if (ownerId != -1 && ownerId != likerId) {
            notify(ownerId, "LIKE", postId);
        }
    }

    public void notifyComment(int commentId, int commenterId) {
        int ownerId = dao.getPostOwnerForComment(commentId);
        if (ownerId != -1 && ownerId != commenterId) {
            notify(ownerId, "COMMENT", commentId);
        }
    }

    public void notifyFollow(int followedUserId, int followerId) {

        if (followedUserId == followerId)
            return;

        notify(followedUserId, "FOLLOW", followerId);
    }

    public void notifyShare(int postId, int sharerId) {
        int ownerId = dao.getPostOwnerForLike(postId);
        if (ownerId != -1 && ownerId != sharerId) {
            notify(ownerId, "SHARE", postId);
        }
    }

    public void notifyConnectionRequest(int senderId, int receiverId) {
        notify(receiverId, "CONNECTION", senderId);
    }
}
