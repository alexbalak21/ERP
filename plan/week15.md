# ERP Platform
## Week 15 - Scheduler, Background Jobs & Batch Processing Engine

Version: 1.0

---

# Week Objective

At the end of Week 14, the platform contains:

```text
Metadata Dictionary

Runtime Engine

Functions

Objects

Screens

Menus

Security

Audit

Workflow Engine

Notification Engine

Entry Point Engine

Script Engine
```

The platform can:

```text
Manage Data

Manage Processes

Manage Users

Manage Approvals

Send Notifications
```

However, everything is currently user-driven.

Every operation requires:

```text
User Interaction
```

Modern ERP systems must also execute processes automatically.

---

# Main Problem

Current Architecture

```text
User

↓

Clicks Button

↓

Process Executes
```

Missing:

```text
Scheduled Processes

Background Jobs

Batch Processing

Automatic Imports

Data Synchronization

Maintenance Tasks
```

---

# Strategic Goal

Create a centralized Scheduler and Job Execution Engine.

The platform must become capable of:

```text
Executing Business Logic

Without User Interaction
```

---

# Business Examples

---

## Automatic Order Import

```text
Every Night

↓

Import Orders

↓

Create Customers

↓

Send Notifications
```

---

## Inventory Recalculation

```text
Every Hour

↓

Recalculate Stock
```

---

## Workflow Escalation

```text
Task Waiting 5 Days

↓

Escalation Notification
```

---

## Data Cleanup

```text
Weekly

↓

Archive History
```

---

## Accounting Closing

```text
Month End

↓

Generate Financial Entries
```

---

# Long-Term Vision

```text
Scheduler

↓

Job Definition

↓

Execution Engine

↓

Workflow

↓

Notifications

↓

Audit
```

---

# New Architecture

Before

```text
User

↓

Runtime

↓

Database
```

After

```text
User

or

Scheduler

↓

Job Engine

↓

Runtime

↓

Database
```

---

# New Components

---

## Job Dictionary

Job definitions.

---

## Scheduler Engine

Trigger execution.

---

## Execution Engine

Run jobs.

---

## Job Queue

Manage execution requests.

---

## Job History

Track execution.

---

## Monitoring Dashboard

Observe execution.

---

# Job Types

---

## Script Job

Execute JavaScript.

---

## Workflow Job

Launch workflow.

---

## Import Job

Import external data.

---

## Export Job

Generate files.

---

## Maintenance Job

System maintenance.

---

## Report Job

Generate reports.

---

# Day 1 - Job Dictionary

---

# Goal

Create metadata for scheduled jobs.

---

# Create meta_jobs

```sql
CREATE TABLE meta_jobs
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    job_type VARCHAR(100),

    description TEXT,

    active BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Job Types

```text
SCRIPT

WORKFLOW

REPORT

IMPORT

EXPORT

SYSTEM
```

---

# Examples

```text
DAILY_ORDER_IMPORT

STOCK_RECALCULATION

MONTH_END_CLOSING

USER_SYNC
```

---

# Deliverable

Job Dictionary exists.

---

# Day 2 - Scheduling Rules

---

# Goal

Define execution schedules.

---

# Create job_schedules

```sql
CREATE TABLE job_schedules
(
    id UUID PRIMARY KEY,

    job_id UUID,

    schedule_type VARCHAR(50),

    cron_expression VARCHAR(255),

    active BOOLEAN
);
```

---

# Supported Types

```text
ONCE

DAILY

WEEKLY

MONTHLY

CRON
```

---

# Examples

---

Daily

```text
Every day 02:00
```

Cron

```text
0 0 2 * * *
```

---

Every Hour

```text
0 0 * * * *
```

---

# Deliverable

Scheduling Rules exist.

---

# Day 3 - Scheduler Runtime Engine

---

# Goal

Execute jobs automatically.

---

# Technology

```text
Spring Scheduler
```

Initial version.

---

# Create

```java
SchedulerEngine
```

---

# Responsibilities

```text
Load Active Jobs

Check Schedule

Create Execution Request

Send To Queue
```

---

# Runtime Flow

```text
Scheduler

↓

Schedule Match

↓

Queue Job

↓

Execution Engine
```

---

# Deliverable

Automatic Scheduling Engine.

---

# Day 4 - Job Execution Engine

---

# Goal

Execute background jobs.

---

# Create

```java
JobExecutionEngine
```

---

# Supported Jobs

Version 1

```text
Script Jobs
```

only.

---

# Example

Job

```text
RECALCULATE_STOCK
```

---

Script

```javascript
console.log(
   "Stock recalculated"
);
```

---

# Runtime

```text
Queue

↓

Execute Script

↓

Store Result
```

---

# Deliverable

Background Execution Runtime.

---

# Day 5 - Queue Management

---

# Goal

Manage asynchronous execution.

---

# Create job_queue

```sql
CREATE TABLE job_queue
(
    id UUID PRIMARY KEY,

    job_code VARCHAR(100),

    queue_status VARCHAR(50),

    priority INTEGER,

    queued_at TIMESTAMP,

    started_at TIMESTAMP,

    completed_at TIMESTAMP
);
```

---

# Queue Status

```text
WAITING

