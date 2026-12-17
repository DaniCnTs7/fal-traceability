import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';

export interface WorkOrder {
  id: number;
  serialNumber: string;
  model: string;
  status: 'CREATED' | 'IN_ASSEMBLY' | 'BLOCKED' | 'COMPLETED';
  station: 'STRUCTURE' | 'ENGINE' | 'AVIONICS' | 'FINAL_TESTS';
  createdAt: string;
  completedAt: string;
}

export interface Part {
  id: number;
  serialNumber: string;
  partType: string;
  installedAtStation: string;
  installedAt: string;
}

export interface NonConformity {
  id: number;
  workOrderId: number;
  station: string;
  description: string;
  severity: 'MINOR' | 'MAJOR' | 'CRITICAL';
  status: 'OPEN' | 'RESOLVED';
  reportedBy: string;
  reportedAt: string;
  resolvedBy: string | null;
  resolvedAt: string | null;
}

export interface TraceabilityEvent {
  id: number;
  eventType: string;
  station: string | null;
  username: string;
  details: string;
  occurredAt: string;
}

@Injectable({ providedIn: 'root' })
export class WorkOrderService {
  private readonly http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/work-orders';

  findAll(): Observable<WorkOrder[]> {
    return this.http.get<WorkOrder[]>(this.apiUrl);
  }

  create(serialNumber: string, model: string): Observable<WorkOrder> {
    return this.http.post<WorkOrder>(this.apiUrl, { serialNumber, model });
  }

  findById(id: number): Observable<WorkOrder> {
    return this.http.get<WorkOrder>(`${this.apiUrl}/${id}`);
  }

  findParts(id: number): Observable<Part[]> {
    return this.http.get<Part[]>(`${this.apiUrl}/${id}/parts`);
  }

  findNonConformities(id: number): Observable<NonConformity[]> {
    return this.http.get<NonConformity[]>(`${this.apiUrl}/${id}/non-conformities`);
  }

  findEvents(id: number): Observable<TraceabilityEvent[]> {
    return this.http.get<TraceabilityEvent[]>(`${this.apiUrl}/${id}/events`);
  }

  advance(id: number, partSerialNumber: string, partType: string): Observable<WorkOrder> {
    return this.http.post<WorkOrder>(`${this.apiUrl}/${id}/advance`, {
      partSerialNumber,
      partType,
    });
  }

  openNonConformity(id: number, description: string, severity: string): Observable<NonConformity> {
    return this.http.post<NonConformity>(`${this.apiUrl}/${id}/non-conformities`, {
      description,
      severity,
    });
  }

  resolveNonConformity(nonConformityId: number): Observable<NonConformity> {
    return this.http.patch<NonConformity>(
      `${this.apiUrl}/non-conformities/${nonConformityId}/resolve`,
      {},
    );
  }
}
