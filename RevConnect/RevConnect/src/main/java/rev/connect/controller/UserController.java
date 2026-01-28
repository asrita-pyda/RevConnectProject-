package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.User;
import rev.connect.service.UserService;
import java.util.Scanner;

public class UserController {

    private static final Logger logger = LogManager.getLogger(UserController.class);

    private final UserService userService;
    private final Scanner scanner;

    public UserController(UserService userService, Scanner scanner) {
        this.userService = userService;
        this.scanner = scanner;
    }

    public UserController() {
        this(new UserService(), new Scanner(System.in));
    }

    public User register() {
        logger.info("=== Register ===");

        logger.info("Email: ");
        String email = scanner.nextLine().trim();

        logger.info("Username: ");
        String username = scanner.nextLine().trim();

        logger.info("Password: ");
        String password = scanner.nextLine();

        logger.info("Role (PERSONAL/CREATOR/BUSINESS): ");
        String role = scanner.nextLine().trim().toUpperCase();

        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        user.setPasswordHash(password);
        user.setRole(role);

        if (userService.register(user)) {
            logger.info("Registration successful.");
            User registeredUser = userService.login(email, password);

            logger.info("Do you want to set up your profile now? (YES/NO)");
            String choice = scanner.nextLine().trim();
            if ("YES".equalsIgnoreCase(choice)) {
                setupProfile(registeredUser);
            }
            return registeredUser;
        }

        logger.warn("Registration failed. Please try again with different credentials.");
        return null;
    }

    public User login() {
        logger.info("=== Login ===");

        logger.info("Email: ");
        String email = scanner.nextLine().trim();

        logger.info("Password: ");
        String password = scanner.nextLine();

        try {
            User user = userService.login(email, password);
            if (user != null) {
                logger.info("Welcome, {}", user.getUsername());
                return user;
            }
        } catch (RuntimeException e) {
            logger.warn("Login failed: {}", e.getMessage());
        }
        return null;
    }

    public void forgotPassword() {
        logger.info("=== Forgot Password ===");
        logger.info("Enter Email: ");
        String email = scanner.nextLine().trim();

        User user = userService.searchUsers(email).stream().filter(u -> u.getEmail().equals(email)).findFirst()
                .orElse(null);
        if (user == null) {
            logger.warn("User not found.");
            return;
        }

        rev.connect.dao.SecuritySettingsDAO securityDAO = new rev.connect.dao.SecuritySettingsDAO();
        rev.connect.model.SecuritySettings settings = securityDAO.getSecuritySettings(user.getUserId());

        if (settings == null) {
            logger.warn("No security settings found for this user. Cannot recover password.");
            return;
        }

        logger.info("Security Question: {}", settings.getSecurityQuestion());
        logger.info("Answer: ");
        String answer = scanner.nextLine().trim();

        if (org.mindrot.jbcrypt.BCrypt.checkpw(answer, settings.getSecurityAnswerHash())) {
            logger.info("Authentication successful.");
            logger.info("Enter New Password: ");
            String newPass = scanner.nextLine();
            String newHash = org.mindrot.jbcrypt.BCrypt.hashpw(newPass,
                    org.mindrot.jbcrypt.BCrypt.gensalt());

            securityDAO.forceUpdatePassword(user.getUserId(), newHash);
            logger.info("Password reset successful.");
        } else {
            logger.warn("Incorrect answer.");
            logger.info("Hint: {}", settings.getPasswordHint());
        }
    }

    public boolean deleteAccount(User loggedInUser) {

        logger.warn("User {} requested account deletion", loggedInUser.getUserId());

        logger.info("CONFIRMATION REQUIRED: Type YES to delete account");
        String confirm = scanner.nextLine().trim().toUpperCase();

        if (!"YES".equals(confirm)) {
            logger.info("Account deletion cancelled by user {}", loggedInUser.getUserId());
            return false;
        }

        try {
            boolean deleted = userService.deleteAccount(loggedInUser.getUserId());

            if (deleted) {
                logger.info("Account deleted successfully for user {}", loggedInUser.getUserId());
                return true;
            } else {
                logger.warn("Account deletion failed. Please try again later.");
                return false;
            }
        } catch (RuntimeException e) {
            logger.warn("Could not delete account: {}", e.getMessage());
            return false;
        }
    }

