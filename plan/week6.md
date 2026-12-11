# ERP Platform
## Week 6 - Action Engine & Event Processing Framework

Version: 1.0

---

# Week Objective

At the end of Week 5, the platform supports:

```text
Modules
Functions
Menus
Objects
Windows
Screens

Dynamic Forms
Dynamic Grids

Navigation
```

The ERP can now:

```text
Open Customer Screen

Create Customer

Update Customer

Delete Customer
```

However, there is still a critical limitation:

```text
No Business Events
```

Nothing happens before or after an operation.

There is no equivalent of:

```text
Validation

Business Rules

Triggers

Runtime Interception
```

This is exactly what Actions provide.

---

# Why Week 6 Matters

This week introduces the first version of the ERP Runtime Event Engine.

Without Actions:

```text
User Saves Record

↓

SQL Update

↓

Finished
```

With Actions:

```text
User Saves Record

↓

BEFORE_VALIDATE

↓

BEFORE_SAVE

↓

SAVE

↓

AFTER_SAVE

↓

AFTER_COMMIT
```

This architecture becomes the foundation for:

```text
Scripts

Workflows

Approvals

Notifications

Audit

Security Controls
```

All future business logic will be built on top of this week.

---

# Strategic Goal

Reproduce the equivalent of:

```text
Action Dictionary
```

found in mature ERP platforms.

---

# New Architecture

Before:

```text
Object
    ↓
Database
```

After:

```text
Object
    ↓
Action Engine
    ↓
Database
```

---

# Runtime Pipeline

```text
Save Record

    ↓

ON_LOAD

    ↓

BEFORE_VALIDATE

    ↓

VALIDATION

    ↓

BEFORE_SAVE

    ↓

PERSIST

    ↓

AFTER_SAVE

    ↓

AFTER_COMMIT
```

---

# Week Deliverables

Implement:

```text
Action Dictionary

Action Engine

Event Dispatcher

Action Binding

Runtime Context

Action History
```

---

# Day 1 - Action Dictionary

---

# Goal

Create Action metadata.

Actions represent runtime events.

---

# Create meta_actions

```sql
CREATE TABLE meta_actions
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

# Standard Actions

Create system actions.

---

## Record Lifecycle

```text
ON_LOAD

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

## Transaction Lifecycle

```text
BEFORE_COMMIT

AFTER_COMMIT

AFTER_ROLLBACK
```

---

## User Interface Lifecycle

```text
ON_OPEN

ON_CLOSE

ON_REFRESH

ON_SEARCH
```

---

# Deliverable

Action Dictionary exists.

---

# Day 2 - Action Bindings

---

# Goal

Associate Actions with Objects.

---

# Create meta_object_actions

```sql
CREATE TABLE meta_object_actions
(
    id UUID PRIMARY KEY,

    object_id UUID,

    action_id UUID,

    execution_order INTEGER,

    active BOOLEAN
);
```

---

# Example

```text
CUSTOMER

  BEFORE_CREATE

  AFTER_CREATE

  BEFORE_UPDATE

  AFTER_UPDATE
```

---

# Execution Order

Multiple actions may execute.

Example:

```text
BEFORE_SAVE

  10 VALIDATE_CODE

  20 VALIDATE_COUNTRY

  30 VALIDATE_CREDIT
```

---

# Deliverable

Objects can subscribe to actions.

---

# Day 3 - Event Dispatcher

---

# Goal

Build Action Engine Core.

---

# Create

```java
EventDispatcherService
```

---

# Responsibilities

```text
Load Actions

Load Bindings

Load Context

Execute Events

Track Execution
```

---

# API

```java
dispatch(
    objectCode,
    eventName,
    context
)
```

---

# Example

```java
dispatch(
   "CUSTOMER",
   "BEFORE_CREATE",
   context
)
```

---

# Flow

```text
Find Actions

↓

Sort By Order

↓

Execute

↓

Return Result
```

---

# Deliverable

Central Event Dispatcher exists.

---

# Day 4 - Runtime Context Engine

---

# Goal

Pass contextual information through the runtime.

---

# Create

```java
RuntimeEventContext
```

---

# Data Available

```java
User

Function

Object

Record

Operation

Timestamp
```

---

# Example

```json
{
    "user":"ADMIN",

    "function":"CUSTOMERS",

    "object":"CUSTOMER",

    "operation":"CREATE",

    "record":{
        "CODE":"C0001"
    }
}
```

---

# Future Usage

Needed for:

```text
Scripts

Workflow

Permissions

Audit
```

---

# Deliverable

Unified Runtime Context.

---

# Day 5 - Action Execution Pipeline

---

# Goal

Integrate Actions into CRUD.

---

# Create Runtime Pipeline

Current:

```text
Create Record

↓

Insert SQL
```

---

# New Create Pipeline

```text
Create Record

↓

BEFORE_VALIDATE

↓

AFTER_VALIDATE

↓

BEFORE_CREATE

↓

CREATE

↓

AFTER_CREATE

↓

AFTER_COMMIT
```

