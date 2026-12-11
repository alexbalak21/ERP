# ERP Platform
## Week 2 - Relations, Indexes, Objects & Physical Database Generation

Version: 1.0

---

# Week Objective

During Week 1 we created:

```text
Dictionary
 ├ Tables
 └ Fields
```

The ERP is now capable of describing metadata.

However, metadata currently has no effect on the real database.

The goal of Week 2 is to make metadata executable.

At the end of Week 2 the ERP must be capable of:

```text
Create Table
Create Fields
Create Relations
Create Indexes
Create Object

↓

Publish

↓

Generate Physical PostgreSQL Tables
```

This is the first time the ERP starts behaving like Sage X3.

---

# Main Deliverable

The following workflow must work:

```text
Dictionary

CUSTOMER

Fields:
- CODE
- NAME
- EMAIL

Object:
- CUSTOMER

Publish

↓

PostgreSQL

customer
```

created automatically.

---

# Philosophy

We are NOT generating screens yet.

We are NOT generating forms yet.

We are NOT generating business logic yet.

We are building the equivalent of:

```text
Sage X3
    ↓
Table Dictionary
    ↓
Field Dictionary
    ↓
Index Dictionary
    ↓
Object Dictionary
```

---

# Week Architecture

New Entities:

```text
MetaRelation
MetaIndex
MetaIndexField
MetaObject
MetaPublication
```

New Services:

```text
SchemaGeneratorService

PublishService

DatabaseInspectorService
```

---

# Day 1 : Relations

---

# Goal

Create relationships between metadata tables.

Equivalent:

```text
ARELATION
```

in Sage X3.

---

## Create MetaRelation

```sql
CREATE TABLE meta_relations
(
    id UUID PRIMARY KEY,

    source_table_id UUID NOT NULL,

    source_field_id UUID NOT NULL,

    target_table_id UUID NOT NULL,

    target_field_id UUID NOT NULL,

    relation_type VARCHAR(30),

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

## Supported Relation Types

```text
ONE_TO_ONE

ONE_TO_MANY

MANY_TO_ONE

MANY_TO_MANY
```

For MVP:

```text
MANY_TO_ONE
```

is sufficient.

---

## Example

```text
CUSTOMER

COUNTRY_CODE
```

points to:

```text
COUNTRY

CODE
```

---

## REST API

```http
GET /api/meta/relations

POST /api/meta/relations

PUT /api/meta/relations/{id}

DELETE /api/meta/relations/{id}
```

---

## Angular Screen

Menu:

```text
Dictionary
   Relations
```

Grid:

```text
Source Table

Source Field

Target Table

Target Field

