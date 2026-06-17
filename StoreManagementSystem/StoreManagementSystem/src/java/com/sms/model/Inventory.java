package com.sms.model;

public class Inventory {

    private String inventory_id;
    private String product_id;
    private String location_id;
    private int quantity;
    private int minimum_level;
    private String user_id;

    // Constructors
    public Inventory() {
    }

    public Inventory(String inventory_id, String product_id, String location_id, int quantity, int minimum_level, String user_id) {
        this.inventory_id = inventory_id;
        this.product_id = product_id;
        this.location_id = location_id;
        this.quantity = quantity;
        this.minimum_level = minimum_level;
        this.user_id = user_id;
    }

    // Getters
    public String getInventory_id() {
        return inventory_id;
    }

    public String getProduct_id() {
        return product_id;
    }

    public String getLocation_id() {
        return location_id;
    }

    public int getQuantity() {
        return quantity;
    }

    public int getMinimum_level() {
        return minimum_level;
    }

    public String getUser_id() {
        return user_id;
    }
}