---

# Update Pipeline

```text
Update Record

↓

BEFORE_VALIDATE

↓

AFTER_VALIDATE

↓

BEFORE_UPDATE

↓

UPDATE

↓

AFTER_UPDATE

↓

AFTER_COMMIT
```

---

# Delete Pipeline

```text
Delete Record

↓

BEFORE_DELETE

↓

DELETE

↓

AFTER_DELETE

↓

AFTER_COMMIT
```

---

# Deliverable

Action Engine controls all CRUD.

---

# Day 6 - Action Logging

---

# Goal

Track event execution.

---

# Create meta_action_history

```sql
CREATE TABLE meta_action_history
(
    id UUID PRIMARY KEY,

    object_code VARCHAR(50),

    action_code VARCHAR(50),

    execution_time TIMESTAMP,

    execution_duration_ms BIGINT,

    status VARCHAR(50),

    error_message TEXT
);
```

---

# Logged Information

```text
Action

Object

Duration

Result

Errors
```

---

# Example

```text
CUSTOMER

BEFORE_CREATE

SUCCESS

12 ms
```

---

# Deliverable

ERP Event Monitoring.

---

# Day 7 - Action Administration

---

# Goal

Build administration UI.

---

# New Angular Pages

```text
Actions

Object Actions

Action History
```

---

# Actions Screen

Display:

```text
Action Code

Label

Category

Status
```

---

# Object Action Screen

Display:

```text
Object

Action

Execution Order
```

---

# History Screen

Display:

```text
Date

Object

Action

Duration

Status
```

---

# Deliverable

Action Administration Console.

---

# New Backend APIs

---

## Actions

```http
GET /api/meta/actions

POST /api/meta/actions

PUT /api/meta/actions/{id}

DELETE /api/meta/actions/{id}
```

---

## Object Action Bindings

```http
GET /api/meta/object-actions

POST /api/meta/object-actions

PUT /api/meta/object-actions/{id}

DELETE /api/meta/object-actions/{id}
```

---

## Action History

```http
GET /api/runtime/action-history
```

---

# New Angular Modules

---

## Administration

```text
Actions
Object Actions
Action History
```

---

# Runtime Architecture Evolution

Before Week 6:

```text
Function

↓

Object

↓

Database
```

---

After Week 6:

```text
Function

↓

Object

↓

Action Engine

↓

Database
```

---

# Example Runtime Execution

Create Customer

---

Input

```json
{
   "CODE":"C0001",
   "NAME":"Customer"
}
```

---

Process

```text
BEFORE_VALIDATE

↓

AFTER_VALIDATE

↓

BEFORE_CREATE

↓

INSERT

↓

AFTER_CREATE

↓

AFTER_COMMIT
```

---

Result

```json
{
    "success":true
}
```

---

# Technical Decisions

---

# No Scripts Yet

Do NOT execute JavaScript.

Week 6 focuses only on Actions.

Week 7 introduces Scripts.

---

# Action Engine First

Architecture:

```text
Week 6

Action Engine

Week 7

Script Engine
```

---

Reason:

Scripts execute inside Actions.

Without Actions:

```text
No Execution Pipeline
```

exists.

---

# Testing Scenario

---

Create Object:

```text
CUSTOMER
```

---

Bind:

```text
BEFORE_CREATE

AFTER_CREATE

AFTER_COMMIT
```

---

Create Record.

Verify:

```text
Action History
```

shows:

```text
BEFORE_CREATE

SUCCESS

AFTER_CREATE

SUCCESS

AFTER_COMMIT

SUCCESS
```

---

# End Of Week 6 Success Criteria

The project is successful if:

✅ Action Dictionary exists

✅ Action Bindings exist

✅ Event Dispatcher exists

✅ Runtime Context exists

✅ CRUD uses Action Engine

✅ Action Execution Order exists

✅ Action History exists

✅ Administration UI exists

✅ Monitoring exists

✅ No Scripts are required yet

---

# Architecture Status After Week 6

Completed:

```text
Metadata Dictionary

Table Engine

Field Engine

Relation Engine

Index Engine

Object Engine

Window Engine

Screen Engine

Menu Engine

Function Engine

Navigation Engine

Database Generator

Runtime CRUD Engine

Dynamic Forms

Dynamic Grids

Action Engine
```

Remaining:

```text
Script Engine

Entry Points

Security

Workflow

Reports

Scheduling
```

---

# Expected Demo

Demonstrate:

```text
Customer Object

↓

Create Record

↓

Action Pipeline Triggered
```

Observe:

```text
BEFORE_VALIDATE

BEFORE_CREATE

AFTER_CREATE

AFTER_COMMIT
```

executed in order.

Display:

```text
Action History
```

showing the complete execution trace.

At the end of Week 6, the platform gains a true runtime lifecycle and becomes capable of supporting business extensibility in future iterations.