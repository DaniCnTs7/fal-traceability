package com.dev.fal_traceability.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dev.fal_traceability.domain.NonConformity;

public interface NonConformityRepository extends JpaRepository<NonConformity, Long> {
  boolean existsByWorkOrderIdAndStatus(Long workOrderId, NonConformity.Status status);

  List<NonConformity> findByWorkOrderIdOrderByReportedAtDesc(Long workOrderId);

}
