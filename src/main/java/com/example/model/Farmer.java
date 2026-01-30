package com.example.model;

import java.io.Serializable;

public class Farmer implements Serializable {
    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;

    private Location location;

    private String phoneNumber;

    public Farmer() {}

    public Farmer(Long id, String name, Location location, String phoneNumber) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.phoneNumber = phoneNumber;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Location getLocation() { return location; }
    public void setLocation(Location location) { this.location = location; }

    public String getPhoneNumber() { return phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
}