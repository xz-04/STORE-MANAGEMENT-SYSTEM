/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.model;

/**
 *
 * @author fuyan_iqg
 */
public class User {

    private String id;
    private String username;
    private String email;
    private String phoneNumber;
    private String password;
    private String roles;

    //Constructor Kosong (Wajib untuk FavaBean)
    public User() {
    }

    //Constructor dengan ID (Untuk Update & Delete)
    public User(String UserId, String Username, String Email, String phoneNumber, String roles, String password) {
        this.id = UserId;
        this.username = Username;
        this.email = Email;
        this.phoneNumber = phoneNumber;
        this.roles = roles;
        this.password = password;
    }

    //Constructor tanpa ID (Untuk Insert)
    public User(String Username, String Email, String phoneNumber, String roles, String password) {
        this.username = Username;
        this.email = Email;
        this.phoneNumber = phoneNumber;
        this.roles = roles;
        this.password = password;
    }

    //Getter and Setter
    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String Email) {
        this.email = Email;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public String getRoles() {
        return roles;
    }

    public void setRoles(String roles) {
        this.roles = roles;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
