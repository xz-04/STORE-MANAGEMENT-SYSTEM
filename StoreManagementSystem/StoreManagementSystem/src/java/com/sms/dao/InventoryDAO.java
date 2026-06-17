package com.sms.dao;

import DBConnection.DBConnection;
import com.sms.model.Inventory;
import java.math.BigDecimal;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class InventoryDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public List<String[]> getAllLocations() throws SQLException {
        List<String[]> list = new ArrayList<>();
        String sql = "SELECT location_id, location_name FROM Location";
        try (Connection conn = getConnection(); Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                list.add(new String[]{rs.getString("location_id"), rs.getString("location_name")});
            }
        }
        return list;
    }

    public void insertLocation(String id, String name) throws SQLException {
        String sql = "INSERT INTO Location (location_id, location_name) VALUES (?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, id);
            ps.setString(2, name);
            ps.executeUpdate();
        }
    }

    public String getLocationNameById(Connection conn, String locId) throws SQLException {
        String sql = "SELECT location_name FROM Location WHERE location_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, locId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getString("location_name") : "Unknown";
            }
        }
    }

    public String getLocationNameById(String locId) throws SQLException {
        try (Connection conn = getConnection()) {
            return getLocationNameById(conn, locId);
        }
    }

    public Inventory getInventoryByProductAndLocation(String pid, String locId) throws SQLException {
        try (Connection conn = getConnection()) {
            return getInventoryByProductAndLocation(conn, pid, locId);
        }
    }

    public Inventory getInventoryByProductAndLocation(Connection conn, String pid, String locId) throws SQLException {
        String sql = "SELECT * FROM Inventory WHERE product_id = ? AND location_id = ? LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pid);
            ps.setString(2, locId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Inventory(
                            rs.getString("inventory_id"),
                            pid, locId, rs.getInt("quantity"), 0, rs.getString("user_id")
                    );
                }
            }
        }
        return null;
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

    /**
     * GENERATES CUSTOM PURCHASE ID SQUENCE: P0001-DDMMYYYY
     */
    private String generateCustomPurchaseId(Connection conn, String dateStr) throws SQLException {
        String sql = "SELECT purchase_id FROM Purchase WHERE purchase_id LIKE ? ORDER BY purchase_id DESC LIMIT 1";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "P%-" + dateStr);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String lastPurchaseId = rs.getString("purchase_id");
                    String numericPart = lastPurchaseId.split("-")[0].substring(1);
                    int nextSequence = Integer.parseInt(numericPart) + 1;
                    return String.format("P%04d-%s", nextSequence, dateStr);
                }
            }
        }
        return "P0001-" + dateStr;
    }

    /**
     * TRANSACTIONAL STOCK ENTRY PROCESSOR
     */
    public boolean replenishStock(String pid, int qty, String locId, String userId) throws SQLException {
        Connection conn = null;
        PreparedStatement psDeduct = null;
        PreparedStatement psAdd = null;
        PreparedStatement psIns = null;
        PreparedStatement psLog = null;
        PreparedStatement psPur = null;
        PreparedStatement psPurDet = null;

        try {
            conn = getConnection();
            conn.setAutoCommit(false); // Enable protected transaction block

            String fromLocation = "Supplier";
            String transType = "Replenishment";
            String transDesc = "Stock Receipt from Supplier";

            String targetLocationName = getLocationNameById(conn, locId);
            boolean isShowcase = targetLocationName.toLowerCase().contains("showcase") || locId.toUpperCase().endsWith("2") || locId.toUpperCase().endsWith("L2");

            // Look up product cost dynamically from Product table to compile automated transaction valuations
            BigDecimal unitCost = BigDecimal.ZERO;
            String priceSql = "SELECT standard_price FROM Product WHERE product_id = ? LIMIT 1";
            try (PreparedStatement psPrice = conn.prepareStatement(priceSql)) {
                psPrice.setString(1, pid);
                try (ResultSet rsPrice = psPrice.executeQuery()) {
                    if (rsPrice.next()) {
                        unitCost = rsPrice.getBigDecimal("standard_price");
                        if (unitCost == null) {
                            unitCost = BigDecimal.ZERO;
                        }
                    }
                }
            }
            BigDecimal totalCostCalculation = unitCost.multiply(BigDecimal.valueOf(qty));

            if (isShowcase) {
                String storeroomId = locId;
                if (locId.toUpperCase().endsWith("L2")) {
                    storeroomId = locId.substring(0, locId.length() - 2) + "L1";
                } else if (locId.endsWith("2")) {
                    storeroomId = locId.substring(0, locId.length() - 1) + "1";
                }

                fromLocation = storeroomId;
                transType = "Transfer";
                transDesc = "Replenished Showcase from Storeroom";

                Inventory storeroomInv = getInventoryByProductAndLocation(conn, pid, storeroomId);
                if (storeroomInv == null) {
                    String missingInvId = generateNextInventoryId(conn);
                    String initStoreroomSql = "INSERT INTO Inventory (inventory_id, product_id, location_id, quantity, user_id) VALUES (?, ?, ?, 0, ?)";
                    try (PreparedStatement psInit = conn.prepareStatement(initStoreroomSql)) {
                        psInit.setString(1, missingInvId);
                        psInit.setString(2, pid);
                        psInit.setString(3, storeroomId);
                        psInit.setString(4, userId);
                        psInit.executeUpdate();
                    }
                    storeroomInv = getInventoryByProductAndLocation(conn, pid, storeroomId);
                }

                if (storeroomInv.getQuantity() < qty) {
                    throw new SQLException("Cannot complete movement! Storeroom (" + storeroomId + ") only has " + storeroomInv.getQuantity() + " items available.");
                }

                String deductSql = "UPDATE Inventory SET quantity = quantity - ?, user_id = ? WHERE inventory_id = ?";
                psDeduct = conn.prepareStatement(deductSql);
                psDeduct.setInt(1, qty);
                psDeduct.setString(2, userId);
                psDeduct.setString(3, storeroomInv.getInventory_id());
                psDeduct.executeUpdate();
            } else {
                // EXCLUSIVE ACTION: Process Supplier Replenishment and save to your modified tracking tables
                String todayDateStr = new SimpleDateFormat("ddMMyyyy").format(new Date());
                String customPurchaseId = generateCustomPurchaseId(conn, todayDateStr);
                String customPurchaseDetailId = String.format("%s-PD001", customPurchaseId);

                // A. Insert Purchase Header Row Record
                String insertPurchaseSql = "INSERT INTO Purchase (purchase_id, user_id, order_date, total_cost) VALUES (?, ?, NOW(), ?)";
                psPur = conn.prepareStatement(insertPurchaseSql);
                psPur.setString(1, customPurchaseId);
                psPur.setString(2, userId);
                psPur.setBigDecimal(3, totalCostCalculation);
                psPur.executeUpdate();

                // B. Insert Purchase Item breakdown row Record
                String insertPurchaseDetailSql = "INSERT INTO Purchase_Detail (purchase_details_id, product_id, purchase_id, quantity, unit_cost, subtotal_purchase) VALUES (?, ?, ?, ?, ?, ?)";
                psPurDet = conn.prepareStatement(insertPurchaseDetailSql);
                psPurDet.setString(1, customPurchaseDetailId);
                psPurDet.setString(2, pid);
                psPurDet.setString(3, customPurchaseId);
                psPurDet.setInt(4, qty);
                psPurDet.setBigDecimal(5, unitCost);
                psPurDet.setBigDecimal(6, totalCostCalculation);
                psPurDet.executeUpdate();
            }

            // Update Target Location Stock levels
            Inventory destinationInv = getInventoryByProductAndLocation(conn, pid, locId);
            String targetInvId = "";

            if (destinationInv != null) {
                targetInvId = destinationInv.getInventory_id();
                String addSql = "UPDATE Inventory SET quantity = quantity + ?, user_id = ? WHERE inventory_id = ?";
                psAdd = conn.prepareStatement(addSql);
                psAdd.setInt(1, qty);
                psAdd.setString(2, userId);
                psAdd.setString(3, targetInvId);
                psAdd.executeUpdate();
            } else {
                targetInvId = generateNextInventoryId(conn);
                String insertSql = "INSERT INTO Inventory (inventory_id, product_id, location_id, quantity, user_id) VALUES (?, ?, ?, ?, ?)";
                psIns = conn.prepareStatement(insertSql);
                psIns.setString(1, targetInvId);
                psIns.setString(2, pid);
                psIns.setString(3, locId);
                psIns.setInt(4, qty);
                psIns.setString(5, userId);
                psIns.executeUpdate();
            }

            // Log entry tracking record straight down into audit ledger
            String logSql = "INSERT INTO Inventory_Transaction (product_id, inventory_id, transaction_type, transaction_desc, quantity, from_location, to_location, reference_id) "
                    + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            psLog = conn.prepareStatement(logSql);
            psLog.setString(1, pid);
            psLog.setString(2, targetInvId);
            psLog.setString(3, transType);
            psLog.setString(4, transDesc);
            psLog.setInt(5, qty);
            psLog.setString(6, fromLocation);
            psLog.setString(7, locId);
            psLog.setString(8, userId);
            psLog.executeUpdate();

            conn.commit(); // Finalize updates safely
            return true;

        } catch (Exception e) {
            if (conn != null && !conn.isClosed()) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
            throw new SQLException(e.getMessage());
        } finally {
            if (psDeduct != null) {
                psDeduct.close();
            }
            if (psAdd != null) {
                psAdd.close();
            }
            if (psIns != null) {
                psIns.close();
            }
            if (psLog != null) {
                psLog.close();
            }
            if (psPur != null) {
                psPur.close();
            }
            if (psPurDet != null) {
                psPurDet.close();
            }
            if (conn != null && !conn.isClosed()) {
                conn.close();
            }
        }
    }
}
