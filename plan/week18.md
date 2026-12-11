# ERP Platform
## Week 18 - Window Designer, Workspace Management & Application Layout Framework

Version: 1.0

---

# Week Objective

At the end of Week 17, the platform contains:

```text
Visual Screen Designer

Drag & Drop Screen Builder

Sections

Field Layouts

Component Catalog

Live Preview

Screen Templates
```

Users can visually design a screen.

Example:

```text
Customer Screen

General Information

Address Information

Financial Information
```

and publish it.

However, a critical ERP concept is still missing.

---

# Current Limitation

A Screen represents:

```text
One Form
```

but a real ERP application contains:

```text
Header

Multiple Tabs

Grids

Panels

Actions

Related Records

Embedded Components
```

A single screen cannot represent a complete business application.

---

# Strategic Goal

Create the Window Designer.

A Window is the composition layer above Screens.

It defines:

```text
Workspace Layout

Tabs

View Composition

Navigation Context
```

---

# Long-Term Vision

```text
Function

↓

Window

↓

Screens

↓

Sections

↓

Fields
```

The Window becomes the primary user workspace.

---

# ERP Examples

---

## Customer

Window:

```text
Customer

↓

General

Addresses

Contacts

Statistics

Financial
```

---

## Sales Order

Window:

```text
Sales Order

↓

Header

Lines

Delivery

Invoicing

History
```

---

## Product

Window:

```text
Product

↓

General

Stock

Suppliers

Sales

Purchasing
```

---

# Why Week 18 Matters

Week 17 built:

```text
Screen Designer
```

Week 18 builds:

```text
Application Designer
```

---

# Concept Hierarchy

After Week 18:

```text
Function

↓

Window

↓

Tab

↓

Screen

↓

Section

↓

Field
```

---

# New Components

---

## Window Designer

Visual workspace designer.

---

## Tab Management

Screen organization.

---

## Multi-Screen Layout Engine

Composite user interfaces.

---

## Workspace Templates

Pre-built structures.

---

## Dynamic Tabs

Conditional tabs.

---

## Window Preview Engine

Live workspace rendering.

---

# Day 1 - Window Metadata Model

---

# Goal

Create Window Dictionary enhancements.

---

# Create meta_windows

Expand existing entity.

---

Fields

```sql
window_type

icon

default_width

default_height

active
```

---

# Window Types

```text
STANDARD

MASTER_DETAIL

DOCUMENT

INQUIRY

DASHBOARD
```

---

# Examples

```text
CUSTOMER_WINDOW

ORDER_WINDOW

PRODUCT_WINDOW
```

---

# Deliverable

Window Model enriched.

---

# Day 2 - Tab Engine

---

# Goal

Support multiple tabs.

---

# Create meta_window_tabs

```sql
CREATE TABLE meta_window_tabs
(
    id UUID PRIMARY KEY,

    window_id UUID,

    code VARCHAR(100),

    label VARCHAR(255),

    icon VARCHAR(100),

    display_order INTEGER,

    active BOOLEAN
);
```

---

# Example

Customer Window

```text
General

Addresses

Contacts

Financial

Statistics
```

---

# Runtime

Generated Tabs automatically.

---

# Deliverable

Tab Management exists.

---

# Day 3 - Screen Composition Engine

---

# Goal

Associate screens with tabs.

---

# Create meta_tab_screens

```sql
CREATE TABLE meta_tab_screens
(
    id UUID PRIMARY KEY,

    tab_id UUID,

    screen_id UUID,

    display_order INTEGER
);
```

---

# Example

Tab

```text
General
```

includes:

```text
CUSTOMER_GENERAL
```

---

Tab

```text
Addresses
```

includes:

```text
CUSTOMER_ADDRESS
```

---

# Deliverable

Multi-screen composition.

---

# Day 4 - Window Designer UI

---

# Goal

Create visual Window Designer.

---

# Angular Component

```text
WindowDesignerComponent
```

---

# Layout

```text
Screen Library

↓

Window Canvas

↓

Property Panel
```

---

# User Actions

Add Tab

Add Screen

Reorder Tabs

Rename Tabs

Remove Tabs

---

# Example

Drag:

```text
CUSTOMER_GENERAL
```

into:

```text
General Tab
```

---

# Deliverable

Visual Window Builder.

---

# Day 5 - Window Templates

---

# Goal

Accelerate window creation.

---

# Create meta_window_templates

```sql
CREATE TABLE meta_window_templates
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    template_json JSONB
);
```

---

