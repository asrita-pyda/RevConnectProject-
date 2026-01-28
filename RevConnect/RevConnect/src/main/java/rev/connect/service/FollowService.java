package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.FollowDAO;

public class FollowService {

    private static final Logger logger = LogManager.getLogger(FollowService.class);

    private final FollowDAO followDAO = new FollowDAO();
    private final rev.connect.dao.UserDAO userDAO = new rev.connect.dao.UserDAO();
    private final NotificationService notificationService = new NotificationService();

    public boolean followUser(int followerId, int followingId) {

        logger.info("{} attempting to follow {}", followerId, followingId);

        if (followerId == followingId) {
            throw new IllegalArgumentException("Cannot follow yourself");
        }

        if (userDAO.getUserById(followingId) == null) {
            logger.warn("Attempted to follow non-existent user {}", followingId);
            throw new RuntimeException("User not found");
        }

        if (followDAO.isFollowing(followerId, followingId)) {
            throw new RuntimeException("Already following this user");
        }

        boolean result = followDAO.follow(followerId, followingId);

        if (result) {
            notificationService.notifyFollow(followingId, followerId);
        }

        return result;
    }

    public boolean unfollowUser(int followerId, int followingId) {

        if (!followDAO.isFollowing(followerId, followingId)) {
            throw new RuntimeException("You are not following this user");
        }

        return followDAO.unfollow(followerId, followingId);
    }

    public int getFollowerCount(int userId) {
        return followDAO.getFollowerCount(userId);
    }

    public int getFollowingCount(int userId) {
        return followDAO.getFollowingCount(userId);
    }

    public java.util.Map<String, Integer> getFollowerDemographics(int userId) {
        return followDAO.getFollowerLocations(userId);
    }
}
