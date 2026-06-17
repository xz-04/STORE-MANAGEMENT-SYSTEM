/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.dao;

/**
 *
 * @author fuyan_iqg
 */
import DBConnection.DBConnection;
import com.sms.dto.InventoryReportDTO;
import com.sms.dto.LocationDTO;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class InventoryReportDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public List<LocationDTO> getAllLocations() {
        List<LocationDTO> locList = new ArrayList<>();
        String sql = "SELECT location_id, location_name FROM Location ORDER BY location_name ASC";

        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql); ResultSet rs = pstmt.executeQuery()) {
            while (rs.next()) {
                locList.add(new LocationDTO(rs.getString("location_id"), rs.getString("location_name")));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return locList;
    }

    public List<InventoryReportDTO> getCurrentStockStatus(String locationId) {
        List<InventoryReportDTO> reportList = new ArrayList<>();

        StringBuilder sql = new StringBuilder();
        sql.append("SELECT l.location_name, p.product_id, p.product_name, ")
                .append("i.quantity AS current_stock, p.min_stock ")
                .append("FROM Inventory i ")
                .append("JOIN Location l ON i.location_id = l.location_id ")
                .append("JOIN Product p ON i.product_id = p.product_id ");

        boolean filterByLocation = (locationId != null && !locationId.equals("ALL") && !locationId.trim().isEmpty());
        if (filterByLocation) {
            sql.append("WHERE i.location_id = ? ");
        }

        sql.append("ORDER BY l.location_name ASC, i.quantity ASC");

        try (Connection conn = getConnection(); PreparedStatement pstmt = conn.prepareStatement(sql.toString())) {

            if (filterByLocation) {
                pstmt.setString(1, locationId);
            }

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String locName = rs.getString("location_name");
                    String prodId = rs.getString("product_id");
                    String prodName = rs.getString("product_name");
                    int currentStock = rs.getInt("current_stock");
                    int minStock = rs.getInt("min_stock");
                                      
                    boolean isShowCase = locName != null && 
                                        (locName.toLowerCase().contains("show case") || locName.toLowerCase().contains("showcase"));

                    String status;
                    if (isShowCase) {
                        status = null;
                    } else {
                        if (currentStock <= 0) {
                            status = "OUT OF STOCK";
                        } else if (currentStock <= minStock) {
                            status = "LOW STOCK";
                        } else {
                            status = "NORMAL";
                        }
                    }

                    reportList.add(new InventoryReportDTO(locName, prodId, prodName, currentStock, minStock, status));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reportList;
    }
}
