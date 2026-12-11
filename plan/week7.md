# ERP Platform
## Week 7 - Script Engine & Business Logic Framework

Version: 1.0

---

# Week Objective

At the end of Week 6, the platform supports:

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
```

The platform can now execute:

```text
BEFORE_CREATE

AFTER_CREATE

BEFORE_UPDATE

AFTER_UPDATE

BEFORE_DELETE

AFTER_DELETE
```

However, Actions are currently empty containers.

The ERP can trigger events but it cannot execute custom business logic.

Week 7 introduces:

```text
Scripts
```

This is one of the most important capabilities of the platform.

This week is where the ERP becomes customizable.

---

# Strategic Objective

Build the equivalent of a business scripting framework.

Goal:

Allow administrators, consultants, and integrators to add business behavior without:

```text
Java compilation

Spring deployment

Application restart
```

---

# End Of Week Deliverable

The following scenario must work:

```text
Object = CUSTOMER

↓

Action

BEFORE_CREATE

↓

Script

VALIDATE_CUSTOMER_CODE

↓

User Saves Record

↓

Script Executes

↓

Record Accepted

or

Record Rejected
```

---

# Future Vision

The long-term architecture will be:

```text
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

Week 7 introduces the Script layer.

Week 8 introduces Entry Points.

---

# Why Scripts Matter

Without Scripts:

```text
Metadata Only
```

With Scripts:

```text
Metadata

+

Business Logic
```

---

# Example

Validation.

---

Without Script:

```text
CODE=""
```

record saved.

---

With Script:

```javascript
if(record.CODE == null || record.CODE === "")
{
   throw "Customer code is required";
}
```

record rejected.

---

# New Architecture

Before:

```text
CRUD

↓

Action

↓

Database
```

After:

```text
CRUD

↓

Action

↓

Script Engine

↓

Database
```

---

# New Components

---

## MetaScript

Script Definition.

---

## MetaScriptVersion

Script Versioning.

---

## MetaActionScript

Action Binding.

---

## Script Engine

Execution Runtime.

---

## Script Context

Context available for execution.

---

## Script History

Execution Monitoring.

---

# Day 1 - Script Dictionary

---

# Goal

Create Script metadata.

---

# Create meta_scripts

```sql
CREATE TABLE meta_scripts
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    language VARCHAR(50),

    category VARCHAR(50),

    description TEXT,

    active BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Supported Languages

Version 1:

```text
JAVASCRIPT
```

only.

Future:

```text
GROOVY

ERP DSL
```

---

# Examples

```text
VALIDATE_CUSTOMER

CHECK_CREDIT_LIMIT

GENERATE_REFERENCE

