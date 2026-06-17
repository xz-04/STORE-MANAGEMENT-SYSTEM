/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.sms.dto;

/**
 *
 * @author fuyan_iqg
 */
public class LocationDTO {
    private String locationId;
    private String locationName;

    public LocationDTO(String locationId, String locationName) {
        this.locationId = locationId;
        this.locationName = locationName;
    }

    public String getLocationId() { return locationId; }
    public String getLocationName() { return locationName; }
}
