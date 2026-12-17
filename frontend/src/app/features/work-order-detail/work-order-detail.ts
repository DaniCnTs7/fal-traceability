import { Component, OnInit, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AuthService } from '../../core/auth.service';
import {
  NonConformity,
  Part,
  TraceabilityEvent,
  WorkOrder,
  WorkOrderService,
} from '../../core/work-order.service';

@Component({
  selector: 'app-work-order-detail',
  imports: [FormsModule, RouterLink, DatePipe],
  templateUrl: './work-order-detail.html',
  styleUrl: './work-order-detail.css',
})
export class WorkOrderDetail implements OnInit {
  private readonly workOrderService = inject(WorkOrderService);
  private readonly authService = inject(AuthService);
  private readonly route = inject(ActivatedRoute);

  readonly order = signal<WorkOrder | null>(null);
  readonly parts = signal<Part[]>([]);
  readonly nonConformities = signal<NonConformity[]>([]);
  readonly events = signal<TraceabilityEvent[]>([]);
  readonly error = signal<string | null>(null);
  readonly role = this.authService.role;

  private id = 0;

  partSerialNumber = '';
  partType = '';
  ncDescription = '';
  ncSeverity = 'MAJOR';

  ngOnInit(): void {
    this.id = Number(this.route.snapshot.paramMap.get('id'));
    this.load();
  }

  load(): void {
    this.workOrderService.findById(this.id).subscribe({
      next: (order) => this.order.set(order),
      error: () => this.error.set('Could not load work order'),
    });
    this.workOrderService.findParts(this.id).subscribe({
      next: (parts) => this.parts.set(parts),
    });
    this.workOrderService.findNonConformities(this.id).subscribe({
      next: (ncs) => this.nonConformities.set(ncs),
    });
    this.workOrderService.findEvents(this.id).subscribe({
      next: (events) => this.events.set(events),
    });
  }

  advance(): void {
    this.error.set(null);
    this.workOrderService.advance(this.id, this.partSerialNumber, this.partType).subscribe({
      next: () => {
        this.partSerialNumber = '';
        this.partType = '';
        this.load();
      },
      error: (err) => this.error.set(err.error?.message ?? 'Could not advance'),
    });
  }

  openNonConformity(): void {
    this.error.set(null);
    this.workOrderService
      .openNonConformity(this.id, this.ncDescription, this.ncSeverity)
      .subscribe({
        next: () => {
          this.ncDescription = '';
          this.load();
        },
        error: (err) => this.error.set(err.error?.message ?? 'Could not open non-conformity'),
      });
  }

  resolve(nc: NonConformity): void {
    this.error.set(null);
    this.workOrderService.resolveNonConformity(nc.id).subscribe({
      next: () => this.load(),
      error: (err) => this.error.set(err.error?.message ?? 'Could not resolve'),
    });
  }
}
