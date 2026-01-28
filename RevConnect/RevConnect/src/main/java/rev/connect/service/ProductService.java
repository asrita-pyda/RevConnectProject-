package rev.connect.service;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.dao.PostDAO;
import rev.connect.dao.ProductDAO;
import rev.connect.model.Post;
import rev.connect.model.Product;

import java.util.List;

public class ProductService {

    private static final Logger logger = LogManager.getLogger(ProductService.class);

    private final ProductDAO productDAO = new ProductDAO();
    private final PostDAO postDAO = new PostDAO();

    public boolean addProductToPost(int postId, String name, String url, int ownerId) {

        logger.info("Adding product to post {} (name={}, ownerId={})", postId, name, ownerId);

        Post post = postDAO.getPostById(postId);
        if (post == null) {
            logger.warn("Post {} not found", postId);
            throw new RuntimeException("Post not found");
        }

        if (post.getUserId() != ownerId) {
            logger.warn("User {} is not the owner of post {}. Tagging blocked.", ownerId, postId);
            throw new RuntimeException("Unauthorized: You don't own this post");
        }

        Product product = new Product();
        product.setPostId(postId);
        product.setName(name);
        product.setUrl(url);

        boolean result = productDAO.addProduct(product);
        logger.info("Product added result={}", result);
        return result;
    }

    public List<Product> getProductsForPost(int postId) {
        logger.info("Fetching products for post {}", postId);

        List<Product> products = productDAO.getProductsForPost(postId);

        if (products.isEmpty()) {
            logger.info("Post ID {} does not exist or has no tagged products", postId);
        }

        return products;
    }
}
