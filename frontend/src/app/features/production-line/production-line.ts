import { Component, OnDestroy, OnInit, computed, inject, signal } from '@angular/core';
import { Router } from '@angular/router';
import { WorkOrder, WorkOrderService } from '../../core/work-order.service';
import { CdkDragDrop, DragDropModule } from '@angular/cdk/drag-drop';
import { FormsModule } from '@angular/forms';

const STATIONS = ['STRUCTURE', 'ENGINE', 'AVIONICS', 'FINAL_TESTS'] as const;

@Component({
  selector: 'app-production-line',
  imports: [DragDropModule, FormsModule],
  templateUrl: './production-line.html',
  styleUrl: './production-line.css',
})
export class ProductionLine implements OnInit, OnDestroy {
  private readonly workOrderService = inject(WorkOrderService);
  private readonly router = inject(Router);

  readonly workOrders = signal<WorkOrder[]>([]);
  readonly stations = STATIONS;
  readonly pendingOrder = signal<WorkOrder | null>(null);
  readonly error = signal<string | null>(null);
  partSerialNumber = '';
  partType = '';

  onDrop(event: CdkDragDrop<WorkOrder[]>, targetStation: string): void {
    const order = event.item.data as WorkOrder;
    const currentIndex = STATIONS.indexOf(order.station);
    const targetIndex = STATIONS.indexOf(targetStation as (typeof STATIONS)[number]);

    const movesToNextStation = targetIndex === currentIndex + 1;
    const completesFinalTests = targetStation === 'COMPLETED' && order.station === 'FINAL_TESTS';

    if (order.status === 'COMPLETED' || (!movesToNextStation && !completesFinalTests)) {
      this.error.set('Work orders can only move on the next station');
      this.load();
      return;
    }

    this.error.set(null);
    this.partSerialNumber = '';
    this.partType = '';
    this.pendingOrder.set(order);
  }

  confirmAdvance(): void {
    const order = this.pendingOrder();
    if (!order) return;

    this.workOrderService.advance(order.id, this.partSerialNumber, this.partType).subscribe({
      next: () => {
        this.pendingOrder.set(null);
        this.load();
      },
      error: (err) => {
        this.error.set(err.error?.message ?? 'Could not advance');
        this.pendingOrder.set(null);
        this.load();
      },
    });
  }

  cancelAdvance(): void {
    this.pendingOrder.set(null);
    this.load();
  }

  readonly byStation = computed(() => {
    const groups = new Map<string, WorkOrder[]>();
    for (const station of STATIONS) {
      groups.set(station, []);
    }
    groups.set('COMPLETED', []);
    for (const order of this.workOrders()) {
      if (order.status === 'COMPLETED') {
        groups.get('COMPLETED')!.push(order);
      } else {
        groups.get(order.station)!.push(order);
      }
    }
    return groups;
  });

  private refreshTimer: ReturnType<typeof setInterval> | null = null;

  ngOnInit(): void {
    this.load();
    this.refreshTimer = setInterval(() => this.load(), 10_000);
  }

  ngOnDestroy(): void {
    if (this.refreshTimer) {
      clearInterval(this.refreshTimer);
    }
  }

  load(): void {
    this.workOrderService.findAll().subscribe({
      next: (orders) => this.workOrders.set(orders),
    });
  }

  open(order: WorkOrder): void {
    this.router.navigate(['/work-orders', order.id]);
  }
}
