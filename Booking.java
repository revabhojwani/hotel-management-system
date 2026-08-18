package com.hotel;

import java.io.Serializable;
import java.time.LocalDate;

public class Booking implements Serializable {
    private static final long serialVersionUID = 4L;

    private static int bookingCounter = 1;

    private int bookingId;
    private Customer customer;
    private Room room;
    private LocalDate checkInDate;
    private LocalDate checkOutDate;
    private double totalCost;

    public Booking(Customer customer, Room room, LocalDate checkInDate, LocalDate checkOutDate) {
        this.bookingId = bookingCounter++;
        this.customer = customer;
        this.room = room;
        this.checkInDate = checkInDate;
        this.checkOutDate = checkOutDate;
        long days = java.time.temporal.ChronoUnit.DAYS.between(checkInDate, checkOutDate);
        this.totalCost = days * room.getPricePerDay();
    }

    public static void setBookingCounter(int counter) {
        bookingCounter = counter;
    }

    public int getBookingId() { return bookingId; }
    public Customer getCustomer() { return customer; }
    public Room getRoom() { return room; }
    public LocalDate getCheckInDate() { return checkInDate; }
    public LocalDate getCheckOutDate() { return checkOutDate; }
    public double getTotalCost() { return totalCost; }

    @Override
    public String toString() {
        return "Booking #" + bookingId + " | " + customer.getName() +
               " | Room " + room.getRoomNumber() +
               " | " + checkInDate + " to " + checkOutDate +
               " | Total: Rs." + totalCost;
    }
}