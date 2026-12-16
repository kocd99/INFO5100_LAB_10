CREATE DATABASE IF NOT EXISTS lab10;
USE lab10;

-- Units Table
CREATE TABLE units (
    unit_id INT AUTO_INCREMENT PRIMARY KEY,
    unit_number VARCHAR(10) NOT NULL UNIQUE
);

-- Users Table
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role ENUM('SUPER', 'ADMIN', 'OWNER', 'TENANT') NOT NULL,
    unit_id INT,
    FOREIGN KEY (unit_id) REFERENCES units(unit_id)
);

-- Service Requests Table
CREATE TABLE service_requests (
    request_id INT AUTO_INCREMENT PRIMARY KEY,
    unit_id INT NOT NULL,
    title VARCHAR(100) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (unit_id) REFERENCES units(unit_id)
);

-- Deliveries Table
CREATE TABLE deliveries (
    delivery_id INT AUTO_INCREMENT PRIMARY KEY,
    unit_id INT NOT NULL,
    courier VARCHAR(100) NOT NULL,
    description VARCHAR(255) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'RECEIVED',
    received_at DATETIME DEFAULT CURRENT_TIMESTAMP,
    picked_up_at DATETIME,
    FOREIGN KEY (unit_id) REFERENCES units(unit_id)
);

-- First Floor
INSERT INTO units (unit_id, unit_number) VALUES
(1, '101'),
(2, '102'),
(3, '103'),
(4, '104'),
(5, '105');

-- Second Floor
INSERT INTO units (unit_id, unit_number) VALUES
(6, '201'),
(7, '202'),
(8, '203'),
(9, '204'),
(10, '205');

-- Sample Admins and Superintendents
INSERT INTO users (full_name, username, password, role, unit_id) VALUES
('James', 'super', 'super123', 'SUPER', NULL),
('Sarah', 'admin', 'admin123', 'ADMIN', NULL),
('Michael', 'super2', 'super123', 'SUPER', NULL);

-- Sample Owners
INSERT INTO users (full_name, username, password, role, unit_id) VALUES
('John', 'owner', 'owner123', 'OWNER', 1),
('Alex', 'owner2', 'owner123', 'OWNER', 2),
('Taylor', 'owner3', 'owner123', 'OWNER', 6),
('Emily', 'owner4', 'owner123', 'OWNER', 8);

-- Sample Tenants
INSERT INTO users (full_name, username, password, role, unit_id) VALUES
('Mary', 'tenant', 'tenant123', 'TENANT', 1),
('Daniel', 'tenant2', 'tenant123', 'TENANT', 6);

-- Sample Service Requests
INSERT INTO service_requests (unit_id, title, description, status) VALUES
(1, 'Plumbing', 'Kitchen sink is leaking', 'PENDING'),
(1, 'Heating', 'Heater is not working', 'APPROVED'),
(2, 'Electrical', 'Bedroom light is not working', 'PENDING'),
(2, 'Painting', 'Request to repaint the living room', 'REJECTED'),
(6, 'Door Repair', 'Front door handle is loose', 'COMPLETED'),
(6, 'Water Pressure', 'Low water pressure in the bathroom', 'PENDING'),
(8, 'Window Repair', 'Bedroom window does not close properly', 'APPROVED');

-- Sample Received Deliveries
INSERT INTO deliveries (unit_id, courier, description) VALUES
(1, 'Amazon', 'Small package'),
(1, 'FedEx', 'Electronic equipment'),
(2, 'DHL', 'Document envelope'),
(6, 'UPS', 'Large cardboard box'),
(8, 'Canada Post', 'Clothing package'),
(6, 'Amazon', 'Kitchen equipment');

-- Sample Picked Up Deliveries
INSERT INTO deliveries (unit_id, courier, description, status, received_at, picked_up_at) VALUES
(1, 'Canada Post', 'Book delivery', 'PICKED_UP', DATE_SUB(NOW(), INTERVAL 1 DAY), NOW()),
(2, 'Amazon', 'Office supplies', 'PICKED_UP', DATE_SUB(NOW(), INTERVAL 3 DAY), DATE_SUB(NOW(), INTERVAL 2 DAY)),
(6, 'FedEx', 'Computer accessories', 'PICKED_UP', DATE_SUB(NOW(), INTERVAL 2 DAY), NOW());