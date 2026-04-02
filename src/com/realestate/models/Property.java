package com.realestate.models;

public class Property {
    private int propertyId;
    private int ownerId;
    private int brokerId;
    private double price;
    private String propertyType; // New field

    public Property(int propertyId, int ownerId, int brokerId, double price, String propertyType) {
        this.propertyId = propertyId;
        this.ownerId = ownerId;
        this.brokerId = brokerId;
        this.price = price;
        this.propertyType = propertyType;
    }

    public int getPropertyId() { return propertyId; }
    public void setPropertyId(int propertyId) { this.propertyId = propertyId; }
    public int getOwnerId() { return ownerId; }
    public void setOwnerId(int ownerId) { this.ownerId = ownerId; }
    public int getBrokerId() { return brokerId; }
    public void setBrokerId(int brokerId) { this.brokerId = brokerId; }
    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }
    public String getPropertyType() { return propertyType; }
    public void setPropertyType(String propertyType) { this.propertyType = propertyType; }

    @Override
    public String toString() {
        return "Property [" + propertyType + " ID=" + propertyId + ", Price=₹" + price + "]";
    }
}
