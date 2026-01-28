package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;
import rev.connect.dao.UserDAO;
import rev.connect.model.User;

import java.util.List;

public class UserService {

    private static final Logger logger = LogManager.getLogger(UserService.class);

    private final UserDAO userDAO = new UserDAO();
    private final rev.connect.dao.ProfileDAO profileDAO = new rev.connect.dao.ProfileDAO();
    private final rev.connect.dao.BusinessCreatorProfileDAO businessProfileDAO = new rev.connect.dao.BusinessCreatorProfileDAO();

    public boolean register(User user) {

        logger.info("Registering user with email {}", user.getEmail());

        if (user.getEmail() == null || user.getEmail().isBlank() ||
                user.getPasswordHash() == null || user.getPasswordHash().isBlank() ||
                user.getUsername() == null || user.getUsername().isBlank()) {

            logger.warn("Registration failed: missing required fields");
            throw new IllegalArgumentException("Email, username, and password are required");
        }

        String hashedPassword = BCrypt.hashpw(user.getPasswordHash(), BCrypt.gensalt());
        user.setPasswordHash(hashedPassword);

        boolean result = userDAO.createUser(user);
        logger.info("User registration result={}", result);
        return result;
    }

    public User login(String email, String password) {

        logger.info("Login attempt for email {}", email);

        if (email == null || email.isBlank() || password == null || password.isBlank()) {
            logger.warn("Login failed: empty credentials");
            throw new IllegalArgumentException("Email and password cannot be empty");
        }

        User user = userDAO.getUserByEmail(email.trim());
        if (user == null || !BCrypt.checkpw(password, user.getPasswordHash())) {
            logger.warn("Invalid login attempt for email {}", email);
            throw new RuntimeException("Invalid email or password");
        }

        logger.info("Login successful for userId {}", user.getUserId());
        return user;
    }

    public boolean deleteAccount(int userId) {
        logger.info("Deleting account for userId {}", userId);
        return userDAO.deleteUser(userId);
    }

    public User getUser(int userId) {
        logger.info("Fetching user struct for userId {}", userId);
        return userDAO.getUserById(userId);
    }

    public rev.connect.model.Profile getUserProfile(int userId) {
        return profileDAO.getProfileByUserId(userId);
    }

    public rev.connect.model.BusinessCreatorProfile getBusinessProfile(int userId) {
        return businessProfileDAO.getProfileByUserId(userId);
    }

    public boolean createUserProfile(rev.connect.model.Profile profile) {
        return profileDAO.createProfile(profile);
    }

    public boolean updateUserProfile(rev.connect.model.Profile profile) {
        return profileDAO.updateProfile(profile);
    }

    public boolean createBusinessProfile(rev.connect.model.BusinessCreatorProfile profile) {
        return businessProfileDAO.createProfile(profile);
    }

    public boolean updateBusinessProfile(rev.connect.model.BusinessCreatorProfile profile) {
        return businessProfileDAO.updateProfile(profile);
    }

    public boolean updatePrivacy(int userId, boolean isPrivate) {
        logger.info("Updating privacy for user {}", userId);
        return userDAO.updatePrivacy(userId, isPrivate);
    }

    public List<User> searchUsers(String keyword) {

        logger.info("Searching users with keyword '{}'", keyword);

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Search keyword cannot be empty");
        }

        return userDAO.searchUsers(keyword);
    }

    public List<User> getAllUsers() {

        logger.info("Fetching all users");

        return userDAO.getAllUsers();
    }
}
