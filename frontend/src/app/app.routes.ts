import { Routes } from '@angular/router';
import { Login } from './features/login/login';
import { WorkOrders } from './features/work-orders/work-orders';
import { authGuard } from './core/auth.guard';
import { guestGuard } from './core/guest.guard';
import { WorkOrderDetail } from './features/work-order-detail/work-order-detail';
import { ProductionLine } from './features/production-line/production-line';

export const routes: Routes = [
  { path: 'login', component: Login, canActivate: [guestGuard] },
  { path: 'work-orders', component: WorkOrders, canActivate: [authGuard] },
  { path: 'work-orders/:id', component: WorkOrderDetail, canActivate: [authGuard] },
  { path: 'production-line', component: ProductionLine, canActivate: [authGuard] },
  { path: '', redirectTo: 'work-orders', pathMatch: 'full' },
  { path: '**', redirectTo: 'work-orders' },
];
