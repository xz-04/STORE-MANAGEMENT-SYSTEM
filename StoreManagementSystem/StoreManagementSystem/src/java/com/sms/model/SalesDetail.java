package com.sms.model;

import java.math.BigDecimal;

public class SalesDetail {

    private String productId;
    private int quantity;
    private BigDecimal subtotal;
    private String locationId;
    private String salesDetailId;

    // Getters and Setters
    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }
    // SalesDetail.java addition

    public String getLocationId() {
        return locationId;
    }

    public void setLocationId(String locationId) {
        this.locationId = locationId;
    }

    public String getSalesDetailId() {
        return salesDetailId;
    }

    public void setSalesDetailId(String salesDetailId) {
        this.salesDetailId = salesDetailId;
    }
}
