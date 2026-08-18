package com.hotel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class RoomManagement {

    private TableView<Room> tableView;
    private ObservableList<Room> roomList;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("tab-content");

        Text title = new Text("Room Management");
        title.getStyleClass().add("title-text");

        // Table
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Room, Integer> numCol = new TableColumn<>("Room No.");
        numCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        TableColumn<Room, String> typeCol = new TableColumn<>("Type");
        typeCol.setCellValueFactory(new PropertyValueFactory<>("roomType"));

        TableColumn<Room, Double> priceCol = new TableColumn<>("Price/Day (Rs.)");
        priceCol.setCellValueFactory(new PropertyValueFactory<>("pricePerDay"));

        TableColumn<Room, Boolean> availCol = new TableColumn<>("Available");
        availCol.setCellValueFactory(new PropertyValueFactory<>("available"));

        tableView.getColumns().addAll(numCol, typeCol, priceCol, availCol);
        roomList = FXCollections.observableArrayList(MainApp.hotelData.getAllRooms());
        tableView.setItems(roomList);

        // Form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);
        form.setPadding(new Insets(10));
        form.getStyleClass().add("form-box");

        TextField roomNumField = new TextField();
        roomNumField.setPromptText("Room Number");

        ComboBox<RoomType> roomTypeBox = new ComboBox<>();
        roomTypeBox.getItems().addAll(RoomType.values());
        roomTypeBox.setPromptText("Select Type");

        TextField priceField = new TextField();
        priceField.setPromptText("Price Per Day");

        CheckBox jacuzziBox = new CheckBox("Jacuzzi");
        CheckBox minibarBox = new CheckBox("Minibar");
        Label extraLabel = new Label("Deluxe extras:");

        form.add(new Label("Room Number:"), 0, 0);
        form.add(roomNumField, 1, 0);
        form.add(new Label("Room Type:"), 0, 1);
        form.add(roomTypeBox, 1, 1);
        form.add(new Label("Price/Day:"), 0, 2);
        form.add(priceField, 1, 2);
        form.add(extraLabel, 0, 3);
        form.add(jacuzziBox, 1, 3);
        form.add(minibarBox, 2, 3);

        // Buttons
        Button addBtn = new Button("Add Room");
        addBtn.getStyleClass().add("btn-primary");

        Button showAvailBtn = new Button("Show Available");
        showAvailBtn.getStyleClass().add("btn-success");

        Button showAllBtn = new Button("Show All");
        showAllBtn.getStyleClass().add("btn-secondary");

        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Show/hide deluxe extras
        roomTypeBox.setOnAction(e -> {
            boolean isDeluxe = roomTypeBox.getValue() == RoomType.DELUXE;
            extraLabel.setVisible(isDeluxe);
            jacuzziBox.setVisible(isDeluxe);
            minibarBox.setVisible(isDeluxe);
        });
        extraLabel.setVisible(false);
        jacuzziBox.setVisible(false);
        minibarBox.setVisible(false);

        // Add Room button action
        addBtn.setOnAction(e -> {
            try {
                String roomNumText = roomNumField.getText().trim();
                String priceText = priceField.getText().trim();
                RoomType type = roomTypeBox.getValue();

                // Validation
                if (roomNumText.isEmpty() || priceText.isEmpty()) {
                    statusLabel.setText("Please fill all fields!");
                    return;
                }

                if (type == null) {
                    statusLabel.setText("Please select a room type!");
                    return;
                }

                int num = Integer.parseInt(roomNumText);
                double price = Double.parseDouble(priceText);

                // Check room number is positive
                if (num <= 0) {
                    statusLabel.setText("Room number must be greater than 0!");
                    return;
                }

                // Check price is greater than 0
                if (price <= 0) {
                    statusLabel.setText("Price must be greater than 0!");
                    return;
                }

                // Check duplicate room number
                if (MainApp.hotelData.getRoomByNumber(num) != null) {
                    statusLabel.setText("Room " + num + " already exists!");
                    return;
                }

                Room newRoom;
                if (type == RoomType.DELUXE) {
                    newRoom = new DeluxeRoom(num, price, jacuzziBox.isSelected(), minibarBox.isSelected());
                } else {
                    newRoom = new Room(num, type, price);
                }

                MainApp.hotelData.addRoom(newRoom);
                roomList.setAll(MainApp.hotelData.getAllRooms());
                statusLabel.setText("Room " + num + " added successfully!");

                // Clear fields
                roomNumField.clear();
                priceField.clear();
                roomTypeBox.setValue(null);
                jacuzziBox.setSelected(false);
                minibarBox.setSelected(false);

            } catch (NumberFormatException ex) {
                statusLabel.setText("Please enter valid number and price!");
            }
        });

        // Show available rooms
        showAvailBtn.setOnAction(e -> {
            roomList.setAll(MainApp.hotelData.getAvailableRooms());
            statusLabel.setText("Showing available rooms only.");
        });

        // Show all rooms
        showAllBtn.setOnAction(e -> {
            roomList.setAll(MainApp.hotelData.getAllRooms());
            statusLabel.setText("Showing all rooms.");
        });

        HBox buttons = new HBox(10, addBtn, showAvailBtn, showAllBtn);
        root.getChildren().addAll(title, tableView, form, buttons, statusLabel);
        return root;
    }
}