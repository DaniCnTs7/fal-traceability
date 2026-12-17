package com.dev.fal_traceability.domain;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;

@Entity
@Table(name = "work_order")
public class WorkOrder {
  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String serialNumber;

  @Column(nullable = false)
  private String model;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private WorkOrderStatus status;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Station station;

  @Column(nullable = false)
  private Instant createdAt;

  private Instant completedAt;

  @Version
  private Long version;

  protected WorkOrder() {
  }

  public WorkOrder(String serialNumber, String model) {
    this.serialNumber = serialNumber;
    this.model = model;
    this.status = WorkOrderStatus.CREATED;
    this.station = Station.STRUCTURE;
    this.createdAt = Instant.now();
  }

  public void startAssembly() {
    this.status = WorkOrderStatus.IN_ASSEMBLY;
  }

  public void advanceToNextStation() {
    Station nextStation = this.station.next();
    if (nextStation == null) {
      this.status = WorkOrderStatus.COMPLETED;
      this.completedAt = Instant.now();
    } else {
      this.station = nextStation;
      this.status = WorkOrderStatus.IN_ASSEMBLY;
    }
  }

  public void block() {
    this.status = WorkOrderStatus.BLOCKED;
  }

  public void unblock() {
    this.status = WorkOrderStatus.IN_ASSEMBLY;
  }

  public boolean isCompleted() {
    return this.status == WorkOrderStatus.COMPLETED;
  }

  public Long getId() {
    return id;
  }

  public String getSerialNumber() {
    return serialNumber;
  }

  public String getModel() {
    return model;
  }

  public WorkOrderStatus getStatus() {
    return status;
  }

  public Station getStation() {
    return station;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getCompletedAt() {
    return completedAt;
  }
}
