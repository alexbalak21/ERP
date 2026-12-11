# ERP Platform
## Week 17 - Visual Screen Designer & UI Composition Framework

Version: 1.0

---

# Week Objective

At the end of Week 16, the platform supports:

```text
Metadata Dictionary

Database Generator

Runtime Engine

Functions

Objects

Windows

Screens

Menus

Authentication

Authorization

Audit

Workflow Engine

Notification Engine

Scheduler Engine

Monitoring Dashboard
```

The platform can already generate:

```text
Forms

Grids

Navigation
```

from metadata.

However, creating screens is still technical.

Administrators must manually define:

```text
Screen

Screen Fields

Field Order

Field Position
```

inside metadata tables.

This is not acceptable for a modern low-code platform.

---

# Main Problem

Current Situation

```text
Create Field

↓

Open Screen Definition

↓

Configure Rows

↓

Configure Columns

↓

Configure Positions
```

This process is too technical.

---

# Strategic Goal

Create a visual screen designer.

Users must be able to:

```text
Create Screen

↓

Drag Fields

↓

Organize Sections

↓

Preview Layout

↓

Publish
```

without touching metadata structures directly.

---

# Long-Term Vision

```text
Dictionary

↓

Visual Designer

↓

Metadata

↓

Runtime Engine

↓

Application UI
```

The visual designer becomes the primary tool for application construction.

---

# Why Week 17 Matters

This week transforms the platform from:

```text
Metadata Administration Tool
```

into:

```text
Low-Code Application Builder
```

---

# New Architecture

Before

```text
Field

↓

Metadata Tables

↓

Runtime UI
```

After

```text
Visual Designer

↓

Metadata Tables

↓

Runtime UI
```

---

# New Components

---

## Screen Designer

Visual editing environment.

---

## Section Designer

Logical grouping of components.

---

## Field Layout Engine

Positioning framework.

---

## Component Catalog

Available controls.

---

## Preview Engine

Live rendering.

---

## Layout Persistence

Store visual configurations.

---

# Design Principles

---

## Drag & Drop First

Users should never enter:

```text
Row = 7

Column = 3
```

manually.

---

## Business Friendly

Target users:

```text
Consultants

Business Analysts

Administrators

Power Users
```

not developers.

---

## Responsive Layout

Generated screens should work on:

```text
Desktop

Tablet

Future Mobile
```

---

# Day 1 - Layout Engine Foundation

---

# Goal

Create layout infrastructure.

---

# Create meta_layouts

```sql
CREATE TABLE meta_layouts
(
    id UUID PRIMARY KEY,

    screen_id UUID,

    layout_type VARCHAR(50),

    columns_count INTEGER,

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Layout Types

```text
SINGLE_COLUMN

TWO_COLUMNS

THREE_COLUMNS

TABS

ACCORDION
```

---

# MVP

Support:

```text
1 Column

2 Columns
```

only.

---

# Deliverable

Layout framework exists.

---

# Day 2 - Sections Engine

---

# Goal

Create UI sections.

---

# Create meta_sections

```sql
CREATE TABLE meta_sections
(
    id UUID PRIMARY KEY,

    screen_id UUID,

    code VARCHAR(100),

    label VARCHAR(255),

    display_order INTEGER,

    collapsible BOOLEAN
);
```

---

# Examples

```text
General Information

Address

Financial Information

Statistics
```

---

# Runtime

Generated Screen:

```text
Customer

General Information

Address Information
```

---

# Deliverable

Sections supported.

---

# Day 3 - Component Catalog

---

# Goal

Define available visual components.

---

# Create meta_components

```sql
CREATE TABLE meta_components
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    category VARCHAR(50)
);
```

---

# Component Types

```text
Text Field

Text Area

Checkbox

Date Picker

Number Field

Currency Field

Lookup

Grid
```

---

# Runtime Mapping

Field Type

↓

Component

---

Example

```text
BOOLEAN

↓

Checkbox
```

---

# Deliverable

Component Catalog exists.

---

# Day 4 - Drag & Drop Designer

---

# Goal

Create visual design workspace.

---

# Angular Component

```text
ScreenDesignerComponent
```

---

# Zones

```text
Field Palette

Canvas

Properties Panel
```

---

# Layout

```text
+------------------------+
| Field List             |
+------------------------+

↓

Drag

↓

Canvas
```

---

# Example

User drags:

```text
CODE
```

to:

```text
General Section
```

---

Metadata generated automatically.

---

# Deliverable

Visual Layout Editor.

---

# Day 5 - Property Editor

---

# Goal

Configure field behavior visually.

---

# Editable Properties

```text
Label

