package org.jsp.supplychainlogistics.service;

import java.util.List;

import org.jsp.supplychainlogistics.entity.*;
import org.jsp.supplychainlogistics.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import jakarta.transaction.Transactional;

@Service
public class ShipmentService {

    @Autowired
    private ShipmentRepository shipmentRepository;

    @Autowired
    private ShipmentLogRepository shipmentLogRepository;

    @Autowired
    private UserRepository userRepository;

    @Transactional
    public Shipment updateShipmentStatus(String trackingNumber, String newStatus, Integer userId) throws Exception {
        
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber);
        if (shipment == null) {
            throw new Exception("Shipment not found!");
        }

        String currentStatus = shipment.getStatus();

        if (!isValidTransition(currentStatus, newStatus)) {
            throw new Exception("Illegal state transition from " + currentStatus + " to " + newStatus);
        }

        // 1. Fetch the user making the change
        User user = userRepository.findById(userId).orElseThrow(() -> new Exception("User not found"));

        // 2. Create the Audit Log
        ShipmentLog log = new ShipmentLog();
        log.setShipment(shipment);
        log.setChangedByUser(user);
        log.setPreviousStatus(currentStatus);
        log.setNewStatus(newStatus);
        
        // 3. Update the Shipment
        shipment.setStatus(newStatus);

        // 4. Save both to the database
        shipmentLogRepository.save(log);
        return shipmentRepository.save(shipment);
    }
 // CREATE NEW SHIPMENT LOGIC
    public Shipment createShipment(String productName) {
        Shipment newShipment = new Shipment();
        
        // 1. Auto-generate a random 8-character tracking number
        String randomUUID = java.util.UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        newShipment.setTrackingNumber("TRK-" + randomUUID);
        
        // 2. Set the details
        newShipment.setProductName(productName);
        newShipment.setStatus("PENDING"); // State machine always starts here
        newShipment.setCreatedAt(java.time.LocalDateTime.now());
        
        // 3. Save to MySQL
        return shipmentRepository.save(newShipment);
    }

    // Helper method to enforce strict logistics rules
    private boolean isValidTransition(String current, String next) {
        if (current.equals("PENDING") && next.equals("PACKED")) return true;
        if (current.equals("PACKED") && next.equals("SHIPPED")) return true;
        if (current.equals("SHIPPED") && next.equals("DELIVERED")) return true;
        
        // If it doesn't match the strict flow above, reject it.
        return false;
    }
 // Fetch logs from the repository
    public java.util.List<ShipmentLog> getShipmentHistory(long shipmentId) {
        java.util.List<ShipmentLog> logs = shipmentLogRepository.findByShipmentId(shipmentId);
        
        // Never return null. If there are no logs, return an empty list.
        if (logs == null) {
            return new java.util.ArrayList<>();
        }
        return logs;
    }
//	public List<ShipmentLog> getShipmentHistory(long id) {
//		// TODO Auto-generated method stub
//		return null;
//	}
}