Relation Type
```

---

# Day 2 : Indexes

---

# Goal

Allow administrators to define indexes.

Equivalent:

```text
ATABIND
```

in Sage X3.

---

## Create MetaIndex

```sql
CREATE TABLE meta_indexes
(
    id UUID PRIMARY KEY,

    table_id UUID NOT NULL,

    name VARCHAR(100),

    unique_flag BOOLEAN,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

## MetaIndexField

```sql
CREATE TABLE meta_index_fields
(
    id UUID PRIMARY KEY,

    index_id UUID NOT NULL,

    field_id UUID NOT NULL,

    sequence_order INTEGER
);
```

---

## Examples

Unique Customer Code:

```text
UK_CUSTOMER_CODE

CODE
```

---

Composite Index:

```text
IDX_CUSTOMER_SEARCH

NAME
CITY
```

---

## API

```http
GET /api/meta/indexes

POST /api/meta/indexes

PUT /api/meta/indexes/{id}

DELETE /api/meta/indexes/{id}
```

---

## Angular Screen

```text
Dictionary
    Indexes
```

with:

```text
Create Index

Add Fields

Unique Flag
```

---

# Day 3 : Object Engine

---

# Goal

Create the first version of Object metadata.

Equivalent:

```text
Object Dictionary
```

in Sage X3.

---

# Why Objects Matter

Objects are the heart of Sage X3.

An Object controls:

```text
Read

Create

Update

Delete

Duplicate

Import

Export
```

---

## Create MetaObject

```sql
CREATE TABLE meta_objects
(
    id UUID PRIMARY KEY,

    code VARCHAR(50),

    label VARCHAR(255),

    main_table_id UUID NOT NULL,

    created_at TIMESTAMP,

    updated_at TIMESTAMP
);
```

---

## Example

```text
CUSTOMER
```

linked to:

```text
CUSTOMER TABLE
```

---

## API

```http
GET /api/meta/objects

POST /api/meta/objects

PUT /api/meta/objects/{id}

DELETE /api/meta/objects/{id}
```

---

## Angular Screen

```text
Dictionary
    Objects
```

Columns:

```text
Code

Label

Main Table
```

---

# Day 4 : Publication Framework

---

# Goal

Prepare the ERP to transform metadata into physical structures.

This is the beginning of the Runtime Engine.

---

## Create Publication Status

Add to meta_tables:

```sql
publication_status
```

Values:

```text
DRAFT

PUBLISHED

ERROR
```

---

## Create MetaPublication

```sql
CREATE TABLE meta_publications
(
    id UUID PRIMARY KEY,

    table_id UUID,

    publication_date TIMESTAMP,

    publication_status VARCHAR(50),

    publication_log TEXT
);
```

---

# Publish Process

```text
User Clicks Publish

↓

Metadata Validation

↓

Generate SQL

↓

Execute SQL

↓

Update Status
```

---

# Day 5 : Schema Generator

---

# Goal

Generate PostgreSQL tables automatically.

This is the most important deliverable of Week 2.

---

## Create Service

```java
SchemaGeneratorService
```

Methods:

```java
generateCreateTable()

generateColumns()

generateIndexes()

generateRelations()
```

---

# Example

Metadata:

```text
CUSTOMER

CODE STRING(20)

NAME STRING(80)

EMAIL STRING(255)
```

Generated SQL:

```sql
CREATE TABLE customer
(
    id UUID PRIMARY KEY,

    code VARCHAR(20),

    name VARCHAR(80),

    email VARCHAR(255)
);
```

---

## Field Type Mapping

Metadata:

```text
STRING
```

SQL:

```sql
VARCHAR(n)
```

---

Metadata:

```text
TEXT
```

SQL:

```sql
TEXT
```

---

Metadata:

```text
INTEGER
```

SQL:

```sql
INTEGER
```

---

Metadata:

```text
BOOLEAN
```

SQL:

```sql
BOOLEAN
```

---

Metadata:

```text
DATE
```

SQL:

```sql
DATE
```

---

Metadata:

```text
DATETIME
```

SQL:

```sql
TIMESTAMP
```

---

# Day 6 : Publish Button

---

# Backend Endpoint

```http
POST /api/publish/object/{id}
```

---

# Process

```text
Load Object

↓

Get Main Table

↓

Get Fields

↓

Generate SQL

↓

Execute SQL

↓

Store Publication Result
```

---

## Angular

Object Page:

```text
Publish Button
```

Action:

```text
Publish CUSTOMER
```

---

# Day 7 : Validation & Demonstration

---

# Verify Metadata

Create:

```text
Table:
CUSTOMER
```

---

Fields:

```text
CODE

NAME

EMAIL

ACTIVE
```

---

Index:

```text
UK_CUSTOMER_CODE
```

---

Object:

```text
CUSTOMER
```

---

Publish:

```text
SUCCESS
```

---

Verify PostgreSQL

Expected:

```sql
SELECT *
FROM information_schema.tables;
```

returns:

```text
customer
```

---

Verify Columns

Expected:

```text
id

code

name

email

active
```

---

Verify Index

Expected:

```text
UK_CUSTOMER_CODE
```

exists.

---

# End Of Week 2 Success Criteria

The project is successful if:

✅ Relations can be defined

✅ Indexes can be defined

✅ Objects can be created

✅ Publish framework exists

✅ Publish button exists

✅ PostgreSQL tables are generated automatically

✅ PostgreSQL indexes are generated automatically

✅ Metadata status is tracked

✅ Publication logs are stored

✅ No custom SQL scripts are required

---

# Expected Demo At End Of Week 2

Demonstrate:

```text
Dictionary
     ↓

Create CUSTOMER

     ↓

Add Fields

     ↓

Add Index

     ↓

Create Object

     ↓

Publish

     ↓

PostgreSQL Table Created
```

Result:

The ERP now behaves like a very small version of the Sage X3 Development Platform.

You have moved from a passive dictionary to an active metadata engine capable of generating a physical database structure.