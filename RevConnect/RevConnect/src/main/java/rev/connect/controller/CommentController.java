package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.Comment;
import rev.connect.model.User;
import rev.connect.service.CommentService;
import java.util.List;
import java.util.Scanner;

public class CommentController {

    private static final Logger logger = LogManager.getLogger(CommentController.class);
    private final CommentService commentService;
    private final Scanner scanner;

    public CommentController(CommentService commentService, Scanner scanner) {
        this.commentService = commentService;
        this.scanner = scanner;
    }

    public CommentController() {
        this(new CommentService(), new Scanner(System.in));
    }

    public void addComment(User user) {
        try {
            logger.info("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine().trim());

            logger.info("Enter comment: ");
            String content = scanner.nextLine();

            if (content.isEmpty()) {
                logger.warn("Comment cannot be empty");
                return;
            }

            Comment comment = new Comment();
            comment.setPostId(postId);
            comment.setUserId(user.getUserId());
            comment.setContent(content);

            boolean success = commentService.addComment(comment);
            if (success) {
                logger.info("Comment added successfully");
            } else {
                logger.warn("Failed to add comment");
            }

        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (Exception e) {
            logger.warn("Could not add comment: {}", e.getMessage());
        }
    }

    public void viewComments() {
        try {
            logger.info("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine().trim());

            List<Comment> comments = commentService.getCommentsForPostWithUser(postId);

            if (comments.isEmpty()) {
                logger.info("No comments yet");
                return;
            }

            logger.info("=== Comments ===");
            for (Comment c : comments) {
                logger.info("{} : {}", c.getUsername(), c.getContent());
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (Exception e) {
            logger.warn("Could not retrieve comments: {}", e.getMessage());
        }
    }

    public void deleteComment(User user) {
        try {
            logger.info("Enter Comment ID to delete: ");
            int commentId = Integer.parseInt(scanner.nextLine().trim());

            boolean deleted = commentService.deleteComment(commentId, user.getUserId());
            logger.info(deleted ? "Comment deleted successfully"
                    : "You can delete only your own comments or comment may not exist");
        } catch (NumberFormatException e) {
            logger.warn("Invalid Comment ID. Please enter a valid numeric ID.");
        } catch (Exception e) {
            logger.warn("Could not delete comment: {}", e.getMessage());
        }
    }
}
