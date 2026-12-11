# ERP Platform
## Week 5 - Functions, Menus, Navigation & Application Runtime

Version: 1.0

---

# Week Objective

At the end of Week 4, the platform can:

```text
Create Tables
Create Fields
Create Relations
Create Objects
Create Windows
Create Screens
Create Menus

Publish

↓

Generate Database

↓

Generate CRUD APIs

↓

Generate Forms

↓

Generate Grids
```

The platform now behaves like a metadata-driven CRUD framework.

However, it still does not behave like a real ERP.

Something important is missing:

```text
Navigation
Functions
Application Modules
Object Launching
Context Management
```

The purpose of Week 5 is to build the first true ERP navigation engine.

This is the week where the platform starts feeling like an ERP instead of a CRUD generator.

---

# Main Deliverable

The following user experience must work:

```text
Sales
   Customers
   Orders

Purchasing
   Suppliers

Inventory
   Products

↓

Launch Screen

↓

Load Object

↓

Load Window

↓

Load Screens

↓

Display Data
```

Everything must be metadata-driven.

---

# Why Week 5 Is Important

Most CRUD generators stop at forms.

ERP systems go much further.

An ERP introduces the concept of:

```text
Module
    ↓
Function
    ↓
Object
    ↓
Window
    ↓
Screen
```

This week introduces the "Function" concept.

---

# New Architecture

Current Runtime:

```text
Object
    ↓
Grid
    ↓
Form
```

Week 5 Runtime:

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
```

---

# New Components

---

## MetaModule

Equivalent:

```text
Sales
Purchasing
Inventory
Finance
```

---

## MetaFunction

Equivalent:

```text
Customer Management

Supplier Management

