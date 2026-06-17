package com.sms.model; // Updated package

public class Product {

    private String product_id, product_name, product_desc, category, brand, supplier_id, start_date, end_date;
    private double standard_price;
    private int min_stock;
    private int currentLocationQuantity;

    public Product() {
    }

    public Product(String id, String name, String desc, String cat, String brnd, double price, String supp, String start, String end, int min_stock) {
        this.product_id = id;
        this.product_name = name;
        this.product_desc = desc;
        this.category = cat;
        this.brand = brnd;
        this.standard_price = price;
        this.supplier_id = supp;
        this.start_date = start;
        this.end_date = end;
        this.min_stock = min_stock;
    }

    // Getters and Setters
    public String getProduct_id() {
        return product_id;
    }

    public void setProduct_id(String product_id) {
        this.product_id = product_id;
    }

    public String getProduct_name() {
        return product_name;
    }

    public void setProduct_name(String product_name) {
        this.product_name = product_name;
    }

    public String getProduct_desc() {
        return product_desc;
    }

    public void setProduct_desc(String product_desc) {
        this.product_desc = product_desc;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public double getStandard_price() {
        return standard_price;
    }

    public void setStandard_price(double standard_price) {
        this.standard_price = standard_price;
    }

    public String getSupplier_id() {
        return supplier_id;
    }

    public void setSupplier_id(String supplier_id) {
        this.supplier_id = supplier_id;
    }

    public String getStart_date() {
        return start_date;
    }

    public void setStart_date(String start_date) {
        this.start_date = start_date;
    }

    public String getEnd_date() {
        return end_date;
    }

    public void setEnd_date(String end_date) {
        this.end_date = end_date;
    }

    public int getMin_stock() {
        return min_stock;
    }

    public void setMin_stock(int min_stock) {
        this.min_stock = min_stock;
    }

    public int getCurrentLocationQuantity() {
        return currentLocationQuantity;
    }

    public void setCurrentLocationQuantity(int currentLocationQuantity) {
        this.currentLocationQuantity = currentLocationQuantity;
    }
}
