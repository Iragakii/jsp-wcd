package com.example.dao;

import com.example.model.Product;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;

/**
 * ProductDAO with JDBC implementation and caching using ConcurrentHashMap
 *
 * Cache Strategy:
 * - ConcurrentHashMap<Integer, Product> is used for thread-safe caching
 * - Read from cache first (O(1) lookup), if not found read from DB and cache it
 * - Update cache on insert/update/delete operations
 * - Cache provides better performance for frequently accessed products
 */
public class ProductDAO {
    private static final String JDBC_URL = "jdbc:mysql://localhost:3306/product_cart_app";
    private static final String JDBC_USER = "root";
    private static final String JDBC_PASSWORD = "password";

    // Thread-safe cache using ConcurrentHashMap
    private static final ConcurrentHashMap<Integer, Product> productCache = new ConcurrentHashMap<>();

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }

    /**
     * Get database connection
     */
    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, JDBC_USER, JDBC_PASSWORD);
    }

    /**
     * Get all products - uses ArrayList for the result list
     * ArrayList is chosen because:
     * - Provides fast random access O(1)
     * - Good for read-heavy operations
     * - Maintains insertion order
     */
    public List<Product> getAllProducts() {
        List<Product> products = new ArrayList<>();
        String sql = "SELECT * FROM products";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                Product product = mapResultSetToProduct(rs);
                products.add(product);
                // Cache the product for future lookups
                productCache.put(product.getId(), product);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return products;
    }

    /**
     * Get product by ID - first check cache, then DB if not found
     * Time complexity: O(1) for cache hit, O(log n) for DB query + O(1) cache put
     */
    public Product getProductById(int id) {
        // First check cache - O(1) lookup
        Product cachedProduct = productCache.get(id);
        if (cachedProduct != null) {
            return cachedProduct;
        }

        // If not in cache, read from DB
        String sql = "SELECT * FROM products WHERE id = ?";
        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    Product product = mapResultSetToProduct(rs);
                    // Cache the product for future lookups
                    productCache.put(id, product);
                    return product;
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return null;
    }

    /**
     * Insert new product
     */
    public boolean insertProduct(Product product) {
        String sql = "INSERT INTO products (name, price, description) VALUES (?, ?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setString(3, product.getDescription());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Get generated ID and cache the product
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        product.setId(rs.getInt(1));
                        productCache.put(product.getId(), product);
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Update existing product
     */
    public boolean updateProduct(Product product) {
        String sql = "UPDATE products SET name = ?, price = ?, description = ? WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, product.getName());
            stmt.setDouble(2, product.getPrice());
            stmt.setString(3, product.getDescription());
            stmt.setInt(4, product.getId());

            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Update cache
                productCache.put(product.getId(), product);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Delete product by ID
     */
    public boolean deleteProduct(int id) {
        String sql = "DELETE FROM products WHERE id = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();
            if (rowsAffected > 0) {
                // Remove from cache
                productCache.remove(id);
                return true;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    /**
     * Helper method to map ResultSet to Product object
     */
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product product = new Product();
        product.setId(rs.getInt("id"));
        product.setName(rs.getString("name"));
        product.setPrice(rs.getDouble("price"));
        product.setDescription(rs.getString("description"));
        return product;
    }

    /**
     * Clear cache (useful for testing or cache invalidation)
     */
    public void clearCache() {
        productCache.clear();
    }

    /**
     * Get cache size (for monitoring)
     */
    public int getCacheSize() {
        return productCache.size();
    }
}
