package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.mindrot.jbcrypt.BCrypt;
import rev.connect.service.SecuritySettingsService;

import java.util.Scanner;

public class SecuritySettingsController {

    private static final Logger logger = LogManager.getLogger(SecuritySettingsController.class);

    private final SecuritySettingsService service;
    private final Scanner sc;

    public SecuritySettingsController(SecuritySettingsService service, Scanner scanner) {
        this.service = service;
        this.sc = scanner;
    }

    public SecuritySettingsController() {
        this(new SecuritySettingsService(), new Scanner(System.in));
    }

    public void changePassword(int userId) {
        logger.info("Old password: ");
        String oldPass = sc.nextLine().trim();

        logger.info("New password: ");
        String newPass = sc.nextLine().trim();

        if (service.changePassword(userId, oldPass, newPass)) {
            logger.info("Password updated successfully.");
        } else {
            logger.warn("Incorrect old password or update failed.");
        }
    }

    public void setupSecuritySettings(int userId) {
        logger.info("Setup security question: ");
        String question = sc.nextLine().trim();

        logger.info("Answer (will be hashed): ");
        String answer = sc.nextLine().trim();
        String answerHash = BCrypt.hashpw(answer, BCrypt.gensalt());

        logger.info("Password hint: ");
        String hint = sc.nextLine().trim();

        if (service.saveSecuritySettings(userId, question, answerHash, hint)) {
            logger.info("Security settings saved successfully.");
        } else {
            logger.warn("Failed to save security settings.");
        }
    }

}
