package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class HashtagDAO {

    private static final Logger logger = LogManager.getLogger(HashtagDAO.class);

    public int getOrCreateHashtag(String tagName) {

        String cleanTag = tagName.startsWith("#") ? tagName.substring(1) : tagName;
        cleanTag = cleanTag.toLowerCase();

        Integer existingId = getHashtagId(cleanTag);
        if (existingId != null)
            return existingId;

        return createHashtag(cleanTag);
    }

    private Integer getHashtagId(String tagName) {
        String sql = "SELECT hashtag_id FROM hashtag WHERE tag_name=?";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, tagName);
            ResultSet rs = ps.executeQuery();
            if (rs.next())
                return rs.getInt("hashtag_id");

        } catch (SQLException e) {
            logger.error("Error fetching hashtag id for {}", tagName, e);
            throw new RuntimeException(e);
        }
        return null;
    }

    private int createHashtag(String tagName) {
        String sql = "INSERT INTO hashtag (tag_name) VALUES(?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, tagName);
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next())
                    return rs.getInt(1);
            }

        } catch (SQLException e) {
            logger.error("Error creating hashtag {}", tagName, e);
            throw new RuntimeException(e);
        }
        throw new RuntimeException("Failed to create hashtag " + tagName);
    }

    public void addPostHashtag(int postId, int hashtagId) {
        String sql = "INSERT IGNORE INTO post_hashtag (post_id, hashtag_id) VALUES(?,?)";
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ps.setInt(2, hashtagId);
            ps.executeUpdate();

        } catch (SQLException e) {
            logger.error("Error linking post {} to hashtag {}", postId, hashtagId, e);
            throw new RuntimeException(e);
        }
    }

    public List<String> getHashtagsForPost(int postId) {
        String sql = "SELECT h.tag_name FROM hashtag h JOIN post_hashtag ph ON h.hashtag_id = ph.hashtag_id WHERE ph.post_id=?";
        List<String> tags = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, postId);
            ResultSet rs = ps.executeQuery();
            while (rs.next())
                tags.add("#" + rs.getString("tag_name"));

        } catch (SQLException e) {
            logger.error("Error fetching hashtags for post {}", postId, e);
            throw new RuntimeException(e);
        }
        return tags;
    }

    public List<String> getTrendingHashtags() {
        String sql = """
                    SELECT h.tag_name, COUNT(ph.post_id) as count
                    FROM hashtag h
                    JOIN post_hashtag ph ON h.hashtag_id = ph.hashtag_id
                    GROUP BY h.hashtag_id, h.tag_name
                    ORDER BY count DESC
                    LIMIT 10
                """;
        List<String> hashtags = new ArrayList<>();
        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                hashtags.add("#" + rs.getString("tag_name") + " (" + rs.getInt("count") + " posts)");
            }

        } catch (SQLException e) {
            logger.error("Error fetching trending hashtags", e);
            throw new RuntimeException(e);
        }
        return hashtags;
    }
}
