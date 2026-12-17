-- ==========================================
-- DDL - Sistema de Renta de Vehículos (PostgreSQL 17)
-- ==========================================

DROP TABLE IF EXISTS rentals;
DROP TABLE IF EXISTS vehicles;
DROP TABLE IF EXISTS vehicle_categories;
DROP TABLE IF EXISTS customers;
DROP TABLE IF EXISTS employees;

-- 1. Empleados (Único rol: EMPLOYEE)
CREATE TABLE employees (
    id BIGSERIAL PRIMARY KEY,
    employee_number VARCHAR(30) NOT NULL UNIQUE,
    full_name VARCHAR(150) NOT NULL,
    birth_date DATE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'EMPLOYEE' CHECK (role = 'EMPLOYEE'),
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 2. Clientes
CREATE TABLE customers (
    id BIGSERIAL PRIMARY KEY,
    full_name VARCHAR(150) NOT NULL,
    address VARCHAR(255) NOT NULL,
    birth_date DATE NOT NULL,
    phone_number VARCHAR(20) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 3. Categorías de Vehículos
CREATE TABLE vehicle_categories (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(50) NOT NULL UNIQUE,
    description VARCHAR(255),
    default_daily_rate NUMERIC(10, 2) NOT NULL CHECK (default_daily_rate > 0)
);

-- 4. Vehículos
-- Estados: AVAILABLE (Disponible), RENTED (Rentado), MAINTENANCE (Fallas mecanicas / No disponible)
CREATE TABLE vehicles (
    id BIGSERIAL PRIMARY KEY,
    category_id BIGINT NOT NULL REFERENCES vehicle_categories(id),
    license_plate VARCHAR(20) NOT NULL UNIQUE,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year INT NOT NULL CHECK (year >= 1990 AND year <= 2030),
    color VARCHAR(30) NOT NULL,
    daily_rate NUMERIC(10, 2) NOT NULL CHECK (daily_rate > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE'
        CHECK (status IN ('AVAILABLE', 'RENTED', 'MAINTENANCE')),
    condition_notes TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 5. Rentas y Devoluciones
-- Estados: ACTIVE (En curso), COMPLETED (Devuelto), CANCELLED (Cancelada)
CREATE TABLE rentals (
    id BIGSERIAL PRIMARY KEY,
    customer_id BIGINT NOT NULL REFERENCES customers(id),
    vehicle_id BIGINT NOT NULL REFERENCES vehicles(id),
    employee_id BIGINT NOT NULL REFERENCES employees(id),
    start_date DATE NOT NULL,
    expected_end_date DATE NOT NULL,
    actual_return_date DATE,
    daily_rate_applied NUMERIC(10, 2) NOT NULL CHECK (daily_rate_applied > 0),
    total_amount NUMERIC(10, 2) CHECK (total_amount >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'
        CHECK (status IN ('ACTIVE', 'COMPLETED', 'CANCELLED')),
    initial_vehicle_condition TEXT NOT NULL,
    return_vehicle_condition TEXT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_dates CHECK (expected_end_date >= start_date)
);

-- Índices para acelerar reportes y consultas de disponibilidad
CREATE INDEX idx_vehicles_status ON vehicles(status);
CREATE INDEX idx_rentals_status ON rentals(status);
CREATE INDEX idx_rentals_vehicle ON rentals(vehicle_id);
CREATE INDEX idx_rentals_customer ON rentals(customer_id);
