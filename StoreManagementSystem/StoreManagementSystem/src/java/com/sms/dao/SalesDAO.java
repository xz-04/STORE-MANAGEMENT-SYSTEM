package com.sms.dao;

import DBConnection.DBConnection;
import com.sms.model.Sales;
import com.sms.model.SalesDetail;
import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class SalesDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    /**
     * GENERATES CUSTOM MASTER SALES ID: S0001-DDMMYYYY Inspects active database
     * entries matching today's date context signature.
     */
    private String generateCustomSalesId(Connection conn, String dateStr) throws SQLException {
        String sql = "SELECT sales_id FROM Sales WHERE sales_id LIKE ? ORDER BY sales_id DESC LIMIT 1";

        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "S%-" + dateStr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastSalesId = rs.getString("sales_id");
                    String numericPart = lastSalesId.split("-")[0].substring(1);
                    int nextSequence = Integer.parseInt(numericPart) + 1;
                    return String.format("S%04d-%s", nextSequence, dateStr);
                }
            }
        }
        return "S0001-" + dateStr;
    }

    /**
     * TRANSACTION BOUNDARY CONTEXT HANDLER: Saves Master Sale headers, builds
     * individual itemized Sales Detail lines, deducts local store shelf
     * quantities, and logs data tracking parameters cleanly. FIXED: Changed
     * return type to boolean to guarantee accurate batch completion tracking.
     */
    public boolean insertSale(Sales sale) throws SQLException {
        Connection conn = null;
        PreparedStatement psSale = null;
        PreparedStatement psDetail = null;
        PreparedStatement psUpdateStock = null;
        PreparedStatement psT = null;

        String insertSaleSql = "INSERT INTO Sales (sales_id, user_id, total_amount, sales_date) VALUES (?, ?, ?, ?)";

        // Aligned with your database schema field layout: sales_detail_id, product_id, sales_id, quantity, subtotal
        String insertDetailSql = "INSERT INTO Sales_Detail (sales_detail_id, product_id, sales_id, quantity, subtotal) VALUES (?, ?, ?, ?, ?)";
        String updateStockSql = "UPDATE Inventory SET quantity = quantity - ?, user_id = ? WHERE product_id = ? AND location_id = ?";

        // Fixed: Maps parameters cleanly without unstable inline subqueries
        String insertTransSql = "INSERT INTO Inventory_Transaction (transaction_id, product_id, inventory_id, transaction_type, transaction_desc, quantity, from_location, to_location, reference_id) "
                + "VALUES (NULL, ?, ?, ?, ?, ?, ?, 'Customer', ?)";

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Secure session changes inside an atomic transaction block

            // 1. Generate Custom Parent Sales ID String
            String todayDateStr = new SimpleDateFormat("ddMMyyyy").format(new Date());
            String customSalesId = generateCustomSalesId(conn, todayDateStr);
            sale.setSalesId(customSalesId);

            // 2. Insert Master Sale Invoice Header Row
            psSale = conn.prepareStatement(insertSaleSql);
            psSale.setString(1, sale.getSalesId());
            psSale.setString(2, sale.getUserId());
            psSale.setBigDecimal(3, sale.getTotalAmount());
            psSale.setTimestamp(4, sale.getSalesDate());
            psSale.executeUpdate();

            psDetail = conn.prepareStatement(insertDetailSql);
            psUpdateStock = conn.prepareStatement(updateStockSql);
            psT = conn.prepareStatement(insertTransSql);

            // 3. Batch Process Cart Items Mapping Elements
            int detailIndex = 1;

            for (SalesDetail detail : sale.getDetails()) {

                String customDetailId = String.format("%s-SD%03d", sale.getSalesId(), detailIndex);
                detail.setSalesDetailId(customDetailId);

                // A. Populate Sales_Detail Columns
                psDetail.setString(1, detail.getSalesDetailId()); // sales_detail_id
                psDetail.setString(2, detail.getProductId());     // product_id
                psDetail.setString(3, sale.getSalesId());        // sales_id
                psDetail.setInt(4, detail.getQuantity());         // quantity
                psDetail.setBigDecimal(5, detail.getSubtotal());   // subtotal
                psDetail.addBatch();

                // B. Deduct quantity strictly from Inventory showcase shelf rows
                psUpdateStock.setInt(1, detail.getQuantity());
                psUpdateStock.setString(2, sale.getUserId());
                psUpdateStock.setString(3, detail.getProductId());
                psUpdateStock.setString(4, detail.getLocationId());
                psUpdateStock.addBatch();

                // C. REFERENTIAL INTEGRITY CHECK: Resolves missing index rows to prevent Foreign Key constraint drops
                String verifiedInvId = null;
                String lookupSql = "SELECT inventory_id FROM Inventory WHERE product_id=? AND location_id=? LIMIT 1";
                try (PreparedStatement psLook = conn.prepareStatement(lookupSql)) {
                    psLook.setString(1, detail.getProductId());
                    psLook.setString(2, detail.getLocationId());
                    try (ResultSet rsLook = psLook.executeQuery()) {
                        if (rsLook.next()) {
                            verifiedInvId = rsLook.getString("inventory_id");
                        }
                    }
                }

                // Fallback action: If this product doesn't exist at this location layout yet, initialize it gracefully
                if (verifiedInvId == null) {
                    verifiedInvId = generateNextInventoryId(conn);
                    String initInvSql = "INSERT INTO Inventory (inventory_id, product_id, location_id, quantity, user_id) VALUES (?, ?, ?, 0, ?)";
                    try (PreparedStatement psInit = conn.prepareStatement(initInvSql)) {
                        psInit.setString(1, verifiedInvId);
                        psInit.setString(2, detail.getProductId());
                        psInit.setString(3, detail.getLocationId());
                        psInit.setString(4, sale.getUserId());
                        psInit.executeUpdate();
                    }
                }

                // D. Write parameters to the transaction audit history log table
                psT.setString(1, detail.getProductId());          // product_id
                psT.setString(2, verifiedInvId);                  // inventory_id (Guaranteed valid FK relation)
                psT.setString(3, "Sales");                        // transaction_type
                psT.setString(4, "Customer Checkout");            // transaction_desc
                psT.setInt(5, detail.getQuantity());              // quantity
                psT.setString(6, detail.getLocationId());         // from_location
                psT.setString(7, sale.getSalesId());             // reference_id
                psT.addBatch();

                detailIndex++;
            }

            // Execute batch arrays concurrently
            psDetail.executeBatch();
            psUpdateStock.executeBatch();
            psT.executeBatch();

            conn.commit(); // Save everything permanently!
            return true;   // Complete transaction commit succeeded

        } catch (SQLException e) {
            if (conn != null) {
                try {
                    System.err.println("Database transactional integrity fault. Reverting operations...");
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw e; // Bubble the exception context up to the controller layer
        } finally {
            if (psSale != null) {
                psSale.close();
            }
            if (psDetail != null) {
                psDetail.close();
            }
            if (psUpdateStock != null) {
                psUpdateStock.close();
            }
            if (psT != null) {
                psT.close();
            }
            if (conn != null) {
                conn.close();
            }
        }
    }

    private String generateNextInventoryId(Connection conn) throws SQLException {
        String maxIdSql = "SELECT inventory_id FROM Inventory ORDER BY CAST(SUBSTRING(inventory_id, 4) AS UNSIGNED) DESC LIMIT 1";
        try (PreparedStatement psMax = conn.prepareStatement(maxIdSql); ResultSet rsMax = psMax.executeQuery()) {
            if (rsMax.next()) {
                String lastId = rsMax.getString("inventory_id");
                if (lastId != null && lastId.length() > 3) {
                    String numericPart = lastId.substring(3).replaceAll("[^0-9]", "");
                    if (!numericPart.isEmpty()) {
                        int nextNum = Integer.parseInt(numericPart) + 1;
                        return String.format("INV%05d", nextNum);
                    }
                }
            }
        }
        return "INV00001";
    }

    public BigDecimal getProductPrice(String productId) throws SQLException {
        String sql = "SELECT * FROM Product WHERE product_id = ? LIMIT 1";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, productId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    ResultSetMetaData metaData = rs.getMetaData();
                    int columnCount = metaData.getColumnCount();
                    String targetColumnName = null;

                    for (int i = 1; i <= columnCount; i++) {
                        String columnName = metaData.getColumnName(i).toLowerCase();
                        if (columnName.contains("price") || columnName.contains("cost") || columnName.contains("harga")) {
                            targetColumnName = metaData.getColumnName(i);
                            break;
                        }
                    }

                    if (targetColumnName != null) {
                        return rs.getBigDecimal(targetColumnName);
                    } else {
                        throw new SQLException("Pricing column could not be discovered inside product table schemas.");
                    }
                }
            }
        }
        return null;
    }
}
