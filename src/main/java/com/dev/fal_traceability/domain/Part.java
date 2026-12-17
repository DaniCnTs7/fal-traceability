package com.dev.fal_traceability.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "part")
public class Part {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @Column(nullable = false, unique = true)
  private String serialNumber;

  @Column(nullable = false)
  private String partType;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "work_order_id", nullable = false)
  private WorkOrder workOrder;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Station installedAtStation;

  @Column(nullable = false)
  private Instant installedAt;

  protected Part() {
  }

  public Part(String serialNumber, String partType, WorkOrder workOrder, Station station) {
    this.serialNumber = serialNumber;
    this.partType = partType;
    this.workOrder = workOrder;
    this.installedAtStation = station;
    this.installedAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public String getSerialNumber() {
    return serialNumber;
  }

  public String getPartType() {
    return partType;
  }

  public WorkOrder getWorkOrder() {
    return workOrder;
  }

  public Station getInstalledAtStation() {
    return installedAtStation;
  }

  public Instant getInstalledAt() {
    return installedAt;
  }
}