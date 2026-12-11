# ERP Platform - Starting Plan

**Project Name:** ERP Platform (working title)

**Inspired By:** Sage X3

**Goal:**
Build a modern metadata-driven ERP allowing administrators, consultants, and developers to create:

- Tables
- Fields
- Relations
- Indexes
- Screens
- Objects
- Menus
- Local Menus
- Workflows
- Business Rules
- Custom Code

without modifying ERP source code.

---

# Vision

The ERP must behave similarly to Sage X3:

```text
Dictionary
        ↓
Runtime Engine
        ↓
User Interface
```

All business entities should be generated from metadata.

Example:

```text
Create Table CUSTOMER
Create Field CODE
Create Field NAME

Publish
```

Automatically generates:

- PostgreSQL table
- REST API
- Angular pages
- Search screens
- Security permissions

---

# Technology Stack

## Backend

### Framework

```text
Spring Boot 3
```

Reason:

- Enterprise ready
- Huge ecosystem
- Excellent PostgreSQL integration
- Strong typing
- Long-term support

---

### Language

```text
Java 21 LTS
```

---

### Build Tool

```text
Maven
```

---

### ORM

```text
Spring Data JPA
Hibernate
```

---

### Database Migrations

```text
Flyway
```

Reason:

- Version tracking
- Deployment consistency
- Schema rollback support

---

### API Documentation

```text
OpenAPI
Swagger
```

---

### Authentication

```text
Keycloak
```

Supports:

- SSO
- Active Directory
- LDAP
- MFA

---

### Script Engine

Phase 1:

```text
JavaScript
```

Using:

```text
GraalVM
```

Later:

```text
Custom ERP Scripting Language
```

similar to Sage 4GL.

---

# Frontend

## Framework

```text
Angular 20+
```

Reason:

- Enterprise structure
- TypeScript
- Long-term maintainability
- Strong forms support

---

## UI Library

```text
Angular Material
```

---

## Data Grids

```text
AG Grid Enterprise
```

Reason:

Closest experience to Sage X3 grids.

Supports:

- Filtering
- Grouping
- Export
- Pivoting
- Millions of rows

---

## State Management

```text
NgRx
```

(Optional initially)

---

# Database

## Engine

```text
PostgreSQL
```

Version:

```text
17+
```

Reason:

- Open source
- Enterprise grade
- JSON support
- Partitioning
- Replication

---

# Infrastructure

## Containers

```text
Docker
```

---

## Container Orchestration

Future:

```text
Kubernetes
```

---

# Repository Structure

```text
erp-platform/

├── backend/
│
├── frontend/
│
├── database/
│
├── docs/
│
├── docker/
│
└── scripts/
```

---

# Backend Structure

```text
backend/

├── metadata
├── runtime
├── security
├── workflow
├── scripting
├── reporting
├── audit
├── administration
└── integrations
```

---

# Phase 1 - Metadata Foundation

## Objective

Create the ERP dictionary.

Equivalent to Sage X3:

```text
Tables
Fields
Links
Indexes
Objects
Screens
```

---

# Metadata Tables

## meta_tables

Stores ERP tables.

```sql
CREATE TABLE meta_tables
(
    id UUID PRIMARY KEY,
    code VARCHAR(50),
    label VARCHAR(255),
    description TEXT
);
```

---

## meta_fields

Stores field definitions.

```sql
CREATE TABLE meta_fields
(
    id UUID PRIMARY KEY,

    table_id UUID,

    name VARCHAR(50),

    label VARCHAR(255),

    field_type VARCHAR(50),

    length INTEGER,

    decimals INTEGER,

    mandatory BOOLEAN,

    default_value TEXT
);
```

---

## meta_relations

Stores links between tables.

```sql
CREATE TABLE meta_relations
(
    id UUID PRIMARY KEY,

    source_table VARCHAR(50),
    source_field VARCHAR(50),

    target_table VARCHAR(50),
    target_field VARCHAR(50)
);
```

---

## meta_indexes

Stores indexes.

```sql
CREATE TABLE meta_indexes
(
    id UUID PRIMARY KEY,

    table_name VARCHAR(50),

    index_name VARCHAR(100),

    is_unique BOOLEAN
);
```

---

# Deliverables

Administrative screens:

```text
Dictionary
    Tables
    Fields
    Relations
    Indexes
```

---

# Phase 2 - Physical Database Generator

## Goal

Generate PostgreSQL structures from metadata.

Example:

Metadata:

```text
CUSTOMER

CODE
NAME
COUNTRY
```

Generated SQL:

```sql
CREATE TABLE customer
(
    id UUID PRIMARY KEY,

    code VARCHAR(30),

    name VARCHAR(250),

    country VARCHAR(3)
);
```

---

# Publication Engine

Workflow:

```text
Create metadata
        ↓
Validate
        ↓
Generate migration
        ↓
Deploy to database
```

---

# Phase 3 - Dynamic API Generator

