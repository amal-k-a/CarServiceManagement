-- =====================================================================
-- SMART CAR SERVICE CENTER MANAGEMENT SYSTEM - DATABASE SCHEMA
-- =====================================================================

CREATE DATABASE IF NOT EXISTS car_service_db;
USE car_service_db;

-- 1. Customers Table
CREATE TABLE IF NOT EXISTS customers (
    customer_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(30) NOT NULL,
    email VARCHAR(100)
);

-- 2. Vehicles Table
CREATE TABLE IF NOT EXISTS vehicles (
    registration_number VARCHAR(50) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    brand VARCHAR(50) NOT NULL,
    model VARCHAR(50) NOT NULL,
    year INT NOT NULL,
    fuel_type VARCHAR(30) NOT NULL,
    mileage INT NOT NULL,
    FOREIGN KEY (customer_id) REFERENCES customers(customer_id) ON DELETE CASCADE
);

-- 3. Mechanics Table
CREATE TABLE IF NOT EXISTS mechanics (
    mechanic_id VARCHAR(50) PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    specialization VARCHAR(50) NOT NULL,
    available BOOLEAN NOT NULL DEFAULT TRUE,
    current_workload INT NOT NULL DEFAULT 0
);

-- 4. Service Requests Table
CREATE TABLE IF NOT EXISTS service_requests (
    service_id VARCHAR(50) PRIMARY KEY,
    vehicle_number VARCHAR(50) NOT NULL,
    service_type VARCHAR(100) NOT NULL,
    priority VARCHAR(30) NOT NULL,
    priority_rank INT NOT NULL,
    estimated_cost DOUBLE NOT NULL,
    status VARCHAR(30) NOT NULL,
    assigned_mechanic_id VARCHAR(50),
    request_timestamp BIGINT NOT NULL,
    FOREIGN KEY (vehicle_number) REFERENCES vehicles(registration_number) ON DELETE CASCADE,
    FOREIGN KEY (assigned_mechanic_id) REFERENCES mechanics(mechanic_id) ON DELETE SET NULL
);

-- 5. Service History Table (Stores Vehicle Service Records)
CREATE TABLE IF NOT EXISTS service_history (
    history_id INT AUTO_INCREMENT PRIMARY KEY,
    service_id VARCHAR(50) NOT NULL,
    vehicle_number VARCHAR(50) NOT NULL,
    service_date VARCHAR(30) NOT NULL,
    service_type VARCHAR(100) NOT NULL,
    mechanic_name VARCHAR(100) NOT NULL,
    cost DOUBLE NOT NULL,
    status VARCHAR(30) NOT NULL,
    FOREIGN KEY (vehicle_number) REFERENCES vehicles(registration_number) ON DELETE CASCADE
);

-- 6. Bills Table
CREATE TABLE IF NOT EXISTS bills (
    invoice_id VARCHAR(50) PRIMARY KEY,
    vehicle_number VARCHAR(50) NOT NULL,
    service_id VARCHAR(50) NOT NULL,
    service_type VARCHAR(100) NOT NULL,
    service_charge DOUBLE NOT NULL,
    parts_cost DOUBLE NOT NULL,
    labour_cost DOUBLE NOT NULL,
    discount DOUBLE NOT NULL,
    tax DOUBLE NOT NULL,
    total_amount DOUBLE NOT NULL
);

-- =====================================================================
-- INITIAL SEED DATA
-- =====================================================================

-- Seed Customers
INSERT IGNORE INTO customers (customer_id, name, phone, email) VALUES
('CUST101', 'Aarav Mehta', '9876543210', 'aarav@example.com'),
('CUST102', 'Diya Sharma', '9812345678', 'diya@example.com'),
('CUST103', 'Rohan Gupta', '9900112233', 'rohan@example.com'),
('CUST104', 'Sneha Nair', '9845098450', 'sneha@example.com'),
('CUST105', 'Karthik Iyer', '9741234567', 'karthik@example.com');

-- Seed Vehicles
INSERT IGNORE INTO vehicles (registration_number, customer_id, brand, model, year, fuel_type, mileage) VALUES
('KA01AB1234', 'CUST101', 'Toyota', 'Innova Crysta', 2020, 'Diesel', 55000),
('KA05CD5678', 'CUST102', 'Honda', 'City', 2021, 'Petrol', 32000),
('KA03EF9012', 'CUST103', 'Hyundai', 'Creta', 2022, 'Diesel', 22000),
('KA04IJ7890', 'CUST104', 'Maruti', 'Swift', 2019, 'Petrol', 48000),
('KA08GH3456', 'CUST105', 'Tata', 'Nexon EV', 2023, 'EV', 12000),
('KA10KL1122', 'CUST101', 'Mahindra', 'XUV700', 2022, 'Diesel', 18000);

-- Seed Mechanics
INSERT IGNORE INTO mechanics (mechanic_id, name, specialization, available, current_workload) VALUES
('M01', 'Rajesh Kumar', 'Engine', TRUE, 0),
('M02', 'Sunil Verma', 'Brake', TRUE, 0),
('M03', 'Anil Sharma', 'General', TRUE, 0),
('M04', 'Vikram Patel', 'Electrical', TRUE, 0),
('M05', 'Dinesh Rao', 'AC & Climate', TRUE, 0);

-- Seed Initial Service History
INSERT IGNORE INTO service_history (service_id, vehicle_number, service_date, service_type, mechanic_name, cost, status) VALUES
('SR090', 'KA01AB1234', '2026-01-15', 'Oil Change', 'Anil Sharma', 2200.0, 'COMPLETED'),
('SR095', 'KA01AB1234', '2026-05-10', 'Brake Overhaul', 'Sunil Verma', 4800.0, 'COMPLETED'),
('SR092', 'KA05CD5678', '2026-03-20', 'AC Servicing', 'Dinesh Rao', 3500.0, 'COMPLETED');

-- Seed Initial Service Requests
INSERT IGNORE INTO service_requests (service_id, vehicle_number, service_type, priority, priority_rank, estimated_cost, status, assigned_mechanic_id, request_timestamp) VALUES
('SR101', 'KA01AB1234', 'Emergency Engine Repair', 'EMERGENCY', 1, 8500.0, 'WAITING', NULL, 1728564000000),
('SR102', 'KA05CD5678', 'Brake Pad Replacement', 'HIGH', 2, 3800.0, 'WAITING', NULL, 1728564060000),
('SR103', 'KA03EF9012', 'Routine Oil Change', 'NORMAL', 4, 2000.0, 'WAITING', NULL, 1728564120000),
('SR104', 'KA04IJ7890', 'General Inspection', 'NORMAL', 4, 1500.0, 'WAITING', NULL, 1728564180000);
