import { Component, inject, OnInit, signal } from '@angular/core';
import { CurrencyPipe } from '@angular/common';
import { ReportService } from '../../core/services/report.service';
import { Rental, VehicleAvailabilityReport } from '../../core/models/models';

@Component({
  selector: 'app-reports',
  standalone: true,
  imports: [CurrencyPipe],
  styles: [`
    .kpi-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
      gap: 1rem;
      margin-bottom: 1.25rem;
    }
    .kpi {
      background: #fff;
      padding: 1rem;
      border-radius: 8px;
      text-align: center;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
    }
    .kpi strong {
      font-size: 1.75rem;
      display: block;
    }
  `],
  template: `
    <h2>Reportes Operativos</h2>

    @if (availability(); as rep) {
      <div class="kpi-grid">
        <div class="kpi"><strong>{{ rep.totalVehicles }}</strong> Total Flotilla</div>
        <div class="kpi"><strong>{{ rep.availableCount }}</strong> Disponibles</div>
        <div class="kpi"><strong>{{ rep.rentedCount }}</strong> Rentados</div>
        <div class="kpi"><strong>{{ rep.maintenanceCount }}</strong> En Mantenimiento</div>
      </div>
    }

    <section class="card">
      <h3>Rentas Activas</h3>
      <table>
        <thead>
          <tr><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Fin Est.</th><th>Monto Est.</th></tr>
        </thead>
        <tbody>
          @for (r of activeRentals(); track r.id) {
            <tr>
              <td>{{ r.customerName }}</td>
              <td>{{ r.vehicleDescription }} ({{ r.licensePlate }})</td>
              <td>{{ r.startDate }}</td>
              <td>{{ r.expectedEndDate }}</td>
              <td>{{ r.totalAmount | currency }}</td>
            </tr>
          }
        </tbody>
      </table>
    </section>

    <section class="card">
      <h3>Rentas Realizadas (Completadas)</h3>
      <table>
        <thead>
          <tr><th>Cliente</th><th>Vehículo</th><th>Inicio</th><th>Devolución</th><th>Total Cobrado</th></tr>
        </thead>
        <tbody>
          @for (r of completedRentals(); track r.id) {
            <tr>
              <td>{{ r.customerName }}</td>
              <td>{{ r.vehicleDescription }} ({{ r.licensePlate }})</td>
              <td>{{ r.startDate }}</td>
              <td>{{ r.actualReturnDate }}</td>
              <td>{{ r.totalAmount | currency }}</td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `
})
export class ReportsComponent implements OnInit {
  private reportService = inject(ReportService);

  availability = signal<VehicleAvailabilityReport | null>(null);
  activeRentals = signal<Rental[]>([]);
  completedRentals = signal<Rental[]>([]);

  ngOnInit() {
    this.reportService.getVehicleAvailability().subscribe(res => this.availability.set(res));
    this.reportService.getActiveRentals().subscribe(res => this.activeRentals.set(res));
    this.reportService.getCompletedRentals().subscribe(res => this.completedRentals.set(res));
  }
}
