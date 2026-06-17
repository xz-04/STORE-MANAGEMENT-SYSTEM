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
import com.sms.dto.SalesReportDTO;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.sql.Date;
import java.math.BigDecimal;

public class SalesReportDAO {

    private Connection getConnection() throws SQLException {
        return DBConnection.getConnection();
    }

    public List<SalesReportDTO> getDetailedSalesReport(Date startDate, 
            Date endDate){
        List<SalesReportDTO> reportList = new ArrayList<>();
        
        String sql = "SELECT s.sales_id, sd.product_id, p.product_name, " +
             "DATE_FORMAT(s.sales_date, '%Y-%m-%d %H:%i:%s') AS formatted_date, " +
             "sd.quantity, " +
             "p.standard_price AS unit_price, " +                           
             "(sd.quantity * p.standard_price) AS subtotal " +              
             "FROM Sales s " +
             "JOIN Sales_Detail sd ON s.sales_id = sd.sales_id " +
             "JOIN Product p ON sd.product_id = p.product_id " +
             "WHERE s.sales_date >= ? AND s.sales_date < ? " +
             "ORDER BY s.sales_date DESC";
        
        try(Connection conn = getConnection();
                PreparedStatement pstmt = conn.prepareStatement(sql)){
            
            pstmt.setDate(1, startDate);
            pstmt.setDate(2, endDate);
            
            try(ResultSet rs = pstmt.executeQuery()){
                
                while(rs.next()){
                    String transId = rs.getString("sales_id");
                    String prodId = rs.getString("product_id");
                    String prodName = rs.getString("product_name");
                    String date = rs.getString("formatted_date");
                    int qty = rs.getInt("quantity");
                    BigDecimal unitPrice = rs.getBigDecimal("unit_price");
                    BigDecimal subtotal = rs.getBigDecimal("subtotal");

                    reportList.add(new SalesReportDTO(transId, prodId, prodName,
                            date, qty, unitPrice, subtotal));
                }
            }
        } catch (SQLException e){
            e.printStackTrace();
            
        }
        return reportList;
        
    }
    
}
