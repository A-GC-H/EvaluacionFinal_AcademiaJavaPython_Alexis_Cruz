import { Routes } from '@angular/router';
import { authGuard } from './core/guards/auth.guard';

export const routes: Routes = [
  {
    path: 'login',
    loadComponent: () => import('./features/auth/login/login.component').then(m => m.LoginComponent)
  },
  {
    path: 'customers',
    canActivate: [authGuard],
    loadComponent: () => import('./features/customers/customers.component').then(m => m.CustomersComponent)
  },
  {
    path: 'vehicles',
    canActivate: [authGuard],
    loadComponent: () => import('./features/vehicles/vehicles.component').then(m => m.VehiclesComponent)
  },
  {
    path: 'rentals',
    canActivate: [authGuard],
    loadComponent: () => import('./features/rentals/rentals.component').then(m => m.RentalsComponent)
  },
  {
    path: 'reports',
    canActivate: [authGuard],
    loadComponent: () => import('./features/reports/reports.component').then(m => m.ReportsComponent)
  },
  { path: '', redirectTo: 'rentals', pathMatch: 'full' },
  { path: '**', redirectTo: 'rentals' }
];
