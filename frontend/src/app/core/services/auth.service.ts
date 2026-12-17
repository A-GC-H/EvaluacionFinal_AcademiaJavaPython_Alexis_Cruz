import { Injectable, inject, signal } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Router } from '@angular/router';
import { tap } from 'rxjs';
import { LoginResponse } from '../models/models';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private http = inject(HttpClient);
  private router = inject(Router);
  private readonly apiUrl = 'http://localhost:8080/api/auth';
  private readonly tokenKey = 'vr_jwt_token';

  isAuthenticated = signal<boolean>(!!localStorage.getItem(this.tokenKey));

  login(employeeNumber: string, password: string) {
    return this.http.post<LoginResponse>(`${this.apiUrl}/login`, { employeeNumber, password }).pipe(
      tap(res => {
        localStorage.setItem(this.tokenKey, res.token);
        this.isAuthenticated.set(true);
      })
    );
  }

  getToken(): string | null {
    return localStorage.getItem(this.tokenKey);
  }

  logout() {
    localStorage.removeItem(this.tokenKey);
    this.isAuthenticated.set(false);
    this.router.navigate(['/login']);
  }
}
