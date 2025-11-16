package com.parking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import com.parking.service.ParkingService;

public class ExitController {
    @FXML private TextField vehicleNoField;
    @FXML private Label feeLabel;
    @FXML private Label messageLabel;
    @FXML private Label detailsLabel;
    @FXML private Button processButton;
    @FXML private Button clearButton;
    
    private ParkingService service = new ParkingService();

    @FXML
    private void initialize() {
        feeLabel.setVisible(false);
        detailsLabel.setVisible(false);
    }

    @FXML
    private void handleExit() {
        String vehicleNo = vehicleNoField.getText().trim().toUpperCase();
        
        if (vehicleNo.isEmpty()) {
            showMessage("Please enter vehicle number!", "error");
            return;
        }
        
        double fee = service.processExit(vehicleNo);
        
        if (fee < 0) {
            showMessage("No active parking found for vehicle: " + vehicleNo, "error");
            feeLabel.setVisible(false);
            detailsLabel.setVisible(false);
        } else {
            feeLabel.setText("Total Fee: ₹" + String.format("%.2f", fee));
            feeLabel.setVisible(true);
            detailsLabel.setText("Payment Status: Pending");
            detailsLabel.setVisible(true);
            showMessage("Exit processed successfully!", "success");
            
            PauseTransition pause = new PauseTransition(Duration.seconds(4));
            pause.setOnFinished(e -> clearFields());
            pause.play();
        }
    }
    
    @FXML
    private void clearFields() {
        vehicleNoField.clear();
        messageLabel.setText("");
        feeLabel.setVisible(false);
        detailsLabel.setVisible(false);
    }
    
    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().removeAll("success-message", "error-message");
        messageLabel.getStyleClass().add(type + "-message");
    }
}