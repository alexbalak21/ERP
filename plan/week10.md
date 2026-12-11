# ERP Platform
## Week 10 - Authorization, Roles & Permission Engine

Version: 1.0

---

# Week Objective

At the end of Week 9, the platform supports:

```text
Authentication

Identity Management

User Sessions

JWT Security

Keycloak Integration
```

Users can:

```text
Login

Logout

Access ERP
```

However, every authenticated user still has access to everything.

This is not sufficient for a real ERP.

---

# Main Problem

Current Situation:

```text
ADMIN

↓

Can access everything
```

```text
ACCOUNTANT

↓

Can access everything
```

```text
WAREHOUSE USER

↓

Can access everything
```

---

# Goal

Introduce Authorization.

The system must determine:

```text
WHO

can do

WHAT

on

WHICH OBJECT

inside

WHICH FUNCTION
```

---

# Strategic Objective

Build the first complete Authorization Framework.

This week introduces:

```text
Roles

Permissions

Permission Evaluation

Security Context
```

This becomes the foundation for:

```text
Object Security

Menu Security

Workflow Security

Field Security

Audit Security
```

later.

---

# Philosophy

Authentication answers:

```text
Who are you?
```

Authorization answers:

```text
What are you allowed to do?
```

---

# Future Runtime

```text
User

↓

Authentication

↓

Authorization

↓

Function

↓

Object

↓

Action

↓

Entry Point

↓

Database
```

---

# New Components

---

## Roles

Business roles.

---

## Permissions

Fine-grained rights.

---

## User Roles

Role assignment.

---

## Authorization Engine

Permission evaluation.

---

## Security Context

Current permissions.

---

## Access History

Tracking.

---

# Day 1 - Role Dictionary

---

# Goal

Create Role infrastructure.

---

# Create roles

```sql
CREATE TABLE roles
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    description TEXT,

    active BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Examples

```text
ADMIN

SALES

PURCHASING

INVENTORY

FINANCE

MANAGER
```

---

# Angular

Create:

```text
Administration

↓

