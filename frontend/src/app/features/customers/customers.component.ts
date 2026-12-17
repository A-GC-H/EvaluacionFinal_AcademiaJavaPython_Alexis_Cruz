import { Component, inject, OnInit, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { CustomerService } from '../../core/services/customer.service';
import { Customer } from '../../core/models/models';

@Component({
  selector: 'app-customers',
  standalone: true,
  imports: [ReactiveFormsModule],
  template: `
    <h2>Gestión de Clientes</h2>

    <section class="card">
      <h3>Registrar Cliente</h3>
      <form class="form-grid" [formGroup]="form" (ngSubmit)="createCustomer()">
        <input formControlName="fullName" placeholder="Nombre completo" />
        <input formControlName="address" placeholder="Dirección" />
        <input type="date" formControlName="birthDate" />
        <input formControlName="phoneNumber" placeholder="Teléfono" />
        <button type="submit" [disabled]="form.invalid">Guardar Cliente</button>
      </form>
    </section>

    <section class="card">
      <h3>Clientes Registrados</h3>
      <table>
        <thead>
          <tr>
            <th>Nombre</th>
            <th>Dirección</th>
            <th>Fecha Nac.</th>
            <th>Teléfono</th>
            <th>Acción</th>
          </tr>
        </thead>
        <tbody>
          @for (c of customers(); track c.id) {
            <tr>
              <td>{{ c.fullName }}</td>
              <td>{{ c.address }}</td>
              <td>{{ c.birthDate }}</td>
              <td>{{ c.phoneNumber }}</td>
              <td>
                <button class="btn-danger" (click)="deleteCustomer(c.id)">Eliminar</button>
              </td>
            </tr>
          }
        </tbody>
      </table>
    </section>
  `
})
export class CustomersComponent implements OnInit {
  private customerService = inject(CustomerService);
  private fb = inject(FormBuilder);

  customers = signal<Customer[]>([]);

  form = this.fb.nonNullable.group({
    fullName: ['', Validators.required],
    address: ['', Validators.required],
    birthDate: ['', Validators.required],
    phoneNumber: ['', Validators.required]
  });

  ngOnInit() {
    this.loadCustomers();
  }

  loadCustomers() {
    this.customerService.getAll().subscribe(res => this.customers.set(res));
  }

  createCustomer() {
    if (this.form.invalid) return;
    this.customerService.create(this.form.getRawValue()).subscribe(() => {
      this.form.reset();
      this.loadCustomers();
    });
  }

  deleteCustomer(id: number) {
    this.customerService.delete(id).subscribe(() => this.loadCustomers());
  }
}
