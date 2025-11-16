package com.parking.service;

import java.sql.Timestamp;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import com.parking.model.ParkingRecord;
import com.parking.dao.ParkingDAO;

public class ParkingService {
    private ParkingDAO dao;
    private static final double HOURLY_RATE = 20.0; // Rs 20 per hour

    public ParkingService() {
        this.dao = new ParkingDAO();
    }

    public String generateToken() {
        UUID uuid = UUID.randomUUID();
        return uuid.toString().substring(0, 8).toUpperCase();
    }

    public String addVehicleEntry(String vehicleNo, int slotNo) {
        if (!isSlotAvailable(slotNo)) {
            return null;
        }
        
        String token = generateToken();
        Timestamp entryTime = new Timestamp(System.currentTimeMillis());
        
        ParkingRecord record = new ParkingRecord(vehicleNo, token, slotNo, 
                                                 entryTime, "ACTIVE");
        
        if (dao.insertRecord(record)) {
            return token;
        }
        return null;
    }

    public double processExit(String vehicleNo) {
        ParkingRecord record = dao.getRecordByVehicle(vehicleNo);
        
        if (record == null) {
            return -1;
        }

        Timestamp exitTime = new Timestamp(System.currentTimeMillis());
        Instant entryInstant = record.getEntryTime().toInstant();
        Instant exitInstant = exitTime.toInstant();
        
        Duration duration = Duration.between(entryInstant, exitInstant);
        long minutes = duration.toMinutes();
        double hours = Math.max(1, Math.ceil(minutes / 60.0)); // Minimum 1 hour
        
        double fee = hours * HOURLY_RATE;
        
        record.setExitTime(exitTime);
        record.setFee(fee);
        record.setStatus("COMPLETED");
        
        if (dao.updateRecord(record)) {
            return fee;
        }
        return -1;
    }

    public boolean isSlotAvailable(int slotNo) {
        return dao.isSlotFree(slotNo);
    }

    public List<ParkingRecord> getActiveRecords() {
        return dao.getActiveRecords();
    }
    
    public List<ParkingRecord> getAllRecords() {
        return dao.getAllRecords();
    }
}