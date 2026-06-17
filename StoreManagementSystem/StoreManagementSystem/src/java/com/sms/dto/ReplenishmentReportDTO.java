/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.dto;

/**
 *
 * @author fuyan_iqg
 */
import java.math.BigDecimal;

public class ReplenishmentReportDTO {

    private String purchaseId;        // Purchase_ID
    private String supplierName;   // Supplier_Name
    private String productName;    // Product_Name
    private String orderDate;      // Date
    private int quantity;          // Quantity
    private BigDecimal amount;     // Amount 

    public ReplenishmentReportDTO(String purchaseId, String supplierName, String productName,
            String orderDate, int quantity, BigDecimal amount) {
        this.purchaseId = purchaseId;
        this.supplierName = supplierName;
        this.productName = productName;
        this.orderDate = orderDate;
        this.quantity = quantity;
        this.amount = amount;
    }

    // Getters
    public String getPurchaseId() {
        return purchaseId;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public String getProductName() {
        return productName;
    }

    public String getOrderDate() {
        return orderDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getAmount() {
        return amount;
    }
}
