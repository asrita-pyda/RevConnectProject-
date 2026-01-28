package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.LikeDAO;
import rev.connect.dao.PostDAO;
import rev.connect.model.Post;

public class LikeService {

    private static final Logger logger = LogManager.getLogger(LikeService.class);

    private final LikeDAO likeDAO = new LikeDAO();
    private final PostDAO postDAO = new PostDAO();
    private final NotificationService notificationService = new NotificationService();

    public boolean likePost(int userId, int postId) {

        logger.info("User {} attempting to like post {}", userId, postId);

        Post post = postDAO.getPostById(postId);
        if (post == null) {
            logger.error("Post {} not found", postId);
            throw new RuntimeException("Post does not exist");
        }

        if (likeDAO.hasUserLiked(userId, postId)) {
            logger.warn("User {} already liked post {}", userId, postId);
            throw new RuntimeException("Post already liked");
        }

        boolean result = likeDAO.likePost(postId, userId);

        if (result) {
            notificationService.notifyLike(postId, userId);
        }

        logger.info("Like result={} (userId={}, postId={})", result, userId, postId);
        return result;
    }

    public boolean unlikePost(int userId, int postId) {

        logger.info("User {} attempting to unlike post {}", userId, postId);
        if (!likeDAO.postExists(postId)) {
            throw new RuntimeException("Post does not exist");
        }
        if (!likeDAO.hasUserLiked(userId, postId)) {
            throw new RuntimeException("You have not liked this post");
        }

        return likeDAO.unlikePost(postId, userId);
    }

    public int getLikeCount(int postId) {
        return likeDAO.getLikeCount(postId);
    }
}
