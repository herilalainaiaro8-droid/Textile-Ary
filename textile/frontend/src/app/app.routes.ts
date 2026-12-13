import { Routes } from '@angular/router';
import { authGuard, roleGuard } from './core/auth.guard';

const manager = roleGuard('ADMIN', 'MANAGER');
const admin = roleGuard('ADMIN');

export const routes: Routes = [
  { path: 'login', loadComponent: () => import('./pages/login').then(m => m.LoginPage) },

  { path: 'dashboard', canActivate: [authGuard], loadComponent: () => import('./pages/dashboard').then(m => m.DashboardPage) },

  { path: 'orders', canActivate: [authGuard], loadComponent: () => import('./pages/orders-list').then(m => m.OrdersListPage) },
  { path: 'orders/new', canActivate: [manager], loadComponent: () => import('./pages/order-form').then(m => m.OrderFormPage) },
  { path: 'orders/delayed', canActivate: [authGuard], loadComponent: () => import('./pages/delayed').then(m => m.DelayedPage) },
  { path: 'orders/:id', canActivate: [authGuard], loadComponent: () => import('./pages/order-detail').then(m => m.OrderDetailPage) },

  { path: 'quality', canActivate: [authGuard], loadComponent: () => import('./pages/quality').then(m => m.QualityPage) },
  { path: 'deliveries', canActivate: [authGuard], loadComponent: () => import('./pages/deliveries').then(m => m.DeliveriesPage) },
  { path: 'statistiques', canActivate: [authGuard], loadComponent: () => import('./pages/statistiques').then(m => m.StatistiquesPage) },

  { path: 'clients', canActivate: [manager], loadComponent: () => import('./pages/clients').then(m => m.ClientsPage) },
  { path: 'clients/new', canActivate: [manager], loadComponent: () => import('./pages/client-form').then(m => m.ClientFormPage) },
  { path: 'clients/:id/edit', canActivate: [manager], loadComponent: () => import('./pages/client-form').then(m => m.ClientFormPage) },

  { path: 'products', canActivate: [manager], loadComponent: () => import('./pages/products').then(m => m.ProductsPage) },
  { path: 'products/new', canActivate: [manager], loadComponent: () => import('./pages/product-form').then(m => m.ProductFormPage) },
  { path: 'products/:id/edit', canActivate: [manager], loadComponent: () => import('./pages/product-form').then(m => m.ProductFormPage) },

  { path: 'admin/users', canActivate: [admin], loadComponent: () => import('./pages/users').then(m => m.UsersPage) },
  { path: 'admin/users/new', canActivate: [admin], loadComponent: () => import('./pages/user-form').then(m => m.UserFormPage) },
  { path: 'admin/users/:id/edit', canActivate: [admin], loadComponent: () => import('./pages/user-form').then(m => m.UserFormPage) },

  { path: '', pathMatch: 'full', redirectTo: 'dashboard' },
  { path: '**', redirectTo: 'dashboard' }
];
