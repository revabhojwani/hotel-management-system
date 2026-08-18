package com.hotel;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Tab;
import javafx.scene.control.TabPane;
import javafx.stage.Stage;

public class MainApp extends Application {

    public static HotelData hotelData;

    @Override
    public void start(Stage primaryStage) throws Exception {
        hotelData = HotelData.loadFromFile();

        // Load FXML welcome screen first
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/hotel.fxml"));
        Parent fxmlRoot = loader.load();

        // Create main tab pane
        TabPane tabPane = new TabPane();
        tabPane.setTabClosingPolicy(TabPane.TabClosingPolicy.UNAVAILABLE);

        Tab welcomeTab = new Tab("🏨 Welcome", fxmlRoot);
        Tab roomTab = new Tab("🛏 Rooms", new RoomManagement().getView());
        Tab bookingTab = new Tab("📋 Bookings", new BookingManagement().getView());
        Tab customerTab = new Tab("👤 Customers", new CustomerManagement().getView());
        Tab billingTab = new Tab("💰 Billing", new BillingManagement().getView());

        tabPane.getTabs().addAll(welcomeTab, roomTab, bookingTab, customerTab, billingTab);

        Scene scene = new Scene(tabPane, 950, 650);
        scene.getStylesheets().add(getClass().getResource("/styles.css").toExternalForm());

        primaryStage.setTitle("Hotel Management System");
        primaryStage.setScene(scene);
        primaryStage.show();

        primaryStage.setOnCloseRequest(e -> hotelData.saveToFile());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
