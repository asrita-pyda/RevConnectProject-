package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Post;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class ShareDAO {

    private static final Logger logger = LogManager.getLogger(ShareDAO.class);
    private final PostDAO postDAO = new PostDAO();

    public boolean sharePost(int postId, int userId) {
        Post post = postDAO.getPostById(postId);
        if (post == null) {
            logger.warn("Cannot share post {}: post does not exist", postId);
            return false;
        }

        String sql = "INSERT INTO share (post_id, user_id, created_at) VALUES (?, ?, NOW())";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();
            return rows > 0;

        } catch (SQLException e) {
            logger.error("Failed to share post {} by user {}", postId, userId, e);
            throw new RuntimeException("Failed to share post", e);
        }
    }

}
