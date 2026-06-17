/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.dto;

import java.math.BigDecimal;

/**
 *
 * @author fuyan_iqg
 */
public class SalesReportDTO {

    private String transactionId;
    private String productId;
    private String productName;
    private String salesDate;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal; 

    public SalesReportDTO(String transactionId, String productId, String productName,
            String salesDate, int quantity, BigDecimal unitPrice, BigDecimal subtotal) {
        this.transactionId = transactionId;
        this.productId = productId;
        this.productName = productName;
        this.salesDate = salesDate;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.subtotal = subtotal;
    }

    // Getters
    public String getTransactionId() {
        return transactionId;
    } // 【修改】回傳 String

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public String getSalesDate() {
        return salesDate;
    }

    public int getQuantity() {
        return quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }
}
