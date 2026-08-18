package com.hotel;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import java.io.IOException;

public class FXMLController {

    @FXML
    private Label label;

    @FXML
    private Button button;

    @FXML
    public void initialize() {
        if (label != null) {
            label.setText("Hotel Management System");
        }
    }

    @FXML
    public void handleButton() {
        if (button != null) {
            button.setText("Welcome to Hotel Management!");
        }
    }
}