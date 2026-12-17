import { Component, inject, OnInit, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { WorkOrder, WorkOrderService } from '../../core/work-order.service';
import { AuthService } from '../../core/auth.service';
import { Router, RouterLink } from '@angular/router';

@Component({
  imports: [FormsModule, RouterLink],
  selector: 'app-work-orders',
  styleUrl: './work-orders.css',
  templateUrl: './work-orders.html',
})
export class WorkOrders implements OnInit {
  private readonly workOrderService = inject(WorkOrderService);
  private readonly authService = inject(AuthService);
  private readonly router = inject(Router);

  readonly workOrders = signal<WorkOrder[]>([]);
  readonly error = signal<string | null>(null);
  readonly username = this.authService.username;
  readonly role = this.authService.role;

  newSerialNumber = '';
  newModel = '';

  ngOnInit(): void {
    this.load();
  }

  load(): void {
    this.workOrderService.findAll().subscribe({
      next: (orders) => this.workOrders.set(orders),
      error: () => this.error.set('Could not load work orders page'),
    });
  }

  create(): void {
    this.error.set(null);
    this.workOrderService.create(this.newSerialNumber, this.newModel).subscribe({
      next: () => {
        this.newSerialNumber = '';
        this.newModel = '';
        this.load();
      },
      error: (err) => this.error.set(err.error?.message ?? 'Could not create work order'),
    });
  }

  logout(): void {
    this.authService.logout();
    this.router.navigate(['/login']);
  }

  open(order: WorkOrder): void {
    this.router.navigate(['/work-orders', order.id]);
  }
}
