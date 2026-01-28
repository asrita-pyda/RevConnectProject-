package rev.connect;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.controller.*;
import rev.connect.model.User;

import java.util.Scanner;

public class Main {

    private static final Logger logger = LogManager.getLogger(Main.class);
    private static final Scanner scanner = new Scanner(System.in);

    private static final UserController userController = new UserController(new rev.connect.service.UserService(),
            scanner);
    private static final PostController postController = new PostController(new rev.connect.service.PostService(),
            new rev.connect.service.ProductService(), scanner);
    private static final CommentController commentController = new CommentController(
            new rev.connect.service.CommentService(), scanner);
    private static final LikeController likeController = new LikeController(new rev.connect.service.LikeService(),
            scanner);
    private static final FollowController followController = new FollowController(
            new rev.connect.service.FollowService(), scanner);
    private static final ConnectionRequestController connectionRequestController = new ConnectionRequestController(
            new rev.connect.service.ConnectionRequestService(), scanner);
    private static final ConnectionController connectionController = new ConnectionController(
            new rev.connect.service.ConnectionService(), scanner);
    private static final MessageController messageController = new MessageController(
            new rev.connect.service.MessageService(), scanner);
    private static final NotificationController notificationController = new NotificationController(
            new rev.connect.service.NotificationService(), scanner);
    private static final SecuritySettingsController securityController = new SecuritySettingsController(
            new rev.connect.service.SecuritySettingsService(), scanner);
    private static final ShareController shareController = new ShareController(new rev.connect.service.ShareService(),
            scanner);

