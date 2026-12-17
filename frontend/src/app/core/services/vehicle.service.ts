import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Vehicle, VehicleCategory, VehicleStatus } from '../models/models';

@Injectable({ providedIn: 'root' })
export class VehicleService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/vehicles';

  getAll(status?: VehicleStatus) {
    const query = status ? `?status=${status}` : '';
    return this.http.get<Vehicle[]>(`${this.apiUrl}${query}`);
  }

  getCategories() {
    return this.http.get<VehicleCategory[]>(`${this.apiUrl}/categories`);
  }

  create(payload: Record<string, unknown>) {
    return this.http.post<Vehicle>(this.apiUrl, payload);
  }

  updateStatus(id: number, status: VehicleStatus, conditionNotes: string) {
    return this.http.patch<Vehicle>(`${this.apiUrl}/${id}/status`, { status, conditionNotes });
  }
}
