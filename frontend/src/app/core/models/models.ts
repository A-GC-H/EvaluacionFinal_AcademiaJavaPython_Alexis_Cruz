export interface LoginResponse {
  token: string;
  employeeNumber: string;
  fullName: string;
  role: string;
}

export interface Customer {
  id: number;
  fullName: string;
  address: string;
  birthDate: string;
  phoneNumber: string;
}

export interface VehicleCategory {
  id: number;
  name: string;
  description: string;
  defaultDailyRate: number;
}

export type VehicleStatus = 'AVAILABLE' | 'RENTED' | 'MAINTENANCE';

export interface Vehicle {
  id: number;
  categoryId: number;
  categoryName: string;
  licensePlate: string;
  brand: string;
  model: string;
  year: number;
  color: string;
  dailyRate: number;
  status: VehicleStatus;
  conditionNotes: string;
}

export interface Rental {
  id: number;
  customerId: number;
  customerName: string;
  vehicleId: number;
  vehicleDescription: string;
  licensePlate: string;
  employeeNumber: string;
  startDate: string;
  expectedEndDate: string;
  actualReturnDate?: string;
  dailyRateApplied: number;
  totalAmount: number;
  status: 'ACTIVE' | 'COMPLETED' | 'CANCELLED';
  initialVehicleCondition: string;
  returnVehicleCondition?: string;
}

export interface VehicleAvailabilityReport {
  totalVehicles: number;
  availableCount: number;
  rentedCount: number;
  maintenanceCount: number;
  availableVehicles: Vehicle[];
  allVehicles: Vehicle[];
}
