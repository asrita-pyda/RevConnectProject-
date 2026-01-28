package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Post;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PostDAO {

    private static final Logger logger = LogManager.getLogger(PostDAO.class);

    public boolean createPost(Post post) {
        String sql = "INSERT INTO post (user_id, content, is_promotional, image_path, scheduled_time) VALUES (?,?,?,?,?)";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, post.getUserId());
            ps.setString(2, post.getContent());
            ps.setBoolean(3, post.isPromotional());
            ps.setString(4, post.getImagePath());
            ps.setTimestamp(5, post.getScheduledTime());

            int affectedRows = ps.executeUpdate();
            if (affectedRows == 0)
                return false;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    post.setPostId(rs.getInt(1));
            }

            logger.info("Post created: postId={}, userId={}", post.getPostId(), post.getUserId());
            return true;

        } catch (SQLException e) {
            logger.error("Failed to create post for user {}", post.getUserId(), e);
            throw new RuntimeException("Failed to create post", e);
        }
    }

    public boolean updatePost(Post post) {
        String sql = "UPDATE post SET content=?, is_promotional=?, image_path=?, scheduled_time=?, updated_at=CURRENT_TIMESTAMP WHERE post_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, post.getContent());
            ps.setBoolean(2, post.isPromotional());
            ps.setString(3, post.getImagePath());
            ps.setTimestamp(4, post.getScheduledTime());
            ps.setInt(5, post.getPostId());

            boolean updated = ps.executeUpdate() > 0;
            logger.info("Post updated: postId={}", post.getPostId());
            return updated;

        } catch (SQLException e) {
            logger.error("Failed to update post {}", post.getPostId(), e);
            throw new RuntimeException("Failed to update post", e);
        }
    }

    public Post getPostById(int postId) {
        String sql = "SELECT * FROM post WHERE post_id=?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next())
                    return mapResultSetToPost(rs);
            }

        } catch (SQLException e) {
            logger.error("Failed to fetch post {}", postId, e);
            throw new RuntimeException("Failed to get post by id", e);
        }
        return null;
    }

    public List<Post> getPostsByUser(int userId) {
        String sql = "SELECT * FROM post WHERE user_id=? ORDER BY is_pinned DESC, created_at DESC";
        List<Post> posts = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    posts.add(mapResultSetToPost(rs));
            }

            logger.debug("Fetched {} posts for user {}", posts.size(), userId);

        } catch (SQLException e) {
            logger.error("Failed to fetch posts for user {}", userId, e);
            throw new RuntimeException("Failed to get posts by user", e);
        }
        return posts;
    }

    public boolean updatePinStatus(int postId, boolean isPinned) {
        String sql = "UPDATE post SET is_pinned=? WHERE post_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setBoolean(1, isPinned);
            ps.setInt(2, postId);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            logger.error("Failed to update pin status for post {}", postId, e);
            throw new RuntimeException(e);
        }
    }

    public boolean deletePost(int postId) {
        String sql = "DELETE FROM post WHERE post_id=?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, postId);
            boolean deleted = ps.executeUpdate() > 0;
            logger.info("Post deleted: postId={}", postId);
            return deleted;

        } catch (SQLException e) {
            logger.error("Failed to delete post {}", postId, e);
            throw new RuntimeException("Failed to delete post", e);
        }
    }

    public List<Post> getFeed(int userId) {
        String sql = """
                    SELECT DISTINCT p.*
                    FROM post p
                    WHERE (p.user_id = ?
                       OR p.user_id IN (
                           SELECT CASE WHEN c.requester_id=? THEN c.receiver_id ELSE c.requester_id END
                           FROM connection c
                           WHERE (c.requester_id=? OR c.receiver_id=?) AND c.status='ACCEPTED'
                       )
                       OR p.user_id IN (
                           SELECT following_id FROM follow WHERE follower_id=?
                       ))
                       AND (p.scheduled_time IS NULL OR p.scheduled_time <= CURRENT_TIMESTAMP)
                    ORDER BY p.created_at DESC
                """;

        List<Post> posts = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            for (int i = 1; i <= 5; i++)
                ps.setInt(i, userId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    posts.add(mapResultSetToPost(rs));
            }

            logger.debug("Feed size for user {} = {}", userId, posts.size());

        } catch (SQLException e) {
            logger.error("Failed to fetch feed for user {}", userId, e);
            throw new RuntimeException("Failed to fetch feed", e);
        }

        return posts;
    }

    public List<Post> getPostAnalytics(int userId) {
        String sql = """
                    SELECT p.*, COALESCE(l.like_count,0) AS like_count, COALESCE(c.comment_count,0) AS comment_count
                    FROM post p
                    LEFT JOIN (SELECT post_id, COUNT(*) AS like_count FROM like_table GROUP BY post_id) l
                        ON p.post_id = l.post_id
                    LEFT JOIN (SELECT post_id, COUNT(*) AS comment_count FROM comment GROUP BY post_id) c
                        ON p.post_id = c.post_id
                    WHERE p.user_id = ?
                    ORDER BY p.created_at DESC
                """;

        List<Post> posts = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next())
                    posts.add(mapResultSetToPost(rs));
            }
        } catch (SQLException e) {
            logger.error("Failed to fetch post analytics for user {}", userId, e);
            throw new RuntimeException(e);
        }
        return posts;
    }

    public void incrementViews(int postId) {
        String sql = "UPDATE post SET views = views + 1 WHERE post_id=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, postId);
            ps.executeUpdate();
        } catch (SQLException e) {
            logger.error("Failed to increment views for post {}", postId, e);
        }
    }

    public List<Post> getTrendingPosts() {
        String sql = """
                    SELECT p.*, COALESCE(l.like_count,0) AS like_count, COALESCE(c.comment_count,0) AS comment_count
                    FROM post p
                    LEFT JOIN (SELECT post_id, COUNT(*) AS like_count FROM like_table GROUP BY post_id) l
                        ON p.post_id = l.post_id
                    LEFT JOIN (SELECT post_id, COUNT(*) AS comment_count FROM comment GROUP BY post_id) c
                        ON p.post_id = c.post_id
                    WHERE (p.scheduled_time IS NULL OR p.scheduled_time <= CURRENT_TIMESTAMP)
                    ORDER BY (COALESCE(l.like_count,0)+COALESCE(c.comment_count,0)) DESC
                    LIMIT 10
                """;

        List<Post> posts = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next())
                posts.add(mapResultSetToPost(rs));
            logger.debug("Fetched {} trending posts", posts.size());

        } catch (SQLException e) {
            logger.error("Failed to fetch trending posts", e);
            throw new RuntimeException("Failed to fetch trending posts", e);
        }
        return posts;
    }

    public List<Post> getPostsByHashtag(String hashtag) {
        String cleanTag = hashtag.startsWith("#") ? hashtag.substring(1) : hashtag;
        String sql = """
                    SELECT p.*
                    FROM post p
                    JOIN post_hashtag ph ON p.post_id = ph.post_id
                    JOIN hashtag h ON ph.hashtag_id = h.hashtag_id
                    WHERE h.tag_name = ?
                    AND (p.scheduled_time IS NULL OR p.scheduled_time <= CURRENT_TIMESTAMP)
                    ORDER BY p.created_at DESC
                """;
        List<Post> posts = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, cleanTag);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                posts.add(mapResultSetToPost(rs));
        } catch (SQLException e) {
            logger.error("Failed to fetch posts by hashtag {}", hashtag, e);
            throw new RuntimeException(e);
        }
        return posts;
    }

    private Post mapResultSetToPost(ResultSet rs) throws SQLException {
        Post p = new Post();
        p.setPostId(rs.getInt("post_id"));
        p.setUserId(rs.getInt("user_id"));
        p.setContent(rs.getString("content"));
        p.setPromotional(rs.getBoolean("is_promotional"));
        p.setImagePath(rs.getString("image_path"));
        p.setScheduledTime(rs.getTimestamp("scheduled_time"));
        p.setCreatedAt(rs.getTimestamp("created_at"));
        p.setUpdatedAt(rs.getTimestamp("updated_at"));
        try {
            p.setViews(rs.getInt("views"));
        } catch (SQLException e) {
            p.setViews(0);
        }
        try {
            p.setPinned(rs.getBoolean("is_pinned"));
        } catch (SQLException e) {
            p.setPinned(false);
        }

        if (columnExists(rs, "like_count"))
            p.setLikeCount(rs.getInt("like_count"));
        if (columnExists(rs, "comment_count"))
            p.setCommentCount(rs.getInt("comment_count"));

        return p;
    }

    private boolean columnExists(ResultSet rs, String columnName) {
        try {
            rs.findColumn(columnName);
            return true;
        } catch (SQLException e) {
            return false;
        }
    }
}
