package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.SecuritySettingsDAO;
import rev.connect.model.SecuritySettings;

public class SecuritySettingsService {

    private static final Logger logger = LogManager.getLogger(SecuritySettingsService.class);

    private final SecuritySettingsDAO dao = new SecuritySettingsDAO();

    public boolean changePassword(int userId, String oldPassword, String newPassword) {
        logger.info("User {} attempting password change", userId);

        rev.connect.dao.UserDAO userDAO = new rev.connect.dao.UserDAO();
        rev.connect.model.User user = userDAO.getUserById(userId);

        if (user == null) {
            logger.warn("User {} not found", userId);
            return false;
        }

        if (!org.mindrot.jbcrypt.BCrypt.checkpw(oldPassword, user.getPasswordHash())) {
            logger.warn("Old password verification failed for user {}", userId);
            return false;
        }

        String newHash = org.mindrot.jbcrypt.BCrypt.hashpw(newPassword,
                org.mindrot.jbcrypt.BCrypt.gensalt());

        boolean result = dao.forceUpdatePassword(userId, newHash);
        logger.info("Password change result={}", result);
        return result;
    }

    public boolean saveSecuritySettings(int userId, String question, String answerHash, String passwordHint) {
        SecuritySettings s = new SecuritySettings();
        s.setUserId(userId);
        s.setSecurityQuestion(question);
        s.setSecurityAnswerHash(answerHash);
        s.setPasswordHint(passwordHint);

        logger.info("Saving security settings for user {}", userId);
        return dao.save(s);
    }

}
