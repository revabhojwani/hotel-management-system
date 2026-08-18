package com.hotel;

import java.io.Serializable;

public abstract class AbstractRoom implements Serializable {
    private static final long serialVersionUID = 6L;

    private int roomNumber;
    private double pricePerDay;
    private boolean isAvailable;

    public AbstractRoom(int roomNumber, double pricePerDay) {
        this.roomNumber = roomNumber;
        this.pricePerDay = pricePerDay;
        this.isAvailable = true;
    }

    // Abstract method - must be implemented by subclasses
    public abstract String getDetails();

    // Concrete methods
    public int getRoomNumber() { return roomNumber; }
    public double getPricePerDay() { return pricePerDay; }
    public boolean isAvailable() { return isAvailable; }
    public void setAvailable(boolean available) { isAvailable = available; }
    public void setPricePerDay(double price) { this.pricePerDay = price; }
}