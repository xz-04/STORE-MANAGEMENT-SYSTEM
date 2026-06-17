package com.sms.dao; // Updated package

import DBConnection.DBConnection;
import com.sms.model.Product; // Imports the model from the new package
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ProductDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public boolean isIdDuplicate(String id) {
        String sql = "SELECT product_id FROM product WHERE product_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ResultSet rs = ps.executeQuery();
            return rs.next();
        } catch (SQLException e) {
            return false;
        }
    }

    public void insertProduct(Product p) throws SQLException {
        // Exactly 10 question marks here
        String sql = "INSERT INTO Product (product_id, product_name, product_desc, category, brand, standard_price, supplier_id, price_start_date, price_end_date, min_stock) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getProduct_id());
            ps.setString(2, p.getProduct_name());
            ps.setString(3, p.getProduct_desc());
            ps.setString(4, p.getCategory());
            ps.setString(5, p.getBrand());
            ps.setDouble(6, p.getStandard_price());
            ps.setString(7, p.getSupplier_id());
            ps.setString(8, p.getStart_date());
            ps.setString(9, p.getEnd_date());
            ps.setInt(10, p.getMin_stock()); // FIXED: This is now parameter index 10, and no index 11 exists anymore!

            ps.executeUpdate();
        }
    }

    public List<Product> selectAllProducts() throws SQLException {
        List<Product> productList = new ArrayList<>();
        String sql = "SELECT * FROM Product ORDER BY product_id ASC";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Product p = new Product(
                        rs.getString("product_id"),
                        rs.getString("product_name"),
                        rs.getString("product_desc"),
                        rs.getString("category"),
                        rs.getString("brand"),
                        rs.getDouble("standard_price"),
                        rs.getString("supplier_id"),
                        rs.getString("price_start_date"),
                        rs.getString("price_end_date"),
                        rs.getInt("min_stock") // FIXED: Passing exactly 10 parameters to match your new constructor
                );
                productList.add(p);
            }
        }
        return productList;
    }

    public List<Product> searchProducts(String query) throws SQLException {
        List<Product> list = new ArrayList<>();
        // SQL using LIKE for partial matches
        String sql = "SELECT * FROM Product WHERE product_name LIKE ? OR product_id LIKE ? OR brand LIKE ? OR category LIKE ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            String searchTerm = "%" + query + "%";
            ps.setString(1, searchTerm);
            ps.setString(2, searchTerm);
            ps.setString(3, searchTerm);
            ps.setString(4, searchTerm);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Product(
                        rs.getString("product_id"),
                        rs.getString("product_name"),
                        rs.getString("product_desc"),
                        rs.getString("category"),
                        rs.getString("brand"),
                        rs.getDouble("standard_price"),
                        rs.getString("supplier_id"),
                        rs.getString("price_start_date"),
                        rs.getString("price_end_date"),
                        rs.getInt("min_stock") // FIXED: Passing exactly 10 parameters to match your new constructor
                ));
            }
        }
        return list;
    }

    public Product selectProduct(String id) {
        Product p = null;
        String sql = "SELECT * FROM Product WHERE product_id = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    p = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("product_desc"),
                            rs.getString("category"),
                            rs.getString("brand"),
                            rs.getDouble("standard_price"),
                            rs.getString("supplier_id"),
                            rs.getString("price_start_date"),
                            rs.getString("price_end_date"),
                            rs.getInt("min_stock") // FIXED: Passing exactly 10 parameters to match your new constructor
                    );
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return p;
    }

    public boolean updateStockQuantity(String id, int qty) {
        String sql = "UPDATE product SET stock_quantity = stock_quantity + ? WHERE product_id = ?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, qty);
            ps.setString(2, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public void updateProduct(Product p) throws SQLException {
        String sql = "UPDATE Product SET product_name=?, product_desc=?, category=?, brand=?, standard_price=?, supplier_id=?, price_start_date=?, price_end_date=?, min_stock=? WHERE product_id=?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, p.getProduct_name());
            ps.setString(2, p.getProduct_desc());
            ps.setString(3, p.getCategory());
            ps.setString(4, p.getBrand());
            ps.setDouble(5, p.getStandard_price());
            ps.setString(6, p.getSupplier_id());
            ps.setString(7, p.getStart_date());
            ps.setString(8, p.getEnd_date());
            ps.setInt(9, p.getMin_stock());
            ps.setString(10, p.getProduct_id()); // Matches the WHERE product_id=? criteria placement

            ps.executeUpdate();
        }
    }

    public boolean deleteProduct(String id) {
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement("DELETE FROM product WHERE product_id = ?")) {
            ps.setString(1, id);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

// Method 2: Create the transaction record in inventory_transaction table
    public void recordTransaction(String pid, String invId, String type, int qty, String from, String to, String user) throws SQLException {
        String sql = "INSERT INTO inventory_transaction (product_id, inventory_id, transaction_type, quantity, from_location, to_location, date, reference_id) VALUES (?, ?, ?, ?, ?, ?, NOW(), ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pid);
            ps.setString(2, invId);
            ps.setString(3, type);
            ps.setInt(4, qty);
            ps.setString(5, from);
            ps.setString(6, to);
            ps.setString(7, user); // Using user_id as reference_id
            ps.executeUpdate();
        }
    }

    public List<String> getAllSupplierIds() throws SQLException {
        List<String> ids = new ArrayList<>();
        String sql = "SELECT supplier_id FROM supplier";
        try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                ids.add(rs.getString("supplier_id"));
            }
        }
        System.out.println("DEBUG: Found " + ids.size() + " suppliers in database.");
        return ids;
    }

    public List<Product> searchProductsByLocation(String query, String locId) throws SQLException {
        List<Product> list = new ArrayList<>();

        // FIXED: Selecting min_stock from product (p) and fetching location-specific quantity safely via LEFT JOIN
        String sql = "SELECT p.*, COALESCE(i.quantity, 0) AS loc_qty "
                + "FROM Product p "
                + "LEFT JOIN Inventory i ON p.product_id = i.product_id AND i.location_id = ? "
                + "WHERE p.product_name LIKE ? OR p.brand LIKE ? OR p.category LIKE ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            String pattern = "%" + query + "%";
            ps.setString(1, locId);
            ps.setString(2, pattern);
            ps.setString(3, pattern);
            ps.setString(4, pattern); // Added category fallback scanning support to make search flexible

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Initialize your model instance parameters
                    Product prod = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("product_desc"),
                            rs.getString("category"),
                            rs.getString("brand"),
                            rs.getDouble("standard_price"),
                            rs.getString("supplier_id"),
                            rs.getString("price_start_date"),
                            rs.getString("price_end_date"),
                            rs.getInt("min_stock") // Correctly retrieved from Product table fields
                    );

                    // Set the current location's quantity so your low stock alert check calculation works!
                    prod.setCurrentLocationQuantity(rs.getInt("loc_qty"));

                    list.add(prod);
                }
            }
        }
        return list;
    }

    public String generateNextProductId() throws SQLException {
        String sql = "SELECT product_id FROM Product ORDER BY product_id DESC LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                String lastId = rs.getString("product_id"); // e.g., "P00002"
                // Extract numbers after the 'P'
                int numericPart = Integer.parseInt(lastId.substring(1));
                int nextIdNum = numericPart + 1;
                // Format back to P followed by 5 digits padded with zeros
                return String.format("P%05d", nextIdNum);
            } else {
                return "P00001"; // Default starting point if table is empty
            }
        }
    }

    // Inside com.sms.dao.ProductDAO.java
    public List<Product> selectAllProductsByLocation(String locId) throws SQLException {
        List<Product> list = new ArrayList<>();
        String sql = "SELECT p.*, COALESCE(i.quantity, 0) AS loc_qty "
                + "FROM Product p "
                + "LEFT JOIN Inventory i ON p.product_id = i.product_id AND i.location_id = ?";

        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, locId);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Product prod = new Product(
                            rs.getString("product_id"),
                            rs.getString("product_name"),
                            rs.getString("product_desc"),
                            rs.getString("category"),
                            rs.getString("brand"),
                            rs.getDouble("standard_price"),
                            rs.getString("supplier_id"),
                            rs.getString("price_start_date"),
                            rs.getString("price_end_date"),
                            rs.getInt("min_stock")
                    );

                    // Vital assignment step so that your alert checker on Inventory.jsp doesn't read 0
                    prod.setCurrentLocationQuantity(rs.getInt("loc_qty"));
                    list.add(prod);
                }
            }
        }
        return list;
    }

// Helper mapper function to keep your code DRY
    private Product mapResultSetToProduct(ResultSet rs) throws SQLException {
        Product prod = new Product();
        prod.setProduct_id(rs.getString("product_id"));
        prod.setProduct_name(rs.getString("product_name"));
        prod.setProduct_desc(rs.getString("product_desc"));
        prod.setCategory(rs.getString("category"));
        prod.setBrand(rs.getString("brand"));
        prod.setStandard_price(rs.getBigDecimal("standard_price") != null ? rs.getBigDecimal("standard_price").doubleValue() : 0.0);
        prod.setMin_stock(rs.getInt("min_stock")); // Make sure your model has getMin_stock/setMin_stock
        return prod;
    }
}
