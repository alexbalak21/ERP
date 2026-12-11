# ERP Platform

A modern, metadata-driven Enterprise Resource Planning (ERP) platform built with:

- Java 21
- Spring Boot
- PostgreSQL
- Angular
- Angular Material
- AG Grid
- Docker
- Flyway
- Keycloak
- GraalVM

---

# Overview

ERP Platform is designed as a highly customizable, metadata-driven business application framework.

Instead of hardcoding entities, screens, APIs, and business logic, the platform stores application definitions as metadata and uses a runtime engine to generate behavior dynamically.

The goal is to allow administrators and developers to create and customize business applications without continuously modifying source code.

---

# Key Concepts

The platform is built around a central dictionary that describes the application.

```text
Metadata
    ↓
Runtime Engine
    ↓
Database
    ↓
REST API
    ↓
User Interface
```

Every business entity is described by metadata.

Examples:

- Customers
- Suppliers
- Products
- Orders
- Invoices
- Warehouses
- Assets

can all be defined through the platform.

---

# Design Principles

## Metadata First

The system should generate behavior from metadata.

Instead of:

```text
Write Java code
Create Database Table
Create UI
```

the workflow becomes:

```text
Create Table Definition
Add Fields
Define Behavior
Publish
```

and the platform generates:

- Database structures
- APIs
- User interfaces
- Security permissions

---

## Configuration Over Development

Business functionality should be configurable whenever possible.

Examples:

- New fields
- New screens
- New menus
- New workflows
- New business rules

should not require backend development.

---

## Extensible

The platform must allow:

- Customer extensions
- Integrator extensions
- Upgrade-safe customizations

without modifying the core platform.

---

## API First

All functionality should be accessible through REST APIs.

Future support:

- GraphQL
- Webhooks
- Event Streaming

---

# Architecture

## High-Level Architecture

```text
+------------------------------------------------+
|                 Angular UI                     |
+------------------------------------------------+
                    |
                    |
                    v
+------------------------------------------------+
|               Spring Boot API                  |
+------------------------------------------------+
|                                                |
| Metadata Engine                                |
| Runtime Engine                                 |
| Security Engine                                |
| Workflow Engine                                |
| Reporting Engine                               |
| Script Engine                                  |
|                                                |
+------------------------------------------------+
                    |
                    |
                    v
+------------------------------------------------+
|                 PostgreSQL                     |
+------------------------------------------------+
| Metadata                                       |
| Business Data                                  |
| Audit Data                                     |
+------------------------------------------------+
```

---

# Runtime Execution Flow

Every operation flows through the runtime engine.

```text
Menu
    ↓
Function
    ↓
Object
    ↓
Window
    ↓
Screen
    ↓
Action
    ↓
Entry Point
    ↓
Script
    ↓
Persistence
```

---

# Core Components

---

## Dictionary

The dictionary is the heart of the platform.

It defines:

- Tables
- Fields
- Relations
- Indexes
- Objects
- Screens
- Windows
- Menus
- Functions
- Actions
- Workflows

---

## Runtime Engine

The runtime engine interprets metadata and executes business operations.

Responsibilities:

- Load metadata
- Execute actions
- Execute scripts
- Manage transactions
- Generate forms
- Generate APIs

---

## Publication Engine

Responsible for converting metadata into physical structures.

Example:

```text
Create Table Definition
        ↓
Publish
        ↓
PostgreSQL Table Created
```

---

## Script Engine

Responsible for custom business logic.

Initial scripting language:

```text
JavaScript
```

executed through:

```text
GraalVM
```

Example:

```javascript
if(record.CREDIT_LIMIT < 0)
{
    throw "Credit limit cannot be negative";
}
```

---

## Workflow Engine

Handles:

- Approvals
- Validations
- Notifications
- Escalations

---

## Security Engine

Handles:

- Authentication
- Roles
- Permissions
- Access Control

Based on:

```text
Spring Security
Keycloak
```

---

## Reporting Engine

Provides:

- PDF Export
- Excel Export
- CSV Export

Future:

- Template Designer
- Scheduled Reports

---

# Metadata Model

The platform uses metadata tables to describe application behavior.

---

## Tables

Defines business entities.

Examples:

```text
CUSTOMER
SUPPLIER
PRODUCT
```

---

## Fields

Defines attributes.

Examples:

```text
CODE
NAME
EMAIL
```

---

## Relations

Defines links between entities.

Examples:

```text
ORDER → CUSTOMER

PRODUCT → CATEGORY
```

---

## Indexes

Defines:

- Uniqueness
- Performance
- Search optimization

---

## Objects

Business behavior definitions.

Objects are responsible for:

```text
Create
Read
Update
Delete
Duplicate
Import
Export
Print
```

---

## Windows

Visual compositions.

Examples:

```text
Customer Window

Supplier Window
```

---

## Screens

Field layout definitions.

Examples:

```text
General Information

Financial Information

Address Information
```

---

## Menus

Navigation hierarchy.

Example:

```text
Sales
    Customers
    Orders

Purchasing
    Suppliers
```

---

## Functions

Application entry points.

Examples:

```text
Customers

Suppliers

Orders
```

---

## Actions

System events.

Examples:

```text
Before Create

After Create

Before Update

After Update
```

---

## Scripts

Custom business logic attached to actions.

---

## Entry Points

Extension mechanisms allowing functionality to be injected into runtime execution without modifying standard behavior.

---

# Repository Structure

```text
erp-platform
│
├── backend
│
├── frontend
│
├── database
│
├── docker
│
├── docs
│
└── scripts
```

---

# Backend Structure

```text
backend
│
├── metadata
├── runtime
├── security
├── workflow
├── scripting
├── reporting
├── administration
└── integrations
```

---

# Frontend Structure

```text
frontend
│
├── core
├── shared
├── dictionary
├── runtime
├── administration
├── workflow
└── reporting
```

---

# Development Roadmap

---

## Phase 1

Metadata Foundation

Deliverables:

- Tables
- Fields
- Relations
- Indexes

---

## Phase 2

Database Generation

Deliverables:

- Object Definitions
- Publication Engine
- PostgreSQL Generation

---

## Phase 3

Runtime Management

Deliverables:

- Dynamic CRUD APIs
- Dynamic Data Access

---

## Phase 4

User Interface Generation

Deliverables:

- Dynamic Forms
- Dynamic Grids
- Dynamic Navigation

---

## Phase 5

Security

Deliverables:

- Authentication
- Authorization
- Role Management

---

## Phase 6

Custom Development Framework

Deliverables:

- Actions
- Entry Points
- Scripts

---

## Phase 7

Workflow & Automation

Deliverables:

- Workflow Designer
- Notifications
- Scheduled Jobs

---

## Phase 8

Reporting

Deliverables:

- Reports
- Dashboards
- KPIs

---

# First MVP Goal

A user should be able to:

```text
Create Table

Add Fields

Define Relations

Create Object

Create Menu

Publish
```

and automatically obtain:

```text
Database Table

REST API

Form

Grid

Navigation

Validation
```

without writing application code.

---

# Long-Term Goal

Provide a platform where most business applications can be assembled from metadata and configuration rather than developed from scratch.

The platform should support:

- CRM
- Sales
- Purchasing
- Inventory
- Finance
- Manufacturing
- Services
- Custom Applications

through a unified runtime architecture and extensible metadata framework.

---

# License

This project is currently under active development.

License and contribution guidelines will be published in a future release.