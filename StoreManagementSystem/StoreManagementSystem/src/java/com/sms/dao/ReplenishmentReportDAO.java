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
import com.sms.dto.ReplenishmentReportDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;
import java.math.BigDecimal;
import java.sql.DriverManager;

public class ReplenishmentReportDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public List<ReplenishmentReportDTO> getReplenishmentReport(Date startDate, Date endDate) {
        List<ReplenishmentReportDTO> reportList = new ArrayList<>();
        
        String sql = "SELECT p.purchase_id, sup.supplier_name, prod.product_name, " +
             "DATE_FORMAT(p.order_date, '%Y-%m-%d %H:%i:%s') AS formatted_date, " +
             "pd.quantity, " +
             "(pd.quantity * pd.unit_cost) AS amount " +                    
             "FROM Purchase p " +
             "JOIN Purchase_Detail pd ON p.purchase_id = pd.purchase_id " +
             "JOIN Product prod ON pd.product_id = prod.product_id " +
             "JOIN Supplier sup ON prod.supplier_id = sup.supplier_id " +
             "WHERE p.order_date >= ? AND p.order_date < ? " +
             "ORDER BY p.order_date DESC";

        try (Connection conn = getConnection(); 
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, startDate);
            pstmt.setDate(2, endDate);

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String purchaseId = rs.getString("purchase_id");
                    String supplierName = rs.getString("supplier_name");
                    String productName = rs.getString("product_name");
                    String date = rs.getString("formatted_date");
                    int quantity = rs.getInt("quantity");
                    BigDecimal amount = rs.getBigDecimal("amount");

                    reportList.add(new ReplenishmentReportDTO(purchaseId, supplierName, productName, date, quantity, amount));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return reportList;
    }
    
}
