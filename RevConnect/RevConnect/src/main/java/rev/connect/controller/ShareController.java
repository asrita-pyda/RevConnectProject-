package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.service.ShareService;
import java.util.Scanner;

public class ShareController {

    private static final Logger logger = LogManager.getLogger(ShareController.class);
    private final ShareService service;
    private final Scanner sc;

    public ShareController(ShareService service, Scanner scanner) {
        this.service = service;
        this.sc = scanner;
    }

    public ShareController() {
        this(new ShareService(), new Scanner(System.in));
    }

    public void sharePost(int userId) {
        try {
            logger.info("Enter Post ID to share: ");
            int postId = Integer.parseInt(sc.nextLine().trim());

            boolean shared = service.sharePost(postId, userId);
            if (shared) {
                logger.info("Post {} shared successfully!", postId);
            } else {
                logger.warn("Could not share Post {}", postId);
            }

        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not share post: {}", e.getMessage());
        }
    }
}
