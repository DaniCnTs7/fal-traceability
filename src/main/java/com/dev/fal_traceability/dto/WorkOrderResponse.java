package com.dev.fal_traceability.dto;

import java.time.Instant;

import com.dev.fal_traceability.domain.Station;
import com.dev.fal_traceability.domain.WorkOrder;
import com.dev.fal_traceability.domain.WorkOrderStatus;

public record WorkOrderResponse(
    Long id,
    String serialNumber,
    String model,
    WorkOrderStatus status,
    Station station,
    Instant createdAt,
    Instant completedAt) {
  public static WorkOrderResponse from(WorkOrder workOrder) {
    return new WorkOrderResponse(
        workOrder.getId(),
        workOrder.getSerialNumber(),
        workOrder.getModel(),
        workOrder.getStatus(),
        workOrder.getStation(),
        workOrder.getCreatedAt(),
        workOrder.getCompletedAt());
  }
}
