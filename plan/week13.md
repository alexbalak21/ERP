# ERP Platform
## Week 13 - Workflow Engine Foundation & Business Process Automation

Version: 1.0

---

# Week Objective

At the end of Week 12, the platform contains:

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

Roles

Permissions

Action Engine

Script Engine

Entry Point Engine

Audit Engine
```

The platform supports:

```text
Business Data

Security

Traceability

Customization
```

However, a critical ERP capability is still missing:

```text
Business Process Control
```

Today:

```text
User creates record

↓

Record saved
```

Nothing controls:

```text
Approvals

Validations

Decision Chains

Status Progression

Human Tasks
```

---

# Strategic Goal

Build the Workflow Engine.

The platform must become capable of orchestrating business processes.

---

# Long-Term Vision

The ERP must support processes such as:

```text
Purchase Request

↓

Manager Approval

↓

Financial Approval

↓

Purchase Order Creation

↓

Supplier Notification
```

without custom Java code.

---

# Why Week 13 Matters

Many ERP systems manage:

```text
Data
```

Only mature ERP systems manage:

```text
Business Processes
```

Week 13 introduces:

```text
Workflow Definitions

Workflow Execution

Workflow Tasks

Workflow History
```

---

# Business Examples

---

## Sales Order

```text
DRAFT

↓

SUBMITTED

↓

APPROVED

↓

READY_FOR_DELIVERY

↓

COMPLETED
```

---

## Purchase Request

```text
CREATED

↓

MANAGER APPROVAL

↓

PURCHASING VALIDATION

↓

ORDER CREATION
```

---

## New Customer

```text
CREATED

↓

SALES VALIDATION

↓

FINANCE VALIDATION

↓

ACTIVE
```

---

# New Architecture

Before

```text
User

↓

Save Data

↓

Database
```

After

```text
User

↓

Workflow

↓

Task

↓

Decision

↓

Process Transition

↓

Database
```

---

# Workflow Concepts

---

## Workflow Definition

Business process model.

---

## Workflow Instance

Running process.

---

## Workflow Step

Individual stage.

---

## Workflow Task

Action requiring human work.

---

## Workflow Decision

Approval or rejection.

---

## Workflow Transition

Move between steps.

---

## Workflow History

Traceability.

---

# New Components

---

## Meta Workflow

Workflow definition.

---

## Meta Workflow Step

Process stages.

---

## Meta Workflow Transition

Step connections.

---

## Workflow Runtime

Process execution.

---

## Workflow Task Manager

User assignments.

---

## Workflow History

Traceability.

---

# Day 1 - Workflow Dictionary

---

# Goal

Create workflow metadata.

---

# Create meta_workflows

```sql
CREATE TABLE meta_workflows
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    description TEXT,

    object_code VARCHAR(100),

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Examples

```text
PURCHASE_APPROVAL

CUSTOMER_VALIDATION

ORDER_APPROVAL
```

---

# Angular

Create:

```text
Development

↓

Workflows
```

---

# Deliverable

Workflow Dictionary exists.

---

# Day 2 - Workflow Steps

---

# Goal

Define process stages.

---

# Create meta_workflow_steps

```sql
CREATE TABLE meta_workflow_steps
(
    id UUID PRIMARY KEY,

    workflow_id UUID,

    code VARCHAR(100),

    label VARCHAR(255),

    step_type VARCHAR(50),

    sequence_order INTEGER,

    active BOOLEAN
);
```

---

# Step Types

```text
START

TASK

APPROVAL

SYSTEM

END
```

---

# Example

```text
PURCHASE_REQUEST

START

MANAGER_APPROVAL

PURCHASE_APPROVAL

END
```

---

# Deliverable

Workflow Steps defined.

---

# Day 3 - Workflow Transitions

---

# Goal

Connect workflow steps.

---

# Create meta_workflow_transitions

```sql
CREATE TABLE meta_workflow_transitions
(
    id UUID PRIMARY KEY,

    source_step_id UUID,

    target_step_id UUID,

    transition_code VARCHAR(100),

    transition_label VARCHAR(255)
);
```

---

# Example

```text
MANAGER_APPROVAL

↓

APPROVE

↓

PURCHASE_APPROVAL
```

---

```text
MANAGER_APPROVAL

↓

REJECT

↓

END
```

---

# Deliverable

Process Navigation defined.

---

# Day 4 - Workflow Runtime Engine

---

# Goal

Execute workflow definitions.

---

# Create workflow_instances

```sql
CREATE TABLE workflow_instances
(
    id UUID PRIMARY KEY,

    workflow_code VARCHAR(100),

    object_code VARCHAR(100),

    record_id VARCHAR(255),

    current_step VARCHAR(100),

    status VARCHAR(50),

    start_date TIMESTAMP
);
```

---

# Status

```text
RUNNING

COMPLETED

REJECTED

CANCELLED
```

---

# Runtime Service

Create:

```java
WorkflowEngine
```

---

# Responsibilities

```text
Start Process

Move Process

Complete Process

Cancel Process
```

---

# Deliverable

Workflow Runtime exists.

---

# Day 5 - Task Management

---

# Goal

Assign work to users.

---

# Create workflow_tasks

