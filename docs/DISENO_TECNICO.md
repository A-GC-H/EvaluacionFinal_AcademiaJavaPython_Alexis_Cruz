# Diseño Técnico y Análisis de Requerimientos — Sistema de Renta de Vehículos

## 1. Requerimientos Funcionales (RF)
* **RF-01 Autenticación:** El empleado inicia sesión mediante número de empleado y contraseña para obtener un JWT con rol `EMPLOYEE`.
* **RF-02 Gestión de Clientes:** Alta, consulta, edición y baja de clientes (nombre completo, dirección, fecha de nacimiento y teléfono).
* **RF-03 Gestión de Vehículos:** Administración de la flotilla (categoría, placa, marca, modelo, año, color, tarifa diaria, estado y notas de condición).
* **RF-04 Control de Disponibilidad:** Solo los vehículos con estado `AVAILABLE` pueden ser rentados. Los vehículos en `MAINTENANCE` (fallas mecánicas) o `RENTED` quedan bloqueados.
* **RF-05 Registro de Rentas:** Asignación de un vehículo disponible a un cliente en un rango de fechas, mostrando y registrando la condición inicial del vehículo y calculando el monto estimado.
* **RF-06 Devolución de Vehículos:** Cierre de una renta activa, cálculo del monto final según días reales, registro de la condición de devolución y actualización automática del estado del vehículo (`AVAILABLE` o `MAINTENANCE`).
* **RF-07 Reportes Operativos:** Consulta de rentas realizadas (`COMPLETED`), rentas activas (`ACTIVE`) y disponibilidad actual de la flotilla.

## 2. Requerimientos No Funcionales (RNF)
* **RNF-01 Seguridad:** Autenticación stateless mediante JWT (HS256) y contraseñas cifradas con BCrypt.
* **RNF-02 Arquitectura:** Separación de responsabilidades en capas (Controller, Service, Repository, DTO, Entity), principios SOLID y manejo centralizado de excepciones.
* **RNF-03 Portabilidad Local:** Base de datos PostgreSQL 17 ejecutada mediante Docker Compose; backend y frontend ejecutados en entorno local.
* **RNF-04 Calidad:** Pruebas unitarias en la capa de servicio validando las reglas críticas de negocio.

## 3. Reglas de Negocio (RN)
* **RN-01:** La fecha de fin estimada (`expected_end_date`) debe ser igual o posterior a la fecha de inicio (`start_date`). El cobro mínimo equivale a 1 día de renta.
* **RN-02:** Un vehículo solo puede tener una renta `ACTIVE` a la vez.
* **RN-03:** Si al registrar una devolución se reportan fallas mecánicas, el vehículo pasa a estado `MAINTENANCE` y no queda disponible hasta ser reparado manualmente.
* **RN-04:** La tarifa diaria aplicada (`daily_rate_applied`) se congela en la tabla `rentals` al momento de crear la renta para preservar el historial financiero aunque la tarifa del vehículo cambie en el futuro.
* **RN-05:** Todos los endpoints de negocio (`/api/**`, excepto `/api/auth/login`) requieren un JWT válido con rol `EMPLOYEE`.

## 4. Diagrama Entidad-Relación

```mermaid
erDiagram
    EMPLOYEES ||--o{ RENTALS : "registra"
    CUSTOMERS ||--o{ RENTALS : "solicita"
    VEHICLE_CATEGORIES ||--o{ VEHICLES : "clasifica"
    VEHICLES ||--o{ RENTALS : "es_rentado_en"

    EMPLOYEES {
        bigserial id PK
        varchar employee_number UK
        varchar full_name
        date birth_date
        varchar phone_number
        varchar password_hash
        varchar role
    }

    CUSTOMERS {
        bigserial id PK
        varchar full_name
        varchar address
        date birth_date
        varchar phone_number
    }

    VEHICLE_CATEGORIES {
        bigserial id PK
        varchar name UK
        varchar description
        numeric default_daily_rate
    }

    VEHICLES {
        bigserial id PK
        bigint category_id FK
        varchar license_plate UK
        varchar brand
        varchar model
        int year
        varchar color
        numeric daily_rate
        varchar status
        text condition_notes
    }

    RENTALS {
        bigserial id PK
        bigint customer_id FK
        bigint vehicle_id FK
        bigint employee_id FK
        date start_date
        date expected_end_date
        date actual_return_date
        numeric daily_rate_applied
        numeric total_amount
        varchar status
        text initial_vehicle_condition
        text return_vehicle_condition
    }
```

