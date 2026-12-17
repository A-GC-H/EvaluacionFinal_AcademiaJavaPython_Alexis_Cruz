import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Rental, VehicleAvailabilityReport } from '../models/models';

@Injectable({ providedIn: 'root' })
export class ReportService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/reports';

  getActiveRentals() {
    return this.http.get<Rental[]>(`${this.apiUrl}/rentals-active`);
  }

  getCompletedRentals() {
    return this.http.get<Rental[]>(`${this.apiUrl}/rentals-completed`);
  }

  getVehicleAvailability() {
    return this.http.get<VehicleAvailabilityReport>(`${this.apiUrl}/vehicle-availability`);
  }
}
