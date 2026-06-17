/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.model;

/**
 *
 * @author User
 */
public class Supplier {

    private String supplier_id;
    private String supplier_name;
    private String supplier_phNumber;
    private String supplier_email;
    private String supplier_address;

    public Supplier() {
    }

    public Supplier(String id, String name, String phone, String email, String address) {
        this.supplier_id = id;
        this.supplier_name = name;
        this.supplier_phNumber = phone;
        this.supplier_email = email;
        this.supplier_address = address;
    }

    // Getters & Setters
    public String getSupplier_id() {
        return supplier_id;
    }

    public void setSupplier_id(String supplier_id) {
        this.supplier_id = supplier_id;
    }

    public String getSupplier_name() {
        return supplier_name;
    }

    public void setSupplier_name(String supplier_name) {
        this.supplier_name = supplier_name;
    }

    public String getSupplier_phNumber() {
        return supplier_phNumber;
    }

    public void setSupplier_phNumber(String supplier_phNumber) {
        this.supplier_phNumber = supplier_phNumber;
    }

    public String getSupplier_email() {
        return supplier_email;
    }

    public void setSupplier_email(String supplier_email) {
        this.supplier_email = supplier_email;
    }

    public String getSupplier_address() {
        return supplier_address;
    }

    public void setSupplier_address(String supplier_address) {
        this.supplier_address = supplier_address;
    }
}
