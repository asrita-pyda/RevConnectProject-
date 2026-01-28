package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.PostDAO;
import rev.connect.dao.HashtagDAO;
import rev.connect.model.Post;

import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class PostService {

    private static final Logger logger = LogManager.getLogger(PostService.class);

    private final PostDAO postDAO;
    private final HashtagDAO hashtagDAO;

    public PostService(PostDAO postDAO, HashtagDAO hashtagDAO) {
        this.postDAO = postDAO;
        this.hashtagDAO = hashtagDAO;
    }

    public PostService() {
        this(new PostDAO(), new HashtagDAO());
    }

    public boolean createPost(Post post) {
        logger.info("Creating post for user {}", post.getUserId());

        if (post.getContent() == null || post.getContent().isBlank()) {
            logger.warn("Post creation failed: empty content");
            throw new IllegalArgumentException("Post content cannot be empty");
        }

        boolean result = postDAO.createPost(post);

        if (result) {
            extractAndSaveHashtags(post);
        }

        logger.info("Post creation result={}", result);
        return result;
    }

    private void extractAndSaveHashtags(Post post) {
        if (post.getContent() == null)
            return;

        Pattern pattern = Pattern.compile("#(\\w+)");
        Matcher matcher = pattern.matcher(post.getContent());

        while (matcher.find()) {
            String tag = matcher.group(1);
            try {
                int id = hashtagDAO.getOrCreateHashtag(tag);
                hashtagDAO.addPostHashtag(post.getPostId(), id);
                logger.debug("Linked hashtag #{} to post {}", tag, post.getPostId());
            } catch (Exception e) {
                logger.error("Failed to save hashtag {}", tag, e);
            }
        }
    }

    public boolean updatePost(Post post, int userId) {
        logger.info("User {} attempting to update post {}", userId, post.getPostId());

        Post existing = postDAO.getPostById(post.getPostId());
        if (existing == null) {
            logger.error("Post {} not found", post.getPostId());
            throw new RuntimeException("Post not found");
        }

        if (existing.getUserId() != userId) {
            logger.warn("Unauthorized update attempt by user {}", userId);
            throw new RuntimeException("Not authorized to edit this post");
        }

        boolean updated = postDAO.updatePost(post);
        if (updated) {

            extractAndSaveHashtags(post);
        }
        return updated;
    }

    public List<Post> getUserPosts(int userId) {
        logger.info("Fetching posts for user {}", userId);
        List<Post> posts = postDAO.getPostsByUser(userId);
        enrichPostsWithHashtags(posts);
        for (Post p : posts) {
            postDAO.incrementViews(p.getPostId());
        }
        return posts;
    }

    public List<Post> getFeed(int userId) {
        logger.info("Fetching feed for user {}", userId);
        List<Post> posts = postDAO.getFeed(userId);
        enrichPostsWithHashtags(posts);
        for (Post p : posts) {
            postDAO.incrementViews(p.getPostId());
        }
        return posts;
    }

    private void enrichPostsWithHashtags(List<Post> posts) {
        for (Post p : posts) {
            List<String> tags = hashtagDAO.getHashtagsForPost(p.getPostId());
            p.setHashtags(tags);
        }
    }

    public boolean deletePost(int postId, int userId) {
        logger.info("User {} attempting to delete post {}", userId, postId);

        Post post = postDAO.getPostById(postId);
        if (post == null) {
            logger.error("Post {} not found", postId);
            throw new RuntimeException("Post not found");
        }

        if (post.getUserId() != userId) {
            logger.warn("Unauthorized delete attempt by user {}", userId);
            throw new RuntimeException("Unauthorized");
        }

        return postDAO.deletePost(postId);
    }

    public List<Post> getTrendingPosts() {
        logger.info("Fetching trending posts");
        return postDAO.getTrendingPosts();
    }

    public List<String> getTrendingHashtags() {
        logger.info("Fetching trending hashtags");
        return hashtagDAO.getTrendingHashtags();
    }

    public List<Post> searchPostsByHashtag(String hashtag) {
        logger.info("Searching posts with hashtag #{}", hashtag);
        List<Post> posts = postDAO.getPostsByHashtag(hashtag);
        enrichPostsWithHashtags(posts);
        return posts;
    }

    public boolean pinPost(int postId, int userId) {
        Post post = postDAO.getPostById(postId);
        if (post == null || post.getUserId() != userId) {
            logger.warn("User {} cannot pin post {}", userId, postId);
            return false;
        }
        return postDAO.updatePinStatus(postId, true);
    }

    public boolean unpinPost(int postId, int userId) {
        Post post = postDAO.getPostById(postId);
        if (post == null || post.getUserId() != userId) {
            logger.warn("User {} cannot unpin post {}", userId, postId);
            return false;
        }
        return postDAO.updatePinStatus(postId, false);
    }

    public List<Post> getPostAnalytics(int userId) {

        return postDAO.getPostAnalytics(userId);
    }
}
