# ERP Platform
## Week 1 - Foundation & Metadata Dictionary

**Goal:** Build the first working version of the ERP Development Platform.

At the end of Week 1, the application should allow a user to:

- Create a table definition
- Create field definitions
- View the dictionary
- Store metadata in PostgreSQL
- Manage metadata through Angular
- Expose REST APIs from Spring Boot

No business tables should be generated yet.

No dynamic forms.

No customers.

No orders.

Only the metadata engine.

---

# Week 1 Deliverables

## Backend

Spring Boot project running with:

- PostgreSQL connection
- JPA/Hibernate
- Flyway
- Swagger/OpenAPI

---

## Frontend

Angular application running with:

- Angular Material
- Basic layout
- Routing
- Dictionary pages

---

## Database

Metadata schema created:

```text
meta_tables
meta_fields
```

---

## Functional Result

User can:

```text
Create Table CUSTOMER
```

and then:

```text
Create Field CODE
Create Field NAME
Create Field EMAIL
```

and see everything in the dictionary.

---

# Day 1 : Environment Setup

## Create Git Repository

```text
erp-platform
```

Structure:

```text
erp-platform
│
├── backend
├── frontend
├── database
├── docs
└── docker
```

---

## Create Spring Boot Project

Dependencies:

```text
Spring Web
Spring Data JPA
PostgreSQL Driver
Flyway
Validation
Lombok
Springdoc OpenAPI
```

Java:

```text
Java 21
```

Package:

```text
com.erp.platform
```

---

## Create Angular Project

```bash
ng new frontend
```

Options:

```text
Routing = Yes

Styles = SCSS
```

---

## Install Angular Material

```bash
ng add @angular/material
```

Theme:

```text
Azure Blue
```

---

## Create PostgreSQL

Docker compose:

```yaml
version: '3.8'

services:

  postgres:

    image: postgres:17

    environment:
      POSTGRES_DB: erp
      POSTGRES_USER: erp
      POSTGRES_PASSWORD: erp

    ports:
      - "5432:5432"
```

---

# Day 2 : Database Foundation

## Create Metadata Schema

Create Flyway migration:

```text
V1__metadata.sql
```

---

## Create meta_tables

```sql
CREATE TABLE meta_tables
(
    id UUID PRIMARY KEY,

    code VARCHAR(50) UNIQUE NOT NULL,

    label VARCHAR(255),

    description TEXT,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

## Create meta_fields

```sql
CREATE TABLE meta_fields
(
    id UUID PRIMARY KEY,

    table_id UUID NOT NULL,

    code VARCHAR(50) NOT NULL,

    label VARCHAR(255),

    field_type VARCHAR(50),

    field_length INTEGER,

    mandatory BOOLEAN,

    default_value TEXT,

    created_at TIMESTAMP,

    updated_at TIMESTAMP,

    CONSTRAINT fk_meta_fields_table
        FOREIGN KEY(table_id)
        REFERENCES meta_tables(id)
);
```

---

## Supported Types (MVP)

```text
STRING

TEXT

INTEGER

DECIMAL

BOOLEAN

DATE

DATETIME
```

---

# Day 3 : Backend Metadata API

## Create Entity

```text
MetaTable
```

---

### Fields

```java
UUID id

String code

String label

String description
```

---

## Create Entity

```text
MetaField
```

---

### Fields

```java
UUID id

UUID tableId

String code

String label

String fieldType

Integer fieldLength

Boolean mandatory
```

---

## Repositories

Create:

```java
MetaTableRepository

MetaFieldRepository
```

---

## Services

Create:

```java
MetaTableService

MetaFieldService
```

---

## Controllers

Create:

```java
MetaTableController

MetaFieldController
```

---

## Endpoints

### Tables

```http
GET /api/meta/tables

GET /api/meta/tables/{id}

POST /api/meta/tables

PUT /api/meta/tables/{id}

DELETE /api/meta/tables/{id}
```

---

### Fields

```http
GET /api/meta/fields

GET /api/meta/fields/{id}

POST /api/meta/fields

PUT /api/meta/fields/{id}

DELETE /api/meta/fields/{id}
```

---

# Day 4 : Angular Foundation

## Create Layout

```text
ERP Platform
```

Navigation:

```text
Dictionary
```

---

## Create Routes

```text
/dashboard

/dictionary/tables

/dictionary/fields
```

---

## Create Components

```text
TableListComponent

TableEditComponent

FieldListComponent

FieldEditComponent
```

---

# Day 5 : Dictionary UI

## Tables Page

Columns:

```text
Code

Label

Description
```

---

Buttons:

```text
Create

Edit

Delete
```

---

## Fields Page

Columns:

```text
Table

Code

Type

Length

Required
```

---

Buttons:

```text
Create

Edit

Delete
```

---

# Day 6 : Validation and UX

## Backend Validation

Table:

```text
Code Required

Code Unique
```

---

Field:

```text
Field Required

Type Required
```

---

## Frontend Validation

Display errors before submit.

Example:

```text
Code is required

Field type is required
```

---

# Day 7 : Polish & Demonstration

## Swagger

Verify:

```text
/api/meta/tables

/api/meta/fields
```

available.

---

## Database Validation

Verify:

```sql
SELECT * FROM meta_tables;

SELECT * FROM meta_fields;
```

works correctly.

---

## Demo Scenario

Create:

```text
CUSTOMER
```

Table.

---

Create fields:

```text
CODE

NAME

EMAIL
```

---

View them in:

```text
Dictionary > Tables

Dictionary > Fields
```

---

# End of Week 1 Success Criteria

The project is successful if:

✅ Spring Boot starts successfully

✅ PostgreSQL is connected

✅ Flyway migrations execute

✅ Metadata tables exist

✅ REST APIs work

✅ Angular application works

✅ User can create tables

✅ User can create fields

✅ User can list metadata

✅ Metadata is persisted in PostgreSQL

---

# Week 2 Preview

Objectives:

- Add Relations
- Add Indexes
- Add Objects
- Add Publish Button
- Generate Physical PostgreSQL Tables

Expected Demo:

```text
Dictionary

    CUSTOMER
        ↓
    CODE
    NAME
    EMAIL

        ↓

Publish

        ↓

PostgreSQL Table Created
```

This is the moment the ERP starts behaving like a real Sage X3-style development platform.