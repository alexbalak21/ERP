# ERP Platform
## Week 11 - Function Security, Menu Security & Data Visibility Framework

Version: 1.0

---

# Week Objective

At the end of Week 10, the platform supports:

```text
Authentication

Users

Sessions

Roles

Permissions

Authorization Engine
```

Users can now:

```text
Create

Read

Update

Delete
```

objects based on permissions.

Example:

```text
CUSTOMER.CREATE

CUSTOMER.UPDATE

CUSTOMER.DELETE
```

However, a major ERP capability is still missing.

The system still exposes:

```text
All Menus

All Functions

All Modules

All Objects
```

to every authenticated user.

This is not how enterprise ERP systems work.

---

# Main Problem

Current Situation:

```text
Sales User

↓

Can See

Finance Menu
Manufacturing Menu
Administration Menu
```

Even if access is denied later.

This creates:

```text
Poor User Experience

Confusion

Security Risks
```

---

# Strategic Goal

Move security from:

```text
Operation Level
```

to:

```text
Navigation Level
```

The ERP should only display:

```text
What the user is allowed to access.
```

---

# Week Deliverable

The platform must dynamically build navigation based on:

```text
User

↓

Roles

↓

Permissions

↓

Allowed Menus

↓

Allowed Functions

↓

Allowed Objects
```

---

# Future Runtime

Before:

```text
Login

↓

See Everything
```

After:

```text
Login

↓

See Only Authorized Applications
```

---

# New Components

---

## Function Permissions

Control access to Functions.

---

## Menu Permissions

Control visibility of Menus.

---

## Object Visibility

Control object access.

---

## Dynamic Navigation Filter

Build user-specific navigation.

---

## Security Profiles

Permission bundles.

---

## User Landing Pages

Role-based starting experience.

---

# Security Architecture

Before:

```text
User

↓

Menu

↓

Function

↓

Security Check
```

After:

```text
User

↓

Security Evaluation

↓

Visible Menu

↓

Visible Function

↓

Object Access
```

---

# Day 1 - Function Security

---

# Goal

Protect Functions.

---

# Why

Example:

```text
CUSTOMERS

SUPPLIERS

ORDERS

INVOICES
```

A user should require permission before launching a Function.

---

# Create function_permissions

```sql
CREATE TABLE function_permissions
(
    id UUID PRIMARY KEY,

    function_id UUID,

    permission_id UUID
);
```

---

# Example

Function:

```text
CUSTOMERS
```

Requires:

```text
CUSTOMER.READ
```

---

# Runtime

Open Function:

```text
CUSTOMERS

↓

Check Permission

↓

Allowed / Denied
```

---

# Deliverable

Function access control.

---

# Day 2 - Menu Security

---

# Goal

Hide unauthorized menus.

---

# Create menu_permissions

```sql
CREATE TABLE menu_permissions
(
    id UUID PRIMARY KEY,

    menu_id UUID,

    permission_id UUID
);
```

---

# Example

Menu:

```text
Finance
```

Permission:

```text
FINANCE.ACCESS
```

---

# Result

Without permission:

```text
Finance Menu Hidden
```

---

# Deliverable

Dynamic Menu Visibility.

---

# Day 3 - Navigation Filtering Engine

---

# Goal

Generate navigation specifically for the current user.

---

# Create

```java
NavigationSecurityService
```

---

# Responsibilities

Determine:

```text
Visible Menus

Visible Functions

Visible Modules
```

---

# Example

User:

```text
SALES_USER
```

Role:

```text
SALES
```

---

# Result

Navigation:

```text
Sales

  Customers

  Orders
```

---

# Hidden

```text
Finance

Manufacturing

Administration
```

---

# Deliverable

User-Specific Menu Generation.

---

# Day 4 - Security Profiles

---

# Goal

Simplify administration.

---

# Why

Instead of assigning hundreds of permissions.

Create profiles.

---

# Create security_profiles

```sql
CREATE TABLE security_profiles
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    description TEXT
);
```

---

# Example Profiles

```text
SALES_USER

PURCHASE_USER

ACCOUNTANT

INVENTORY_MANAGER

ADMIN
```

---

# Profile Assignments

Profile:

```text
SALES_USER
```

contains:

```text
CUSTOMER.READ

CUSTOMER.CREATE

ORDER.READ

ORDER.CREATE
```

---

# Deliverable

Profile-Based Security.

---

# Day 5 - Data Visibility Layer

---

# Goal

