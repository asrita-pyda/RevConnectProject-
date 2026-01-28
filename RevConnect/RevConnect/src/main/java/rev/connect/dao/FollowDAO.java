package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class FollowDAO {

    private static final Logger logger = LogManager.getLogger(FollowDAO.class);

    public boolean follow(int followerId, int followingId) {
        String sql = "INSERT INTO follow (follower_id, following_id) VALUES (?, ?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            boolean result = ps.executeUpdate() > 0;
            logger.info("User {} followed user {}", followerId, followingId);
            return result;

        } catch (SQLException e) {
            logger.error("Failed to follow user {} -> {}", followerId, followingId, e);
            throw new RuntimeException("Failed to follow user", e);
        }
    }

    public boolean unfollow(int followerId, int followingId) {
        String sql = "DELETE FROM follow WHERE follower_id = ? AND following_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            boolean result = ps.executeUpdate() > 0;
            logger.info("User {} unfollowed user {}", followerId, followingId);
            return result;

        } catch (SQLException e) {
            logger.error("Failed to unfollow user {} -> {}", followerId, followingId, e);
            throw new RuntimeException("Failed to unfollow user", e);
        }
    }

    public boolean isFollowing(int followerId, int followingId) {
        String sql = "SELECT 1 FROM follow WHERE follower_id = ? AND following_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, followerId);
            ps.setInt(2, followingId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean result = rs.next();
                logger.debug("isFollowing check: {} -> {} = {}", followerId, followingId, result);
                return result;
            }

        } catch (SQLException e) {
            logger.error("Failed isFollowing check {} -> {}", followerId, followingId, e);
            throw new RuntimeException(e);
        }
    }

    public int getFollowerCount(int userId) {
        String sql = "SELECT COUNT(*) FROM follow WHERE following_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();

            int count = rs.getInt(1);
            logger.debug("Follower count for user {} = {}", userId, count);
            return count;

        } catch (SQLException e) {
            logger.error("Failed to get follower count for user {}", userId, e);
            throw new RuntimeException(e);
        }
    }

    public int getFollowingCount(int userId) {
        String sql = "SELECT COUNT(*) FROM follow WHERE follower_id = ?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            rs.next();

            int count = rs.getInt(1);
            logger.debug("Following count for user {} = {}", userId, count);
            return count;

        } catch (SQLException e) {
            logger.error("Failed to get following count for user {}", userId, e);
            throw new RuntimeException(e);
        }
    }

    public java.util.Map<String, Integer> getFollowerLocations(int userId) {
        String sql = """
                    SELECT p.location, COUNT(f.follower_id) as count
                    FROM follow f
                    JOIN profile p ON f.follower_id = p.user_id
                    WHERE f.following_id = ? AND p.location IS NOT NULL
                    GROUP BY p.location
                """;
        java.util.Map<String, Integer> map = new java.util.HashMap<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString("location"), rs.getInt("count"));
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to fetch follower demographics for user {}", userId, e);
        }
        return map;
    }
}
