package org.jsp.supplychainlogistics.repository;


import org.jsp.supplychainlogistics.entity.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ShipmentLogRepository extends JpaRepository<ShipmentLog, Integer> {
}
