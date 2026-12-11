# ERP Platform
## Week 19 - Local Menus, Lookups, Reference Data & Smart Selection Framework

Version: 1.0

---

# Week Objective

At the end of Week 18, the platform supports:

```text
Visual Screen Designer

Window Designer

Tabs

Sections

Forms

Grids

Menus

Functions

Objects

Runtime Engine
```

Applications are now visually designable.

Users can create sophisticated ERP workspaces.

However, a critical ERP capability is still missing.

---

# Main Problem

Current Fields

```text
Code

Name

Email

Address
```

work correctly.

But business applications require:

```text
Status

Country

Currency

Language

Tax Regime

Order Type

Payment Method
```

These values should not be entered manually.

Users must select them from controlled lists.

---

# Strategic Goal

Build the Reference Data Framework.

This week introduces:

```text
Local Menus

Lookups

Selection Lists

Reference Tables

Dropdown Controls

Smart Search
```

---

# Why Week 19 Matters

Without lookups:

```text
Country = FR

Country = France

Country = french

Country = FRA
```

Data quality becomes inconsistent.

---

With lookups:

```text
Country

↓

France
Germany
Spain
Italy
```

Data remains controlled.

---

# Long-Term Vision

```text
Field

↓

Lookup

↓

Reference Data

↓

Controlled Selection
```

This becomes one of the pillars of ERP usability.

---

# Business Examples

---

## Customer Status

```text
Prospect

Active

Blocked

Closed
```

---

## Currency

```text
EUR

USD

CHF

GBP
```

---

## Country

```text
France

Germany

Spain
```

---

## Sales Order Status

```text
Draft

Approved

Delivered

Invoiced

Cancelled
```

---

## Payment Terms

```text
Cash

30 Days

60 Days

90 Days
```

---

# ERP Concepts Introduced

---

## Local Menus

Static controlled values.

---

## Dynamic Lookups

Values obtained from tables.

---

## Search Selectors

Lookup with filtering.

---

## Reference Data

Master lists.

---

## Selection Engine

Unified user interface.

---

# New Components

---

## Local Menu Dictionary

Manages static value lists.

---

## Local Menu Values

Menu entries.

---

## Lookup Dictionary

Dynamic selections.

---

## Selector Engine

Search-based selection.

---

## Reference Data Manager

Reusable lists.

---

## Translation Support

Multi-language labels.

---

# Day 1 - Local Menu Dictionary

---

# Goal

Create local menu infrastructure.

---

# Create meta_local_menus

```sql
CREATE TABLE meta_local_menus
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    description TEXT,

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Examples

```text
CUSTOMER_STATUS

ORDER_STATUS

PAYMENT_METHOD

LANGUAGE
```

---

# Angular

Create:

```text
Development

↓

Local Menus
```

---

# Deliverable

Local Menu Dictionary exists.

---

# Day 2 - Local Menu Values

---

# Goal

Define selectable values.

---

# Create meta_local_menu_values

```sql
CREATE TABLE meta_local_menu_values
(
    id UUID PRIMARY KEY,

    menu_id UUID,

    value_code VARCHAR(100),

    value_label VARCHAR(255),

    display_order INTEGER,

    active BOOLEAN
);
```

---

# Example

Menu

```text
CUSTOMER_STATUS
```

Values

```text
PROSPECT

ACTIVE

BLOCKED

CLOSED
```

---

# Example

Menu

```text
ORDER_STATUS
```

Values

```text
DRAFT

APPROVED

DELIVERED

INVOICED

CANCELLED
```

---

# Deliverable

Menu values managed dynamically.

---

# Day 3 - Lookup Dictionary

---

# Goal

Support table-based selections.

---

# Create meta_lookups

```sql
CREATE TABLE meta_lookups
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    source_table VARCHAR(100),

    key_field VARCHAR(100),

    description_field VARCHAR(100),

    active BOOLEAN
);
```

---

# Example

Country Lookup

```text
COUNTRY

Key:
CODE

Description:
NAME
```

---

# Example

Customer Lookup

```text
CUSTOMER

Key:
CODE

Description:
NAME
```

---

# Deliverable

Lookup Framework exists.

---

# Day 4 - Runtime Lookup Engine

---

# Goal

Load lookup values dynamically.

---

# Create

```java
LookupEngine
```

---

# Responsibilities

```text
Load Values

Search Values

Cache Results

Return Selection Lists
```

---

# Example

Field

```text
COUNTRY
```

↓

Lookup

```text
FR - France
DE - Germany
ES - Spain
```

---

# Deliverable

Runtime Lookup Engine.

---

# Day 5 - Selector Components

---

# Goal

Improve user experience.

---

# Components

---

## Dropdown Selector

Used for:

```text
Status

Language

Currency
```

---

## Search Selector

Used for:

```text
Customer

Supplier

