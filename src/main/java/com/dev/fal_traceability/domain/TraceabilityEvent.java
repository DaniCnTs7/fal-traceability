package com.dev.fal_traceability.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "traceability_event")
public class TraceabilityEvent {

  public enum EventType {
    WORK_ORDER_CREATED,
    STATION_COMPLETED,
    PART_INSTALLED,
    NON_CONFORMITY_OPENED,
    NON_CONFORMITY_RESOLVED,
    WORK_ORDER_COMPLETED
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "work_order_id", nullable = false)
  private WorkOrder workOrder;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private EventType eventType;

  @Enumerated(EnumType.STRING)
  private Station station;

  @Column(nullable = false)
  private String username;

  @Column(length = 1000)
  private String details;

  @Column(nullable = false)
  private Instant occurredAt;

  protected TraceabilityEvent() {
  }

  public TraceabilityEvent(WorkOrder workOrder, EventType eventType, Station station,
      String username, String details) {
    this.workOrder = workOrder;
    this.eventType = eventType;
    this.station = station;
    this.username = username;
    this.details = details;
    this.occurredAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public WorkOrder getWorkOrder() {
    return workOrder;
  }

  public EventType getEventType() {
    return eventType;
  }

  public Station getStation() {
    return station;
  }

  public String getUsername() {
    return username;
  }

  public String getDetails() {
    return details;
  }

  public Instant getOccurredAt() {
    return occurredAt;
  }
}