    public static void main(String[] args) {
        User loggedInUser = null;

        while (true) {
            logger.info("=== Welcome to RevConnect ===");
            logger.info("1. Sign up");
            logger.info("2. Login");
            logger.info("3. Forgot Password");
            logger.info("4. Exit");
            logger.info("Choose an option:");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    try {
                        loggedInUser = userController.register();
                    } catch (RuntimeException e) {
                        logger.error("Registration failed: {}", e.getMessage());
                    }
                    break;

                case "2":
                    try {
                        loggedInUser = userController.login();
                        if (loggedInUser != null) {
                            logger.info("Login successful! Welcome {}", loggedInUser.getUsername());
                            userMenu(loggedInUser);
                        }
                    } catch (RuntimeException e) {
                        logger.error("Login failed: {}", e.getMessage());
                    }
                    break;

                case "3":
                    userController.forgotPassword();
                    break;

                case "4":
                    logger.info("Exiting application. Goodbye!");
                    rev.connect.config.DBConnection.closeConnection();
                    System.exit(0);

                default:
                    logger.warn("Invalid choice. Try again.");
            }
        }
    }

    private static void userMenu(User user) {
        while (true) {
            logger.info("\n=== Main Menu ===");
            logger.info("1. Posts");
            logger.info("2. Comments");
            logger.info("3. Likes");
            logger.info("4. Follow / Unfollow");
            logger.info("5. Connections");
            logger.info("6. Messages");
            logger.info("7. Notifications");
            logger.info("8. Security Settings");
            logger.info("9. User Actions");
            logger.info("10. Logout");

            String choice = scanner.nextLine().trim();

            try {
                switch (choice) {
                    case "1":
                        postMenu(user);
                        break;
                    case "2":
                        commentMenu(user);
                        break;
                    case "3":
                        likeMenu(user);
                        break;
                    case "4":
                        followMenu(user);
                        break;
                    case "5":
                        connectionMenu(user);
                        break;
                    case "6":
                        messageMenu(user);
                        break;
                    case "7":
                        notificationMenu(user);
                        break;
                    case "8":
                        securityMenu(user);
                        break;
                    case "9":
                        userActionsMenu(user);
                        break;
                    case "10":
                        logger.info("Logged out successfully.");
                        return;
                    default:
                        logger.warn("Invalid choice. Try again.");
                }
            } catch (RuntimeException e) {
                logger.warn("An unexpected error occurred: {}", e.getMessage());
            }
        }
    }

    private static void postMenu(User user) {
        while (true) {
            logger.info("\n=== Post Menu ===");
            logger.info("1. Create Post");
            logger.info("2. Edit Post");
            logger.info("3. View My Posts");
            logger.info("4. View Feed");
            logger.info("5. Delete Post");
            logger.info("6. Tag Product to Post");
            logger.info("7. View Products for Post");
            logger.info("8. Share Post");
            logger.info("9. View Trending");
            logger.info("10. Search Posts by Hashtag");
            logger.info("11. Pin/Unpin Post");
            logger.info("12. View Post Analytics");
            logger.info("13. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    postController.createPost(user);
                    break;
                case "2":
                    postController.editPost(user);
                    break;
                case "3":
                    postController.viewMyPosts(user);
                    break;
                case "4":
                    postController.viewFeed(user);
                    break;
                case "5":
                    postController.deletePost(user);
                    break;
                case "6":
                    postController.tagProduct(user);
                    break;
                case "7":
                    postController.viewProductsForPost();
                    break;
                case "8":
                    shareController.sharePost(user.getUserId());
                    break;
                case "9":
                    postController.viewTrending();
                    break;
                case "10":
                    postController.searchPosts();
                    break;
                case "11":
                    postController.togglePin(user);
                    break;
                case "12":
                    postController.viewAnalytics(user);
                    break;
                case "13":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void commentMenu(User user) {
        while (true) {
            logger.info("\n=== Comment Menu ===");
            logger.info("1. Add Comment");
            logger.info("2. View Comments");
            logger.info("3. Delete Comment");
            logger.info("4. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    commentController.addComment(user);
                    break;
                case "2":
                    commentController.viewComments();
                    break;
                case "3":
                    commentController.deleteComment(user);
                    break;
                case "4":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void likeMenu(User user) {
        while (true) {
            logger.info("\n=== Like Menu ===");
            logger.info("1. Like Post");
            logger.info("2. Unlike Post");
            logger.info("3. Show Like Count");
            logger.info("4. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    likeController.likePost(user);
                    break;
                case "2":
                    likeController.unlikePost(user);
                    break;
                case "3":
                    likeController.showLikeCount();
                    break;
                case "4":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void followMenu(User user) {
        while (true) {
            logger.info("\n=== Follow Menu ===");
            logger.info("1. Follow User");
            logger.info("2. Unfollow User");
            logger.info("3. View Follower/Following Counts");
            logger.info("4. View Follower Demographics");
            logger.info("5. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    followController.follow(user);
                    break;
                case "2":
                    followController.unfollow(user);
                    break;
                case "3":
                    followController.viewCounts(user);
                    break;
                case "4":
                    followController.viewDemographics(user);
                    break;
                case "5":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void connectionMenu(User user) {
        while (true) {
            logger.info("\n=== Connection Menu ===");
            logger.info("1. Send Connection Request");
            logger.info("2. Accept Connection Request");
            logger.info("3. Reject Connection Request");
            logger.info("4. View Pending Requests");
            logger.info("5. View Connections");
            logger.info("6. Remove Connection");
            logger.info("7. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    connectionRequestController.sendRequest(user);
                    break;
                case "2":
                    connectionRequestController.acceptRequest(user);
                    break;
                case "3":
                    connectionRequestController.rejectRequest();
                    break;
                case "4":
                    connectionController.viewPendingRequests(user);
                    break;
                case "5":
                    connectionController.viewConnections(user);
                    break;
                case "6":
                    connectionController.removeConnection(user);
                    break;
                case "7":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void messageMenu(User user) {
        while (true) {
            logger.info("\n=== Message Menu ===");
            logger.info("1. Send Message");
            logger.info("2. View Conversation");
            logger.info("3. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    messageController.sendMessage(user.getUserId());
                    break;
                case "2":
                    messageController.viewConversation(user.getUserId());
                    break;
                case "3":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void notificationMenu(User user) {
        while (true) {
            logger.info("\n=== Notification Menu ===");
            logger.info("1. Show All Notifications");
            logger.info("2. Mark Notification As Read");
            logger.info("3. Show Unread Notifications");
            logger.info("4. Configure Notification Preferences");
            logger.info("5. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    notificationController.showNotifications(user.getUserId());
                    break;
                case "2":
                    notificationController.markNotificationAsRead(user.getUserId());
                    break;
                case "3":
                    notificationController.showUnreadNotifications(user.getUserId());
                    break;
                case "4":
                    notificationController.configurePreferences(user.getUserId());
                    break;
                case "5":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void securityMenu(User user) {
        while (true) {
            logger.info("\n=== Security Menu ===");
            logger.info("1. Change Password");
            logger.info("2. Setup Security Settings");
            logger.info("3. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    securityController.changePassword(user.getUserId());
                    break;
                case "2":
                    securityController.setupSecuritySettings(user.getUserId());
                    break;
                case "3":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }

    private static void userActionsMenu(User user) {
        while (true) {
            logger.info("\n=== User Actions Menu ===");
            logger.info("1. View Profile");
            logger.info("2. Edit Profile");
            logger.info("3. Change Privacy");
            logger.info("4. Search Users");
            logger.info("5. View All Users");
            logger.info("6. Delete Account");
            logger.info("7. Back");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1":
                    userController.viewProfile(user);
                    break;
                case "2":
                    userController.editProfile(user);
                    break;
                case "3":
                    userController.changePrivacy(user);
                    break;
                case "4":
                    userController.searchUsers();
                    break;
                case "5":
                    userController.viewAllUsers();
                    break;
                case "6":
                    userController.deleteAccount(user);
                    return;
                case "7":
                    return;
                default:
                    logger.warn("Invalid choice.");
            }
        }
    }
}
