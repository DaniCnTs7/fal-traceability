package com.dev.fal_traceability.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import com.dev.fal_traceability.domain.WorkOrder;
import com.dev.fal_traceability.dto.AdvanceStationRequest;
import com.dev.fal_traceability.dto.CreateNonConformityRequest;
import com.dev.fal_traceability.dto.CreateWorkOrderRequest;
import com.dev.fal_traceability.dto.NonConformityResponse;
import com.dev.fal_traceability.dto.PartResponse;
import com.dev.fal_traceability.dto.TraceabilityEventResponse;
import com.dev.fal_traceability.dto.WorkOrderResponse;
import com.dev.fal_traceability.service.WorkOrderService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {
  private final WorkOrderService workOrderService;

  public WorkOrderController(WorkOrderService workOrderService) {
    this.workOrderService = workOrderService;
  }

  @PostMapping
  @ResponseStatus(HttpStatus.CREATED)
  public WorkOrderResponse create(@Valid @RequestBody CreateWorkOrderRequest request, Authentication auth) {
    WorkOrder workOrder = workOrderService.create(request, auth.getName());
    return WorkOrderResponse.from(workOrder);
  }

  @PostMapping("/{id}/advance")
  public WorkOrderResponse advance(@PathVariable Long id, @Valid @RequestBody AdvanceStationRequest request,
      Authentication auth) {
    WorkOrder workOrder = workOrderService.advance(id, request, auth.getName());
    return WorkOrderResponse.from(workOrder);
  }

  @PostMapping("/{id}/non-conformities")
  @ResponseStatus(HttpStatus.CREATED)
  public NonConformityResponse openNonConformity(@PathVariable Long id,
      @Valid @RequestBody CreateNonConformityRequest request, Authentication auth) {
    return NonConformityResponse.from(workOrderService.openNonConformity(id, request, auth.getName()));
  }

  @GetMapping
  public List<WorkOrderResponse> findAll() {
    List<WorkOrder> workOrders = workOrderService.findAll();
    return workOrders.stream()
        .map(WorkOrderResponse::from)
        .toList();
  }

  @GetMapping("/{id}")
  public WorkOrderResponse findById(@PathVariable Long id) {
    return WorkOrderResponse.from(workOrderService.findById(id));
  }

  @GetMapping("/{id}/events")
  public List<TraceabilityEventResponse> events(@PathVariable Long id) {
    return workOrderService.findEvents(id).stream()
        .map(TraceabilityEventResponse::from)
        .toList();
  }

  @GetMapping("/{id}/parts")
  public List<PartResponse> parts(@PathVariable Long id) {
    return workOrderService.findParts(id).stream()
        .map(PartResponse::from).toList();
  }

  @GetMapping("/{id}/non-conformities")
  public List<NonConformityResponse> nonConformities(@PathVariable Long id) {
    return workOrderService.findNonConformities(id).stream()
        .map(NonConformityResponse::from)
        .toList();
  }

  @PatchMapping("/non-conformities/{nonConformityId}/resolve")
  public NonConformityResponse resolveNonConformity(@PathVariable Long nonConformityId, Authentication auth) {
    return NonConformityResponse.from(workOrderService.resolveNonConformity(nonConformityId, auth.getName()));
  }

}
