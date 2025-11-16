package com.parking.model;

import javafx.beans.property.*;
import java.sql.Timestamp;

public class ParkingRecord {
    private final StringProperty vehicleNo;
    private final StringProperty token;
    private final IntegerProperty slotNo;
    private final ObjectProperty<Timestamp> entryTime;
    private final ObjectProperty<Timestamp> exitTime;
    private final DoubleProperty fee;
    private final StringProperty status;

    public ParkingRecord(String vehicleNo, String token, int slotNo, 
                        Timestamp entryTime, String status) {
        this.vehicleNo = new SimpleStringProperty(vehicleNo);
        this.token = new SimpleStringProperty(token);
        this.slotNo = new SimpleIntegerProperty(slotNo);
        this.entryTime = new SimpleObjectProperty<>(entryTime);
        this.exitTime = new SimpleObjectProperty<>();
        this.fee = new SimpleDoubleProperty(0.0);
        this.status = new SimpleStringProperty(status);
    }
    
    public ParkingRecord(String vehicleNo, String token, int slotNo, 
                        Timestamp entryTime, Timestamp exitTime, 
                        double fee, String status) {
        this(vehicleNo, token, slotNo, entryTime, status);
        this.exitTime.set(exitTime);
        this.fee.set(fee);
    }

    // Getters
    public String getVehicleNo() { return vehicleNo.get(); }
    public StringProperty vehicleNoProperty() { return vehicleNo; }
    
    public String getToken() { return token.get(); }
    public StringProperty tokenProperty() { return token; }
    
    public int getSlotNo() { return slotNo.get(); }
    public IntegerProperty slotNoProperty() { return slotNo; }
    
    public Timestamp getEntryTime() { return entryTime.get(); }
    public ObjectProperty<Timestamp> entryTimeProperty() { return entryTime; }
    
    public Timestamp getExitTime() { return exitTime.get(); }
    public void setExitTime(Timestamp exitTime) { this.exitTime.set(exitTime); }
    public ObjectProperty<Timestamp> exitTimeProperty() { return exitTime; }
    
    public double getFee() { return fee.get(); }
    public void setFee(double fee) { this.fee.set(fee); }
    public DoubleProperty feeProperty() { return fee; }
    
    public String getStatus() { return status.get(); }
    public void setStatus(String status) { this.status.set(status); }
    public StringProperty statusProperty() { return status; }
}