Product
```

---

## Auto Complete

Used for:

```text
Large Datasets
```

---

# Example

Type

```text
FRA
```

↓

Results

```text
France
```

---

# Deliverable

Smart Selection Components.

---

# Day 6 - Multi-Language Menus

---

# Goal

Support translations.

---

# Create meta_menu_translations

```sql
CREATE TABLE meta_menu_translations
(
    id UUID PRIMARY KEY,

    menu_value_id UUID,

    language_code VARCHAR(20),

    translated_label VARCHAR(255)
);
```

---

# Example

ACTIVE

---

English

```text
Active
```

---

French

```text
Actif
```

---

German

```text
Aktiv
```

---

# Runtime

Display based on:

```text
User Language
```

---

# Deliverable

Translated Lookups.

---

# Day 7 - Reference Data Administration

---

# Goal

Provide management UI.

---

# Angular Pages

```text
Local Menus

Menu Values

Lookups

Translations
```

---

# Local Menus

Display:

```text
Code

Label

Values
```

---

# Menu Values

Display:

```text
Code

Label

Order
```

---

# Lookups

Display:

```text
Lookup

Source Table

Key Field

Description Field
```

---

# Deliverable

Reference Data Console.

---

# Runtime Integration

---

# Field Definition

Extend:

```text
MetaField
```

with:

```text
Lookup Type

Lookup Code

Local Menu
```

---

# Example

Field

```text
STATUS
```

uses:

```text
CUSTOMER_STATUS
```

---

# Runtime

Field rendered automatically as:

```text
Dropdown
```

---

# Screen Designer Integration

Screen Designer supports:

```text
Dropdown

Lookup

Auto Complete
```

---

# Window Designer Integration

Lookup components available inside:

```text
Tabs

Sections
```

---

# Workflow Integration

Workflow Steps may use:

```text
Status Values

Approval States
```

from local menus.

---

# Notification Integration

Templates may resolve:

```text
Localized Labels
```

instead of raw codes.

---

# Audit Integration

History stores:

```text
Code

Displayed Label
```

for traceability.

---

# Future Enhancements

---

## Hierarchical Menus

Example

```text
Country

  Region

    City
```

---

## Cascading Lookups

Example

```text
Country

↓

Region

↓

City
```

---

## Dynamic Filters

Example

```text
Only Active Customers
```

---

## User Favorites

Frequently selected values.

---

## Reference Data Import

Excel Import.

---

# Backend APIs

---

## Local Menus

```http
GET /api/local-menus

POST /api/local-menus
```

---

## Menu Values

```http
GET /api/local-menus/{id}/values

POST /api/local-menus/{id}/values
```

---

## Lookups

```http
GET /api/lookups

POST /api/lookups
```

---

## Lookup Search

```http
GET /api/lookups/{code}/search
```

---

## Translations

```http
GET /api/translations
```

---

# Angular Modules

---

## Development

```text
Local Menus

Lookups

Translations

Reference Data
```

---

## Runtime

```text
Dropdown

Selector

Lookup Search
```

---

# Testing Scenario

Create Local Menu:

```text
CUSTOMER_STATUS
```

---

Values:

```text
PROSPECT

ACTIVE

BLOCKED

CLOSED
```

---

Create Field:

```text
STATUS
```

---

Assign:

```text
CUSTOMER_STATUS
```

---

Open Screen.

---

Expected:

```text
Dropdown Automatically Generated
```

---

Create Lookup:

```text
COUNTRY
```

---

Source:

```text
COUNTRY Table
```

---

Open Screen.

---

Expected:

```text
Searchable Country Selector
```

---

Test:

```text
French User
```

---

Expected:

```text
Translated Labels Displayed
```

---

# End Of Week 19 Success Criteria

The project is successful if:

✅ Local Menu Dictionary Exists

✅ Menu Values Exist

✅ Lookup Dictionary Exists

✅ Lookup Engine Exists

✅ Search Selectors Exist

✅ Auto Complete Exists

✅ Multi-Language Labels Exist

✅ Screen Designer Integration Exists

✅ Runtime Lookup Rendering Works

✅ Reference Data Console Exists

---

# Architecture Status After Week 19

Completed:

```text
Metadata Dictionary

Database Generator

Runtime Engine

Functions

Objects

Windows

Screens

Sections

Forms

Tabs

Menus

Local Menus

Lookups

Reference Data

Security

Audit

Workflow Engine

Notification Engine

Scheduler Engine

Monitoring

Screen Designer

Window Designer
```

Remaining:

```text
Query Engine

Advanced Search

Reporting Engine

Dashboards

Analytics

Business Intelligence
```

---

# Expected Demo

Create:

```text
Customer Status Menu
```

---

Add Values:

```text
Prospect

Active

Blocked

Closed
```

---

Associate with:

```text
Customer Status Field
```

---

Open Runtime Screen.

---

Dropdown generated automatically.

---

Create:

```text
Country Lookup
```

---

Type:

```text
Fra
```

---

Results:

```text
France
```

---

Select Country.

---

Save Record.

---

Everything works dynamically from metadata.

---

# Major Milestone

At the end of Week 19, the ERP evolves from a form-driven platform into a data-governed platform.

Business fields can now be controlled through:

```text
Reference Data

Lookups

Local Menus

Search Selectors

Translations
```

providing consistency, usability, and enterprise-grade data quality throughout the system.