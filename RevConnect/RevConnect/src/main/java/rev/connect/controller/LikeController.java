package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.User;
import rev.connect.service.LikeService;

import java.util.Scanner;

public class LikeController {

    private static final Logger logger = LogManager.getLogger(LikeController.class);
    private final LikeService likeService;
    private final Scanner scanner;

    public LikeController(LikeService likeService, Scanner scanner) {
        this.likeService = likeService;
        this.scanner = scanner;
    }

    public LikeController() {
        this(new LikeService(), new Scanner(System.in));
    }

    public void likePost(User user) {
        try {
            logger.info("Enter Post ID to like: ");
            int postId = Integer.parseInt(scanner.nextLine().trim());

            if (likeService.likePost(user.getUserId(), postId)) {
                logger.info("Post liked successfully");
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not like post: {}", e.getMessage());
        }
    }

    public void unlikePost(User user) {
        try {
            logger.info("Enter Post ID to unlike: ");
            int postId = Integer.parseInt(scanner.nextLine().trim());

            if (likeService.unlikePost(user.getUserId(), postId)) {
                logger.info("Post unliked successfully");
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not unlike post: {}", e.getMessage());
        }
    }

    public void showLikeCount() {
        try {
            logger.info("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine().trim());

            int count = likeService.getLikeCount(postId);
            logger.info("Total Likes: {}", count);
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not retrieve like count: {}", e.getMessage());
        }
    }
}
