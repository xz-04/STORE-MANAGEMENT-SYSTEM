/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.dto;

/**
 *
 * @author fuyan_iqg
 */
public class InventoryReportDTO {

    private String locationName;
    private String productId;
    private String productName;
    private int currentStock;
    private int minimumStock;
    private String stockStatus;

    public InventoryReportDTO(String locationName, String productId, String productName,
            int currentStock, int minimumStock, String stockStatus) {
        this.locationName = locationName;
        this.productId = productId;
        this.productName = productName;
        this.currentStock = currentStock;
        this.minimumStock = minimumStock;
        this.stockStatus = stockStatus;
    }

    public String getLocationName() {
        return locationName;
    }

    public String getProductId() {
        return productId;
    }

    public String getProductName() {
        return productName;
    }

    public int getCurrentStock() {
        return currentStock;
    }

    public int getMinimumStock() {
        return minimumStock;
    }

    public String getStockStatus() {
        return stockStatus;
    }
}
