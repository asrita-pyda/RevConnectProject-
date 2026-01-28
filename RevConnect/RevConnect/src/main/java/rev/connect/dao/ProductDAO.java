package rev.connect.dao;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import rev.connect.config.DBConnection;
import rev.connect.model.Product;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private static final Logger logger = LogManager.getLogger(ProductDAO.class);

    public boolean addProduct(Product product) {
        String sql = "INSERT INTO PRODUCT (post_id, name, url, created_at) VALUES (?,?,?,CURRENT_TIMESTAMP)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setInt(1, product.getPostId());
            ps.setString(2, product.getName());
            ps.setString(3, product.getUrl());

            int affected = ps.executeUpdate();
            if (affected == 0) return false;

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) product.setProductId(rs.getInt(1));
            }

            logger.info("Product added: productId={}, postId={}", product.getProductId(), product.getPostId());
            return true;

        } catch (SQLException e) {
            logger.error("Failed to add product for post {}", product.getPostId(), e);
            throw new RuntimeException("Failed to add product", e);
        }
    }

    public List<Product> getProductsForPost(int postId) {
        String sql = "SELECT * FROM PRODUCT WHERE post_id=? ORDER BY created_at ASC";
        List<Product> products = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, postId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product p = new Product();
                    p.setProductId(rs.getInt("product_id"));
                    p.setPostId(rs.getInt("post_id"));
                    p.setName(rs.getString("name"));
                    p.setUrl(rs.getString("url"));
                    p.setCreatedAt(rs.getTimestamp("created_at"));
                    products.add(p);
                }
            }

            logger.debug("Fetched {} products for post {}", products.size(), postId);

        } catch (SQLException e) {
            logger.error("Failed to fetch products for post {}", postId, e);
            throw new RuntimeException("Failed to fetch products", e);
        }

        return products;
    }
}
