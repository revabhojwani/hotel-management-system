package com.hotel;
import java.io.Serializable;

public class DeluxeRoom extends Room implements Serializable {
    private static final long serialVersionUID = 2L;

    private boolean hasJacuzzi;
    private boolean hasMinibar;

    public DeluxeRoom(int roomNumber, double pricePerDay, boolean hasJacuzzi, boolean hasMinibar) {
        super(roomNumber, RoomType.DELUXE, pricePerDay);
        this.hasJacuzzi = hasJacuzzi;
        this.hasMinibar = hasMinibar;
    }

    public boolean isHasJacuzzi() { return hasJacuzzi; }
    public boolean isHasMinibar() { return hasMinibar; }

    // Method Overriding
    @Override
    public String getDetails() {
        return super.getDetails() +
               " | Jacuzzi: " + (hasJacuzzi ? "Yes" : "No") +
               " | Minibar: " + (hasMinibar ? "Yes" : "No");
    }

    @Override
    public String toString() {
        return getDetails();
    }
}