SEND_NOTIFICATION
```

---

# Deliverable

Script Dictionary exists.

---

# Day 2 - Script Source Code Management

---

# Goal

Store script source code.

---

# Create meta_script_versions

```sql
CREATE TABLE meta_script_versions
(
    id UUID PRIMARY KEY,

    script_id UUID,

    version_number INTEGER,

    source_code TEXT,

    published BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Example

```javascript
if(record.CODE == null)
{
   throw "Code required";
}
```

---

# Why Versioning

Future:

```text
Rollback

History

Compare Changes
```

---

# Script Publishing

Only published versions can execute.

---

# Deliverable

Versioned scripting repository.

---

# Day 3 - Script Editor

---

# Goal

Provide script management UI.

---

# Angular

Create:

```text
Scripts
```

menu.

---

# Pages

```text
Script List

Script Editor

Script Versions
```

---

# Features

```text
Create Script

Edit Script

Publish Script

View History
```

---

# MVP Editor

Simple:

```text
Monaco Editor
```

---

# Packages

Install:

```bash
npm install monaco-editor
```

---

# Deliverable

Integrated code editor.

---

# Day 4 - Script Engine

---

# Goal

Execute JavaScript dynamically.

---

# Technology

```text
GraalVM
```

---

# Why GraalVM

Benefits:

```text
Embedded

Fast

Supported by Java

No external processes
```

---

# Create Service

```java
ScriptEngineService
```

---

# API

```java
execute(
    script,
    context
)
```

---

# Example

```javascript
record.CODE
```

returns:

```text
C0001
```

---

# Deliverable

JavaScript execution engine.

---

# Day 5 - Runtime Context Injection

---

# Goal

Provide useful runtime objects inside scripts.

---

# Create ScriptContext

```java
ScriptContext
```

---

# Context Variables

---

## record

Current data.

Example:

```javascript
record.NAME
```

---

## object

Current Object.

Example:

```javascript
object.code
```

---

## user

Current User.

Example:

```javascript
user.username
```

---

## function

Current Function.

---

## operation

Current CRUD operation.

Example:

```javascript
operation
```

returns:

```text
CREATE

UPDATE

DELETE
```

---

## timestamp

Current execution time.

---

# Example

```javascript
if(operation == "CREATE")
{
   console.log("creation");
}
```

---

# Deliverable

Scripts have access to ERP runtime.

---

# Day 6 - Action Script Binding

---

# Goal

Connect Actions and Scripts.

---

# Create table

```sql
CREATE TABLE meta_action_scripts
(
    id UUID PRIMARY KEY,

    action_id UUID,

    script_id UUID,

    execution_order INTEGER,

    active BOOLEAN
);
```

---

# Example

```text
CUSTOMER

BEFORE_CREATE

VALIDATE_CUSTOMER
```

---

# Runtime

When:

```text
BEFORE_CREATE
```

occurs:

```text
Load Scripts

↓

Execute Scripts

↓

Continue Pipeline
```

---

# Example

```javascript
if(record.CODE == null)
{
   throw "Customer code required";
}
```

---

# Deliverable

Scripts can execute during Actions.

---

# Day 7 - Script Monitoring

---

# Goal

Track all script executions.

---

# Create meta_script_execution_history

```sql
CREATE TABLE meta_script_execution_history
(
    id UUID PRIMARY KEY,

    script_code VARCHAR(100),

    object_code VARCHAR(100),

    action_code VARCHAR(100),

    execution_time TIMESTAMP,

    duration_ms BIGINT,

    status VARCHAR(50),

    error_message TEXT
);
```

---

# Example

```text
VALIDATE_CUSTOMER

SUCCESS

4ms
```

---

# Angular

Create:

```text
Script Monitoring
```

page.

---

# Show

```text
Script

Object

Action

Duration

Result

Date
```

---

# Deliverable

Script Execution Monitoring.

---

# Runtime Execution Pipeline

Before Week 7:

```text
BEFORE_CREATE

↓

Action

↓

Continue
```

---

After Week 7:

```text
BEFORE_CREATE

↓

Action

↓

Script

↓

Validation

↓

Continue
```

---

# Example Scenario 1

Customer Validation.

---

Script:

```javascript
if(record.CODE == "")
{
   throw "Customer code mandatory";
}
```

---

User Saves

```json
{
   "NAME":"Customer A"
}
```

---

Result

```json
{
   "error":"Customer code mandatory"
}
```

---

# Example Scenario 2

Auto Generated Reference

---

Script

```javascript
if(record.CODE == null)
{
   record.CODE =
      "CUST-" +
      Date.now();
}
```

---

Input

```json
{
   "NAME":"ABC"
}
```

---

Output

```json
{
   "CODE":"CUST-173456789"
}
```

---

# Example Scenario 3

Audit Message

---

Script

```javascript
console.log(
   "Customer created"
);
```

---

Executed after creation.

---

# Technical Decisions

---

# Why JavaScript First

Not:

```text
Java
```

because:

```text
Compilation Required

Server Restart

Developer Required
```

---

JavaScript provides:

```text
Dynamic

Simple

Sandboxable
```

---

# Why Not Groovy Yet

Can be introduced later.

Goal:

```text
Keep MVP Simple
```

---

# Security Restrictions

Block:

```text
File System

Network Access

Thread Creation

JVM Access
```

inside script runtime.

---

# Future Features

---

## Script Libraries

Reusable functions.

---

## Script Imports

```javascript
import customerLib;
```

---

## DSL Language

Future:

```text
IF CREDIT_LIMIT < 0
    ERROR "Invalid Credit Limit"
ENDIF
```

compiled to JavaScript.

---

## Auto Completion

Metadata-based editor assistance.

---

# New Backend APIs

---

## Scripts

```http
GET /api/meta/scripts

POST /api/meta/scripts

PUT /api/meta/scripts/{id}

DELETE /api/meta/scripts/{id}
```

---

## Versions

```http
GET /api/meta/scripts/{id}/versions

POST /api/meta/scripts/{id}/publish
```

---

## Monitoring

```http
GET /api/runtime/script-history
```

---

# Angular Modules

---

## Development

```text
Scripts
```

---

## Administration

```text
Script Monitoring
```

---

# Testing Scenario

Create:

```text
Script

VALIDATE_CUSTOMER
```

---

Bind:

```text
CUSTOMER

BEFORE_CREATE
```

---

Script:

```javascript
if(record.CODE == "")
{
    throw "Code required";
}
```

---

Attempt Create

```json
{
    "NAME":"ABC"
}
```

---

Expected

```text
Rejected
```

---

Create

```json
{
    "CODE":"C001",
    "NAME":"ABC"
}
```

---

Expected

```text
Accepted
```

---

History

```text
SUCCESS
```

logged.

---

# End Of Week 7 Success Criteria

The project is successful if:

✅ Script Dictionary exists

✅ Script Versioning exists

✅ Monaco Editor integrated

✅ GraalVM execution works

✅ Runtime Context available

✅ Scripts execute inside Actions

✅ Scripts can modify records

✅ Scripts can reject operations

✅ Monitoring exists

✅ Script History exists

✅ No Java compilation required

---

# Architecture Status After Week 7

Completed:

```text
Metadata Dictionary

Database Generator

Dynamic Runtime

Dynamic CRUD

Dynamic Forms

Dynamic Grids

Objects

Functions

Menus

Action Engine

Script Engine
```

Remaining:

```text
Entry Points

Security

Workflow

Reporting

Scheduler

Dashboards
```

---

# Expected Demo

Create:

```text
Customer Object
```

Bind:

```text
BEFORE_CREATE

↓

VALIDATE_CUSTOMER
```

Script:

```javascript
if(record.CODE=="")
{
   throw "Code required";
}
```

User presses:

```text
Save
```

Action Engine executes.

Script executes.

Validation occurs.

Operation accepted or rejected.

No Java code changed.

No application restarted.

At the end of Week 7, the ERP becomes truly customizable and gains the first version of dynamic business logic.