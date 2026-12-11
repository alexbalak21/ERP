# ERP Platform
## Week 9 - Authentication, Identity & Security Foundation

Version: 1.0

---

# Week Objective

At the end of Week 8, the ERP platform supports:

```text
Dictionary

Tables
Fields
Relations
Indexes

Objects

Windows
Screens

Menus
Functions

CRUD Engine

Dynamic Forms

Dynamic Grids

Action Engine

Script Engine

Entry Point Engine
```

The platform is now technically usable.

However, there is still a critical missing capability:

```text
Anyone can access everything.
```

There is:

```text
No Users

No Authentication

No Sessions

No Identity

No Security
```

This is unacceptable for a real ERP.

Week 9 establishes the security foundation on which the entire future platform will rely.

---

# Strategic Goal

Introduce identity into the platform.

Before Week 9:

```text
System Executes
```

After Week 9:

```text
User Executes
```

This distinction is critical.

---

# Long-Term Vision

Future runtime:

```text
User

↓

Authentication

↓

Authorization

↓

Function

↓

Object

↓

Action

↓

Entry Point

↓

Script

↓

Database
```

Week 9 introduces:

```text
Authentication

Identity

Session Management
```

---

# What Week 9 Does NOT Include

Not yet:

```text
Role Permissions

Object Permissions

Menu Security

Field Security
```

These are introduced in:

```text
Week 10
Week 11
```

---

# Week 9 Focus

Only:

```text
Identity

Authentication

Session Context
```

---

# New Components

---

## Identity Provider

Keycloak

---

## User Directory

Internal User Repository

---

## Authentication Layer

Spring Security

---

## Session Management

JWT + Refresh Token

---

## User Context

Runtime User Context

---

## Login UI

Authentication Screens

---

# Why Keycloak?

Avoid building authentication from scratch.

Keycloak provides:

```text
OIDC

OAuth2

LDAP

Active Directory

Single Sign-On

Multi-Factor Authentication
```

Future-proof architecture.

---

# Architecture Overview

Before

```text
Angular

↓

Spring Boot

↓

PostgreSQL
```

After

```text
Angular

↓

Keycloak

↓

Spring Boot

↓

PostgreSQL
```

---

# Authentication Flow

```text
Open Application

↓

Login

↓

Keycloak

↓

Access Token

↓

Angular

↓

Spring Boot

↓

Verify Token

↓

Authorize Request
```

---

# Day 1 - Identity Architecture

---

# Goal

Create authentication architecture.

---

# Infrastructure

Add:

```text
Keycloak
```

to docker environment.

---

# Docker

Add service:

```yaml
keycloak:
```

using:

```text
Keycloak Latest Stable Version
```

---

# Create Realm

```text
ERP
```

---

# Create Client

```text
erp-ui
```

---

# Create Client

```text
erp-api
```

---

# Deliverable

Keycloak environment running.

---

# Day 2 - User Model

---

# Goal

Introduce ERP users.

---

# Create users table

```sql
CREATE TABLE users
(
    id UUID PRIMARY KEY,

    username VARCHAR(100),

    email VARCHAR(255),

    first_name VARCHAR(255),

    last_name VARCHAR(255),

    active BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

# Purpose

ERP-level user information.

---

# Difference

Keycloak stores:

```text
Authentication
```

ERP stores:

```text
Business User Data
```

---

# Future

User preferences.

User dashboards.

User favorites.

User settings.

---

# Deliverable

ERP User Table exists.

---

# Day 3 - Spring Security Integration

---

# Goal

Secure backend APIs.

---

# Dependencies

Add:

```xml
spring-boot-starter-security

spring-boot-starter-oauth2-resource-server
```

---

# Configure JWT

Validate:

```text
Keycloak Access Token
```

---

# Create Security Configuration

```java
SecurityConfig
```

---

# Public APIs

Allow:

```text
Swagger

Health

