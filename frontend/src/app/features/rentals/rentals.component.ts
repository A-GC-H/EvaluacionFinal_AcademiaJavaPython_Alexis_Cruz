import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { CustomerService } from '../../core/services/customer.service';
import { VehicleService } from '../../core/services/vehicle.service';
import { RentalService } from '../../core/services/rental.service';
import { ReportService } from '../../core/services/report.service';
import { Customer, Rental, Vehicle } from '../../core/models/models';

@Component({
  selector: 'app-rentals',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe],
  template: `
    <h2>Gestión de Rentas y Devoluciones</h2>

    <section class="card">
      <h3>Registrar Nueva Renta</h3>
      <form class="form-grid" [formGroup]="rentalForm" (ngSubmit)="createRental()">
        <select formControlName="customerId">
          <option value="">-- Selecciona Cliente --</option>
          @for (c of customers(); track c.id) {
            <option [value]="c.id">{{ c.fullName }}</option>
          }
        </select>

        <select formControlName="vehicleId" (change)="onVehicleSelect($event)">
          <option value="">-- Selecciona Vehículo Disponible --</option>
          @for (v of availableVehicles(); track v.id) {
            <option [value]="v.id">
              {{ v.brand }} {{ v.model }} ({{ v.licensePlate }}) - {{ v.dailyRate | currency }}/día
            </option>
          }
        </select>

        <input type="date" formControlName="startDate" />
        <input type="date" formControlName="expectedEndDate" />
        <textarea formControlName="initialVehicleCondition" placeholder="Observaciones iniciales"></textarea>

        @if (selectedVehicleCondition()) {
          <div class="info-box">
            <strong>Estado actual del vehículo:</strong> {{ selectedVehicleCondition() }}
          </div>
        }

        <button type="submit" [disabled]="rentalForm.invalid">Registrar Renta</button>
      </form>
    </section>

    <section class="card">
      <h3>Rentas Activas</h3>
      <table>
        <thead>
          <tr>
            <th>Cliente</th>
            <th>Vehículo</th>
            <th>Inicio</th>
            <th>Fin Estimado</th>
            <th>Total Est.</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          @for (r of activeRentals(); track r.id) {
            <tr>
              <td>{{ r.customerName }}</td>
              <td>{{ r.vehicleDescription }} ({{ r.licensePlate }})</td>
              <td>{{ r.startDate }}</td>
              <td>{{ r.expectedEndDate }}</td>
              <td>{{ r.totalAmount | currency }}</td>
              <td style="display:flex; gap:0.5rem;">
                <button class="btn-success" (click)="returnVehicle(r.id, false)">Devolver (OK)</button>
                <button class="btn-warning" (click)="returnVehicle(r.id, true)">Devolver (Con Falla)</button>
              </td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `
})
export class RentalsComponent implements OnInit {
  private customerService = inject(CustomerService);
  private vehicleService = inject(VehicleService);
  private rentalService = inject(RentalService);
  private reportService = inject(ReportService);
  private fb = inject(FormBuilder);

  customers = signal<Customer[]>([]);
  availableVehicles = signal<Vehicle[]>([]);
  activeRentals = signal<Rental[]>([]);
  selectedVehicleCondition = signal<string | null>(null);

  rentalForm = this.fb.nonNullable.group({
    customerId: ['', Validators.required],
    vehicleId: ['', Validators.required],
    startDate: ['', Validators.required],
    expectedEndDate: ['', Validators.required],
    initialVehicleCondition: ['']
  });

  ngOnInit() {
    this.loadData();
  }

  loadData() {
    this.customerService.getAll().subscribe(res => this.customers.set(res));
    this.vehicleService.getAll('AVAILABLE').subscribe(res => this.availableVehicles.set(res));
    this.reportService.getActiveRentals().subscribe(res => this.activeRentals.set(res));
  }

  onVehicleSelect(event: Event) {
    const id = Number((event.target as HTMLSelectElement).value);
    const vehicle = this.availableVehicles().find(v => v.id === id);
    this.selectedVehicleCondition.set(vehicle?.conditionNotes ?? null);
    this.rentalForm.patchValue({ initialVehicleCondition: vehicle?.conditionNotes ?? '' });
  }

  createRental() {
    if (this.rentalForm.invalid) return;
    const raw = this.rentalForm.getRawValue();
    this.rentalService.create({
      ...raw,
      customerId: Number(raw.customerId),
      vehicleId: Number(raw.vehicleId)
    }).subscribe(() => {
      this.rentalForm.reset();
      this.selectedVehicleCondition.set(null);
      this.loadData();
    });
  }

  returnVehicle(rentalId: number, hasMechanicalIssues: boolean) {
    const condition = prompt('Ingresa el estado / observaciones del vehículo al devolverlo:') ?? 'Sin observaciones';
    this.rentalService.returnVehicle(rentalId, {
      returnVehicleCondition: condition,
      hasMechanicalIssues
    }).subscribe(() => this.loadData());
  }
}