Order Management
```

---

## Runtime Context

Global execution context.

---

## Navigation Engine

Responsible for menu generation.

---

## Function Launcher

Responsible for opening runtime applications.

---

# Day 1 - Module Engine

---

# Goal

Create ERP modules.

Modules provide logical grouping.

---

# Metadata

## meta_modules

```sql
CREATE TABLE meta_modules
(
    id UUID PRIMARY KEY,

    code VARCHAR(20),

    label VARCHAR(255),

    icon VARCHAR(100),

    display_order INTEGER,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Examples

```text
SALES

PURCHASING

INVENTORY

FINANCE

CRM

ADMINISTRATION
```

---

# Angular

Create:

```text
Modules
```

dictionary.

---

# Deliverable

User can create ERP modules.

---

# Day 2 - Function Engine

---

# Goal

Create Functions.

A Function represents an application entry point.

---

# Function Definition

A Function links:

```text
Object
Window
```

---

# Metadata

## meta_functions

```sql
CREATE TABLE meta_functions
(
    id UUID PRIMARY KEY,

    code VARCHAR(50),

    label VARCHAR(255),

    object_id UUID,

    window_id UUID,

    module_id UUID,

    active BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Example

```text
CUSTOMERS
```

Function:

```text
Object:
CUSTOMER

Window:
CUSTOMER_WINDOW
```

---

# Examples

```text
CUSTOMERS

SUPPLIERS

PRODUCTS

ORDERS
```

---

# Angular

Dictionary:

```text
Functions
```

---

# Deliverable

User can create application entry points.

---

# Day 3 - Navigation Engine

---

# Goal

Generate ERP navigation automatically.

---

# Menu Relationship

```text
Module

↓

Menu

↓

Function
```

---

# Example

```text
Sales

 ├ Customers

 ├ Orders

 └ Quotes
```

---

# Metadata

Extend:

```sql
meta_menus
```

Add:

```sql
function_id UUID
module_id UUID
```

---

# Angular Layout

Left navigation:

```text
Sales

Purchasing

Inventory
```

Expand:

```text
Customers

Orders

Products
```

---

# Deliverable

Full dynamic navigation.

---

# Day 4 - Function Launcher

---

# Goal

Create ERP runtime launcher.

---

# Runtime Process

User clicks:

```text
Customers
```

---

# Navigation Flow

```text
Menu

↓

Function

↓

Load Function

↓

Load Object

↓

Load Window

↓

Load Screens

↓

Open Runtime
```

---

# Backend Endpoint

```http
GET /api/runtime/function/CUSTOMERS
```

---

# Response

```json
{
   "function":"CUSTOMERS",

   "object":"CUSTOMER",

   "window":"CUSTOMER_WINDOW",

   "screens":[
       "GENERAL"
   ]
}
```

---

# Deliverable

Functions can launch applications.

---

# Day 5 - Runtime Context Engine

---

# Goal

Create runtime context.

Every screen execution needs context.

---

# Example Context

```json
{
   "user":"ADMIN",

   "company":"GROUP",

   "site":"MAIN",

   "function":"CUSTOMERS",

   "object":"CUSTOMER"
}
```

---

# Create Context Object

```java
RuntimeContext
```

---

# Contains

```java
CurrentUser

CurrentFunction

CurrentObject

CurrentCompany

CurrentSite
```

---

# Purpose

Future:

```text
Permissions

Scripts

Workflows

Actions
```

will use this context.

---

# Deliverable

Execution Context Infrastructure.

---

# Day 6 - Favorites & Recent Functions

---

# Goal

Improve ERP navigation.

---

# Metadata

## recent_functions

```sql
CREATE TABLE recent_functions
(
    id UUID PRIMARY KEY,

    user_code VARCHAR(50),

    function_code VARCHAR(50),

    last_access TIMESTAMP
);
```

---

# Metadata

## favorite_functions

```sql
CREATE TABLE favorite_functions
(
    id UUID PRIMARY KEY,

    user_code VARCHAR(50),

    function_code VARCHAR(50)
);
```

---

# Features

```text
Recent Functions

Favorite Functions
```

---

# Example

```text
★ Customers

★ Orders
```

---

# Deliverable

Modern ERP navigation experience.

---

# Day 7 - Global Search Engine

---

# Goal

Implement application search.

---

# Search Box

```text
Search...

CUSTOMERS

SUPPLIERS

PRODUCTS

ORDERS
```

---

# Search Metadata

```text
Functions

Menus

Objects
```

---

# Endpoint

```http
GET /api/search?query=customer
```

---

# Results

```json
[
   {
      "type":"FUNCTION",
      "code":"CUSTOMERS"
   }
]
```

---

# Deliverable

Fast ERP navigation.

---

# Angular Enhancements

---

# New Modules

```text
Administration

Modules

Functions

Navigation
```

---

# New Components

```text
ModuleList

ModuleEditor

FunctionList

FunctionEditor

NavigationTree

GlobalSearch
```

---

# New Backend APIs

---

## Modules

```http
GET /api/meta/modules

POST /api/meta/modules

PUT /api/meta/modules/{id}

DELETE /api/meta/modules/{id}
```

---

## Functions

```http
GET /api/meta/functions

POST /api/meta/functions

PUT /api/meta/functions/{id}

DELETE /api/meta/functions/{id}
```

---

## Function Runtime

```http
GET /api/runtime/function/{code}
```

---

## Search

```http
GET /api/search
```

---

# Runtime Flow After Week 5

Before:

```text
Open Object
```

After:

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

Grid

↓

Form
```

---

# Testing Scenario

Create:

```text
Module:
SALES
```

---

Create:

```text
Function:
CUSTOMERS
```

---

Link:

```text
CUSTOMER Object
```

---

Create:

```text
Menu:
Customers
```

---

Open ERP.

---

Navigate:

```text
Sales

↓

Customers
```

---

System loads:

```text
Function

↓

Object

↓

Window

↓

Screen
```

---

Display:

```text
Customer List
```

---

# End Of Week 5 Success Criteria

The project is successful if:

✅ Modules exist

✅ Functions exist

✅ Menus can launch Functions

✅ Navigation is generated dynamically

✅ Runtime Context exists

✅ Function Launcher exists

✅ Global Search exists

✅ Favorite Functions exist

✅ Recent Functions exist

✅ No hardcoded navigation remains

---

# Architecture Status After Week 5

Completed:

```text
Tables

Fields

Relations

Indexes

Objects

Windows

Screens

Menus

Modules

Functions

Database Generator

Dynamic APIs

Dynamic Forms

Dynamic Grids
```

Remaining:

```text
Actions

Scripts

Entry Points

Security

Workflow

Reporting
```

---

# Expected Demo

Demonstrate:

```text
Sales

    Customers

Purchasing

    Suppliers

Inventory

    Products
```

User clicks:

```text
Customers
```

Runtime loads:

```text
Function

↓

Object

↓

Window

↓

Screen
```

Customer application opens.

Everything was generated from metadata.

No custom Angular component.

No custom Controller.

No custom Java Service.

At the end of Week 5, the platform evolves from a Metadata CRUD Framework into the first version of a true ERP Runtime Platform.