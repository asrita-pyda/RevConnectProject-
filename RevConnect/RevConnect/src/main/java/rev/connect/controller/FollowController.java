package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.User;
import rev.connect.service.FollowService;

import java.util.Scanner;

public class FollowController {

    private static final Logger logger = LogManager.getLogger(FollowController.class);
    private final FollowService followService;
    private final Scanner scanner;

    public FollowController(FollowService followService, Scanner scanner) {
        this.followService = followService;
        this.scanner = scanner;
    }

    public FollowController() {
        this(new FollowService(), new Scanner(System.in));
    }

    public void follow(User user) {
        try {
            logger.info("Enter User ID to follow: ");
            int followingId = Integer.parseInt(scanner.nextLine().trim());

            followService.followUser(user.getUserId(), followingId);
            logger.info("Now following user {}", followingId);

        } catch (NumberFormatException e) {
            logger.warn("Invalid User ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not follow user: {}", e.getMessage());
        }
    }

    public void unfollow(User user) {
        try {
            logger.info("Enter User ID to unfollow: ");
            int followingId = Integer.parseInt(scanner.nextLine().trim());

            followService.unfollowUser(user.getUserId(), followingId);
            logger.info("Unfollowed user {}", followingId);

        } catch (NumberFormatException e) {
            logger.warn("Invalid User ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not unfollow user: {}", e.getMessage());
        }
    }

    public void viewCounts(User user) {
        int followers = followService.getFollowerCount(user.getUserId());
        int following = followService.getFollowingCount(user.getUserId());

        logger.info("Followers: {}", followers);
        logger.info("Following: {}", following);
    }

    public void viewDemographics(User user) {
        logger.info("=== Follower Demographics (by Location) ===");
        java.util.Map<String, Integer> stats = followService.getFollowerDemographics(user.getUserId());
        if (stats.isEmpty()) {
            logger.info("No location data available for followers.");
        } else {
            stats.forEach((loc, count) -> logger.info("{}: {} followers", loc, count));
        }
    }
}
