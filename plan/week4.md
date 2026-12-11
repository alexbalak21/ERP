# ERP Platform
## Week 4 - Dynamic UI Engine (Forms, Grids, Windows, Screens & Navigation)

Version: 1.0

---

# Week Objective

During Week 3, the platform became a runtime engine capable of:

```text
Dictionary
        ↓
Publish
        ↓
Database Table
        ↓
Dynamic CRUD API
```

The backend can now manage any business object dynamically.

However, users still need to use API calls.

The purpose of Week 4 is to create the first true ERP user experience.

At the end of Week 4, a user should be able to:

```text
Create Table

Create Fields

Create Object

Publish

↓

Open Screen

↓

Create Records

↓

Edit Records

↓

Delete Records
```

without Postman and without writing frontend code.

---

# Main Deliverable

The ERP should automatically generate:

```text
Forms

Grids

Navigation

Object Browser

Object Screens
```

from metadata.

---

# Strategic Goal

This is the week where the platform starts feeling like a real ERP.

Up until now:

```text
ERP Engine
```

exists.

At the end of Week 4:

```text
ERP Application Platform
```

exists.

---

# User Experience Target

The final demo should be:

```text
Dictionary

CUSTOMER

Fields:
- CODE
- NAME
- EMAIL

Object:
CUSTOMER

Publish

↓

Sales

    Customers

↓

Customer Screen

↓

Create Record
```

without writing Angular code.

---

# New Components

---

## MetaWindow

Equivalent:

```text
Window
```

---

## MetaScreen

Equivalent:

```text
Screen
```

---

## MetaScreenField

Links fields to screens.

---

## MetaSection

Screen sections.

---

## MetaMenu

Navigation system.

---

## Dynamic Form Renderer

Angular component.

---

## Dynamic Grid Renderer

Angular component.

---

# Relationship To Existing Architecture

Current:

```text
MetaTable
MetaField
MetaObject
```

Week 4 adds:

```text
MetaWindow

MetaScreen

MetaScreenField

MetaMenu
```

---

# Day 1 - Window Engine

---

# Goal

Implement Windows.

A Window represents a UI container.

Equivalent:

```text
Customer Window

Supplier Window

Product Window
```

---

# Create Metadata

## meta_windows

```sql
CREATE TABLE meta_windows
(
    id UUID PRIMARY KEY,

    code VARCHAR(50),

    label VARCHAR(255),

    object_id UUID,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Example

```text
CUSTOMER_WINDOW
```

---

# Angular

Create:

```text
Window Management
```

Page:

```text
Dictionary
    Windows
```

---

# Deliverable

User can create windows.

---

# Day 2 - Screen Engine

---

# Goal

Create Screens.

Screens contain fields.

Windows contain Screens.

---

# Metadata

## meta_screens

```sql
CREATE TABLE meta_screens
(
    id UUID PRIMARY KEY,

    code VARCHAR(50),

    label VARCHAR(255),

    window_id UUID,

    display_order INTEGER
);
```

---

# Example

```text
CUSTOMER_GENERAL

CUSTOMER_ADDRESS

CUSTOMER_FINANCE
```

---

# UI

Dictionary:

```text
Screens
```

---

# Deliverable

User can create screens.

---

# Day 3 - Screen Fields

---

# Goal

Associate fields with screens.

---

# Metadata

## meta_screen_fields

```sql
CREATE TABLE meta_screen_fields
(
    id UUID PRIMARY KEY,

    screen_id UUID,

    field_id UUID,

    display_order INTEGER,

    row_number INTEGER,

    column_number INTEGER,

    visible BOOLEAN,

    read_only BOOLEAN,

    required BOOLEAN
);
```

---

# Example

```text
CUSTOMER_GENERAL

CODE

NAME

EMAIL
```

---

# Future

This table will eventually allow:

```text
Drag & Drop Designer

Field Positionning

Visibility Rules
```

---

# Deliverable

Fields can be assigned to screens.

---

# Day 4 - Dynamic Grid Engine

---

# Goal

Build generic object browsing.

Equivalent:

```text
Left List

Object Browser

Search Screen
```

found in ERP applications.

---

# Create Angular Component

```text
DynamicGridComponent
```

Uses:

```text
AG Grid
```

---

# Source

Backend:

```http
GET /api/runtime/object/CUSTOMER
```

returns:

```json
{
   "fields":[
      {
         "code":"CODE"
      },
      {
         "code":"NAME"
      }
   ]
}
```

---

# Grid Generation

Generate automatically:

```text
Code

Name

Email
```

columns.

---

# Features

Support:

```text
Sorting

Filtering

Pagination