RUNNING

SUCCESS

FAILED

CANCELLED
```

---

# Example

```text
DAILY_IMPORT

WAITING
```

↓

```text
RUNNING
```

↓

```text
SUCCESS
```

---

# Deliverable

Job Queue exists.

---

# Day 6 - Job History & Monitoring

---

# Goal

Track all job execution.

---

# Create job_history

```sql
CREATE TABLE job_history
(
    id UUID PRIMARY KEY,

    job_code VARCHAR(100),

    execution_status VARCHAR(50),

    started_at TIMESTAMP,

    completed_at TIMESTAMP,

    duration_ms BIGINT,

    result_message TEXT
);
```

---

# Example

```text
STOCK_RECALCULATION

SUCCESS

12 Seconds
```

---

# Failures

Store:

```text
Error Message

Stack Trace

Script Error
```

---

# Deliverable

Execution History exists.

---

# Day 7 - Job Administration Console

---

# Goal

Manage scheduled jobs.

---

# Angular Pages

```text
Jobs

Schedules

Queue

History

Monitoring
```

---

# Jobs Screen

Display

```text
Code

Type

Status
```

---

# Schedules

Display

```text
Job

Schedule

Next Run
```

---

# Queue

Display

```text
Waiting Jobs

Running Jobs
```

---

# History

Display

```text
Date

Status

Duration
```

---

# Deliverable

Scheduler Administration UI.

---

# Runtime Integration

---

# Script Engine

Scheduler may execute:

```text
Script
```

---

# Workflow Engine

Scheduler may launch:

```text
Workflow
```

---

# Notification Engine

Scheduler may send:

```text
Notification
```

---

# Audit Engine

Every Job generates:

```text
Audit Event
```

---

# Action Engine

Background Jobs can trigger:

```text
Actions
```

---

# Security Integration

---

# Create System User

```text
SYSTEM
```

---

# Purpose

Background executions run as:

```text
SYSTEM
```

instead of anonymous.

---

# Audit Example

```text
Job

STOCK_RECALCULATION

Executed By

SYSTEM
```

---

# Future Enhancements

---

## Parallel Execution

Future Week.

---

## Job Dependencies

```text
Job B waits for Job A
```

---

## Distributed Execution

```text
Multiple Nodes
```

---

## Retry Mechanisms

```text
Retry 3 Times
```

---

## Failure Notifications

```text
Job Failure

↓

Notification
```

---

# Backend APIs

---

## Jobs

```http
GET /api/jobs

POST /api/jobs
```

---

## Schedules

```http
GET /api/jobs/schedules

POST /api/jobs/schedules
```

---

## Queue

```http
GET /api/jobs/queue
```

---

## History

```http
GET /api/jobs/history
```

---

## Execute Now

```http
POST /api/jobs/{id}/execute
```

---

# Angular Modules

---

## Administration

```text
Jobs

Schedules

Queue

History
```

---

## Monitoring

```text
Running Jobs

Job Statistics
```

---

# Testing Scenario

Create:

```text
Job

STOCK_REFRESH
```

---

Type:

```text
SCRIPT
```

---

Schedule:

```text
Every Minute
```

---

Script

```javascript
console.log(
   "Refresh Stock"
);
```

---

Wait One Minute.

---

Expected

```text
Job Queued

↓

Job Started

↓

Job Completed
```

---

Verify

```text
History
```

contains execution.

---

Verify

```text
Audit Event
```

created.

---

Verify

```text
SYSTEM User
```

executed job.

---

# End Of Week 15 Success Criteria

The project is successful if:

✅ Job Dictionary Exists

✅ Scheduling Rules Exist

✅ Scheduler Engine Exists

✅ Execution Engine Exists

✅ Job Queue Exists

✅ Job History Exists

✅ Administration Screens Exist

✅ Jobs Run Automatically

✅ Script Jobs Execute

✅ Audit Integration Exists

✅ Notification Integration Exists

✅ SYSTEM User Exists

---

# Architecture Status After Week 15

Completed:

```text
Metadata Dictionary

Runtime Engine

Objects

Functions

Windows

Screens

Menus

Security

Audit

Workflow Engine

Notification Engine

Action Engine

Script Engine

Entry Point Engine

Scheduler Engine
```

Remaining:

```text
Monitoring Dashboard

Reporting Engine

Document Generation

Advanced Integrations

KPI Engine

Analytics

Business Intelligence
```

---

# Expected Demo

Create:

```text
Scheduled Job

STOCK_REFRESH
```

---

Define:

```text
Every Minute
```

---

Activate.

---

Observe:

```text
Queue

↓

Execution

↓

Success
```

---

Open:

```text
History
```

and see execution details.

---

Open:

```text
Audit
```

and see scheduler events.

---

Open:

```text
Notifications
```

and receive failure alerts if job execution fails.

---

At the end of Week 15, the ERP evolves from a user-driven platform into an autonomous platform capable of executing scheduled business processes, maintenance tasks, and automation workflows without human intervention.