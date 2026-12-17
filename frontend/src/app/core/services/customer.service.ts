import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Customer } from '../models/models';

@Injectable({ providedIn: 'root' })
export class CustomerService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/api/customers';

  getAll() {
    return this.http.get<Customer[]>(this.apiUrl);
  }

  create(payload: Omit<Customer, 'id'>) {
    return this.http.post<Customer>(this.apiUrl, payload);
  }

  delete(id: number) {
    return this.http.delete<void>(`${this.apiUrl}/${id}`);
  }
}
