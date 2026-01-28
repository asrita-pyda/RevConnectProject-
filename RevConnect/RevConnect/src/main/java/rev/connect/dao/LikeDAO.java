package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LikeDAO {

    private static final Logger logger = LogManager.getLogger(LikeDAO.class);

    public boolean likePost(int postId, int userId) {
        String sql = "INSERT INTO like_table (post_id, user_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            boolean result = ps.executeUpdate() > 0;
            logger.info("User {} liked post {}", userId, postId);
            return result;

        } catch (SQLException e) {
            if (e.getSQLState() != null && e.getSQLState().startsWith("23")) {
                logger.warn("Duplicate like attempt: user {} post {}", userId, postId);
                return false;
            }
            logger.error("Failed to like post {} by user {}", postId, userId, e);
            throw new RuntimeException("Failed to like post", e);
        }
    }

    public boolean unlikePost(int postId, int userId) {
        String sql = "DELETE FROM like_table WHERE post_id = ? AND user_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, userId);

            boolean result = ps.executeUpdate() > 0;
            logger.info("User {} unliked post {}", userId, postId);
            return result;

        } catch (SQLException e) {
            logger.error("Failed to unlike post {} by user {}", postId, userId, e);
            throw new RuntimeException("Failed to unlike post", e);
        }
    }

    public boolean hasUserLiked(int userId, int postId) {
        String sql = "SELECT 1 FROM like_table WHERE user_id=? AND post_id=?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ps.setInt(2, postId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean result = rs.next();
                logger.debug("hasUserLiked: user {} post {} = {}", userId, postId, result);
                return result;
            }

        } catch (SQLException e) {
            logger.error("Failed to check like for user {} post {}", userId, postId, e);
            throw new RuntimeException("Failed to check if user liked post", e);
        }
    }

    public boolean postExists(int postId) {
        String sql = "SELECT 1 FROM post WHERE post_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check post existence", e);
        }
    }

    public int getLikeCount(int postId) {
        String sql = "SELECT COUNT(*) FROM like_table WHERE post_id=?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                int count = rs.next() ? rs.getInt(1) : 0;
                logger.debug("Like count for post {} = {}", postId, count);
                return count;
            }

        } catch (SQLException e) {
            logger.error("Failed to get like count for post {}", postId, e);
            throw new RuntimeException("Failed to get like count", e);
        }
    }

}
