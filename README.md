# Condo Management System

## Problem Statement

Managing condominium buildings can be difficult because of the number of 
stakeholders involved. Communication and access to information are critical 
for effective condominium management.

The Condo Management System provides a centralized platform where building 
administrators, superintendents, owners, and tenants manage their 
responsibilities through role-based dashboards.

Owners submit service requests for management approval, while superintendents 
register deliveries for residents to track and mark them as picked up when 
collected. Administrators can create new owner accounts associated with 
condominium units or register new superintendents.

## Actors and Their Contributions

- **Admin (Administrator):** Processes service requests, creates owner and 
  superintendent accounts, and views condominium units and deliveries.
- **Super (Building Superintendent):** Registers, updates, and deletes 
  delivery records, marks deliveries as picked up, and views condominium units.
- **Owner:** Submits and manages service requests, tracks their status, 
  and views deliveries associated with their unit.
- **Tenant:** Views service requests and deliveries associated with their unit.

## System Design

The system follows OOP principles, including inheritance, encapsulation, 
and abstraction. UML class and use case diagrams represent the system's 
structure and interactions.

The MVC pattern separates the interface, data models, and application logic. 
The system implements CRUD operations through the management of service 
requests and deliveries. Role-based access control restricts functionality 
according to user responsibilities.

**Tech Used:** JavaFX, FXML, Scene Builder, MySQL, JDBC, Maven, Docker.

## Class Diagram

![Class Diagram](./ClassDiagram.png)

## Use Case Diagram

![Use Case Diagram](./Lab10UseCase.png)
