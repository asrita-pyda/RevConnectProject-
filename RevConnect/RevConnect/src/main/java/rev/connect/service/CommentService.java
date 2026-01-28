package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.CommentDAO;
import rev.connect.dao.PostDAO;
import rev.connect.model.Comment;
import rev.connect.model.Post;

import java.util.List;

public class CommentService {

    private static final Logger logger = LogManager.getLogger(CommentService.class);

    private final CommentDAO commentDAO;
    private final PostDAO postDAO;
    private final NotificationService notificationService;

    public CommentService(CommentDAO commentDAO, PostDAO postDAO,
            NotificationService notificationService) {
        this.commentDAO = commentDAO;
        this.postDAO = postDAO;
        this.notificationService = notificationService;
    }

    public CommentService() {
        this(new CommentDAO(), new PostDAO(), new NotificationService());
    }

    public boolean addComment(Comment comment) {

        logger.info("Adding comment for postId={}", comment.getPostId());

        if (comment.getContent() == null || comment.getContent().isBlank()) {
            logger.warn("Empty comment content");
            return false;
        }

        Post post = postDAO.getPostById(comment.getPostId());
        if (post == null) {
            logger.warn("Post {} does not exist. Cannot add comment.", comment.getPostId());
            return false;
        }

        boolean result = commentDAO.addComment(comment);

        if (result) {
            notificationService.notifyComment(
                    comment.getCommentId(),
                    comment.getUserId());
        }

        return result;
    }

    public List<Comment> getCommentsForPostWithUser(int postId) {
        logger.info("Fetching comments with user for postId={}", postId);
        return commentDAO.getCommentsWithUser(postId);
    }

    public boolean deleteComment(int commentId, int userId) {
        return commentDAO.deleteComment(commentId, userId);
    }
}
