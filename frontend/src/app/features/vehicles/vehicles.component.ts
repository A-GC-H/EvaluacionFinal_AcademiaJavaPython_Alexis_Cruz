import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { CurrencyPipe } from '@angular/common';
import { VehicleService } from '../../core/services/vehicle.service';
import { Vehicle, VehicleCategory, VehicleStatus } from '../../core/models/models';

@Component({
  selector: 'app-vehicles',
  standalone: true,
  imports: [ReactiveFormsModule, CurrencyPipe],
  template: `
    <h2>Gestión de Vehículos</h2>

    <section class="card">
      <h3>Registrar Vehículo</h3>
      <form class="form-grid" [formGroup]="form" (ngSubmit)="createVehicle()">
        <select formControlName="categoryId">
          <option value="">-- Categoría --</option>
          @for (cat of categories(); track cat.id) {
            <option [value]="cat.id">{{ cat.name }}</option>
          }
        </select>
        <input formControlName="licensePlate" placeholder="Placa (ej. XYZ-999)" />
        <input formControlName="brand" placeholder="Marca" />
        <input formControlName="model" placeholder="Modelo" />
        <input type="number" formControlName="year" placeholder="Año" />
        <input formControlName="color" placeholder="Color" />
        <input type="number" formControlName="dailyRate" placeholder="Tarifa diaria" />
        <input formControlName="conditionNotes" placeholder="Estado / Notas iniciales" />
        <button type="submit" [disabled]="form.invalid">Guardar Vehículo</button>
      </form>
    </section>

    <section class="card">
      <h3>Flotilla Actual</h3>
      <table>
        <thead>
          <tr>
            <th>Placa</th>
            <th>Vehículo</th>
            <th>Categoría</th>
            <th>Tarifa/Día</th>
            <th>Estado</th>
            <th>Condición</th>
            <th>Acciones</th>
          </tr>
        </thead>
        <tbody>
          @for (v of vehicles(); track v.id) {
            <tr>
              <td><strong>{{ v.licensePlate }}</strong></td>
              <td>{{ v.brand }} {{ v.model }} ({{ v.year }})</td>
              <td>{{ v.categoryName }}</td>
              <td>{{ v.dailyRate | currency }}</td>
              <td>
                <span class="badge"
                      [class.badge-available]="v.status === 'AVAILABLE'"
                      [class.badge-rented]="v.status === 'RENTED'"
                      [class.badge-maintenance]="v.status === 'MAINTENANCE'">
                  {{ v.status }}
                </span>
              </td>
              <td>{{ v.conditionNotes }}</td>
              <td>
                @if (v.status === 'AVAILABLE') {
                  <button class="btn-warning" (click)="changeStatus(v.id, 'MAINTENANCE')">Marcar Falla</button>
                }
                @if (v.status === 'MAINTENANCE') {
                  <button class="btn-success" (click)="changeStatus(v.id, 'AVAILABLE')">Habilitar</button>
                }
              </td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `
})
export class VehiclesComponent implements OnInit {
  private vehicleService = inject(VehicleService);
  private fb = inject(FormBuilder);

  vehicles = signal<Vehicle[]>([]);
  categories = signal<VehicleCategory[]>([]);

  form = this.fb.nonNullable.group({
    categoryId: ['', Validators.required],
    licensePlate: ['', Validators.required],
    brand: ['', Validators.required],
    model: ['', Validators.required],
    year: [2025, Validators.required],
    color: ['', Validators.required],
    dailyRate: [600, Validators.required],
    conditionNotes: ['Sin detalles']
  });

  ngOnInit() {
    this.loadData();
  }

  loadData() {
    this.vehicleService.getAll().subscribe(res => this.vehicles.set(res));
    this.vehicleService.getCategories().subscribe(res => this.categories.set(res));
  }

  createVehicle() {
    if (this.form.invalid) return;
    const raw = this.form.getRawValue();
    this.vehicleService.create({ ...raw, categoryId: Number(raw.categoryId) }).subscribe(() => {
      this.form.reset({ year: 2025, dailyRate: 600, conditionNotes: 'Sin detalles' });
      this.loadData();
    });
  }

  changeStatus(id: number, status: VehicleStatus) {
    const notes = prompt('Ingresa notas de condición del vehículo:') ?? 'Actualizado';
    this.vehicleService.updateStatus(id, status, notes).subscribe(() => this.loadData());
  }
}
