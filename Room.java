package com.hotel;

import java.io.Serializable;

public class Room extends AbstractRoom implements Serializable {
    private static final long serialVersionUID = 1L;

    private RoomType roomType;

    public Room(int roomNumber, RoomType roomType, double pricePerDay) {
        super(roomNumber, pricePerDay);
        this.roomType = roomType;
    }

    public RoomType getRoomType() { return roomType; }

    // Method Overloading - version 1
    public String getDetails() {
        return "Room " + getRoomNumber() + " [" + roomType + "] - Rs." +
               getPricePerDay() + "/day - " + (isAvailable() ? "Available" : "Occupied");
    }

    // Method Overloading - version 2
    public String getDetails(boolean showPrice) {
        if (showPrice) {
            return "Room " + getRoomNumber() + " [" + roomType + "] - Rs." + getPricePerDay() + "/day";
        }
        return "Room " + getRoomNumber() + " [" + roomType + "]";
    }

    // Method Overloading - version 3
    public String getDetails(String prefix) {
        return prefix + " Room " + getRoomNumber() + " [" + roomType + "]";
    }

    @Override
    public String toString() {
        return getDetails();
    }
}