## 5. Diagrama de Secuencia — Flujo de Renta y Devolución

```mermaid
sequenceDiagram
    actor Empleado
    participant Angular as Frontend (Angular)
    participant API as Backend (Spring Boot)
    participant DB as PostgreSQL 17

    Empleado->>Angular: Inicia sesión (EMP-001 / pass)
    Angular->>API: POST /api/auth/login
    API->>DB: Valida empleado y hash BCrypt
    DB-->>API: OK
    API-->>Angular: 200 OK (JWT)

    Empleado->>Angular: Selecciona cliente, vehículo disponible y fechas
    Angular->>API: POST /api/rentals (Bearer JWT)
    API->>DB: Verifica status == AVAILABLE
    API->>DB: Actualiza vehículo a RENTED e inserta renta ACTIVE
    DB-->>API: OK
    API-->>Angular: 201 Created (RentalResponse)

    Empleado->>Angular: Registra devolución (condición + indicador de falla)
    Angular->>API: PATCH /api/rentals/{id}/return (Bearer JWT)
    API->>DB: Calcula monto final, marca renta COMPLETED
    API->>DB: Actualiza vehículo a AVAILABLE o MAINTENANCE
    DB-->>API: OK
    API-->>Angular: 200 OK (RentalResponse)
```

## 6. Pseudocódigo de Algoritmos Principales

### Algoritmo 1: Registrar Renta
```text
FUNCIÓN crearRenta(customerId, vehicleId, employeeNumber, startDate, expectedEndDate, initialNotes)
    SI expectedEndDate < startDate ENTONCES
        LANZAR BusinessException("Rango de fechas inválido")
    FIN SI

    vehiculo <- buscarVehiculoPorId(vehicleId)
    SI vehiculo NO EXISTE ENTONCES LANZAR ResourceNotFoundException
    SI vehiculo.status == MAINTENANCE ENTONCES
        LANZAR BusinessException("Vehículo con fallas mecánicas")
    FIN SI
    SI vehiculo.status != AVAILABLE ENTONCES
        LANZAR BusinessException("Vehículo no disponible")
    FIN SI

    cliente <- buscarClientePorId(customerId)
    empleado <- buscarEmpleadoPorNumero(employeeNumber)

    dias <- MAX(1, diferenciaEnDias(startDate, expectedEndDate))
    montoTotal <- vehiculo.dailyRate * dias

    INICIAR TRANSACCIÓN
        vehiculo.status <- RENTED
        guardar(vehiculo)

        renta <- NUEVA Renta(cliente, vehiculo, empleado, startDate, expectedEndDate,
                             vehiculo.dailyRate, montoTotal, ACTIVE, initialNotes)
        guardar(renta)
    CONFIRMAR TRANSACCIÓN

    RETORNAR convertirADTO(renta)
FIN FUNCIÓN
```

### Algoritmo 2: Registrar Devolución
```text
FUNCIÓN devolverVehiculo(rentalId, actualReturnDate, returnNotes, hasMechanicalIssues)
    renta <- buscarRentaPorId(rentalId)
    SI renta.status != ACTIVE ENTONCES
        LANZAR BusinessException("La renta no está activa")
    FIN SI

    fechaDevolucion <- actualReturnDate SI NO ES NULO SINO FECHA_ACTUAL()
    diasReales <- MAX(1, diferenciaEnDias(renta.startDate, fechaDevolucion))
    montoFinal <- renta.dailyRateApplied * diasReales

    INICIAR TRANSACCIÓN
        renta.actualReturnDate <- fechaDevolucion
        renta.totalAmount <- montoFinal
        renta.returnVehicleCondition <- returnNotes
        renta.status <- COMPLETED
        guardar(renta)

        vehiculo <- renta.vehicle
        vehiculo.status <- MAINTENANCE SI hasMechanicalIssues ES VERDADERO SINO AVAILABLE
        vehiculo.conditionNotes <- returnNotes
        guardar(vehiculo)
    CONFIRMAR TRANSACCIÓN

    RETORNAR convertirADTO(renta)
FIN FUNCIÓN
```