# Standard Templates

---

## Master Data

```text
General

Address

Notes
```

---

## ERP Business Object

```text
General

Details

History

Statistics
```

---

## Document Entry

```text
Header

Lines

Totals

History
```

---

## Inquiry

```text
Filters

Results
```

---

# Deliverable

Window Template Library.

---

# Day 6 - Runtime Window Engine

---

# Goal

Generate complete workspaces.

---

# Runtime Flow

```text
Function

↓

Load Window

↓

Load Tabs

↓

Load Screens

↓

Generate Workspace
```

---

# Example

Function

```text
CUSTOMERS
```

---

Runtime

```text
Customer Window

General

Addresses

Statistics
```

automatically rendered.

---

# Deliverable

Dynamic Workspace Runtime.

---

# Day 7 - Window Preview & Testing

---

# Goal

Provide complete preview experience.

---

# Preview Modes

---

## Desktop

```text
1920 x 1080
```

---

## Laptop

```text
1366 x 768
```

---

## Tablet

```text
1024 x 768
```

---

# Preview Features

Display:

```text
Tabs

Sections

Forms

Grids
```

---

# Validation Rules

Window must contain:

```text
At Least One Tab

At Least One Screen
```

---

# Deliverable

Full Window Preview.

---

# Workspace Types

---

## Standard Maintenance

Example

```text
Customer

Supplier

Product
```

---

## Document Entry

Example

```text
Sales Order

Purchase Order

Invoice
```

---

## Inquiry

Example

```text
Open Orders

Stock Inquiry
```

---

## Dashboard

Future.

---

# Runtime Architecture

Before

```text
Function

↓

Screen
```

---

After

```text
Function

↓

Window

↓

Tabs

↓

Screens

↓

Sections

↓

Fields
```

---

# Backend APIs

---

## Windows

```http
GET /api/windows

POST /api/windows
```

---

## Tabs

```http
GET /api/windows/tabs

POST /api/windows/tabs
```

---

## Templates

```http
GET /api/windows/templates
```

---

## Preview

```http
GET /api/windows/{id}/preview
```

---

# Angular Modules

---

## Studio

```text
Window Designer

Window Templates

Preview
```

---

## Runtime

```text
Workspace Renderer
```

---

# Future Integration

Week 19:

```text
Local Menus

Selections

Lookups
```

added into window controls.

---

Week 20:

```text
Dynamic Search

Browse Components

Advanced Selectors
```

integrated into screens.

---

Week 21+:

```text
Reports

Dashboards

Widgets
```

embedded into windows.

---

# Testing Scenario

Create:

```text
Customer Window
```

---

Tabs:

```text
General

Addresses

Financial
```

---

Add Screens:

```text
CUSTOMER_GENERAL

CUSTOMER_ADDRESS

CUSTOMER_FINANCIAL
```

---

Preview.

---

Expected:

```text
Tab Navigation

Proper Screen Layout

Responsive Rendering
```

---

Publish.

---

Open Function:

```text
CUSTOMERS
```

---

Expected:

```text
Complete Workspace Loaded
```

---

No Angular coding.

No custom page.

---

# End Of Week 18 Success Criteria

The project is successful if:

✅ Tab Engine Exists

✅ Window Designer Exists

✅ Screen Composition Exists

✅ Window Templates Exist

✅ Dynamic Workspace Rendering Exists

✅ Preview Engine Exists

✅ Multi-Screen Windows Supported

✅ Runtime Window Generation Works

✅ Responsive Rendering Exists

✅ ERP Workspace Concepts Implemented

---

# Architecture Status After Week 18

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
Local Menus

Lookups

Selection Lists

Reporting Engine

Dashboards

Analytics

Business Intelligence
```

---

# Expected Demo

Create:

```text
Customer Window
```

---

Add:

```text
General Tab

Addresses Tab

Financial Tab
```

---

Associate Screens.

---

Preview.

---

Publish.

---

Launch:

```text
CUSTOMERS Function
```

---

Result:

```text
Complete Multi-Tab Workspace

Generated Automatically
```

---

No Angular Component Created.

No Java Controller Created.

No Code Generated.

Only Metadata.

---

# Major Milestone

At the end of Week 18, the ERP evolves from a screen-based application builder into a workspace-based ERP platform.

Business applications are now composed using:

```text
Functions

Windows

Tabs

Screens

Sections

Fields
```

allowing the platform to model complex enterprise applications such as Customers, Orders, Purchasing, Inventory, and Finance without custom user interface development.