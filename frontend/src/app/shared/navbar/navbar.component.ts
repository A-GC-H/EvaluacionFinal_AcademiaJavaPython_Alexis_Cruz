import { Component, inject } from '@angular/core';
import { RouterLink, RouterLinkActive } from '@angular/router';
import { AuthService } from '../../core/services/auth.service';

@Component({
  selector: 'app-navbar',
  standalone: true,
  imports: [RouterLink, RouterLinkActive],
  styles: [`
    nav {
      background: #111827;
      color: #fff;
      padding: 0.85rem 1.5rem;
      display: flex;
      align-items: center;
      justify-content: space-between;
    }
    .links {
      display: flex;
      gap: 1.25rem;
      align-items: center;
    }
    a {
      color: #d1d5db;
      text-decoration: none;
      font-weight: 500;
    }
    a.active, a:hover {
      color: #ffffff;
      text-decoration: underline;
    }
  `],
  template: `
    <nav>
      <strong>Renta de Vehículos</strong>
      <div class="links">
        <a routerLink="/rentals" routerLinkActive="active">Rentas</a>
        <a routerLink="/vehicles" routerLinkActive="active">Vehículos</a>
        <a routerLink="/customers" routerLinkActive="active">Clientes</a>
        <a routerLink="/reports" routerLinkActive="active">Reportes</a>
        <button class="btn-danger" (click)="auth.logout()">Cerrar Sesión</button>
      </div>
    </nav>
  `
})
export class NavbarComponent {
  auth = inject(AuthService);
}