    public void viewProfile(User loggedInUser) {
        logger.info("Viewing profile for userId={}", loggedInUser.getUserId());

        User user = userService.getUser(loggedInUser.getUserId());
        if (user == null) {
            logger.warn("User not found for userId={}", loggedInUser.getUserId());
            return;
        }

        rev.connect.model.Profile profile = userService.getUserProfile(loggedInUser.getUserId());
        rev.connect.model.BusinessCreatorProfile businessProfile = null;

        if (!"PERSONAL".equalsIgnoreCase(user.getRole())) {
            businessProfile = userService.getBusinessProfile(loggedInUser.getUserId());
        }

        logger.info("\n===== USER PROFILE =====");
        logger.info("Username : {}", user.getUsername());
        logger.info("Email    : {}", user.getEmail());
        logger.info("Role     : {}", user.getRole());
        logger.info("Private  : {}", user.isPrivate());
        logger.info("Created  : {}", user.getCreatedAt());

        if (profile != null) {
            logger.info("Name     : {}", profile.getName());
            logger.info("Bio      : {}", profile.getBio());
            logger.info("Location : {}", profile.getLocation());
            logger.info("Website  : {}", profile.getWebsite());
            logger.info("Verified : {}", profile.isVerified() ? "YES" : "NO");
        } else {
            logger.info("No basic profile set up.");
        }

        if (businessProfile != null) {
            logger.info("----- Business Details -----");
            logger.info("Category      : {}", businessProfile.getCategory());
            logger.info("Address       : {}", businessProfile.getAddress());
            logger.info("Contact Info  : {}", businessProfile.getContactInfo());
            logger.info("Business Hours: {}", businessProfile.getBusinessHours());
            logger.info("Detailed Bio  : {}", businessProfile.getDetailedBio());
        }
    }

    public void setupProfile(User user) {
        logger.info("=== Setup Profile ===");

        logger.info("Enter Name (or press Enter to skip): ");
        String name = scanner.nextLine().trim();

        logger.info("Enter Bio: ");
        String bio = scanner.nextLine().trim();

        logger.info("Enter Location: ");
        String location = scanner.nextLine().trim();

        logger.info("Enter Website: ");
        String website = scanner.nextLine().trim();

        rev.connect.model.Profile profile = new rev.connect.model.Profile();
        profile.setUserId(user.getUserId());
        profile.setName(name);
        profile.setBio(bio);
        profile.setLocation(location);
        profile.setWebsite(website);

        profile.setProfilePicPath("default.png");

        userService.createUserProfile(profile);
        logger.info("Basic profile created.");

        if (!"PERSONAL".equalsIgnoreCase(user.getRole())) {
            logger.info("=== Setup Business/Creator Details ===");

            logger.info("Category: ");
            String category = scanner.nextLine().trim();

            logger.info("Address: ");
            String address = scanner.nextLine().trim();

            logger.info("Contact Info: ");
            String contactInfo = scanner.nextLine().trim();

            logger.info("Business Hours: ");
            String businessHours = scanner.nextLine().trim();

            logger.info("Detailed Bio: ");
            String detailedBio = scanner.nextLine().trim();

            rev.connect.model.BusinessCreatorProfile bp = new rev.connect.model.BusinessCreatorProfile();
            bp.setUserId(user.getUserId());
            bp.setCategory(category);
            bp.setAddress(address);
            bp.setContactInfo(contactInfo);
            bp.setBusinessHours(businessHours);
            bp.setDetailedBio(detailedBio);

            userService.createBusinessProfile(bp);
            logger.info("Business profile details added.");
        }
    }

    public void changePrivacy(User loggedInUser) {

        logger.info("Change privacy requested by userId={}", loggedInUser.getUserId());
        logger.info("Enter privacy mode (PUBLIC / PRIVATE):");

        String input = scanner.nextLine().trim().toUpperCase();
        boolean isPrivate;

        if ("PRIVATE".equals(input)) {
            isPrivate = true;
        } else if ("PUBLIC".equals(input)) {
            isPrivate = false;
        } else {
            logger.warn("Invalid privacy option entered");
            return;
        }

        boolean updated = userService.updatePrivacy(loggedInUser.getUserId(), isPrivate);

        if (updated) {
            logger.info("Privacy updated successfully to {}", input);
        } else {
            logger.error("Failed to update privacy for user {}", loggedInUser.getUserId());
        }
    }