Column Resize
```

---

# Deliverable

Any object can be listed.

---

# Day 5 - Dynamic Form Engine

---

# Goal

Build automatic form generation.

This is the most important deliverable of the week.

---

# Create Angular Component

```text
DynamicFormComponent
```

---

# Input

```json
[
   {
      "field":"CODE",
      "type":"STRING"
   },
   {
      "field":"EMAIL",
      "type":"STRING"
   },
   {
      "field":"ACTIVE",
      "type":"BOOLEAN"
   }
]
```

---

# Result

Automatically generate:

```text
Code

[__________]

Email

[__________]

Active

[✓]
```

---

# Type Mapping

---

## STRING

```text
Text Input
```

---

## TEXT

```text
Textarea
```

---

## INTEGER

```text
Number Input
```

---

## DECIMAL

```text
Decimal Input
```

---

## DATE

```text
Date Picker
```

---

## BOOLEAN

```text
Checkbox
```

---

# Deliverable

Any object can be edited.

---

# Day 6 - Object Runtime Screen

---

# Goal

Create a complete object runtime.

Route:

```text
/object/CUSTOMER
```

---

# Layout

```text
+------------------------------------+

Customers

+------------------------------------+

Grid

+------------------------------------+

Create

Edit

Delete

Refresh

+------------------------------------+
```

---

# Record Selection

Clicking a row:

```text
Load Record
```

into:

```text
Dynamic Form
```

---

# Save Button

Calls:

```http
POST

PUT
```

runtime API.

---

# Delete Button

Calls:

```http
DELETE
```

runtime API.

---

# Deliverable

Generic Object Maintenance Screen.

---

# Day 7 - Menu Engine

---

# Goal

Build dynamic navigation.

---

# Metadata

## meta_menus

```sql
CREATE TABLE meta_menus
(
    id UUID PRIMARY KEY,

    parent_id UUID,

    code VARCHAR(50),

    label VARCHAR(255),

    display_order INTEGER,

    object_id UUID
);
```

---

# Example

```text
Sales

    Customers

    Orders

Purchasing

    Suppliers
```

---

# Angular Navigation

Generate menu automatically.

---

# Example

```text
Sales

    Customers
```

opens:

```text
/objects/CUSTOMER
```

---

# Deliverable

Runtime navigation.

---

# New Backend APIs

---

## Windows

```http
GET /api/meta/windows

POST /api/meta/windows
```

---

## Screens

```http
GET /api/meta/screens

POST /api/meta/screens
```

---

## Screen Fields

```http
GET /api/meta/screen-fields

POST /api/meta/screen-fields
```

---

## Menus

```http
GET /api/meta/menus

POST /api/meta/menus
```

---

# New Angular Modules

---

## Dictionary

```text
Windows

Screens

Menus
```

---

## Runtime

```text
Objects

Object Browser

Object Editor
```

---

# Technical Decisions

---

# AG Grid

Use:

```text
AG Grid Community
```

initially.

Upgrade later if needed.

---

# Angular Reactive Forms

Use:

```text
Reactive Forms
```

Do NOT build custom form framework yet.

---

# Metadata Cache

Cache metadata in memory.

Example:

```text
Customer Definition

Fields

Relations
```

Avoid querying metadata tables repeatedly.

---

# End Of Week 4 Demo

Demonstrate:

---

## Create Metadata

```text
CUSTOMER

CODE
NAME
EMAIL
```

---

## Create Object

```text
CUSTOMER
```

---

## Create Window

```text
CUSTOMER_WINDOW
```

---

## Create Screen

```text
CUSTOMER_GENERAL
```

---

## Link Fields

```text
CODE

NAME

EMAIL
```

---

## Create Menu

```text
Sales

    Customers
```

---

## Publish

---

## Runtime

Open:

```text
Sales

    Customers
```

---

Automatically generated:

```text
Grid

Create

Edit

Delete

Search
```

---

Create:

```text
Customer A
```

Save.

Record appears immediately.

---

Edit:

```text
Customer A
```

Update.

Works.

---

Delete.

Works.

---

# End Of Week 4 Success Criteria

The project is successful if:

✅ Window Dictionary exists

✅ Screen Dictionary exists

✅ Menu Dictionary exists

✅ Screen Fields exist

✅ Dynamic Grid works

✅ Dynamic Form works

✅ Runtime Object Screen works

✅ Dynamic Navigation works

✅ CRUD works from UI

✅ No Angular component created per object

✅ One UI engine supports unlimited objects

---

# MVP Milestone Reached

At the end of Week 4 the platform can:

```text
Create Table

Create Fields

Create Object

Create Window

Create Screen

Create Menu

Publish

Use Application
```

without writing:

```java
CustomerService

CustomerController

CustomerRepository

CustomerEntity
```

or

```typescript
CustomerComponent
```

for each new business object.

This is the first complete version of the metadata-driven ERP platform and the first version that can realistically be demonstrated to stakeholders.