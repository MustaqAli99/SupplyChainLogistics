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
 // 4. POST API: Create a new shipment
    // URL: POST http://localhost:8080/api/shipments
    @PostMapping
    public ResponseEntity<?> createShipment(@RequestBody Shipment shipmentRequest) {
        try {
            // We only need the product name from the frontend. 
            // The backend handles the tracking number and status securely.
            Shipment newShipment = shipmentService.createShipment(shipmentRequest.getProductName());
            return ResponseEntity.ok(newShipment);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to create shipment: " + e.getMessage());
        }
    }
    
 // GET API: Retrieve the audit trail for a specific shipment
    // URL: GET http://localhost:8080/api/shipments/{id}/logs
    @GetMapping("/{id}/logs")
    public ResponseEntity<?> getShipmentHistory(@PathVariable long id) {
        try {
            // Assuming your ShipmentService has a method to fetch logs by shipment ID
            return ResponseEntity.ok(shipmentService.getShipmentHistory(id));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to retrieve history: " + e.getMessage());
        }
    }
}