    public void searchUsers() {

        logger.info("Enter username or email to search:");
        String keyword = scanner.nextLine().trim();

        try {
            var users = userService.searchUsers(keyword);

            if (users.isEmpty()) {
                logger.info("No users found for '{}'", keyword);
                return;
            }

            logger.info("Search results:");
            users.forEach(u -> logger.info("UserId={} | Username={} | Role={}",
                    u.getUserId(), u.getUsername(), u.getRole()));

        } catch (RuntimeException e) {
            logger.warn("User search failed: {}", e.getMessage());
        }
    }

    public void editProfile(User user) {
        logger.info("=== Edit Profile ===");

        rev.connect.model.Profile profile = userService.getUserProfile(user.getUserId());
        if (profile == null) {
            logger.info("No profile found. Creating new one.");
            setupProfile(user);
            return;
        }

        logger.info("Current Name: " + profile.getName());
        logger.info("Enter New Name (or press Enter to keep): ");
        String name = scanner.nextLine().trim();
        if (!name.isEmpty())
            profile.setName(name);

        logger.info("Current Bio: " + profile.getBio());
        logger.info("Enter New Bio (or press Enter to keep): ");
        String bio = scanner.nextLine().trim();
        if (!bio.isEmpty())
            profile.setBio(bio);

        logger.info("Current Location: " + profile.getLocation());
        logger.info("Enter New Location (or press Enter to keep): ");
        String location = scanner.nextLine().trim();
        if (!location.isEmpty())
            profile.setLocation(location);

        logger.info("Current Website: " + profile.getWebsite());
        logger.info("Enter New Website (or press Enter to keep): ");
        String website = scanner.nextLine().trim();
        if (!website.isEmpty())
            profile.setWebsite(website);

        userService.updateUserProfile(profile);
        logger.info("Basic profile updated.");

        if (!"PERSONAL".equalsIgnoreCase(user.getRole())) {
            rev.connect.model.BusinessCreatorProfile bp = userService.getBusinessProfile(user.getUserId());
            if (bp == null) {
                logger.info("No business profile found. Please setup profile fully.");

            } else {
                logger.info("Edit Business Details? (YES/NO)");
                if ("YES".equalsIgnoreCase(scanner.nextLine().trim())) {
                    logger.info("Current Category: " + bp.getCategory());
                    logger.info("Enter New Category (or press Enter to keep): ");
                    String cat = scanner.nextLine().trim();
                    if (!cat.isEmpty())
                        bp.setCategory(cat);

                    logger.info("Current Address: " + bp.getAddress());
                    logger.info("Enter New Address (or press Enter to keep): ");
                    String addr = scanner.nextLine().trim();
                    if (!addr.isEmpty())
                        bp.setAddress(addr);

                    logger.info("Current Contact Info: " + bp.getContactInfo());
                    logger.info("Enter New Contact Info (or press Enter to keep): ");
                    String contact = scanner.nextLine().trim();
                    if (!contact.isEmpty())
                        bp.setContactInfo(contact);

                    logger.info("Current Hours: " + bp.getBusinessHours());
                    logger.info("Enter New Hours (or press Enter to keep): ");
                    String hours = scanner.nextLine().trim();
                    if (!hours.isEmpty())
                        bp.setBusinessHours(hours);

                    logger.info("Current Detailed Bio: " + bp.getDetailedBio());
                    logger.info("Enter New Detailed Bio (or press Enter to keep): ");
                    String dbio = scanner.nextLine().trim();
                    if (!dbio.isEmpty())
                        bp.setDetailedBio(dbio);

                    userService.updateBusinessProfile(bp);
                    logger.info("Business profile updated.");
                }
            }
        }
    }

    public void viewAllUsers() {

        logger.info("Fetching all users");

        try {
            var users = userService.getAllUsers();

            if (users.isEmpty()) {
                logger.info("No users found in system");
                return;
            }

            logger.info("===== ALL USERS =====");
            users.forEach(u -> logger.info(
                    "UserId={} | Username={} | Email={} | Role={} | Private={}",
                    u.getUserId(),
                    u.getUsername(),
                    u.getEmail(),
                    u.getRole(),
                    u.isPrivate()));

        } catch (RuntimeException e) {
            logger.warn("Failed to fetch users: {}", e.getMessage());
        }
    }

}
