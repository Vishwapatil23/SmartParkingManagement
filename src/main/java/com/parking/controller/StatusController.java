package com.parking.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import com.parking.model.ParkingRecord;
import com.parking.service.ParkingService;
import java.sql.Timestamp;

public class StatusController {
    @FXML private TableView<ParkingRecord> statusTable;
    @FXML private TableColumn<ParkingRecord, String> vehicleColumn;
    @FXML private TableColumn<ParkingRecord, String> tokenColumn;
    @FXML private TableColumn<ParkingRecord, Integer> slotColumn;
    @FXML private TableColumn<ParkingRecord, Timestamp> entryColumn;
    @FXML private TableColumn<ParkingRecord, Timestamp> exitColumn;
    @FXML private TableColumn<ParkingRecord, Double> feeColumn;
    @FXML private TableColumn<ParkingRecord, String> statusColumn;
    @FXML private Label statsLabel;
    @FXML private RadioButton activeRadio;
    @FXML private RadioButton allRadio;
    @FXML private Button refreshButton;
    
    private ParkingService service = new ParkingService();
    private ToggleGroup viewToggle;

    @FXML
    public void initialize() {
        vehicleColumn.setCellValueFactory(new PropertyValueFactory<>("vehicleNo"));
        tokenColumn.setCellValueFactory(new PropertyValueFactory<>("token"));
        slotColumn.setCellValueFactory(new PropertyValueFactory<>("slotNo"));
        entryColumn.setCellValueFactory(new PropertyValueFactory<>("entryTime"));
        exitColumn.setCellValueFactory(new PropertyValueFactory<>("exitTime"));
        feeColumn.setCellValueFactory(new PropertyValueFactory<>("fee"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Format fee column
        feeColumn.setCellFactory(column -> new TableCell<ParkingRecord, Double>() {
            @Override
            protected void updateItem(Double item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null || item == 0.0) {
                    setText("");
                } else {
                    setText("₹" + String.format("%.2f", item));
                }
            }
        });
        
        // Setup toggle group
        viewToggle = new ToggleGroup();
        activeRadio.setToggleGroup(viewToggle);
        allRadio.setToggleGroup(viewToggle);
        activeRadio.setSelected(true);
        
        viewToggle.selectedToggleProperty().addListener((obs, old, newVal) -> loadData());
        
        loadData();
    }

    @FXML
    private void loadData() {
        ObservableList<ParkingRecord> records;
        
        if (activeRadio.isSelected()) {
            records = FXCollections.observableArrayList(service.getActiveRecords());
            statsLabel.setText("Active Vehicles: " + records.size());
        } else {
            records = FXCollections.observableArrayList(service.getAllRecords());
            long activeCount = records.stream()
                .filter(r -> "ACTIVE".equals(r.getStatus()))
                .count();
            statsLabel.setText("Total Records: " + records.size() + 
                             " | Active: " + activeCount + 
                             " | Completed: " + (records.size() - activeCount));
        }
        
        statusTable.setItems(records);
    }
}