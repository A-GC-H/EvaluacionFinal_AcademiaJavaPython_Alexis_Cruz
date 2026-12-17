import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Rental } from '../models/models';

@Injectable({ providedIn: 'root' })
export class RentalService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/rentals';

  create(payload: Record<string, unknown>) {
    return this.http.post<Rental>(this.apiUrl, payload);
  }

  returnVehicle(id: number, payload: { returnVehicleCondition: string; hasMechanicalIssues: boolean }) {
    return this.http.patch<Rental>(`${this.apiUrl}/${id}/return`, payload);
  }
}
