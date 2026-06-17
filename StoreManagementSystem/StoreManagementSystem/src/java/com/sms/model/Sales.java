package com.sms.model;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class Sales {

    private String salesId;
    private String userId;
    private BigDecimal totalAmount;
    private Timestamp salesDate;
    private List<SalesDetail> details;

    public Sales(String userId, BigDecimal totalAmount) {
        this.userId = userId;
        this.totalAmount = totalAmount;
        this.details = new ArrayList<>();
    }

    public void addDetail(SalesDetail detail) {
        this.details.add(detail);
    }

    public List<SalesDetail> getDetails() {
        return details;
    }

    public String getUserId() {
        return userId;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    /**
     * ALIAS GETTER: Added to fix the "cannot find symbol" error inside
     * SalesDAO.java by mapping directly to your internal totalAmount field.
     */
    public BigDecimal getTotalPrice() {
        return totalAmount;
    }

    public Timestamp getSalesDate() {
        return salesDate;
    }

    public void setSalesDate(Timestamp salesDate) {
        this.salesDate = salesDate;
    }

    public String getSalesId() {
        return salesId;
    }

    public void setSalesId(String salesId) {
        this.salesId = salesId;
    }
}
