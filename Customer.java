package com.hotel;
import java.io.Serializable;

public class Customer implements Serializable {
    private static final long serialVersionUID = 3L;

    private String name;
    private String contactNumber;
    private int roomNumber;

    public Customer(String name, String contactNumber, int roomNumber) {
        this.name = name;
        this.contactNumber = contactNumber;
        this.roomNumber = roomNumber;
    }

    public String getName() { return name; }
    public String getContactNumber() { return contactNumber; }
    public int getRoomNumber() { return roomNumber; }

    @Override
    public String toString() {
        return "Customer: " + name + " | Contact: " + contactNumber + " | Room: " + roomNumber;
    }
}