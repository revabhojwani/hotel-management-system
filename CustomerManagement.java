package com.hotel;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;

public class CustomerManagement {

    private TableView<Customer> tableView;
    private ObservableList<Customer> customerList;

    public VBox getView() {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.getStyleClass().add("tab-content");

        // Title
        Text title = new Text("Customer Management");
        title.getStyleClass().add("title-text");

        // ─── Table ───────────────────────────────────────────
        tableView = new TableView<>();
        tableView.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);

        TableColumn<Customer, String> nameCol = new TableColumn<>("Customer Name");
        nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

        TableColumn<Customer, String> contactCol = new TableColumn<>("Contact Number");
        contactCol.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));

        TableColumn<Customer, Integer> roomCol = new TableColumn<>("Room No.");
        roomCol.setCellValueFactory(new PropertyValueFactory<>("roomNumber"));

        tableView.getColumns().addAll(nameCol, contactCol, roomCol);
        customerList = FXCollections.observableArrayList(MainApp.hotelData.getAllCustomers());
        tableView.setItems(customerList);

        // ─── Search Bar ───────────────────────────────────────
        HBox searchBox = new HBox(10);
        searchBox.setPadding(new Insets(5));

        TextField searchField = new TextField();
        searchField.setPromptText("Search by customer name...");
        searchField.setPrefWidth(300);

        Button searchBtn = new Button("🔍 Search");
        searchBtn.getStyleClass().add("btn-primary");

        Button showAllBtn = new Button("📋 Show All");
        showAllBtn.getStyleClass().add("btn-secondary");

        searchBox.getChildren().addAll(searchField, searchBtn, showAllBtn);

        Label statusLabel = new Label();
        statusLabel.getStyleClass().add("status-label");

        // Refresh button
        Button refreshBtn = new Button("🔄 Refresh");
        refreshBtn.getStyleClass().add("btn-success");

        // Search action
        searchBtn.setOnAction(e -> {
            String query = searchField.getText().trim().toLowerCase();
            if (query.isEmpty()) {
                statusLabel.setText("❌ Please enter a name to search!");
                return;
            }
            ObservableList<Customer> filtered = FXCollections.observableArrayList(
                MainApp.hotelData.getAllCustomers().stream()
                    .filter(c -> c.getName().toLowerCase().contains(query))
                    .collect(java.util.stream.Collectors.toList())
            );
            customerList.setAll(filtered);
            statusLabel.setText("Found " + filtered.size() + " result(s) for: " + query);
        });

        // Show all action
        showAllBtn.setOnAction(e -> {
            customerList.setAll(MainApp.hotelData.getAllCustomers());
            searchField.clear();
            statusLabel.setText("Showing all customers.");
        });

        // Refresh action
        refreshBtn.setOnAction(e -> {
            customerList.setAll(MainApp.hotelData.getAllCustomers());
            statusLabel.setText("✅ Customer list refreshed.");
        });

        HBox buttons = new HBox(10, refreshBtn);

        root.getChildren().addAll(title, searchBox, tableView, buttons, statusLabel);
        return root;
    }
}