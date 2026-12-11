# ERP Platform
## Week 20 - Advanced Query Engine, Search Framework & Smart Data Exploration

Version: 1.0

---

# Week Objective

At the end of Week 19, the platform supports:

```text
Objects

Windows

Screens

Sections

Forms

Tabs

Lookups

Reference Data

Local Menus

Dynamic CRUD

Workflow

Security

Audit
```

Users can:

```text
Create Records

Edit Records

Delete Records

Search Through Basic Lists
```

However, a major ERP capability is still missing.

---

# Main Problem

Current Search Capability

```text
Customer List

↓

Search Text
```

This is insufficient.

Business users need:

```text
Advanced Filtering

Saved Searches

Business Queries

Statistics

Cross-Table Analysis

Data Exploration
```

---

# Strategic Goal

Build the Query Engine.

The platform must allow users to build, execute, save, share, and reuse business queries without writing SQL.

---

# Why Week 20 Matters

This week introduces one of the most frequently used features in any ERP:

```text
Inquiries

Searches

Queries

Lists

Analysis
```

In practice, many users spend more time:

```text
Searching Data
```

than:

```text
Entering Data
```

---

# Long-Term Vision

```text
User

↓

Query Designer

↓

Metadata Engine

↓

Query Runtime

↓

Results

↓

Export

↓

Dashboard
```

---

# Business Examples

---

## Customers

```text
All Active Customers

Created Last 30 Days

Without Email

Blocked Customers
```

---

## Orders

```text
Orders Waiting Approval

Orders Over 10,000 EUR

Late Deliveries
```

---

## Stock

```text
Low Stock Items

Negative Stock

Items Not Sold For 6 Months
```

---

## Finance

```text
Invoices Due This Month

Unpaid Invoices

Customer Balances
```

---

# New Architecture

Before

```text
Object

↓

Grid
```

After

```text
Object

↓

Query Engine

↓

Dynamic Results

↓

Grid

↓

Export

↓

Dashboard
```

---

# New Components

---

## Query Dictionary

Query definitions.

---

## Query Designer

Visual builder.

---

## Query Runtime Engine

Execution framework.

---

## Query Criteria Engine

Filtering logic.

---

## Query Sharing

Reusability layer.

---

## Query Export Engine

Excel / CSV exports.

---

## Smart Search

Global ERP search.

---

# Day 1 - Query Dictionary

---

# Goal

Create metadata model for queries.

---

# Create meta_queries

```sql
CREATE TABLE meta_queries
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    description TEXT,

    primary_object VARCHAR(100),

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Examples

```text
ACTIVE_CUSTOMERS

CUSTOMERS_WITHOUT_EMAIL

OPEN_ORDERS

LOW_STOCK_ITEMS
```

---

# Deliverable

Query Dictionary exists.

---

# Day 2 - Query Columns

---

# Goal

Define displayed fields.

---

# Create meta_query_columns

```sql
CREATE TABLE meta_query_columns
(
    id UUID PRIMARY KEY,

    query_id UUID,

    field_code VARCHAR(100),

    display_order INTEGER
);
```

---

# Example

Query:

```text
ACTIVE_CUSTOMERS
```

Columns:

```text
Customer Code

Customer Name

Email

Country
```

---

# Deliverable

Selectable Columns Framework.

---

# Day 3 - Criteria Engine

---

# Goal

Create dynamic filtering system.

---

# Create meta_query_criteria

```sql
CREATE TABLE meta_query_criteria
(
    id UUID PRIMARY KEY,

    query_id UUID,

    field_code VARCHAR(100),

    operator VARCHAR(50),

    value_expression TEXT
);
```

---

# Operators

```text
=

<

>

<=

>=

!=

LIKE

IN

BETWEEN

IS NULL
```

---

# Example

```text
STATUS = ACTIVE
```

---

# Example

```text
CREATED_DATE > TODAY - 30
```

---

# Deliverable

Filter Definition Engine.

---

# Day 4 - Query Runtime Engine

---

# Goal

Generate SQL dynamically.

---

# Create

```java
DynamicQueryEngine
```

---

# Responsibilities

```text
Load Metadata

Generate SQL

Apply Security

Execute Query

Return Results
```

---

# Runtime Example

Query:

```text
ACTIVE_CUSTOMERS
```

---

Generated SQL

```sql
SELECT
  CODE,
  NAME,
  EMAIL
FROM CUSTOMER
WHERE STATUS='ACTIVE'
```

---

# Deliverable

Execution Engine exists.

---

# Day 5 - Visual Query Designer

---

# Goal

Build no-code query creation.

---

# Angular Component

```text
QueryDesignerComponent
```

---

# User Experience

Select Object

↓

Choose Columns

↓

Add Filters

↓

Preview Result

↓

Save Query

---

# Example

Object

```text
CUSTOMER
```

---

Columns

```text
CODE

