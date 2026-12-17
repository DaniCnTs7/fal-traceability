package com.dev.fal_traceability.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.dev.fal_traceability.domain.TraceabilityEvent;

public interface TraceabilityEventRepository extends JpaRepository<TraceabilityEvent, Long> {
  List<TraceabilityEvent> findByWorkOrderIdOrderByOccurredAtAsc(Long workOrderId);
}
