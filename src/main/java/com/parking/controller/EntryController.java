package com.parking.controller;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.animation.PauseTransition;
import javafx.util.Duration;
import com.parking.service.ParkingService;

public class EntryController {
    @FXML private TextField vehicleNoField;
    @FXML private TextField slotNoField;
    @FXML private Label messageLabel;
    @FXML private Label tokenLabel;
    @FXML private Button submitButton;
    @FXML private Button clearButton;
    
    private ParkingService service = new ParkingService();

    @FXML
    private void initialize() {
        tokenLabel.setVisible(false);
    }

    @FXML
    private void handleEntry() {
        String vehicleNo = vehicleNoField.getText().trim().toUpperCase();
        String slotNoText = slotNoField.getText().trim();
        
        if (vehicleNo.isEmpty() || slotNoText.isEmpty()) {
            showMessage("Please fill all fields!", "error");
            return;
        }
        
        try {
            int slotNo = Integer.parseInt(slotNoText);
            
            if (slotNo < 1 || slotNo > 100) {
                showMessage("Slot number must be between 1 and 100!", "error");
                return;
            }
            
            if (!service.isSlotAvailable(slotNo)) {
                showMessage("Slot " + slotNo + " is already occupied!", "error");
                return;
            }
            
            String token = service.addVehicleEntry(vehicleNo, slotNo);
            
            if (token != null) {
                tokenLabel.setText("Token Generated: " + token);
                tokenLabel.setVisible(true);
                showMessage("Vehicle " + vehicleNo + " parked successfully in Slot " + slotNo, "success");
                
                PauseTransition pause = new PauseTransition(Duration.seconds(3));
                pause.setOnFinished(e -> clearFields());
                pause.play();
            } else {
                showMessage("Failed to add entry. Vehicle may already be parked!", "error");
            }
        } catch (NumberFormatException e) {
            showMessage("Invalid slot number format!", "error");
        }
    }
    
    @FXML
    private void clearFields() {
        vehicleNoField.clear();
        slotNoField.clear();
        messageLabel.setText("");
        tokenLabel.setVisible(false);
    }
    
    private void showMessage(String message, String type) {
        messageLabel.setText(message);
        messageLabel.getStyleClass().removeAll("success-message", "error-message");
        messageLabel.getStyleClass().add(type + "-message");
    }
}