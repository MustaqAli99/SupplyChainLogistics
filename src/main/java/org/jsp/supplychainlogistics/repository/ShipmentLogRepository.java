package org.jsp.supplychainlogistics.repository;


import java.util.List;

import org.jsp.supplychainlogistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShipmentLogRepository extends JpaRepository<ShipmentLog, Long> {
	// Spring Boot automatically writes the SQL query for this!
    List<ShipmentLog> findByShipmentId(Long shipmentId);
}
