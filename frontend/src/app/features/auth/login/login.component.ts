import { Component, inject, signal } from '@angular/core';
import { ReactiveFormsModule, FormBuilder, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../../core/services/auth.service';

@Component({
  selector: 'app-login',
  standalone: true,
  imports: [ReactiveFormsModule],
  styles: [`
    .login-wrapper {
      max-width: 400px;
      margin: 4rem auto;
    }
  `],
  template: `
    <div class="login-wrapper card">
      <h2>Acceso Empleados</h2>
      <form [formGroup]="form" (ngSubmit)="onSubmit()">
        <label>Número de Empleado</label>
        <input formControlName="employeeNumber" placeholder="EMP-001" />

        <label>Contraseña</label>
        <input type="password" formControlName="password" placeholder="••••••••" />

        @if (errorMsg()) {
          <p class="error">{{ errorMsg() }}</p>
        }

        <button type="submit" [disabled]="form.invalid">Iniciar Sesión</button>
      </form>
    </div>
  `
})
export class LoginComponent {
  private fb = inject(FormBuilder);
  private auth = inject(AuthService);
  private router = inject(Router);

  errorMsg = signal<string | null>(null);

  form = this.fb.nonNullable.group({
    employeeNumber: ['', Validators.required],
    password: ['', Validators.required]
  });

  onSubmit() {
    if (this.form.invalid) return;
    const { employeeNumber, password } = this.form.getRawValue();
    this.auth.login(employeeNumber, password).subscribe({
      next: () => this.router.navigate(['/rentals']),
      error: () => this.errorMsg.set('Credenciales inválidas. Verifica tus datos.')
    });
  }
}
