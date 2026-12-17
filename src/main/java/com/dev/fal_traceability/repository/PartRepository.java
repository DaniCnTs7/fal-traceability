package com.dev.fal_traceability.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dev.fal_traceability.domain.Part;

public interface PartRepository extends JpaRepository<Part, Long> {
  boolean existsBySerialNumber(String serialNumber);

  List<Part> findByWorkOrderId(Long workOrderId);
}