## Goal

Generate CRUD APIs automatically.

Example:

```text
CUSTOMER
```

Automatically creates:

```http
GET /api/customer

GET /api/customer/{id}

POST /api/customer

PUT /api/customer/{id}

DELETE /api/customer/{id}
```

---

# Phase 4 - Dynamic Screen Engine

Equivalent to Sage Screens.

---

# Metadata Objects

## meta_screens

```sql
meta_screens
```

---

## meta_screen_sections

```sql
meta_screen_sections
```

---

## meta_screen_fields

```sql
meta_screen_fields
```

---

# Angular Form Generator

Input:

```json
[
    {
        "field":"CODE",
        "type":"STRING"
    },
    {
        "field":"NAME",
        "type":"STRING"
    }
]
```

Result:

```text
Code
[__________]

Name
[__________]
```

No Angular development required.

---

# Phase 5 - Object Engine

Equivalent to Sage Objects.

---

# Object

Example:

```text
CUSTOMER
```

Links:

```text
Table:
CUSTOMER

Screen:
CUSTOMER_SCREEN
```

Behavior:

```text
Create
Update
Delete
Duplicate
Import
Export
Print
```

---

# Phase 6 - Menu Engine

Equivalent to Sage Menus.

---

# Metadata Menus

```sql
meta_menus
```

Example:

```text
Sales
    Customers
    Orders

Purchasing
    Suppliers
```

Generated automatically.

---

# Phase 7 - Local Menus

Equivalent to Sage Local Menus.

---

## Example

```text
Order Status
```

Values:

```text
1 Draft

2 Open

3 Closed

4 Cancelled
```

Stored as metadata.

---

# Phase 8 - Event Engine

Equivalent to Sage Actions.

---

# Events

```text
BEFORE_CREATE

AFTER_CREATE

BEFORE_UPDATE

AFTER_UPDATE

BEFORE_DELETE

AFTER_DELETE

ON_VALIDATE

ON_IMPORT

ON_EXPORT
```

---

# Example

```text
CUSTOMER

BEFORE_SAVE

Check credit limit
```

---

# Phase 9 - Custom Business Logic

Equivalent to Sage Specific Processing.

---

# Scripts

Administrator writes:

```javascript
if(record.CREDIT_LIMIT < 0)
{
    throw "Credit Limit cannot be negative";
}
```

Stored in:

```sql
meta_scripts
```

Executed automatically.

---

# Phase 10 - Security

---

# Entities

```text
Users
Roles
Permissions
Groups
```

---

Example:

```text
CUSTOMER.READ

CUSTOMER.CREATE

CUSTOMER.UPDATE

CUSTOMER.DELETE
```

Generated automatically for every object.

---

# Phase 11 - Workflow Engine

---

Example:

```text
Purchase Request

Manager Approval

Finance Approval

Order Generation
```

Stored as metadata.

No coding required.

---

# Phase 12 - Audit Trail

Track all modifications.

---

## audit_log

Stores:

```text
User
Date
Table
Record
Field
Old Value
New Value
```

---

# Phase 13 - Reporting Layer

Phase 1:

```text
CSV
Excel
PDF
```

---

Phase 2:

```text
JasperReports
```

or

```text
Dynamic Reporting Engine
```

---

# Phase 14 - Sage X3 Reverse Engineering

Build import tools.

Extract metadata from:

```text
ATAB
ATABZON
ATABKEY
ATABIND
ARELATION
AECRAN
AFENETRE
AOBJET
```

Store into ERP metadata tables.

Goal:

```text
Import Sage dictionary
Generate ERP objects
```

---

# First 60-Day Roadmap

## Week 1

Project initialization.

Deliverables:

- Spring Boot
- PostgreSQL
- Angular
- Docker

---

## Week 2

Metadata database.

Deliverables:

- meta_tables
- meta_fields
- meta_relations

---

## Week 3

Dictionary UI.

Deliverables:

- Table maintenance
- Field maintenance

---

## Week 4

Schema generator.

Deliverables:

- Create PostgreSQL tables automatically

---

## Week 5

Dynamic CRUD API.

Deliverables:

- Generic REST controller

---

## Week 6

Angular dynamic forms.

Deliverables:

- Form generation from metadata

---

## Week 7

Menu generation.

Deliverables:

- Dynamic navigation

---

## Week 8

Scripts and events.

Deliverables:

- BEFORE_SAVE
- AFTER_SAVE
- Script execution engine

---

# Definition of Success

At the end of the MVP you should be able to:

1. Create a table in the dictionary.
2. Add fields.
3. Create relations.
4. Create a screen.
5. Create an object.
6. Publish.
7. Automatically obtain:
   - PostgreSQL table
   - REST API
   - Angular form
   - Angular grid
   - Security rights
   - Menu entry

without writing application code.

At that point you will have reproduced the core metadata architecture that makes Sage X3 powerful and extensible.