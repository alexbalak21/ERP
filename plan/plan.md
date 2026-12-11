# ERP Platform
## Master Plan
### Building a Metadata-Driven ERP Inspired by Sage X3

Version: 1.0

---

# Executive Summary

This project aims to build a modern ERP platform inspired by Sage X3 architecture using:

- Spring Boot 3
- Java 21
- PostgreSQL
- Angular
- Angular Material
- AG Grid
- Docker
- Flyway
- Keycloak
- GraalVM

The goal is NOT to recreate Sage X3.

The goal is to recreate the architectural principles that make Sage X3 powerful:

- Metadata-driven architecture
- Dynamic database generation
- Dynamic screen generation
- Dynamic object model
- Dynamic menu system
- Dynamic workflows
- Dynamic permissions
- Entry points
- Runtime scripting
- Upgrade-safe customization

---

# Long-Term Vision

An administrator should be able to:

```text
Create Table
Add Fields
Add Relations
Add Indexes
Create Screen
Create Window
Create Object
Create Menu
Create Workflow
Add Script

Publish
```

Without writing Java code.

The platform automatically generates:

```text
Database Tables
REST APIs
Angular Forms
Angular Grids
Menus
Security
Workflow
Reports
```

---

# Core Philosophy

Traditional ERP

```text
Database
    ↓
Developer writes Java
    ↓
Developer writes Angular
```

ERP Platform

```text
Metadata
    ↓
Runtime Engine
    ↓
Everything Generated
```

---

# Architecture Overview

The architecture follows the same conceptual flow used by Sage X3.

```text
Navigation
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

# Understanding Sage X3 Concepts

---

## Navigation

Represents menu entries visible to users.

Example:

```text
Sales
    Customers
    Orders
```

Equivalent:

```sql
meta_menus
```

---

## Function

Entry point of an application feature.

Example:

```text
GESBPC
GESSOH
```

Function links:

```text
Object
Window
Permissions
```

Equivalent:

```sql
meta_functions
```

---

## Object

The most important concept in Sage X3.

An object manages:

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

Examples:

```text
BPC
SOH
POH
```

Equivalent:

```sql
meta_objects
```

---

## Screen

Defines fields.

Contains:

```text
Labels
Fields
Validation
Display Rules
```

Equivalent:

```sql
meta_screens
```

---

## Window

Combines screens.

Contains:

```text
Tabs
Layouts
Sections
```

Equivalent:

```sql
meta_windows
```

---

## Actions

System events.

Examples:

```text
OUVRE
LIENS
CREATION
MODIFICATION
```

Equivalent:

```text
ON_OPEN

BEFORE_CREATE
AFTER_CREATE

BEFORE_UPDATE
AFTER_UPDATE
```

---

## Entry Points

Extension points allowing custom code execution without modifying standard behavior.

Architecture:

```text
Standard Runtime
      ↓
Entry Point
      ↓
Custom Script
      ↓
Return Runtime
```

Equivalent:

```sql
meta_entry_points
```

---

## Scripts

Custom business logic.

Version 1:

```text
JavaScript
```

using:

```text
GraalVM
```

Future:

```text
Custom ERP DSL
```

similar to Sage 4GL.

---

# Technical Stack

---

## Backend

```text
Java 21
Spring Boot 3
Spring Data JPA
Hibernate
Flyway
OpenAPI
```

---

## Database

```text
PostgreSQL 17
```

---

## Frontend

```text
Angular
Angular Material
AG Grid
```

---

## Security

```text
Spring Security
Keycloak
```

---

## Containers

```text
Docker
Docker Compose
```

Future:

```text
Kubernetes
```

---

# Metadata Model

---

## Meta Tables

```sql
meta_tables
```

Defines business tables.

Examples:

```text
CUSTOMER
PRODUCT
SUPPLIER
```

---

## Meta Fields

```sql
meta_fields
```

Defines columns.

Examples:

```text
CODE
NAME
EMAIL
```

---

## Meta Relations

```sql
meta_relations
```

Defines table links.

Examples:

```text
CUSTOMER → COUNTRY
ORDER → CUSTOMER
```

---

## Meta Indexes

```sql
meta_indexes
```

Defines indexes and uniqueness.

---

## Meta Objects

```sql
meta_objects
```

Business behavior layer.

---

## Meta Windows

```sql
meta_windows
```

Layout definitions.

---

## Meta Screens

```sql
meta_screens
```

Field organization.

---

## Meta Menus

```sql
meta_menus
```

Navigation hierarchy.

---

## Meta Functions

```sql
meta_functions
```

Application entry points.

---

## Meta Scripts

```sql
meta_scripts
```

Custom logic.

---

## Meta Actions

```sql
meta_actions
```

Runtime events.

---

## Meta Entry Points

```sql
meta_entry_points
```

Custom extension points.

---

## Meta Workflows

```sql
meta_workflows
```

Approval processes.

---

# Development Roadmap

---

# Week 1
## Metadata Foundation

Goal:

Build the ERP Dictionary.

Deliverables:

```text
Spring Boot
Angular
PostgreSQL
Flyway

meta_tables
meta_fields
```

Features:

```text
Create Table
Edit Table
Delete Table

