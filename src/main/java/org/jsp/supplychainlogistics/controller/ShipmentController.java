package org.jsp.supplychainlogistics.controller;

import org.jsp.supplychainlogistics.entity.*;
import org.jsp.supplychainlogistics.repository.*;
import org.jsp.supplychainlogistics.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = "*")
@RequestMapping("/api/shipments")
public class ShipmentController {

    @Autowired
    private ShipmentService shipmentService;

    @Autowired
    private ShipmentRepository shipmentRepository;

    // 1. GET API: View all shipments
    @GetMapping
    public List<Shipment> getAllShipments() {
        return shipmentRepository.findAll();
    }

    // 2. GET API: View a single shipment by tracking number
    @GetMapping("/{trackingNumber}")
    public ResponseEntity<?> getShipment(@PathVariable String trackingNumber) {
        Shipment shipment = shipmentRepository.findByTrackingNumber(trackingNumber);
        if (shipment == null) {
            return ResponseEntity.notFound().build(); // Returns 404 Not Found
        }
        return ResponseEntity.ok(shipment); // Returns 200 OK with the shipment JSON
    }

    // 3. PUT API: The State Machine Trigger
    @PutMapping("/{trackingNumber}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable String trackingNumber,
            @RequestParam String newStatus,
            @RequestParam Integer userId) {
        
        try {
            // Hand it off to the Service layer brain
            Shipment updatedShipment = shipmentService.updateShipmentStatus(trackingNumber, newStatus, userId);
            
            // If successful, return the updated shipment and a 200 OK status
            return ResponseEntity.ok(updatedShipment);
            
        } catch (Exception e) {
            // If the state machine rejects it (e.g., PENDING to DELIVERED), catch the error
            // and return a 400 Bad Request with the error message.
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
