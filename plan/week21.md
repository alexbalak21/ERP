# ERP Platform
## Week 21 - Reporting Engine Foundation, Dataset Framework & Document Generation Architecture

Version: 1.0

---

# Week Objective

At the end of Week 20, the platform supports:

```text
Objects

Windows

Screens

Functions

Menus

Queries

Search

Exports

Workflow

Notifications

Scheduling

Monitoring
```

Users can:

```text
Create Data

Search Data

Analyze Data

Export Data
```

However, a fundamental ERP capability is still missing.

---

# Main Problem

Users can view data.

Users can export data.

But users cannot generate:

```text
Business Documents

Operational Reports

Management Reports

Regulatory Reports
```

inside the platform.

---

# Strategic Goal

Create the Reporting Engine Foundation.

This week is NOT about designing report layouts.

That will come in Week 22.

Week 21 is about creating the runtime architecture required for reporting.

---

# Reporting Philosophy

The reporting architecture must separate:

```text
Data

↓

Layout

↓

Output
```

Never:

```text
SQL

+

Report Layout

+

Export Logic

inside the same component
```

---

# Long-Term Vision

```text
Query

↓

Dataset

↓

Report Template

↓

Report Engine

↓

PDF

Excel

CSV

Label

Print
```

---

# Business Examples

---

## Customer List

```text
Customer Directory
```

---

## Sales

```text
Orders By Customer

Monthly Revenue

Top Customers
```

---

## Stock

```text
Inventory Valuation

Low Stock Report

Negative Stock
```

---

## Purchasing

```text
Orders Waiting Reception

Supplier Performance
```

---

## Finance

```text
Customer Balance

Accounts Receivable

VAT Declaration
```

---

# Report Architecture

---

## Report Definition

Metadata describing the report.

---

## Dataset

Data source.

---

## Parameters

Filters supplied by users.

---

## Execution Engine

Runs report.

---

## Render Engine

Produces output.

---

## Output Manager

Stores generated documents.

---

# New Components

---

## MetaReport

Report definition.

---

## MetaReportDataset

Data source.

---

## MetaReportParameters

Filters.

---

## ReportExecution

Runtime execution.

---

## ReportHistory

Traceability.

---

## File Repository

Generated reports.

---

# Day 1 - Report Dictionary

---

# Goal

Create report metadata.

---

# Create meta_reports

```sql
CREATE TABLE meta_reports
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    description TEXT,

    category VARCHAR(100),

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Categories

```text
MASTER_DATA

SALES

PURCHASE

STOCK

ACCOUNTING

SYSTEM
```

---

# Examples

```text
CUSTOMER_LIST

ACTIVE_CUSTOMERS

OPEN_ORDERS

LOW_STOCK
```

---

# Deliverable

Report Dictionary exists.

---

# Day 2 - Dataset Framework

---

# Goal

Create reusable report datasets.

---

# Principle

Reports should not directly depend on SQL.

Reports consume datasets.

---

# Create meta_report_datasets

```sql
CREATE TABLE meta_report_datasets
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    query_id UUID,

    description TEXT,

    active BOOLEAN
);
```

---

# Example

Dataset

```text
ACTIVE_CUSTOMERS
```

Source

```text
CUSTOMER_QUERY
```

---

# Benefits

One dataset can be reused by:

```text
Reports

Dashboards

Widgets

Exports
```

---

# Deliverable

Dataset layer exists.

---

# Day 3 - Report Parameters

---

# Goal

Allow user-driven filtering.

---

# Create meta_report_parameters

```sql
CREATE TABLE meta_report_parameters
(
    id UUID PRIMARY KEY,

    report_id UUID,

    code VARCHAR(100),

    label VARCHAR(255),

    data_type VARCHAR(50),

    required BOOLEAN
);
```

---

# Parameter Types

```text
DATE

DATETIME

STRING

NUMBER

BOOLEAN

LOOKUP
```

---

# Example

Report

```text
SALES_BY_PERIOD
```

Parameters

```text
Start Date

End Date

Customer
```

---

# Deliverable

Parameter Framework exists.

---

# Day 4 - Report Execution Engine

---

# Goal

Execute reporting requests.

---

# Create

```java
ReportExecutionEngine
```

---

# Responsibilities

```text
Load Report

Load Dataset

Load Parameters

Execute Query

Return Result Set
```

---

# Process

```text
Report

↓

Parameters

↓

Dataset

↓

Query

↓

Result Set
```

---

# Deliverable

Execution Runtime exists.

---

# Day 5 - Output Framework

---

# Goal

Create report output architecture.

---

# Create report_outputs

```sql
CREATE TABLE report_outputs
(
    id UUID PRIMARY KEY,

    report_execution_id UUID,

    output_type VARCHAR(50),

    file_path TEXT,

    generated_at TIMESTAMP
);
```

---

# Output Types

```text
PDF

