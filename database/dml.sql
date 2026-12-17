-- ==========================================
-- DML - Datos Iniciales
-- ==========================================

CREATE EXTENSION IF NOT EXISTS pgcrypto;

-- Empleados (Password para ambos: "admin123" en BCrypt)
INSERT INTO employees (employee_number, full_name, birth_date, phone_number, password_hash, role) VALUES
('EMP-001', 'Carlos Mendoza Lopez', '1990-05-14', '5512345678', crypt('admin123', gen_salt('bf', 10)), 'EMPLOYEE'),
('EMP-002', 'Ana Sofia Ramirez', '1994-11-22', '5587654321', crypt('admin123', gen_salt('bf', 10)), 'EMPLOYEE');

-- Categorías
INSERT INTO vehicle_categories (name, description, default_daily_rate) VALUES
('Economico', 'Vehiculo compacto de bajo consumo ideal para ciudad', 550.00),
('Sedan', 'Vehiculo mediano comodo para viajes de negocios o familia', 850.00),
('SUV', 'Camioneta amplia para carretera y mayor capacidad de carga', 1350.00);

-- Vehículos
INSERT INTO vehicles (category_id, license_plate, brand, model, year, color, daily_rate, status, condition_notes) VALUES
(1, 'ABC-101', 'Nissan', 'March', 2024, 'Blanco', 550.00, 'AVAILABLE', 'Sin detalles esteticos ni mecanicos.'),
(1, 'ABC-102', 'Chevrolet', 'Aveo', 2023, 'Gris', 580.00, 'AVAILABLE', 'Pequeno rayon en fascia trasera.'),
(2, 'DEF-201', 'Toyota', 'Corolla', 2025, 'Plata', 850.00, 'RENTED', 'Entregado con tanque lleno y llantas nuevas.'),
(2, 'DEF-202', 'Volkswagen', 'Jetta', 2024, 'Negro', 900.00, 'MAINTENANCE', 'Falla en sensor de ABS, en taller.'),
(3, 'GHI-301', 'Mazda', 'CX-5', 2025, 'Rojo', 1350.00, 'AVAILABLE', 'Excelente estado general.');

-- Clientes
INSERT INTO customers (full_name, address, birth_date, phone_number) VALUES
('Juan Perez Garcia', 'Av. Reforma 123, CDMX', '1988-03-10', '5544332211'),
('Maria Fernanda Torres', 'Calle Insurgentes Sur 456, CDMX', '1992-07-19', '5599887766');

-- Renta activa de prueba (Toyota Corolla DEF-201)
INSERT INTO rentals (
    customer_id, vehicle_id, employee_id,
    start_date, expected_end_date, daily_rate_applied,
    total_amount, status, initial_vehicle_condition
) VALUES (
    1, 3, 1,
    CURRENT_DATE, CURRENT_DATE + INTERVAL '3 days', 850.00,
    2550.00, 'ACTIVE', 'Entregado sin danos, tanque lleno.'
);