Create Field
Edit Field
Delete Field
```

Outcome:

```text
ERP can describe a business model.
```

---

# Week 2
## Database Generation

Goal:

Transform metadata into physical PostgreSQL structures.

Deliverables:

```text
meta_relations
meta_indexes
meta_objects

Publish Service
Schema Generator
```

Features:

```text
Create Relations
Create Indexes
Create Objects

Publish

Generate PostgreSQL Table
```

Outcome:

```text
Metadata becomes executable.
```

---

# Week 3
## Dynamic CRUD Runtime

Goal:

Generate APIs from metadata.

Deliverables:

```text
Dynamic CRUD Engine
Generic Controller
Metadata Resolver
```

Features:

```text
GET /api/data/CUSTOMER

POST /api/data/CUSTOMER

PUT /api/data/CUSTOMER/{id}

DELETE /api/data/CUSTOMER/{id}
```

Outcome:

```text
No custom controller required.
```

---

# Week 4
## Dynamic UI Generation

Goal:

Generate Angular forms and grids.

Deliverables:

```text
Form Generator
Grid Generator
Object Browser
```

Features:

```text
Automatic Forms

Automatic Grids

Automatic Validation
```

Outcome:

```text
Open Customer Object
↓

Dynamic Customer Screen
```

---

# Month 2

---

# Week 5
## Menus, Functions and Navigation

Deliverables:

```text
meta_menus
meta_functions
```

Features:

```text
Dynamic Navigation
Function Execution
Object Launching
```

Outcome:

```text
Navigation
    ↓
Function
    ↓
Object
```

becomes operational.

---

# Week 6
## Action Engine

Deliverables:

```text
meta_actions
```

Features:

```text
ON_OPEN

BEFORE_CREATE

AFTER_CREATE

BEFORE_UPDATE

AFTER_UPDATE

BEFORE_DELETE

AFTER_DELETE
```

Outcome:

```text
Runtime Event System
```

---

# Week 7
## Script Engine

Deliverables:

```text
meta_scripts
```

Technology:

```text
GraalVM
JavaScript
```

Example:

```javascript
if(record.CODE=="")
{
    throw "Code mandatory";
}
```

Outcome:

```text
Custom logic without Java compilation.
```

---

# Week 8
## Entry Point Framework

Deliverables:

```text
meta_entry_points
```

Architecture:

```text
Object
    ↓
Event
    ↓
Entry Point
    ↓
Script
```

Outcome:

```text
Sage-like extensibility.
```

---

# Month 3

---

# Week 9
## Security Foundation

Deliverables:

```text
Users
Roles
Permissions
```

Technology:

```text
Keycloak
```

---

# Week 10
## Object Permissions

Permissions:

```text
CUSTOMER.READ
CUSTOMER.CREATE
CUSTOMER.UPDATE
CUSTOMER.DELETE
```

Generated automatically.

---

# Week 11
## Menu Security

Features:

```text
Hide Menus

Hide Functions

Restrict Objects
```

---

# Week 12
## Audit System

Tables:

```text
audit_log
audit_detail
```

Track:

```text
Who
When
What
Old Value
New Value
```

---

# Month 4

---

# Week 13
## Workflow Engine

Deliverables:

```text
meta_workflows
```

Examples:

```text
Purchase Approval

Expense Approval

Order Approval
```

---

# Week 14
## Notifications

Channels:

```text
Email
In-App
Future Teams
```

---

# Week 15
## Scheduled Jobs

Equivalent:

```text
Sage Batch Server
```

Features:

```text
Night Jobs
Imports
Scheduled Processing
```

---

# Week 16
## Task Monitoring

Administration:

```text
Running Jobs
History
Failures
Logs
```

---

# Month 5

---

# Week 17
## Screen Designer

Visual Designer

Create:

```text
Sections

Tabs

Layouts

Components
```

---

# Week 18
## Window Designer

Equivalent:

```text
Fenêtres X3
```

---

# Week 19
## Local Menus

Equivalent:

```text
Menus locaux
```

Examples:

```text
Status

Country

Currency
```

---

# Week 20
## Dynamic Lookups

Equivalent:

```text
Selection Lists
```

---

# Month 6

---

# Week 21
## Reporting Foundation

Outputs:

```text
PDF
Excel
CSV
```

---

# Week 22
## Report Designer

Equivalent:

```text
States
```

---

# Week 23
## Dashboard Engine

Widgets:

```text
KPI
Charts
Tables
```

---

# Week 24
## BI Integration

Possible integrations:

```text
Metabase
Apache Superset
Power BI
```

---

# Future Versions

---

## V2

Advanced Workflows

Advanced Security

Mobile Application

Document Management

Multi-Tenant Support

Package Export System

---

## V3

Custom ERP Language

Example:

```text
IF CREDIT_LIMIT < 0
    ERROR "Invalid credit limit"
ENDIF
```

Compiled into runtime instructions.

Equivalent conceptually to Sage 4GL.

---

# MVP Success Criteria

The MVP is considered complete when an administrator can:

```text
Create Table
Add Fields
Create Relations
Add Indexes
Create Object
Create Menu
Create Script
Publish
```

and automatically obtain:

```text
PostgreSQL Table
REST API
Angular Form
Angular Grid
Security Permissions
Navigation Entry
```

without writing application code.

At that point, the platform has successfully reproduced the fundamental architecture that makes Sage X3 a metadata-driven ERP.