EXCEL

CSV
```

---

# Week 21 Scope

Implement:

```text
CSV

Excel
```

only.

---

# PDF

Week 22.

---

# Deliverable

Output Architecture exists.

---

# Day 6 - Report Repository & History

---

# Goal

Store generated reports.

---

# Create report_history

```sql
CREATE TABLE report_history
(
    id UUID PRIMARY KEY,

    report_code VARCHAR(100),

    executed_by UUID,

    execution_time TIMESTAMP,

    duration_ms BIGINT,

    output_type VARCHAR(50),

    file_path TEXT
);
```

---

# Benefits

Users can:

```text
Reopen Reports

Download Reports

Review History
```

---

# Deliverable

Report Tracking exists.

---

# Day 7 - Report Administration UI

---

# Goal

Provide report management.

---

# Angular Pages

```text
Reports

Datasets

Report History

Report Executions
```

---

# Reports

Display:

```text
Code

Label

Category
```

---

# Datasets

Display:

```text
Dataset

Source Query

Status
```

---

# History

Display:

```text
Date

User

Output

Duration
```

---

# Deliverable

Reporting Administration Console.

---

# Dataset Architecture

---

# Current Query Flow

```text
Query

↓

Grid
```

---

# New Reporting Flow

```text
Query

↓

Dataset

↓

Report

↓

Output
```

---

# Security Integration

Reports must respect:

```text
User Permissions

Role Permissions

Visibility Rules

Data Filters
```

---

# Example

Sales User

```text
Own Customers Only
```

---

Report Dataset automatically filtered.

---

# Audit Integration

Every report execution generates:

```text
Audit Event
```

---

Store:

```text
User

Date

Parameters

Output Format
```

---

# Scheduler Integration

Future:

```text
Run Report Nightly
```

---

Example

```text
Sales Report

↓

Scheduler

↓

Excel Generated

↓

Email Delivered
```

---

# Notification Integration

Future:

```text
Report Ready
```

notification.

---

# Workflow Integration

Future:

```text
Workflow Approval

↓

Generate Report
```

---

# Backend APIs

---

## Reports

```http
GET /api/reports

POST /api/reports
```

---

## Datasets

```http
GET /api/reports/datasets

POST /api/reports/datasets
```

---

## Execute Report

```http
POST /api/reports/{id}/execute
```

---

## Report History

```http
GET /api/reports/history
```

---

## Download

```http
GET /api/reports/output/{id}
```

---

# Angular Modules

---

## Reporting

```text
Report Library

Datasets

Executions

History
```

---

# Future Enhancements

---

## PDF Rendering

Week 22.

---

## Visual Report Designer

Week 22.

---

## Labels

Week 23.

---

## Batch Reports

Week 23.

---

## Dashboard Integration

Week 24.

---

## KPI Integration

Week 25+.

---

# Testing Scenario

Create Dataset

```text
ACTIVE_CUSTOMERS
```

---

Create Report

```text
Customer Directory
```

---

Assign Dataset.

---

Add Parameter

```text
Country
```

---

Execute.

---

Expected

```text
Dataset Loaded.
```

---

Generate:

```text
Excel File
```

---

Verify:

```text
Report History Updated.
```

---

Verify:

```text
Audit Entry Generated.
```

---

Verify:

```text
File Available For Download.
```

---

# End Of Week 21 Success Criteria

The project is successful if:

✅ Report Dictionary Exists

✅ Dataset Framework Exists

✅ Report Parameters Exist

✅ Execution Engine Exists

✅ Output Framework Exists

✅ Report History Exists

✅ File Repository Exists

✅ Security Integration Exists

✅ Audit Integration Exists

✅ Reporting Console Exists

---

# Architecture Status After Week 21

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

Reporting Foundation
```

Remaining:

```text
Visual Report Designer

PDF Generation

Labels

Dashboards

KPIs

Analytics

Business Intelligence
```

---

# Expected Demo

Create:

```text
Dataset:
ACTIVE_CUSTOMERS
```

---

Create:

```text
Report:
Customer Directory
```

---

Define:

```text
Country Parameter
```

---

Execute Report.

---

Generate:

```text
Excel File
```

---

Download Report.

---

Open Report History.

---

See:

```text
Who Executed

When Executed

Duration

Output Type
```

---

# Major Milestone

At the end of Week 21, the ERP evolves from a data analysis platform into a reporting platform.

The system can now transform:

```text
Business Data

↓

Datasets

↓

Reports

↓

Documents
```

providing the architectural foundation for PDF generation, report design, labels, dashboards, and business intelligence capabilities in subsequent weeks.