NAME

EMAIL
```

---

Criteria

```text
STATUS = ACTIVE
```

---

Save

```text
ACTIVE_CUSTOMERS
```

---

# Deliverable

Visual Query Builder.

---

# Day 6 - Saved Queries & Favorites

---

# Goal

Promote reusability.

---

# Create user_queries

```sql
CREATE TABLE user_queries
(
    id UUID PRIMARY KEY,

    query_id UUID,

    user_id UUID,

    favorite BOOLEAN
);
```

---

# Features

```text
Recent Queries

Favorite Queries

Shared Queries
```

---

# Examples

```text
My Top Customers

Monthly Sales

Pending Deliveries
```

---

# Deliverable

Personal Query Library.

---

# Day 7 - Global Search & Exports

---

# Goal

Create universal search experience.

---

# Global Search

Search across:

```text
Customers

Products

Orders

Suppliers
```

---

# Example

Type

```text
FIELMANN
```

Results

```text
Customer

Order

Invoice
```

---

# Export Engine

Export Results

```text
CSV

Excel
```

---

# Future

```text
PDF
```

---

# Deliverable

Search & Export Framework.

---

# Query Categories

---

## Object Query

Based on one object.

---

Example

```text
Customers
```

---

## Cross Object Query

Based on relations.

---

Example

```text
Orders + Customers
```

---

## Statistical Query

Aggregate data.

---

Example

```text
Customer Count By Country
```

---

# Runtime Flow

Current

```text
Customer List

↓

Search
```

---

After Week 20

```text
Query

↓

Criteria

↓

Execution

↓

Grid

↓

Export
```

---

# Security Integration

---

Every Query respects:

```text
Roles

Permissions

Visibility Rules
```

---

Example

Sales User

```text
Only Own Customers
```

---

Query automatically filtered.

---

# Audit Integration

Track:

```text
Query Execution

Query Exports
```

---

Store:

```text
User

Date

Query

Duration
```

---

# Workflow Integration

Future:

```text
Workflow Triggers Query
```

---

Example

```text
Find Overdue Orders

↓

Create Workflow
```

---

# Dashboard Integration

Queries become future dashboard data sources.

---

Example

```text
Top Customers

Sales This Month

Open Approvals
```

---

# Backend APIs

---

## Queries

```http
GET /api/queries

POST /api/queries
```

---

## Query Execution

```http
POST /api/queries/{id}/execute
```

---

## Favorites

```http
GET /api/queries/favorites
```

---

## Global Search

```http
GET /api/search/global
```

---

## Export

```http
POST /api/export/query
```

---

# Angular Modules

---

## Studio

```text
Query Designer

Query Library
```

---

## Runtime

```text
Query Execution

Search

Export
```

---

# Future Enhancements

---

## Query Templates

```text
Top Customers

Open Orders
```

---

## Query Scheduling

```text
Run Nightly

Send Result
```

---

## Query Notifications

```text
Threshold Exceeded
```

---

## Visual Analytics

Future Week.

---

## Query Marketplace

Reusable query packs.

---

# Testing Scenario

Create Query

```text
ACTIVE_CUSTOMERS
```

---

Columns

```text
CODE

NAME

EMAIL
```

---

Filter

```text
STATUS = ACTIVE
```

---

Execute.

---

Expected:

```text
Customer List Returned.
```

---

Save Query.

---

Add To Favorites.

---

Export:

```text
Excel
```

---

Search:

```text
FIELMANN
```

---

Expected:

```text
Matching Customers Returned.
```

---

# End Of Week 20 Success Criteria

The project is successful if:

✅ Query Dictionary Exists

✅ Query Designer Exists

✅ Criteria Engine Exists

✅ Runtime Query Engine Exists

✅ Saved Queries Exist

✅ Shared Queries Exist

✅ Favorites Exist

✅ Global Search Exists

✅ Export Exists

✅ Security-Aware Queries Exist

---

# Architecture Status After Week 20

Completed:

```text
Metadata Dictionary

Database Generator

Runtime Engine

Functions

Objects

Windows

Screens

Forms

Tabs

Lookups

Queries

Search

Exports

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
Reporting Engine

Document Templates

Dashboards

KPI Framework

Analytics

Business Intelligence
```

---

# Expected Demo

Open:

```text
Query Designer
```

---

Build Query:

```text
Active Customers
```

---

Add Filters.

---

Execute.

---

View Results.

---

Save Query.

---

Add To Favorites.

---

Export To Excel.

---

Use Global Search.

---

Everything works without SQL.

---

# Major Milestone

At the end of Week 20, the ERP evolves from a transaction-processing platform into an information-discovery platform.

Users can now:

```text
Search

Filter

Analyze

Export

Reuse
```

business information dynamically, using metadata-driven queries instead of database expertise or custom development.