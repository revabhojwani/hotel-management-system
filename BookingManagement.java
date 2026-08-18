package com.hotel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import java.time.LocalDate;

public class BookingManagement {

    private TableView<Booking> tableView;
    private ObservableList<Booking> bookingList;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("tab-content");

        // Title
        Text title = new Text("Booking Management");
        title.getStyleClass().add("title-text");

        // ─── Table ───────────────────────────────────────────
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<Booking, String> nameCol = new TableColumn<>("Customer");
        nameCol.setCellValueFactory(data ->
            new javafx.beans.property.SimpleStringProperty(
                data.getValue().getCustomer().getName()));

        TableColumn<Booking, Integer> roomCol = new TableColumn<>("Room No.");
        roomCol.setCellValueFactory(data ->
            new javafx.beans.property.SimpleIntegerProperty(
                data.getValue().getRoom().getRoomNumber()).asObject());

        TableColumn<Booking, LocalDate> checkInCol = new TableColumn<>("Check-In");
        checkInCol.setCellValueFactory(new PropertyValueFactory<>("checkInDate"));

        TableColumn<Booking, LocalDate> checkOutCol = new TableColumn<>("Check-Out");
        checkOutCol.setCellValueFactory(new PropertyValueFactory<>("checkOutDate"));

        TableColumn<Booking, Double> costCol = new TableColumn<>("Total (₹)");
        costCol.setCellValueFactory(new PropertyValueFactory<>("totalCost"));

        tableView.getColumns().addAll(idCol, nameCol, roomCol, checkInCol, checkOutCol, costCol);
        bookingList = FXCollections.observableArrayList(MainApp.hotelData.getAllBookings());
        tableView.setItems(bookingList);

        // ─── Booking Form ─────────────────────────────────────
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.getStyleClass().add("form-box");

        TextField nameField = new TextField();
        nameField.setPromptText("Customer Name");

        TextField contactField = new TextField();
        contactField.setPromptText("Contact Number");

        ComboBox<Integer> roomBox = new ComboBox<>();
        roomBox.setPromptText("Select Room");
        roomBox.getItems().addAll(
            MainApp.hotelData.getAvailableRooms()
                .stream()
                .map(Room::getRoomNumber)
                .collect(java.util.stream.Collectors.toList())
        );

        DatePicker checkInPicker = new DatePicker(LocalDate.now());
        DatePicker checkOutPicker = new DatePicker(LocalDate.now().plusDays(1));

        form.add(new Label("Customer Name:"), 0, 0);
        form.add(nameField, 1, 0);
        form.add(new Label("Contact Number:"), 0, 1);
        form.add(contactField, 1, 1);
        form.add(new Label("Select Room:"), 0, 2);
        form.add(roomBox, 1, 2);
        form.add(new Label("Check-In Date:"), 0, 3);
        form.add(checkInPicker, 1, 3);
        form.add(new Label("Check-Out Date:"), 0, 4);
        form.add(checkOutPicker, 1, 4);

        // ─── Buttons ──────────────────────────────────────────
        Button bookBtn = new Button("📋 Book Room");
        bookBtn.getStyleClass().add("btn-primary");

        Button checkoutBtn = new Button("🚪 Checkout");
        checkoutBtn.getStyleClass().add("btn-danger");

        TextField checkoutRoomField = new TextField();
        checkoutRoomField.setPromptText("Room No. to checkout");
        checkoutRoomField.setMaxWidth(160);

        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Book Room action
        bookBtn.setOnAction(e -> {
            try {
                String name = nameField.getText().trim();
                String contact = contactField.getText().trim();
                Integer roomNum = roomBox.getValue();
                LocalDate checkIn = checkInPicker.getValue();
                LocalDate checkOut = checkOutPicker.getValue();

                if (name.isEmpty() || contact.isEmpty() || roomNum == null) {
                    statusLabel.setText("❌ Please fill all fields!");
                    return;
                }

                if (!checkOut.isAfter(checkIn)) {
                    statusLabel.setText("❌ Check-out must be after check-in!");
                    return;
                }

                Room room = MainApp.hotelData.getRoomByNumber(roomNum);
                Customer customer = new Customer(name, contact, roomNum);
                Booking booking = new Booking(customer, room, checkIn, checkOut);

                String result = MainApp.hotelData.addBooking(booking);
                if (result.equals("SUCCESS")) {
                    bookingList.setAll(MainApp.hotelData.getAllBookings());
                    statusLabel.setText("✅ Room " + roomNum + " booked for " + name + "!");

                    // Refresh room combo
                    roomBox.getItems().setAll(
                        MainApp.hotelData.getAvailableRooms()
                            .stream()
                            .map(Room::getRoomNumber)
                            .collect(java.util.stream.Collectors.toList())
                    );

                    nameField.clear();
                    contactField.clear();
                    roomBox.setValue(null);
                    checkInPicker.setValue(LocalDate.now());
                    checkOutPicker.setValue(LocalDate.now().plusDays(1));
                } else {
                    statusLabel.setText(result);
                }
            } catch (Exception ex) {
                statusLabel.setText("❌ Error: " + ex.getMessage());
            }
        });

        // Checkout action
        checkoutBtn.setOnAction(e -> {
            try {
                int roomNum = Integer.parseInt(checkoutRoomField.getText().trim());
                String result = MainApp.hotelData.checkoutByRoomNumber(roomNum);
                if (result.equals("SUCCESS")) {
                    bookingList.setAll(MainApp.hotelData.getAllBookings());
                    statusLabel.setText("✅ Room " + roomNum + " checked out successfully!");
                    checkoutRoomField.clear();

                    // Refresh room combo
                    roomBox.getItems().setAll(
                        MainApp.hotelData.getAvailableRooms()
                            .stream()
                            .map(Room::getRoomNumber)
                            .collect(java.util.stream.Collectors.toList())
                    );
                } else {
                    statusLabel.setText(result);
                }
            } catch (NumberFormatException ex) {
                statusLabel.setText("❌ Please enter a valid room number!");
            }
        });

        HBox buttons = new HBox(10, bookBtn, checkoutRoomField, checkoutBtn);

        root.getChildren().addAll(title, tableView, form, buttons, statusLabel);
        return root;
    }
}