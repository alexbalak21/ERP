# ERP Platform
## Week 14 - Notification Engine, Messaging & Event Communication Framework

Version: 1.0

---

# Week Objective

At the end of Week 13, the platform supports:

```text
Workflow Engine

Workflow Definitions

Workflow Instances

Workflow Tasks

Task Assignment

Approvals

Workflow History

Workflow Monitoring
```

The ERP can now manage:

```text
Business Processes
```

However, a critical capability is still missing.

Users must actively check:

```text
Tasks

Approvals

Errors

Events
```

The platform does not proactively communicate.

---

# Main Problem

Current Workflow

```text
Purchase Request Created

↓

Task Assigned

↓

Manager Must Discover It
```

There is no notification.

---

# Strategic Goal

Build a centralized communication engine.

The ERP must be capable of notifying users whenever important events occur.

---

# Business Examples

---

## Purchase Request

```text
Create Request

↓

Manager Receives Notification
```

---

## Approval

```text
Manager Approves

↓

Purchasing Receives Notification
```

---

## Workflow Rejection

```text
Request Rejected

↓

Creator Receives Notification
```

---

## Customer Creation

```text
Customer Created

↓

Sales Manager Notified
```

---

## Scheduled Job Failure

```text
Night Import Fails

↓

Administrator Notified
```

---

# Long-Term Vision

```text
Action

↓

Entry Point

↓

Workflow

↓

Notification

↓

User
```

Notifications become a first-class ERP concept.

---

# New Architecture

Before

```text
Workflow

↓

Database
```

After

```text
Workflow

↓

Notification Engine

↓

Delivery Channel

↓

User
```

---

# Week Deliverables

Implement:

```text
Notification Dictionary

Templates

Notification Engine

Notification Queue

Delivery Channels

User Inbox

Notification History
```

---

# New Components

---

## Notification Templates

Reusable messages.

---

## Notification Events

Trigger definitions.

---

## Notification Queue

Asynchronous delivery.

---

## Delivery Engine

Message processing.

---

## User Inbox

Internal ERP messages.

---

## Notification History

Tracking and audit.

---

# Day 1 - Notification Dictionary

---

# Goal

Create notification metadata.

---

# Create meta_notifications

```sql
CREATE TABLE meta_notifications
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    category VARCHAR(100),

    active BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Categories

```text
WORKFLOW

SECURITY

SYSTEM

BUSINESS
```

---

# Examples

```text
TASK_ASSIGNED

TASK_APPROVED

TASK_REJECTED

ACCESS_DENIED

IMPORT_FAILED
```

---

# Deliverable

Notification Dictionary exists.

---

# Day 2 - Template Engine

---

# Goal

Create reusable templates.

---

# Create notification_templates

```sql
CREATE TABLE notification_templates
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255),

    subject_template TEXT,

    body_template TEXT,

    active BOOLEAN
);
```

---

# Example

Subject

```text
Task Assigned
```

Body

```text
A task has been assigned to you.

Task: ${taskName}

Object: ${objectCode}

Reference: ${reference}
```

---

# Variables

Support:

```text
${user}

${object}

${record}

${workflow}

${task}
```

---

# Deliverable

Template Engine exists.

---

# Day 3 - User Inbox

---

# Goal

Create internal ERP messaging.

---

# Create user_notifications

```sql
CREATE TABLE user_notifications
(
    id UUID PRIMARY KEY,

    user_id UUID,

    notification_code VARCHAR(100),

    subject TEXT,

    message TEXT,

    read_flag BOOLEAN,

    created_at TIMESTAMP
);
```

---

# Notification States

```text
UNREAD

READ

ARCHIVED
```

---

# Example

```text
Task Approval Required

Purchase Request #1256

Waiting for your approval.
```

---

# Deliverable

Internal Inbox.

---

# Day 4 - Notification Engine

---

# Goal

Generate notifications automatically.

---

# Create

```java
NotificationEngine
```

---

# Responsibilities

```text
Receive Event

Resolve Template

Generate Message

Create Delivery Tasks
```

---

# Runtime Flow

```text
Workflow Event

↓

Notification Engine

↓

Template Engine

↓

Notification Queue
```

---

# Deliverable

Notification Runtime.

---

# Day 5 - Delivery Channels

---

# Goal

Support multiple channels.

---

# Create notification_channels

```sql
CREATE TABLE notification_channels
(
    id UUID PRIMARY KEY,

    code VARCHAR(100),

    label VARCHAR(255)
);
```

---

# Channels

Version 1

```text
IN_APP
```

---

# Future

```text
EMAIL

SMS

TEAMS

SLACK