```sql
CREATE TABLE workflow_tasks
(
    id UUID PRIMARY KEY,

    workflow_instance_id UUID,

    assigned_user_id UUID,

    step_code VARCHAR(100),

    status VARCHAR(50),

    created_at TIMESTAMP,

    completed_at TIMESTAMP
);
```

---

# Status

```text
OPEN

IN_PROGRESS

COMPLETED

REJECTED
```

---

# Example

```text
Approve Purchase Request
```

assigned to:

```text
Manager
```

---

# Deliverable

Human Task Engine.

---

# Day 6 - Workflow Actions & Decisions

---

# Goal

Allow users to interact with workflows.

---

# Workflow Actions

```text
Approve

Reject

Cancel

Escalate
```

---

# Runtime Process

```text
Task

↓

Decision

↓

Transition

↓

Next Step
```

---

# Example

```text
Manager Approval

↓

APPROVE

↓

Purchasing Approval
```

---

# Example

```text
Manager Approval

↓

REJECT

↓

Workflow End
```

---

# Deliverable

Decision Engine.

---

# Day 7 - Workflow Administration

---

# Goal

Provide workflow monitoring.

---

# Angular Pages

```text
Workflows

Workflow Instances

Workflow Tasks

Workflow History
```

---

# Workflow Designer

MVP:

```text
Grid-Based Designer
```

Visual designer later.

---

# Instance Monitor

Display:

```text
Workflow

Object

Record

Current Step

Status
```

---

# Task Monitor

Display:

```text
Assigned User

Step

Status

Date
```

---

# Deliverable

Workflow Management Console.

---

# Workflow Runtime Flow

Example:

```text
Customer Creation

↓

Workflow Start

↓

Sales Approval

↓

Finance Approval

↓

Customer Activated
```

---

# Workflow History

Create:

```sql
workflow_history
```

---

# Store

```text
Step

User

Action

Date

Comments
```

---

# Example

```text
Sales Approval

Approved

JOHN

11/12/2026

Approved
```

---

# Workflow Integration

---

# Object Engine

Objects can start workflows.

---

Example:

```text
CUSTOMER

↓

AFTER_CREATE

↓

START WORKFLOW
```

---

# Action Engine

Actions trigger workflows.

---

Example

```text
AFTER_CREATE

↓

START CUSTOMER_APPROVAL
```

---

# Entry Point Engine

Scripts may:

```text
Start Workflow

Cancel Workflow

Move Workflow
```

---

# Audit Engine Integration

All transitions are audited.

---

Example

```text
Approval

User

Date

Decision
```

stored automatically.

---

# Backend APIs

---

## Workflow Definitions

```http
GET /api/workflows

POST /api/workflows
```

---

## Workflow Instances

```http
GET /api/workflows/instances
```

---

## Tasks

```http
GET /api/workflows/tasks
```

---

## Approve Task

```http
POST /api/workflows/tasks/{id}/approve
```

---

## Reject Task

```http
POST /api/workflows/tasks/{id}/reject
```

---

# Angular Modules

---

## Development

```text
Workflow Definitions

Workflow Steps

Workflow Transitions
```

---

## Operations

```text
My Tasks

Workflow Monitoring

Workflow History
```

---

# Technical Decisions

---

# State Machine Architecture

Model workflow as:

```text
State Machine
```

not:

```text
Hardcoded If Statements
```

---

# Future

Graphical Designer.

---

# Future

BPMN Import.

---

# Future

Workflow Templates.

---

# Future

Escalations.

---

# Future

Timers.

---

# Future

Notifications.

---

# Testing Scenario

---

Create Workflow

```text
CUSTOMER_APPROVAL
```

---

Steps

```text
START

↓

SALES_APPROVAL

↓

FINANCE_APPROVAL

↓

END
```

---

Create Customer.

---

Workflow Starts.

---

Task Assigned.

---

Sales User:

```text
Approve
```

---

Workflow moves.

---

Finance User:

```text
Approve
```

---

Workflow completes.

---

Confirm:

```text
Workflow History exists.
```

---

Confirm:

```text
Audit Entries exist.
```

---

# End Of Week 13 Success Criteria

The project is successful if:

✅ Workflow Dictionary exists

✅ Workflow Steps exist

✅ Workflow Transitions exist

✅ Workflow Runtime exists

✅ Task Management exists

✅ Approval Engine exists

✅ Workflow History exists

✅ Workflow Monitoring exists

✅ Object Integration exists

✅ Audit Integration exists

---

# Architecture Status After Week 13

Completed:

```text
Metadata Dictionary

Database Generator

Runtime Engine

Forms

Grids

Functions

Menus

Security

Audit

Action Engine

Script Engine

Entry Point Engine

Workflow Engine
```

Remaining:

```text
Notifications

Scheduler

Reporting

Dashboard Engine

BI Integration
```

---

# Expected Demo

Create:

```text
Customer Approval Workflow
```

---

Create Customer.

---

Workflow starts automatically.

---

Sales Approval Task created.

---

Approve.

---

Finance Approval Task created.

---

Approve.

---

Workflow completed.

---

Display:

```text
Workflow History

Task History

Audit Timeline
```

---

At the end of Week 13, the ERP evolves from a data-centric platform into a business-process platform capable of orchestrating approvals, validations, and multi-step workflows without custom code.