Prepare future row-level security.

---

# Example

Sales User:

```text
Only Own Customers
```

---

Manager:

```text
All Customers
```

---

# Create visibility_rules

```sql
CREATE TABLE visibility_rules
(
    id UUID PRIMARY KEY,

    object_code VARCHAR(100),

    role_code VARCHAR(100),

    filter_expression TEXT
);
```

---

# Example

```text
CUSTOMER

salesperson=currentUser
```

---

# Future

Used by:

```text
Dynamic Query Engine
```

---

# Not Fully Enforced Yet

Infrastructure only.

---

# Deliverable

Visibility Framework Foundation.

---

# Day 6 - User Home Pages

---

# Goal

Improve ERP user experience.

---

# Create user_home_pages

```sql
CREATE TABLE user_home_pages
(
    id UUID PRIMARY KEY,

    role_code VARCHAR(100),

    default_function VARCHAR(100)
);
```

---

# Example

Role:

```text
SALES
```

Default:

```text
CUSTOMERS
```

---

# Login

```text
Sales User

↓

Customers
```

opens automatically.

---

# Deliverable

Role-Oriented Navigation.

---

# Day 7 - Security Administration Console

---

# Goal

Manage Function Security.

---

# Angular Pages

```text
Function Security

Menu Security

Security Profiles

Visibility Rules
```

---

# Function Security Screen

Display:

```text
Function

Required Permission
```

---

# Menu Security Screen

Display:

```text
Menu

Permission
```

---

# Profile Screen

Display:

```text
Profile

Permissions
```

---

# Visibility Rules Screen

Display:

```text
Object

Role

Rule
```

---

# Deliverable

Security Management Console.

---

# Backend APIs

---

## Function Security

```http
GET /api/security/functions

POST /api/security/functions
```

---

## Menu Security

```http
GET /api/security/menus

POST /api/security/menus
```

---

## Profiles

```http
GET /api/security/profiles

POST /api/security/profiles
```

---

## Visibility Rules

```http
GET /api/security/visibility

POST /api/security/visibility
```

---

# Runtime Integration

---

# Login

Current:

```text
Login

↓

Menu
```

---

New:

```text
Login

↓

Load Permissions

↓

Generate Navigation

↓

Display User Menu
```

---

# Function Launch

Current:

```text
Click Function
```

---

New:

```text
Click Function

↓

Permission Check

↓

Launch
```

---

# Future Integration

Week 12:

```text
Audit System
```

will record:

```text
Unauthorized Access Attempts

Permission Violations

Security Events
```

---

# Testing Scenario

Create:

```text
Role

SALES
```

---

Profile:

```text
SALES_PROFILE
```

---

Permissions:

```text
CUSTOMER.READ

CUSTOMER.CREATE

ORDER.READ
```

---

User:

```text
JOHN
```

Role:

```text
SALES
```

---

Login.

---

Expected Navigation

```text
Sales

  Customers

  Orders
```

---

Not Visible

```text
Finance

Manufacturing

Administration
```

---

Attempt Access

```text
Finance
```

Result:

```text
403 Forbidden
```

---

# End Of Week 11 Success Criteria

The project is successful if:

✅ Function Security Exists

✅ Menu Security Exists

✅ Navigation Filtering Exists

✅ Security Profiles Exist

✅ Visibility Framework Exists

✅ User Home Pages Exist

✅ Unauthorized Menus Hidden

✅ Unauthorized Functions Hidden

✅ Runtime Security Enforced

✅ Administration Screens Exist

---

# Architecture Status After Week 11

Completed:

```text
Authentication

Authorization

Roles

Permissions

Profiles

Menu Security

Function Security

Navigation Filtering

Objects

Functions

Windows

Screens

Menus

Action Engine

Script Engine

Entry Points
```

Remaining:

```text
Audit

Workflow

Notifications

Reporting

Scheduler

Dashboards
```

---

# Expected Demo

Login:

```text
Sales User
```

---

Navigation generated dynamically.

---

Visible:

```text
Sales
   Customers
   Orders
```

---

Hidden:

```text
Finance
   Ledger
   Accounting Entries

Administration
   Security
   Users
```

---

Attempt direct access:

```text
/finance/ledger
```

Result:

```text
403 Forbidden
```

---

User only sees applications they are allowed to use.

At the end of Week 11, the platform evolves from a generic authorization system into a true ERP security model where navigation, functions, and future data visibility are controlled by roles and permissions.