package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Comment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CommentDAO {

    private static final Logger logger = LogManager.getLogger(CommentDAO.class);

    public boolean addComment(Comment comment) {
        String sql = "INSERT INTO comment (post_id, user_id, content) VALUES (?,?,?)";

        logger.debug("Attempting to add comment for postId={}, userId={}",
                comment.getPostId(), comment.getUserId());

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, comment.getPostId());
            ps.setInt(2, comment.getUserId());
            ps.setString(3, comment.getContent());

            boolean success = ps.executeUpdate() > 0;

            if (success) {
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        comment.setCommentId(rs.getInt(1));
                    }
                }
                logger.info("Comment added successfully for postId={}", comment.getPostId());
            }

            return success;

        } catch (SQLException e) {
            logger.error("Error adding comment for postId={}, userId={}",
                    comment.getPostId(), comment.getUserId(), e);
            throw new RuntimeException("Failed to add comment", e);
        }
    }

    public List<Comment> getCommentsWithUser(int postId) {
        String sql = """
                    SELECT c.comment_id, c.content, u.username, c.created_at
                    FROM comment c
                    JOIN user u ON c.user_id = u.user_id
                    WHERE c.post_id = ?
                    ORDER BY c.created_at DESC
                """;

        logger.debug("Fetching comments with username for postId={}", postId);

        List<Comment> comments = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Comment c = new Comment();
                c.setCommentId(rs.getInt("comment_id"));
                c.setContent(rs.getString("content"));
                c.setUsername(rs.getString("username"));
                c.setCreatedAt(rs.getTimestamp("created_at"));
                comments.add(c);
            }

            logger.info("Fetched {} comments with usernames for postId={}",
                    comments.size(), postId);

        } catch (SQLException e) {
            logger.error("Error fetching comments with user for postId={}", postId, e);
            throw new RuntimeException("Failed to fetch comments with user", e);
        }

        return comments;
    }

    public boolean deleteComment(int commentId, int userId) {
        String sql = "DELETE FROM comment WHERE comment_id = ? AND user_id = ?";

        logger.debug("Attempting to delete commentId={} by userId={}", commentId, userId);

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, commentId);
            ps.setInt(2, userId);

            boolean deleted = ps.executeUpdate() > 0;

            if (deleted) {
                logger.info("Comment deleted successfully. commentId={}, userId={}",
                        commentId, userId);
            } else {
                logger.warn("Delete failed or unauthorized. commentId={}, userId={}",
                        commentId, userId);
            }

            return deleted;

        } catch (SQLException e) {
            logger.error("Error deleting commentId={} by userId={}", commentId, userId, e);
            throw new RuntimeException("Failed to delete comment", e);
        }
    }
}
