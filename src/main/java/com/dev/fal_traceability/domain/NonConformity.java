package com.dev.fal_traceability.domain;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "non_conformity")
public class NonConformity {

  public enum Status {
    OPEN, RESOLVED
  }

  public enum Severity {
    MINOR, MAJOR, CRITICAL
  }

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  private Long id;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  @JoinColumn(name = "work_order_id", nullable = false)
  private WorkOrder workOrder;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Station station;

  @Column(nullable = false, length = 1000)
  private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Severity severity;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private Status status;

  @Column(nullable = false)
  private String reportedBy;

  @Column(nullable = false)
  private Instant reportedAt;

  private String resolvedBy;
  private Instant resolvedAt;

  protected NonConformity() {
  }

  public NonConformity(WorkOrder workOrder, Station station, String description,
      Severity severity, String reportedBy) {
    this.workOrder = workOrder;
    this.station = station;
    this.description = description;
    this.severity = severity;
    this.status = Status.OPEN;
    this.reportedBy = reportedBy;
    this.reportedAt = Instant.now();
  }

  public void resolve(String resolvedBy) {
    this.status = Status.RESOLVED;
    this.resolvedBy = resolvedBy;
    this.resolvedAt = Instant.now();
  }

  public Long getId() {
    return id;
  }

  public WorkOrder getWorkOrder() {
    return workOrder;
  }

  public Station getStation() {
    return station;
  }

  public String getDescription() {
    return description;
  }

  public Severity getSeverity() {
    return severity;
  }

  public Status getStatus() {
    return status;
  }

  public String getReportedBy() {
    return reportedBy;
  }

  public Instant getReportedAt() {
    return reportedAt;
  }

  public String getResolvedBy() {
    return resolvedBy;
  }

  public Instant getResolvedAt() {
    return resolvedAt;
  }
}