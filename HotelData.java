package com.hotel;

import java.io.*;
import java.util.*;
import java.util.stream.Collectors;

public class HotelData implements Serializable {
    private static final long serialVersionUID = 5L;

    private static final String DATA_FILE = "hotel_data.ser";

    private List<Room> rooms;
    private List<Customer> customers;
    private List<Booking> bookings;

    public HotelData() {
        rooms = new ArrayList<>();
        customers = new ArrayList<>();
        bookings = new ArrayList<>();
        addDefaultRooms();
    }

    private void addDefaultRooms() {
        rooms.add(new Room(101, RoomType.SINGLE, 1500));
        rooms.add(new Room(102, RoomType.SINGLE, 1500));
        rooms.add(new Room(201, RoomType.DOUBLE, 2500));
        rooms.add(new Room(202, RoomType.DOUBLE, 2500));
        rooms.add(new DeluxeRoom(301, 5000, true, true));
        rooms.add(new DeluxeRoom(302, 5000, false, true));
    }

    // ─── Room Methods ───────────────────────────────────────

    public void addRoom(Room room) {
        rooms.add(room);
    }

    public List<Room> getAllRooms() {
        return rooms;
    }

    public List<Room> getAvailableRooms() {
        return rooms.stream()
                .filter(Room::isAvailable)
                .collect(Collectors.toList());
    }

    public Room getRoomByNumber(int roomNumber) {
        return rooms.stream()
                .filter(r -> r.getRoomNumber() == roomNumber)
                .findFirst()
                .orElse(null);
    }

    // ─── Customer Methods ────────────────────────────────────

    public void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public List<Customer> getAllCustomers() {
        return customers;
    }

    // ─── Booking Methods ─────────────────────────────────────

    public String addBooking(Booking booking) {
        Room room = booking.getRoom();
        if (!room.isAvailable()) {
            return "ERROR: Room " + room.getRoomNumber() + " is already booked!";
        }
        room.setAvailable(false);
        bookings.add(booking);
        customers.add(booking.getCustomer());
        return "SUCCESS";
    }

    public String checkoutByRoomNumber(int roomNumber) {
        Room room = getRoomByNumber(roomNumber);
        if (room == null) return "ERROR: Room not found!";
        if (room.isAvailable()) return "ERROR: Room " + roomNumber + " is not currently booked!";

        room.setAvailable(true);
        bookings.removeIf(b -> b.getRoom().getRoomNumber() == roomNumber);
        customers.removeIf(c -> c.getRoomNumber() == roomNumber);

        return "SUCCESS";
    }

    public List<Booking> getAllBookings() {
        return bookings;
    }

    // ─── Serialization (File I/O) ────────────────────────────

    public void saveToFile() {
        Thread saveThread = new Thread(() -> {
            synchronized (this) {
                try (ObjectOutputStream oos = new ObjectOutputStream(
                        new FileOutputStream(DATA_FILE))) {
                    oos.writeObject(this);
                    System.out.println("Data saved successfully.");
                } catch (IOException e) {
                    System.out.println("Error saving data: " + e.getMessage());
                }
            }
        });
        saveThread.setDaemon(true);
        saveThread.start();
    }

    public static HotelData loadFromFile() {
        File file = new File(DATA_FILE);
        if (!file.exists()) {
            System.out.println("No saved data found. Starting fresh.");
            return new HotelData();
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            HotelData data = (HotelData) ois.readObject();
            // Restore booking counter to avoid duplicate IDs
            if (!data.bookings.isEmpty()) {
                int maxId = data.bookings.stream()
                    .mapToInt(Booking::getBookingId)
                    .max()
                    .getAsInt();
                Booking.setBookingCounter(maxId + 1);
            }
            System.out.println("Data loaded successfully.");
            return data;
        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
            return new HotelData();
        }
    }
}