WEBHOOK
```

---

# Deliverable

Multi-channel architecture.

---

# Day 6 - Workflow Integration

---

# Goal

Connect Workflow Engine and Notification Engine.

---

# Events

---

## Task Assigned

```text
Create Notification
```

---

## Task Approved

```text
Create Notification
```

---

## Task Rejected

```text
Create Notification
```

---

## Workflow Completed

```text
Create Notification
```

---

# Example

```text
Purchase Request

↓

Manager Approval

↓

Notification Sent
```

---

# Deliverable

Workflow Notifications.

---

# Day 7 - Notification Center UI

---

# Goal

Provide user-facing notification screens.

---

# Angular Pages

```text
Notifications

Inbox

Notification History
```

---

# Notification Center

Display:

```text
Unread Count

Recent Notifications

Action Required
```

---

# Inbox

Display:

```text
Subject

Date

Status
```

---

# Notification Detail

Display:

```text
Subject

Body

Related Object
```

---

# Deliverable

Notification Center.

---

# Notification Runtime Flow

Example

---

Customer Approval Workflow

```text
Customer Created

↓

Workflow Started

↓

Task Assigned

↓

Notification Created

↓

Inbox Updated
```

---

Manager Opens ERP

```text
Notifications (1)
```

---

Manager Clicks

```text
Customer Approval Required
```

---

Task Opens.

---

# Notification Queue

---

# Goal

Introduce asynchronous processing.

---

# Create notification_queue

```sql
CREATE TABLE notification_queue
(
    id UUID PRIMARY KEY,

    notification_id UUID,

    channel_code VARCHAR(50),

    status VARCHAR(50),

    created_at TIMESTAMP,

    processed_at TIMESTAMP
);
```

---

# Status

```text
PENDING

PROCESSING

COMPLETED

FAILED
```

---

# Deliverable

Queue architecture.

---

# Backend APIs

---

## Notifications

```http
GET /api/notifications

POST /api/notifications
```

---

## User Inbox

```http
GET /api/notifications/inbox
```

---

## Mark As Read

```http
PUT /api/notifications/{id}/read
```

---

## Notification History

```http
GET /api/notifications/history
```

---

# Angular Modules

---

## Personal Workspace

```text
Notifications

Inbox
```

---

## Administration

```text
Templates

Channels

Notification Monitoring
```

---

# Notification Security

---

# Rules

Users can only see:

```text
Own Notifications
```

---

Administrators can see:

```text
All Notifications
```

---

# Integration Matrix

| Component | Notifications |
|------------|------------|
| Workflow | ✅ |
| Actions | ✅ |
| Scripts | ✅ |
| Entry Points | ✅ |
| Security | ✅ |
| Scheduler | Future |
| Reports | Future |

---

# Future Extensions

---

## Email Delivery

SMTP Integration

```text
Mailhog (Development)

Microsoft 365

Google Workspace

SMTP Relay
```

---

## Teams Integration

```text
Microsoft Teams Webhook
```

---

## Slack Integration

```text
Slack Webhook
```

---

## Mobile Push

Future.

---

# Testing Scenario

Create Workflow:

```text
Customer Approval
```

---

Create Customer.

---

Expected:

```text
Workflow Starts

↓

Task Assigned

↓

Notification Generated

↓

Inbox Updated
```

---

Manager Logs In.

---

Notification Badge:

```text
1
```

---

Open Notification.

---

Open Task.

---

Approve.

---

Expected:

```text
Notification Sent To Creator
```

---

Workflow Completes.

---

Notification:

```text
Customer Approved
```

generated.

---

# End Of Week 14 Success Criteria

The project is successful if:

✅ Notification Dictionary Exists

✅ Template Engine Exists

✅ User Inbox Exists

✅ Notification Queue Exists

✅ Delivery Engine Exists

✅ Workflow Integration Exists

✅ Notification Center Exists

✅ Read/Unread Tracking Exists

✅ Notification History Exists

✅ Administration Screens Exist

---

# Architecture Status After Week 14

Completed:

```text
Metadata Dictionary

Database Generator

Runtime Engine

Functions

Objects

Windows

Screens

Menus

Security

Audit

Action Engine

Script Engine

Entry Point Engine

Workflow Engine

Notification Engine
```

Remaining:

```text
Scheduler

Background Jobs

Batch Processing

Reporting

Dashboards

Business Intelligence
```

---

# Expected Demo

Create Customer.

---

Workflow Starts.

---

Approval Task Created.

---

Manager Receives Notification.

---

Notification Badge Updates.

---

Manager Opens Task.

---

Approves.

---

Creator Receives Notification.

---

Workflow Completes.

---

History Available.

---

At the end of Week 14, the ERP evolves from a workflow-driven system into a communication-enabled platform that can actively inform users, distribute tasks, and support real business collaboration.