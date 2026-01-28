package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Profile;

import java.sql.*;

public class ProfileDAO {

    private static final Logger logger = LogManager.getLogger(ProfileDAO.class);

    public boolean createProfile(Profile profile) {
        String sql = "INSERT INTO profile (user_id, name, bio, profile_pic_path, location, website, is_verified) VALUES(?,?,?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, profile.getUserId());
            ps.setString(2, profile.getName());
            ps.setString(3, profile.getBio());
            ps.setString(4, profile.getProfilePicPath());
            ps.setString(5, profile.getLocation());
            ps.setString(6, profile.getWebsite());
            ps.setBoolean(7, profile.isVerified());

            boolean created = ps.executeUpdate() > 0;
            logger.info("Profile created for userId={}", profile.getUserId());
            return created;

        } catch (SQLException e) {
            logger.error("Failed to create profile for userId={}", profile.getUserId(), e);
            throw new RuntimeException(e);
        }
    }

    public boolean updateProfile(Profile profile) {
        String sql = "UPDATE profile SET name=?, bio=?, profile_pic_path=?, location=?, website=?, is_verified=? WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, profile.getName());
            ps.setString(2, profile.getBio());
            ps.setString(3, profile.getProfilePicPath());
            ps.setString(4, profile.getLocation());
            ps.setString(5, profile.getWebsite());
            ps.setBoolean(6, profile.isVerified());
            ps.setInt(7, profile.getUserId());

            boolean updated = ps.executeUpdate() > 0;
            logger.info("Profile updated for userId={}", profile.getUserId());
            return updated;

        } catch (SQLException e) {
            logger.error("Failed to update profile for userId={}", profile.getUserId(), e);
            throw new RuntimeException(e);
        }
    }

    public Profile getProfileByUserId(int userId) {
        String sql = "SELECT * FROM profile WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Profile(
                        rs.getInt("profile_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("bio"),
                        rs.getString("profile_pic_path"),
                        rs.getString("location"),
                        rs.getString("website"),
                        rs.getBoolean("is_verified"));
            }

        } catch (SQLException e) {
            logger.error("Failed to fetch profile for userId={}", userId, e);
            throw new RuntimeException(e);
        }
        return null;
    }
}
