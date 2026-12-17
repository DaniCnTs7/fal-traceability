package com.dev.fal_traceability.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dev.fal_traceability.domain.WorkOrder;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, Long> {
  Optional<WorkOrder> findBySerialNumber(String serialNumber);

  boolean existsBySerialNumber(String serialNumber);
}
