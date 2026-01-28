package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.ShareDAO;

public class ShareService {

    private static final Logger logger = LogManager.getLogger(ShareService.class);
    private final ShareDAO dao = new ShareDAO();
    private final NotificationService notificationService = new NotificationService();

    public boolean sharePost(int postId, int userId) {
        logger.info("User {} attempting to share post {}", userId, postId);
        boolean result = dao.sharePost(postId, userId);
        if (result) {
            notificationService.notifyShare(postId, userId);
            logger.info("Post {} successfully shared by user {}", postId, userId);
        } else {
            logger.warn("Failed to share post {} by user {}", postId, userId);
        }
        return result;
    }
}
