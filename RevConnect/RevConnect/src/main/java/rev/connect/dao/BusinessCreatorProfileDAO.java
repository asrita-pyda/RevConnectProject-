package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.BusinessCreatorProfile;

import java.sql.*;

public class BusinessCreatorProfileDAO {

    private static final Logger logger = LogManager.getLogger(BusinessCreatorProfileDAO.class);

    public boolean createProfile(BusinessCreatorProfile profile) {
        String sql = "INSERT INTO business_creator_profile (user_id, category, detailed_bio, address, contact_info, business_hours) VALUES(?,?,?,?,?,?)";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, profile.getUserId());
            ps.setString(2, profile.getCategory());
            ps.setString(3, profile.getDetailedBio());
            ps.setString(4, profile.getAddress());
            ps.setString(5, profile.getContactInfo());
            ps.setString(6, profile.getBusinessHours());

            boolean created = ps.executeUpdate() > 0;
            logger.info("Business/Creator Profile created for userId={}", profile.getUserId());
            return created;

        } catch (SQLException e) {
            logger.error("Failed to create business profile for userId={}", profile.getUserId(), e);
            throw new RuntimeException(e);
        }
    }

    public boolean updateProfile(BusinessCreatorProfile profile) {
        String sql = "UPDATE business_creator_profile SET category=?, detailed_bio=?, address=?, contact_info=?, business_hours=? WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, profile.getCategory());
            ps.setString(2, profile.getDetailedBio());
            ps.setString(3, profile.getAddress());
            ps.setString(4, profile.getContactInfo());
            ps.setString(5, profile.getBusinessHours());
            ps.setInt(6, profile.getUserId());

            boolean updated = ps.executeUpdate() > 0;
            logger.info("Business/Creator Profile updated for userId={}", profile.getUserId());
            return updated;

        } catch (SQLException e) {
            logger.error("Failed to update business profile for userId={}", profile.getUserId(), e);
            throw new RuntimeException(e);
        }
    }

    public BusinessCreatorProfile getProfileByUserId(int userId) {
        String sql = "SELECT * FROM business_creator_profile WHERE user_id=?";

        try (Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new BusinessCreatorProfile(
                        rs.getInt("bc_profile_id"),
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getString("detailed_bio"),
                        rs.getString("address"),
                        rs.getString("contact_info"),
                        rs.getString("business_hours"));
            }

        } catch (SQLException e) {
            logger.error("Failed to fetch business profile for userId={}", userId, e);
            throw new RuntimeException(e);
        }
        return null;
    }
}
