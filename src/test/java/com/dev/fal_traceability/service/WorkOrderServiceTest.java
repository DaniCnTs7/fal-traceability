package com.dev.fal_traceability.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import com.dev.fal_traceability.domain.NonConformity;
import com.dev.fal_traceability.domain.Part;
import com.dev.fal_traceability.domain.Station;
import com.dev.fal_traceability.domain.TraceabilityEvent;
import com.dev.fal_traceability.domain.WorkOrder;
import com.dev.fal_traceability.domain.WorkOrderStatus;
import com.dev.fal_traceability.dto.AdvanceStationRequest;
import com.dev.fal_traceability.repository.NonConformityRepository;
import com.dev.fal_traceability.repository.PartRepository;
import com.dev.fal_traceability.repository.TraceabilityEventRepository;
import com.dev.fal_traceability.repository.WorkOrderRepository;

@ExtendWith(MockitoExtension.class)
public class WorkOrderServiceTest {
  @Mock
  WorkOrderRepository workOrderRepository;
  @Mock
  PartRepository partRepository;
  @Mock
  NonConformityRepository nonConformityRepository;
  @Mock
  TraceabilityEventRepository traceabilityEventRepository;

  @InjectMocks
  private WorkOrderService workOrderService;

  @Test
  void advanceIsBlockedByOpenNonConformity() {
    WorkOrder workOrder = new WorkOrder("ABC-0001", "ABC");
    when(workOrderRepository.findById(1L)).thenReturn(Optional.of(workOrder));
    when(nonConformityRepository.existsByWorkOrderIdAndStatus(
        1L, NonConformity.Status.OPEN)).thenReturn(true);

    ResponseStatusException ex = assertThrows(ResponseStatusException.class,
        () -> workOrderService.advance(1L,
            new AdvanceStationRequest("SERIAL", "Engine"), "operator1"));

    assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    verify(partRepository, never()).save(any(Part.class));
  }

  @Test
  void advanceRejectsDuplicatePartSerialNumber() {
    WorkOrder workOrder = new WorkOrder("ABC-0001", "ABC");
    when(workOrderRepository.findById(1L)).thenReturn(Optional.of(workOrder));
    when(partRepository.existsBySerialNumber("SERIAL")).thenReturn(true);

    ResponseStatusException ex = assertThrows(ResponseStatusException.class,
        () -> workOrderService.advance(1L,
            new AdvanceStationRequest("SERIAL", "Engine"), "operator1"));

    assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
    assertEquals(Station.STRUCTURE, workOrder.getStation());
  }

  @Test
  void advanceInstallsPartAndMovesToNextStation() {
    WorkOrder workOrder = new WorkOrder("ABC-0001", "ABC");
    when(workOrderRepository.findById(1L)).thenReturn(Optional.of(workOrder));

    WorkOrder result = workOrderService.advance(1L,
        new AdvanceStationRequest("SERIAL", "Engine"), "operator1");

    assertEquals(Station.ENGINE, result.getStation());
    assertEquals(WorkOrderStatus.IN_ASSEMBLY, result.getStatus());
    verify(partRepository).save(any(Part.class));
    verify(traceabilityEventRepository, times(2)).save(any(TraceabilityEvent.class));
  }

  @Test
  void resolvingNonConformityUnblocksWorkOrder() {
    WorkOrder workOrder = new WorkOrder("ABC-0001", "ABC");
    workOrder.block();
    NonConformity nc = new NonConformity(workOrder, Station.STRUCTURE,
        "Scratch on frame", NonConformity.Severity.MAJOR, "operator1");
    when(nonConformityRepository.findById(7L)).thenReturn(Optional.of(nc));

    NonConformity result = workOrderService.resolveNonConformity(7L, "quality1");

    assertEquals(NonConformity.Status.RESOLVED, result.getStatus());
    assertEquals("quality1", result.getResolvedBy());
    assertEquals(WorkOrderStatus.IN_ASSEMBLY, workOrder.getStatus());
  }
}