Required

Read Only

Visible

Default Value
```

---

# Advanced

Future:

```text
Conditional Visibility

Validation Rules

Dynamic Styling
```

---

# Example

Field:

```text
Credit Limit
```

---

Configure:

```text
Required = True

Read Only = False
```

---

# Deliverable

Property Configuration Panel.

---

# Day 6 - Live Preview Engine

---

# Goal

Provide real-time rendering.

---

# Architecture

```text
Designer

↓

Preview Generator

↓

Angular Form Renderer
```

---

# User Experience

Move field.

↓

Preview updates.

---

Change section.

↓

Preview updates.

---

# Modes

```text
Design

Preview
```

---

# Deliverable

Real-Time Preview.

---

# Day 7 - Screen Templates

---

# Goal

Accelerate screen creation.

---

# Create meta_screen_templates

```sql
CREATE TABLE meta_screen_templates
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    template_definition JSONB
);
```

---

# Templates

---

## Basic Form

```text
Single Section
```

---

## Master Data

```text
General

Address

Notes
```

---

## ERP Object

```text
General

Financial

Statistics
```

---

# User Flow

```text
Create Screen

↓

Choose Template

↓

Customize
```

---

# Deliverable

Template Library.

---

# Visual Design Architecture

---

# Current

```text
Field

↓

Screen Field

↓

Runtime UI
```

---

# New

```text
Field

↓

Designer

↓

Layout

↓

Screen Metadata

↓

Runtime UI
```

---

# Backend APIs

---

## Layouts

```http
GET /api/designer/layouts

POST /api/designer/layouts
```

---

## Sections

```http
GET /api/designer/sections

POST /api/designer/sections
```

---

## Components

```http
GET /api/designer/components
```

---

## Templates

```http
GET /api/designer/templates
```

---

## Screen Design

```http
POST /api/designer/screens/save
```

---

# Angular Modules

---

## Studio

```text
Screen Designer

Template Manager

Component Library
```

---

## Development

```text
Layouts

Sections
```

---

# Metadata Produced

Designer generates:

```text
meta_screens

meta_sections

meta_screen_fields

meta_layouts
```

automatically.

---

# Future Enhancements

---

## Multi-Column Designer

Week 18+

---

## Responsive Breakpoints

Future.

---

## Tabs Designer

Future.

---

## Accordion Designer

Future.

---

## Conditional Sections

Future.

---

## Theme Support

Future.

---

# Testing Scenario

Create Object:

```text
CUSTOMER
```

---

Create Screen:

```text
CUSTOMER_GENERAL
```

---

Open Designer.

---

Drag:

```text
CODE

NAME

EMAIL
```

into:

```text
General Information
```

---

Drag:

```text
ADDRESS

ZIP_CODE

CITY
```

into:

```text
Address Information
```

---

Save.

---

Open Runtime.

---

Generated Screen:

```text
Customer

General Information

Code
Name
Email

Address Information

Address
Zip Code
City
```

---

No manual metadata editing required.

---

# End Of Week 17 Success Criteria

The project is successful if:

✅ Layout Engine Exists

✅ Sections Exist

✅ Component Catalog Exists

✅ Drag & Drop Designer Exists

✅ Property Editor Exists

✅ Live Preview Exists

✅ Screen Templates Exist

✅ Metadata Generated Automatically

✅ Runtime Compatible

✅ No Manual Coordinate Editing Required

---

# Architecture Status After Week 17

Completed:

```text
Metadata Dictionary

Database Generator

Runtime Engine

Security

Audit

Workflow Engine

Notification Engine

Scheduler Engine

Monitoring

Visual Screen Designer
```

Remaining:

```text
Window Designer

Local Menus

Lookups

Reporting Engine

Dashboard Engine

Analytics

Business Intelligence
```

---

# Expected Demo

Create:

```text
CUSTOMER Object
```

---

Open:

```text
Screen Designer
```

---

Drag:

```text
Customer Fields
```

into sections.

---

Preview updates instantly.

---

Save Design.

---

Open Runtime.

---

Screen automatically rendered.

---

No Angular code written.

No metadata table edited manually.

---

# Major Milestone

At the end of Week 17, the ERP platform evolves from a metadata-driven framework into a true low-code application builder.

Application screens can now be visually designed, organized, previewed, and published by business users, consultants, and administrators without software development.  