# ERP Platform
## Week 8 - Entry Point Framework & Extensibility Platform

Version: 1.0

---

# Week Objective

At the end of Week 7, the ERP supports:

```text
Dictionary

Tables
Fields
Relations
Indexes

Objects

Windows
Screens

Menus
Functions

Dynamic CRUD

Dynamic Forms

Dynamic Grids

Action Engine

Script Engine
```

The platform can execute:

```text
Action
    ↓
Script
    ↓
Business Logic
```

This is already powerful.

However, there is still a major architectural limitation.

---

# Current Limitation

Today:

```text
Object

↓

Action

↓

Script

↓

Database
```

All scripts are directly attached to application objects.

This creates several problems.

---

## Problem 1

Core behavior becomes mixed with custom behavior.

Example:

```text
Customer Validation

↓

Customer Specific Validation

↓

Partner Validation

↓

Country Specific Validation
```

Everything is mixed together.

---

## Problem 2

No Upgrade-Safe Customization

Custom code should never modify platform code.

---

## Problem 3

No Extensibility Layer

There is no way for:

```text
ERP Core

↓

Partner Extension

↓

Customer Extension
```

to coexist.

---

# Strategic Objective

Build the extensibility framework.

This is one of the most important weeks of the entire project.

At the end of Week 8, the platform will support:

```text
Core Runtime

↓

Entry Point

↓

Partner Extension (Z)

↓

Customer Extension (Y)

↓

Return Core Runtime
```

This architecture will support future upgrades without breaking customizations.

---

# What Is An Entry Point?

An Entry Point is a predefined location in the runtime where custom code may execute.

---

# Example

Customer Save.

Core Process:

```text
Validate

↓

Save

↓

Commit
```

New Process:

```text
Validate

↓

ENTRY POINT

↓

Custom Logic

↓

Continue Save

↓

Commit
```

---

# Goal

The ERP runtime will expose safe extension locations.

---

# New Architecture

Before

```text
Object

↓

Action

↓

Script

↓

Database
```

After

```text
Object

↓

Action

↓

Entry Point

↓

Scripts

↓

Database
```

---

# Runtime Pipeline

Target:

```text
Create Customer

↓

BEFORE_VALIDATE

↓

Entry Point

↓

Standard Logic

↓

Entry Point

↓

Persistence

↓

Entry Point

↓

Commit
```

---

# New Components

---

## Meta Entry Point

Definition of extension points.

---

## Entry Point Registry

Runtime registry.

---

## Entry Point Binding

Defines which scripts execute.

---

## Extension Packages

Groups of scripts.

---

## Execution Priorities

Determines execution order.

---

## Runtime Sandbox

Protects ERP core.

---

# Day 1 - Entry Point Dictionary

---

# Goal

Create metadata definitions for entry points.

---

# Create meta_entry_points

```sql
CREATE TABLE meta_entry_points
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    category VARCHAR(100),

    description TEXT,

    active BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Standard Entry Points

Create initial catalog.

---

## Object Lifecycle

```text
BEFORE_CREATE

AFTER_CREATE

BEFORE_UPDATE

AFTER_UPDATE

BEFORE_DELETE

AFTER_DELETE
```

---

## Validation Lifecycle

```text
BEFORE_VALIDATE

AFTER_VALIDATE
```

---

## Runtime Lifecycle

```text
BEFORE_PERSIST

AFTER_PERSIST

BEFORE_COMMIT

AFTER_COMMIT
```

---

## User Interface Lifecycle

```text
ON_OPEN

ON_CLOSE

ON_SEARCH

