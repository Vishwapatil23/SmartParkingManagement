package com.parking.dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import com.parking.model.ParkingRecord;
import com.parking.util.DatabaseConnection;

public class ParkingDAO {
    
    public boolean insertRecord(ParkingRecord record) {
        String sql = "INSERT INTO ParkingRecords (vehicle_no, token, slot_no, " +
                     "entry_time, status) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, record.getVehicleNo());
            stmt.setString(2, record.getToken());
            stmt.setInt(3, record.getSlotNo());
            stmt.setTimestamp(4, record.getEntryTime());
            stmt.setString(5, record.getStatus());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean updateRecord(ParkingRecord record) {
        String sql = "UPDATE ParkingRecords SET exit_time = ?, fee = ?, " +
                     "status = ? WHERE vehicle_no = ?";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setTimestamp(1, record.getExitTime());
            stmt.setDouble(2, record.getFee());
            stmt.setString(3, record.getStatus());
            stmt.setString(4, record.getVehicleNo());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public ParkingRecord getRecordByVehicle(String vehicleNo) {
        String sql = "SELECT * FROM ParkingRecords WHERE vehicle_no = ? AND status = 'ACTIVE'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setString(1, vehicleNo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return new ParkingRecord(
                    rs.getString("vehicle_no"),
                    rs.getString("token"),
                    rs.getInt("slot_no"),
                    rs.getTimestamp("entry_time"),
                    rs.getString("status")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public boolean isSlotFree(int slotNo) {
        String sql = "SELECT COUNT(*) FROM ParkingRecords WHERE slot_no = ? " +
                     "AND status = 'ACTIVE'";
        
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            
            stmt.setInt(1, slotNo);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt(1) == 0;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }

    public List<ParkingRecord> getActiveRecords() {
        List<ParkingRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM ParkingRecords WHERE status = 'ACTIVE' ORDER BY entry_time DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                records.add(new ParkingRecord(
                    rs.getString("vehicle_no"),
                    rs.getString("token"),
                    rs.getInt("slot_no"),
                    rs.getTimestamp("entry_time"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }
    
    public List<ParkingRecord> getAllRecords() {
        List<ParkingRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM ParkingRecords ORDER BY entry_time DESC";
        
        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                records.add(new ParkingRecord(
                    rs.getString("vehicle_no"),
                    rs.getString("token"),
                    rs.getInt("slot_no"),
                    rs.getTimestamp("entry_time"),
                    rs.getTimestamp("exit_time"),
                    rs.getDouble("fee"),
                    rs.getString("status")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return records;
    }
}