package com.dev.fal_traceability.service;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.dev.fal_traceability.domain.NonConformity;
import com.dev.fal_traceability.domain.Part;
import com.dev.fal_traceability.domain.Station;
import com.dev.fal_traceability.domain.TraceabilityEvent;
import com.dev.fal_traceability.domain.WorkOrder;
import com.dev.fal_traceability.dto.AdvanceStationRequest;
import com.dev.fal_traceability.dto.CreateNonConformityRequest;
import com.dev.fal_traceability.dto.CreateWorkOrderRequest;
import com.dev.fal_traceability.repository.NonConformityRepository;
import com.dev.fal_traceability.repository.PartRepository;
import com.dev.fal_traceability.repository.TraceabilityEventRepository;
import com.dev.fal_traceability.repository.WorkOrderRepository;

@Service
public class WorkOrderService {
  private final WorkOrderRepository workOrderRepository;
  private final TraceabilityEventRepository traceabilityEventRepository;
  private final NonConformityRepository nonConformityRepository;
  private final PartRepository partRepository;

  public WorkOrderService(WorkOrderRepository workOrderRepository,
      TraceabilityEventRepository traceabilityEventRepository,
      NonConformityRepository nonConformityRepository,
      PartRepository partRepository) {
    this.workOrderRepository = workOrderRepository;
    this.traceabilityEventRepository = traceabilityEventRepository;
    this.nonConformityRepository = nonConformityRepository;
    this.partRepository = partRepository;
  }

  @Transactional
  public WorkOrder create(CreateWorkOrderRequest request, String username) {
    if (workOrderRepository.existsBySerialNumber(request.serialNumber())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format("A work order with serial number %s already exists.", request.serialNumber()));
    }

    WorkOrder workOrder = new WorkOrder(request.serialNumber(), request.model());
    workOrder = workOrderRepository.save(workOrder);

    TraceabilityEvent event = new TraceabilityEvent(workOrder, TraceabilityEvent.EventType.WORK_ORDER_CREATED,
        workOrder.getStation(), username, "Work order created for model " + request.model());
    traceabilityEventRepository.save(event);

    return workOrder;
  }

  @Transactional(readOnly = true)
  public List<WorkOrder> findAll() {
    return workOrderRepository.findAll();
  }

  @Transactional
  public WorkOrder advance(Long workOrderId, AdvanceStationRequest request, String username) {
    WorkOrder workOrder = findWorkOrderOrThrow(workOrderId);

    if (workOrder.isCompleted()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format("Work order %s is already completed", workOrderId));
    }

    if (nonConformityRepository.existsByWorkOrderIdAndStatus(workOrderId, NonConformity.Status.OPEN)) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format("Work order %s is blocked by an open non-conformity", workOrderId));
    }

    if (partRepository.existsBySerialNumber(request.partSerialNumber())) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format("Part %s is already installed", request.partSerialNumber()));
    }

    Station completedStation = workOrder.getStation();
    Part part = new Part(request.partSerialNumber(), request.partType(), workOrder, completedStation);
    partRepository.save(part);

    TraceabilityEvent event = new TraceabilityEvent(workOrder, TraceabilityEvent.EventType.PART_INSTALLED,
        completedStation, username, String.format("Installed part %s (%s)", request.partSerialNumber(),
            request.partType()));
    traceabilityEventRepository.save(event);

    workOrder.advanceToNextStation();
    traceabilityEventRepository.save(new TraceabilityEvent(workOrder, workOrder.isCompleted()
        ? TraceabilityEvent.EventType.WORK_ORDER_COMPLETED
        : TraceabilityEvent.EventType.STATION_COMPLETED,
        completedStation, username, workOrder.isCompleted()
            ? "Work order completed"
            : String.format("Station %s completed", completedStation)));

    return workOrder;
  }

  @Transactional
  public NonConformity openNonConformity(Long workOrderId, CreateNonConformityRequest request, String username) {
    WorkOrder workOrder = findWorkOrderOrThrow(workOrderId);
    if (workOrder.isCompleted()) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format("Work order %s is already completed", workOrderId));
    }

    NonConformity nonConformity = new NonConformity(workOrder, workOrder.getStation(), request.description(),
        request.severity(), username);
    nonConformity = nonConformityRepository.save(nonConformity);

    workOrder.block();

    TraceabilityEvent event = new TraceabilityEvent(workOrder, TraceabilityEvent.EventType.NON_CONFORMITY_OPENED,
        workOrder.getStation(), username,
        String.format("Non-conformity opened (%s): %s for work order %s", request.severity(), request.description(),
            workOrderId));
    traceabilityEventRepository.save(event);

    return nonConformity;
  }

  @Transactional
  public NonConformity resolveNonConformity(Long nonConformityId, String username) {
    NonConformity nonConformity = nonConformityRepository.findById(nonConformityId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
            "Non-conformity " + nonConformityId + " not found"));

    if (nonConformity.getStatus() == NonConformity.Status.RESOLVED) {
      throw new ResponseStatusException(HttpStatus.CONFLICT,
          String.format("Non-conformity %s is already resolved", nonConformityId));
    }

    nonConformity.resolve(username);
    WorkOrder workOrder = nonConformity.getWorkOrder();
    boolean stillBlocked = nonConformityRepository.existsByWorkOrderIdAndStatus(workOrder.getId(),
        NonConformity.Status.OPEN);

    if (!stillBlocked && !workOrder.isCompleted()) {
      workOrder.unblock();
    }

    TraceabilityEvent event = new TraceabilityEvent(workOrder, TraceabilityEvent.EventType.NON_CONFORMITY_RESOLVED,
        nonConformity.getStation(), username,
        String.format("Non-conformity %s resolved", nonConformityId));
    traceabilityEventRepository.save(event);

    return nonConformity;
  }

  @Transactional(readOnly = true)
  public WorkOrder findById(Long workOrderId) {
    return findWorkOrderOrThrow(workOrderId);
  }

  @Transactional(readOnly = true)
  public List<TraceabilityEvent> findEvents(Long workOrderId) {
    findWorkOrderOrThrow(workOrderId);
    return traceabilityEventRepository.findByWorkOrderIdOrderByOccurredAtAsc(workOrderId);
  }

  @Transactional(readOnly = true)
  public List<Part> findParts(Long workOrderId) {
    findWorkOrderOrThrow(workOrderId);
    return partRepository.findByWorkOrderId(workOrderId);
  }

  @Transactional(readOnly = true)
  public List<NonConformity> findNonConformities(Long workOrderId) {
    findWorkOrderOrThrow(workOrderId);
    return nonConformityRepository.findByWorkOrderIdOrderByReportedAtDesc(workOrderId);
  }

  private WorkOrder findWorkOrderOrThrow(Long workOrderId) {
    return workOrderRepository.findById(workOrderId)
        .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,
            "Work order " + workOrderId + " not found"));
  }
}
