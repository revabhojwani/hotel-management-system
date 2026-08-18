package com.hotel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.SimpleIntegerProperty;

public class BillingManagement {

    private TableView<Booking> tableView;
    private ObservableList<Booking> bookingList;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("tab-content");

        Text title = new Text("Billing Management");
        title.getStyleClass().add("title-text");

        // Summary Cards
        HBox summaryBox = new HBox(20);
        summaryBox.setPadding(new Insets(10));

        long totalBookings = MainApp.hotelData.getAllBookings().size();
        double totalRevenue = MainApp.hotelData.getAllBookings().stream()
                .mapToDouble(Booking::getTotalCost).sum();
        long occupiedRooms = MainApp.hotelData.getAllRooms().stream()
                .filter(r -> !r.isAvailable()).count();
        long availableRooms = MainApp.hotelData.getAvailableRooms().size();

        summaryBox.getChildren().addAll(
            createCard("Total Bookings", String.valueOf(totalBookings)),
            createCard("Total Revenue (Rs.)", String.valueOf(totalRevenue)),
            createCard("Occupied Rooms", String.valueOf(occupiedRooms)),
            createCard("Available Rooms", String.valueOf(availableRooms))
        );

        // Bill Generator
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.getStyleClass().add("form-box");

        TextField roomNumField = new TextField();
        roomNumField.setPromptText("Enter Room Number");

        Button generateBtn = new Button("Generate Bill");
        generateBtn.getStyleClass().add("btn-primary");

        TextArea billArea = new TextArea();
        billArea.setEditable(false);
        billArea.setPrefHeight(180);
        billArea.setPromptText("Bill will appear here...");
        billArea.getStyleClass().add("bill-area");

        form.add(new Label("Room Number:"), 0, 0);
        form.add(roomNumField, 1, 0);
        form.add(generateBtn, 2, 0);
        form.add(billArea, 0, 1, 3, 1);

        // Table
        Text tableTitle = new Text("All Bookings");
        tableTitle.getStyleClass().add("subtitle-text");

        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Booking, Integer> idCol = new TableColumn<>("Booking ID");
        idCol.setCellValueFactory(new PropertyValueFactory<>("bookingId"));

        TableColumn<Booking, String> nameCol = new TableColumn<>("Customer");
        nameCol.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getCustomer().getName()));

        TableColumn<Booking, Integer> roomCol = new TableColumn<>("Room No.");
        roomCol.setCellValueFactory(data ->
            new SimpleIntegerProperty(data.getValue().getRoom().getRoomNumber()).asObject());

        TableColumn<Booking, String> typeCol = new TableColumn<>("Room Type");
        typeCol.setCellValueFactory(data ->
            new SimpleStringProperty(data.getValue().getRoom().getRoomType().toString()));

        TableColumn<Booking, Double> costCol = new TableColumn<>("Total (Rs.)");
        costCol.setCellValueFactory(new PropertyValueFactory<>("totalCost"));

        tableView.getColumns().addAll(idCol, nameCol, roomCol, typeCol, costCol);
        bookingList = FXCollections.observableArrayList(MainApp.hotelData.getAllBookings());
        tableView.setItems(bookingList);

        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Generate Bill action
        generateBtn.setOnAction(e -> {
            try {
                int roomNum = Integer.parseInt(roomNumField.getText().trim());
                Booking booking = MainApp.hotelData.getAllBookings().stream()
                    .filter(b -> b.getRoom().getRoomNumber() == roomNum)
                    .findFirst()
                    .orElse(null);

                if (booking == null) {
                    statusLabel.setText("No active booking found for Room " + roomNum);
                    billArea.clear();
                    return;
                }

                long days = java.time.temporal.ChronoUnit.DAYS.between(
                    booking.getCheckInDate(), booking.getCheckOutDate());

                String bill = "========================================\n" +
                    "         HOTEL MANAGEMENT SYSTEM\n" +
                    "               INVOICE\n" +
                    "========================================\n" +
                    "Booking ID   : #" + booking.getBookingId() + "\n" +
                    "Customer     : " + booking.getCustomer().getName() + "\n" +
                    "Contact      : " + booking.getCustomer().getContactNumber() + "\n" +
                    "----------------------------------------\n" +
                    "Room No.     : " + booking.getRoom().getRoomNumber() + "\n" +
                    "Room Type    : " + booking.getRoom().getRoomType() + "\n" +
                    "Check-In     : " + booking.getCheckInDate() + "\n" +
                    "Check-Out    : " + booking.getCheckOutDate() + "\n" +
                    "No. of Days  : " + days + "\n" +
                    "Price/Day    : Rs." + booking.getRoom().getPricePerDay() + "\n" +
                    "----------------------------------------\n" +
                    "TOTAL AMOUNT : Rs." + booking.getTotalCost() + "\n" +
                    "========================================\n" +
                    "       Thank you for your stay!\n" +
                    "========================================";

                billArea.setText(bill);
                statusLabel.setText("Bill generated for Room " + roomNum);

            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter a valid room number!");
            }
        });

        Button refreshBtn = new Button("Refresh");
        refreshBtn.getStyleClass().add("btn-success");
        refreshBtn.setOnAction(e -> {
    bookingList.setAll(MainApp.hotelData.getAllBookings());

    // Refresh summary cards
    summaryBox.getChildren().clear();
    summaryBox.getChildren().addAll(
        createCard("Total Bookings", String.valueOf(MainApp.hotelData.getAllBookings().size())),
        createCard("Total Revenue (Rs.)", String.valueOf(MainApp.hotelData.getAllBookings().stream().mapToDouble(Booking::getTotalCost).sum())),
        createCard("Occupied Rooms", String.valueOf(MainApp.hotelData.getAllRooms().stream().filter(r -> !r.isAvailable()).count())),
        createCard("Available Rooms", String.valueOf(MainApp.hotelData.getAvailableRooms().size()))
    );

    statusLabel.setText("Billing data refreshed.");
});

        root.getChildren().addAll(title, summaryBox, form, tableTitle, tableView, refreshBtn, statusLabel);
        return root;
    }

    private VBox createCard(String label, String value) {
        VBox card = new VBox(5);
        card.setPadding(new Insets(15));
        card.getStyleClass().add("summary-card");
        card.setPrefWidth(180);

        Label titleLabel = new Label(label);
        titleLabel.getStyleClass().add("card-title");

        Label valueLabel = new Label(value);
        valueLabel.getStyleClass().add("card-value");

        card.getChildren().addAll(titleLabel, valueLabel);
        return card;
    }
}