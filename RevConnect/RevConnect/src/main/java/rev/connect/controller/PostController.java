package rev.connect.controller;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.model.Post;
import rev.connect.model.Product;
import rev.connect.model.User;
import rev.connect.service.PostService;
import rev.connect.service.ProductService;

import java.util.List;
import java.util.Scanner;

public class PostController {

    private static final Logger logger = LogManager.getLogger(PostController.class);

    private final PostService postService;
    private final ProductService productService;
    private final Scanner scanner;

    public PostController(PostService postService, ProductService productService, Scanner scanner) {
        this.postService = postService;
        this.productService = productService;
        this.scanner = scanner;
    }

    public PostController() {
        this(new PostService(), new ProductService(), new Scanner(System.in));
    }

    public void createPost(User user) {
        logger.info("Enter content: ");
        String content = scanner.nextLine();

        Post post = new Post();
        post.setUserId(user.getUserId());
        post.setContent(content);
        post.setPromotional(false);
        post.setScheduledTime(null);

        if (postService.createPost(post))
            logger.info("Post created successfully.");
        else
            logger.warn("Failed to create post.");
    }

    public void editPost(User user) {
        logger.info("Enter Post ID to edit: ");
        int postId;
        try {
            postId = Integer.parseInt(scanner.nextLine());
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a numeric ID.");
            return;
        }

        Post post;
        try {
            post = postService.getUserPosts(user.getUserId())
                    .stream()
                    .filter(p -> p.getPostId() == postId)
                    .findFirst()
                    .orElse(null);
        } catch (RuntimeException e) {
            logger.warn("Could not retrieve post: {}", e.getMessage());
            return;
        }

        if (post == null) {
            logger.warn("Post not found");
            return;
        }

        logger.info("Enter new content: ");
        String content = scanner.nextLine();
        post.setContent(content);

        if (postService.updatePost(post, user.getUserId()))
            logger.info("Post updated successfully.");
        else
            logger.warn("Failed to update post.");
    }

    public void viewMyPosts(User user) {
        List<Post> posts = postService.getUserPosts(user.getUserId());
        logger.info("=== My Posts ===");
        for (Post p : posts) {
            logger.info("{} | {}", p.getPostId(), p.getContent());
        }
    }

    public void viewFeed(User user) {
        List<Post> feed = postService.getFeed(user.getUserId());
        if (feed.isEmpty()) {
            logger.info("Your feed is empty");
            return;
        }

        logger.info("=== Your Feed ===");
        for (Post p : feed) {
            logger.info("Post ID: {} | User ID: {} | {} | {}", p.getPostId(), p.getUserId(), p.getContent(),
                    p.getCreatedAt());
        }
    }

    public void deletePost(User user) {
        logger.info("Enter Post ID to delete: ");
        try {
            int postId = Integer.parseInt(scanner.nextLine());
            if (postService.deletePost(postId, user.getUserId()))
                logger.info("Post deleted successfully.");
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not delete post: {}", e.getMessage());
        }
    }

    public void tagProduct(User user) {
        logger.info("Enter Post ID: ");
        try {
            int postId = Integer.parseInt(scanner.nextLine().trim());

            Post post = postService.getUserPosts(user.getUserId()).stream()
                    .filter(p -> p.getPostId() == postId)
                    .findFirst().orElse(null);

            if (post == null) {
                logger.warn("Post not found or you are not the owner of this post.");
                return;
            }

            logger.info("Enter Product Name: ");
            String name = scanner.nextLine().trim();

            logger.info("Enter Product URL: ");
            String url = scanner.nextLine().trim();

            if (productService.addProductToPost(postId, name, url, user.getUserId())) {
                logger.info("Product tagged successfully.");
            } else {
                logger.warn("Failed to tag product.");
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a numeric ID.");
        } catch (RuntimeException e) {
            logger.warn("Could not tag product: {}", e.getMessage());
        }
    }

    public void viewProductsForPost() {
        try {
            logger.info("Enter Post ID: ");
            int postId = Integer.parseInt(scanner.nextLine().trim());

            List<Product> products = productService.getProductsForPost(postId);
            if (products.isEmpty()) {
                logger.info("No products tagged for this post");
                return;
            }

            logger.info("=== Products for Post ID {} ===", postId);
            for (Product p : products) {
                logger.info("{} | {} | {}", p.getProductId(), p.getName(), p.getUrl());
            }
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a valid numeric ID.");
        } catch (Exception e) {
            logger.warn("Could not retrieve products: {}", e.getMessage());
        }
    }

    public void viewTrending() {
        logger.info("=== Trending Posts ===");
        List<Post> posts = postService.getTrendingPosts();
        if (posts.isEmpty())
            logger.info("No trending posts.");
        else
            posts.forEach(p -> logger.info("{} | {}", p.getContent(), p.getPostId()));

        logger.info("\n=== Trending Hashtags ===");
        List<String> tags = postService.getTrendingHashtags();
        if (tags.isEmpty())
            logger.info("No trending hashtags.");
        else
            tags.forEach(logger::info);
    }

    public void searchPosts() {
        logger.info("Enter hashtag to search (e.g. tech): ");
        String hashtag = scanner.nextLine().trim();
        List<Post> posts = postService.searchPostsByHashtag(hashtag);

        if (posts.isEmpty()) {
            logger.info("No posts found for hashtag #{}", hashtag);
            return;
        }

        logger.info("=== Posts with #{} ===", hashtag);
        for (Post p : posts) {
            logger.info("Post ID: {} | User ID: {} | {}", p.getPostId(), p.getUserId(), p.getContent());
        }
    }

    public void togglePin(User user) {
        logger.info("Enter Post ID to toggle pin: ");
        int postId;
        try {
            postId = Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            logger.warn("Invalid Post ID. Please enter a numeric ID.");
            return;
        }

        Post post = postService.getUserPosts(user.getUserId()).stream()
                .filter(p -> p.getPostId() == postId)
                .findFirst().orElse(null);

        if (post == null) {
            logger.warn("Post not found.");
            return;
        }

        if (post.isPinned()) {
            if (postService.unpinPost(postId, user.getUserId()))
                logger.info("Post unpinned.");
        } else {
            if (postService.pinPost(postId, user.getUserId()))
                logger.info("Post pinned.");
        }
    }

    public void viewAnalytics(User user) {
        List<Post> posts = postService.getPostAnalytics(user.getUserId());
        if (posts.isEmpty()) {
            logger.info("No posts to show analytics for.");
            return;
        }

        logger.info("=== Post Analytics ===");
        logger.info(String.format("%-5s | %-30s | %-5s | %-5s | %-5s", "ID", "Content", "Likes", "Comms", "Views"));
        for (Post p : posts) {
            logger.info(String.format("%-5d | %-30.30s | %-5d | %-5d | %-5d",
                    p.getPostId(),
                    p.getContent(),
                    p.getLikeCount(),
                    p.getCommentCount(),
                    p.getViews()));
        }
    }
}