Roles
```

---

# Deliverable

Role Dictionary exists.

---

# Day 2 - Permission Dictionary

---

# Goal

Define permissions.

---

# Create permissions

```sql
CREATE TABLE permissions
(
    id UUID PRIMARY KEY,

    code VARCHAR(255),

    label VARCHAR(255),

    category VARCHAR(100),

    description TEXT,

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Permission Structure

Convention:

```text
OBJECT.OPERATION
```

---

# Examples

```text
CUSTOMER.READ

CUSTOMER.CREATE

CUSTOMER.UPDATE

CUSTOMER.DELETE
```

---

# Examples

```text
SUPPLIER.READ

SUPPLIER.CREATE
```

---

# Examples

```text
ORDER.READ

ORDER.CREATE

ORDER.VALIDATE
```

---

# Deliverable

Permission Dictionary exists.

---

# Day 3 - Role Permissions

---

# Goal

Assign permissions to roles.

---

# Create role_permissions

```sql
CREATE TABLE role_permissions
(
    id UUID PRIMARY KEY,

    role_id UUID,

    permission_id UUID
);
```

---

# Example

Role:

```text
SALES
```

Permissions:

```text
CUSTOMER.READ

CUSTOMER.CREATE

CUSTOMER.UPDATE

ORDER.READ

ORDER.CREATE
```

---

# Angular

Create:

```text
Role Permissions
```

screen.

---

# Deliverable

Roles grant permissions.

---

# Day 4 - User Roles

---

# Goal

Assign roles to users.

---

# Create user_roles

```sql
CREATE TABLE user_roles
(
    id UUID PRIMARY KEY,

    user_id UUID,

    role_id UUID
);
```

---

# Example

User:

```text
JSMITH
```

Role:

```text
SALES
```

---

# Result

User inherits all permissions.

---

# Future

User can have:

```text
Multiple Roles
```

---

# Example

```text
SALES

+

MANAGER
```

---

# Deliverable

User Role Assignment works.

---

# Day 5 - Authorization Engine

---

# Goal

Evaluate permissions.

---

# Create

```java
AuthorizationService
```

---

# API

```java
hasPermission(
   user,
   permission
)
```

---

# Example

```java
hasPermission(
    ADMIN,
    CUSTOMER.CREATE
)
```

returns:

```text
TRUE
```

---

# Example

```java
hasPermission(
    USER,
    CUSTOMER.DELETE
)
```

returns:

```text
FALSE
```

---

# Deliverable

Authorization Engine exists.

---

# Day 6 - Runtime Integration

---

# Goal

Protect runtime functionality.

---

# CRUD Protection

Before Create:

```text
Need

CUSTOMER.CREATE
```

---

# Before Update

Need:

```text
CUSTOMER.UPDATE
```

---

# Before Delete

Need:

```text
CUSTOMER.DELETE
```

---

# Before Read

Need:

```text
CUSTOMER.READ
```

---

# Runtime Flow

```text
Request

↓

Authentication

↓

Authorization

↓

Action Engine

↓

CRUD Engine
```

---

# Example

User:

```text
SALES
```

tries:

```text
DELETE CUSTOMER
```

without permission.

---

# Result

```http
403 Forbidden
```

---

# Deliverable

Permissions enforced.

---

# Day 7 - Permission Administration

---

# Goal

Build administration console.

---

# New Pages

```text
Roles

Permissions

Role Permissions

User Roles
```

---

# Roles

Display:

```text
Code

Label

Status
```

---

# Permissions

Display:

```text
Code

Category

Description
```

---

# User Roles

Display:

```text
User

Role
```

---

# Deliverable

Full Authorization Administration.

---

# Automatic Permission Generation

---

# Goal

Generate permissions from Objects.

---

# Example

Object:

```text
CUSTOMER
```

Automatically generates:

```text
CUSTOMER.READ

CUSTOMER.CREATE

CUSTOMER.UPDATE

CUSTOMER.DELETE
```

---

# Object Publish

When:

```text
CUSTOMER
```

is published.

---

Create:

```text
Permissions
```

automatically.

---

# Benefit

No manual security setup.

---

# Security Context

---

# Goal

Load user rights into context.

---

# Create

```java
SecurityContext
```

---

# Data

```java
User

Roles

Permissions

Session
```

---

# Example

```javascript
user.roles

user.permissions
```

available inside scripts.

---

# Script Engine Integration

Scripts can now access:

```javascript
user.permissions
```

---

# Example

```javascript
if(
 user.permissions.includes(
   "ORDER.VALIDATE"
 )
)
{
   ...
}
```

---

# Future Extensions

Later:

```text
Menu Security

Function Security

Field Security

Workflow Security
```

will reuse this framework.

---

# New Backend APIs

---

## Roles

```http
GET /api/admin/roles

POST /api/admin/roles

PUT /api/admin/roles/{id}

DELETE /api/admin/roles/{id}
```

---

## Permissions

```http
GET /api/admin/permissions

POST /api/admin/permissions
```

---

## User Roles

```http
GET /api/admin/user-roles

POST /api/admin/user-roles
```

---

## Role Permissions

```http
GET /api/admin/role-permissions

POST /api/admin/role-permissions
```

---

# Angular Modules

---

## Administration

```text
Roles

Permissions

User Roles

Role Permissions
```

---

# Testing Scenario

Create Role:

```text
SALES
```

---

Assign:

```text
CUSTOMER.READ

CUSTOMER.CREATE
```

---

Do NOT Assign:

```text
CUSTOMER.DELETE
```

---

Create User:

```text
SALES_USER
```

---

Assign Role:

```text
SALES
```

---

Result

---

Can:

```text
Open Customer

Create Customer

Update Customer
```

---

Cannot:

```text
Delete Customer
```

---

Expected

```http
403 Forbidden
```

---

# End Of Week 10 Success Criteria

The project is successful if:

✅ Roles exist

✅ Permissions exist

✅ User Role Assignment exists

✅ Role Permission Assignment exists

✅ Authorization Engine exists

✅ Runtime CRUD protected

✅ Security Context exists

✅ Automatic Permissions generated

✅ Administration UI exists

✅ Unauthorized operations blocked

---

# Architecture Status After Week 10

Completed:

```text
Authentication

Users

Sessions

Roles

Permissions

Authorization Engine

Security Context

Objects

Functions

Menus

Windows

Screens

Dynamic Runtime

Action Engine

Script Engine

Entry Points
```

Remaining:

```text
Menu Security

Function Security

Audit

Workflow

Reporting

Scheduler

Dashboards
```

---

# Expected Demo

Login:

```text
SALES_USER
```

---

Role:

```text
SALES
```

---

Permissions:

```text
CUSTOMER.READ

CUSTOMER.CREATE
```

---

Open Customer Screen.

Success.

---

Create Customer.

Success.

---

Delete Customer.

Result:

```text
403 Forbidden
```

---

Administration shows:

```text
Roles

Permissions

User Assignments
```

working.

---

# Major Milestone

At the end of Week 10, the platform evolves from:

```text
Authenticated Platform
```

to

```text
Authenticated
+
Authorized ERP Platform
```

where every action is controlled by roles and permissions, forming the foundation for enterprise-grade security.