Login Endpoints
```

---

# Protect

```text
/api/*
```

---

# Testing

Without token:

```http
401 Unauthorized
```

---

With valid token:

```http
200 OK
```

---

# Deliverable

API Security Enabled.

---

# Day 4 - Angular Authentication

---

# Goal

Authenticate users.

---

# Package

Install:

```bash
npm install keycloak-angular
```

---

# Create Auth Module

```text
Authentication
```

---

# Create Auth Service

```typescript
AuthService
```

---

# Features

```text
Login

Logout

Refresh Token

Current User
```

---

# Route Protection

Use:

```text
Auth Guard
```

---

# Example

Unauthorized user:

```text
Redirect Login
```

---

# Deliverable

Frontend Authentication Working.

---

# Day 5 - User Context

---

# Goal

Create runtime user context.

---

# Create

```java
UserContext
```

---

# Available Data

```java
UserId

Username

Email

Roles

SessionId
```

---

# Runtime Integration

Actions

Scripts

Entry Points

will access:

```java
currentUser
```

---

# Example

Script:

```javascript
user.username
```

returns:

```text
ADMIN
```

---

# Future Support

```javascript
user.email

user.roles
```

---

# Deliverable

Runtime User Context.

---

# Day 6 - Session Management

---

# Goal

Track user sessions.

---

# Create user_sessions

```sql
CREATE TABLE user_sessions
(
    id UUID PRIMARY KEY,

    user_id UUID,

    login_time TIMESTAMP,

    last_activity TIMESTAMP,

    logout_time TIMESTAMP,

    session_status VARCHAR(50)
);
```

---

# Status

```text
ACTIVE

EXPIRED

LOGGED_OUT
```

---

# Features

Track:

```text
Who logged in

When

Current sessions
```

---

# Future

Week 15+:

```text
Disconnect User

Force Logout

Session Monitoring
```

---

# Deliverable

ERP Session Tracking.

---

# Day 7 - Administration Screens

---

# Goal

Manage users and sessions.

---

# Create Administration Module

```text
Administration
```

---

# Create Pages

```text
Users

Sessions
```

---

# Users Screen

Display:

```text
Username

Email

Status
```

---

# Sessions Screen

Display:

```text
User

Login Time

Last Activity

Status
```

---

# Future

Buttons:

```text
Force Logout
```

---

# Deliverable

Identity Administration Console.

---

# Backend APIs

---

## Current User

```http
GET /api/auth/me
```

---

## Sessions

```http
GET /api/admin/sessions
```

---

## Users

```http
GET /api/admin/users
```

---

# Angular Modules

---

## Authentication

```text
Login

Logout

Profile
```

---

## Administration

```text
Users

Sessions
```

---

# Runtime Changes

Before Week 9

```text
Anonymous System
```

---

After Week 9

```text
Authenticated Platform
```

---

# Script Engine Integration

Scripts now access:

```javascript
user.username
```

---

Example

```javascript
console.log(
   user.username
);
```

---

# Entry Point Integration

Context now includes:

```text
Current User

Current Session
```

---

# Testing Scenario

Create User

```text
ADMIN
```

---

Login

```text
Username

Password
```

---

Receive

```text
JWT Token
```

---

Open:

```text
Customers
```

---

Verify:

```text
Current User Context
```

contains:

```text
ADMIN
```

---

Open:

```text
User Sessions
```

---

Verify:

```text
Session Recorded
```

---

# End Of Week 9 Success Criteria

The project is successful if:

✅ Keycloak Running

✅ Realm Configured

✅ Client Configured

✅ Users Table Exists

✅ Spring Security Enabled

✅ JWT Validation Enabled

✅ Angular Authentication Works

✅ Login Works

✅ Logout Works

✅ Session Tracking Works

✅ User Context Exists

✅ Runtime User Context Available

✅ Administration Screens Exist

---

# Architecture Status After Week 9

Completed:

```text
Metadata Dictionary

Database Generator

Dynamic Runtime

Objects

Functions

Windows

Screens

Menus

Action Engine

Script Engine

Entry Points

Authentication

Identity

Session Management
```

Remaining:

```text
Authorization

Role Management

Permissions

Audit

Workflow

Reporting

Scheduler

Dashboards
```

---

# Expected Demo

Start Application.

---

User:

```text
ADMIN
```

logs in.

---

JWT issued.

---

User opens:

```text
Sales

↓

Customers
```

---

Runtime Context contains:

```text
Current User

Current Session
```

---

Administration shows:

```text
Connected Users

Active Sessions
```

---

Logout.

---

Session updated.

---

At the end of Week 9, the platform transitions from an anonymous runtime engine into a secure, identity-aware ERP platform ready for authorization and permission management.