ON_REFRESH
```

---

# Deliverable

ERP contains Entry Point Dictionary.

---

# Day 2 - Entry Point Bindings

---

# Goal

Associate scripts with entry points.

---

# Create meta_entry_point_bindings

```sql
CREATE TABLE meta_entry_point_bindings
(
    id UUID PRIMARY KEY,

    entry_point_id UUID,

    script_id UUID,

    execution_order INTEGER,

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Example

```text
Entry Point

BEFORE_CREATE

↓

Script

VALIDATE_CUSTOMER
```

---

# Deliverable

Entry Points can execute scripts.

---

# Day 3 - Extension Layers

---

# Goal

Support multiple customization layers.

---

# Create Customization Levels

```text
STANDARD

PARTNER

CUSTOMER
```

---

# Metadata

```sql
customization_level
```

---

# Execution Strategy

```text
STANDARD

↓

PARTNER

↓

CUSTOMER
```

---

# Example

```text
STANDARD
Validate Customer

↓

PARTNER
Validate Country

↓

CUSTOMER
Validate Internal Rules
```

---

# Deliverable

Layered customization architecture.

---

# Day 4 - Entry Point Engine

---

# Goal

Create runtime execution engine.

---

# Create

```java
EntryPointEngine
```

---

# Responsibilities

```text
Load Entry Point

Load Scripts

Sort Execution

Execute

Return Result
```

---

# API

```java
execute(
    entryPoint,
    context
)
```

---

# Flow

```text
Find Bindings

↓

Sort

↓

Execute

↓

Collect Results
```

---

# Deliverable

Entry Point Runtime Engine.

---

# Day 5 - Execution Priorities

---

# Goal

Support predictable execution ordering.

---

# Create Levels

```text
10

20

30

40

50
```

---

# Example

```text
10

CHECK_REQUIRED_FIELDS

20

CHECK_COUNTRY

30

CHECK_PARTNER_RULES
```

---

# Runtime

```text
Lowest Number First
```

---

# Deliverable

Deterministic execution ordering.

---

# Day 6 - Runtime Sandbox

---

# Goal

Protect ERP Core.

---

# Prevent

Scripts from:

```text
Stopping Runtime

Destroying Context

Modifying System Objects

Bypassing Security
```

---

# Restrictions

Block:

```text
File System

Socket Access

Thread Creation

Runtime Manipulation

JVM Access
```

---

# Future

Additional restrictions:

```text
Memory Limits

Execution Timeout

CPU Limits
```

---

# Deliverable

Secure execution model.

---

# Day 7 - Extension Administration

---

# Goal

Build administration screens.

---

# Entry Points

Create page:

```text
Entry Points
```

---

# Columns

```text
Code

Label

Category

Status
```

---

# Bindings

Page:

```text
Entry Point Bindings
```

---

# Columns

```text
Entry Point

Script

Priority

Customization Level
```

---

# Runtime Monitor

Page:

```text
Extension Execution History
```

---

# Display

```text
Date

Entry Point

Script

Duration

Status
```

---

# Deliverable

Extension Management Console.

---

# Runtime Flow Example

Customer Creation.

---

Current Process

```text
Create Customer

↓

Script

↓

Save
```

---

New Process

```text
Create Customer

↓

BEFORE_CREATE

↓

Entry Point Engine

↓

STANDARD Scripts

↓

PARTNER Scripts

↓

CUSTOMER Scripts

↓

Save

↓

AFTER_CREATE

↓

Entry Point Engine

↓

Post Processing
```

---

# New Backend APIs

---

## Entry Points

```http
GET /api/meta/entry-points

POST /api/meta/entry-points

PUT /api/meta/entry-points/{id}

DELETE /api/meta/entry-points/{id}
```

---

## Bindings

```http
GET /api/meta/entry-point-bindings

POST /api/meta/entry-point-bindings

PUT /api/meta/entry-point-bindings/{id}

DELETE /api/meta/entry-point-bindings/{id}
```

---

## Monitoring

```http
GET /api/runtime/extensions/history
```

---

# New Angular Modules

---

## Development

```text
Entry Points
```

---

## Administration

```text
Extension Management

Execution Monitoring
```

---

# Technical Decisions

---

# Why Separate Actions And Entry Points

Actions are:

```text
System Events
```

Example:

```text
BEFORE_CREATE
```

---

Entry Points are:

```text
Extension Hooks
```

inside those events.

---

Architecture:

```text
Action

↓

Entry Point

↓

Scripts
```

not:

```text
Action

↓

Scripts
```

---

# Future Architecture

By Week 8 the complete lifecycle becomes:

```text
Function

↓

Object

↓

Action

↓

Entry Point

↓

Script

↓

Database
```

---

# Testing Scenario

Create:

```text
Entry Point

CUSTOMER_BEFORE_CREATE
```

---

Create Script:

```javascript
if(record.CODE=="")
{
   throw "Customer code required";
}
```

---

Bind Script.

---

Create Customer.

---

Expected Flow

```text
BEFORE_CREATE

↓

Entry Point

↓

Script

↓

Validation

↓

Continue
```

---

If invalid:

```text
Rejected
```

---

If valid:

```text
Saved
```

---

# End Of Week 8 Success Criteria

The project is successful if:

✅ Entry Point Dictionary exists

✅ Entry Point Engine exists

✅ Entry Point Bindings exist

✅ Layered Customizations exist

✅ Execution Priorities work

✅ Runtime Sandbox exists

✅ Administration Screens exist

✅ Monitoring exists

✅ Scripts execute through Entry Points

✅ ERP Core remains isolated

---

# Architecture Status After Week 8

Completed:

```text
Metadata Dictionary

Database Generator

Runtime Engine

CRUD Engine

Dynamic UI

Navigation Engine

Functions

Objects

Windows

Screens

Menus

Action Engine

Script Engine

Entry Point Engine
```

Remaining:

```text
Authentication

Authorization

Audit

Workflow

Scheduler

Notifications

Reporting

Dashboards

BI
```

---

# Major Milestone Reached

At the end of Week 8, the ERP platform has acquired the core capabilities required to support:

```text
Extensions

Customizations

Partner Add-ons

Customer Specific Logic

Future Upgrades
```

without modifying platform code.

The platform now possesses the same foundational concepts found in mature enterprise application frameworks:

```text
Dictionary

Objects

Actions

Scripts

Entry Points

Runtime Engine
```

This concludes the first major phase of the ERP platform and establishes the foundation for security, workflow, reporting, and business modules.