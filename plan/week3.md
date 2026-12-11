# ERP Platform
## Week 3 - Dynamic Runtime API Engine

Version: 1.0

---

# Week Objective

During Week 1, we built the metadata dictionary.

During Week 2, we built the publication engine capable of generating physical PostgreSQL structures.

At the beginning of Week 3, the ERP can:

```text
Create Table
Create Fields
Create Relations
Create Indexes
Create Object

Publish

↓

PostgreSQL Table Created
```

However, a generated table is still useless because there is no runtime.

The goal of Week 3 is to build the first version of the Runtime Engine.

For the first time, users will be able to create and manage actual business records.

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

Publish

↓

PostgreSQL Table Created

↓

POST /api/data/CUSTOMER

↓

Customer Created
```

No custom Java controller.

No custom Service.

No Entity class.

Everything generated dynamically.

---

# Philosophy

Most business applications are built like:

```text
Customer Entity
Customer Repository
Customer Service
Customer Controller
```

For every table.

That approach does not scale.

Our platform must work like this:

```text
Metadata
      ↓
Runtime Metadata Resolver
      ↓
Generic Data Engine
      ↓
Any Business Table
```

---

# What We Are Building

This week introduces:

```text
Data Runtime Layer
```

The Runtime Layer is the equivalent of:

```text
Object Supervisor
```

inside traditional ERP platforms.

---

# New Architecture

```text
Angular

    ↓

Generic Data API

    ↓

Runtime Engine

    ↓

Metadata Engine

    ↓

PostgreSQL
```

---

# New Components

---

## Generic Data Controller

```java
DataController
```

---

## Runtime Service

```java
RuntimeDataService
```

---

## Metadata Resolver

```java
MetadataResolverService
```

---

## Dynamic Query Service

```java
DynamicQueryService
```

---

## Data Validation Service

```java
DataValidationService
```

---

## Dynamic SQL Generator

```java
SqlGeneratorService
```

---

# Day 1 - Runtime Metadata Resolver

---

# Goal

The runtime must understand metadata.

Given:

```text
CUSTOMER
```

the system must be able to discover:

```text
Table Name

Fields

Primary Key

Relations

Indexes
```

---

# Create MetadataResolverService

Methods:

```java
getTable(String objectCode)

getFields(String objectCode)

getRelations(String objectCode)

getIndexes(String objectCode)
```

---

# Example

Input:

```text
CUSTOMER
```

Output:

```json
{
  "table":"customer",
  "fields":[
    {
      "code":"CODE",
      "type":"STRING"
    },
    {
      "code":"NAME",
      "type":"STRING"
    }
  ]
}
```

---

# Day 2 - Dynamic Data Query Engine

---

# Goal

Read records from any generated table.

---

# Create DynamicQueryService

Methods:

```java
findAll()

findById()

search()
```

---

# Example

Request:

```http
GET /api/data/CUSTOMER
```

Generated SQL:

```sql
SELECT *
FROM customer
```

---

# Example

Request:

```http
GET /api/data/CUSTOMER/{id}
```

Generated SQL:

```sql
SELECT *
FROM customer
WHERE id = ?
```

---

# Search Feature

Query:

```http
GET /api/data/CUSTOMER?search=optic
```

Generated SQL:

```sql
SELECT *
FROM customer
WHERE
     name ILIKE '%optic%'
```

---

# Deliverable

Read data from any table.

No dedicated repository.

---

# Day 3 - Dynamic Insert Engine

---

# Goal

Create records in any generated table.

---

# Endpoint

```http
POST /api/data/{object}
```

---

# Example

```http
POST /api/data/CUSTOMER
```

Payload:

```json
{
   "CODE":"C001",
   "NAME":"Customer One",
   "EMAIL":"customer@test.com"
}
```

---

# Runtime Process

```text
Resolve Metadata

↓

Validate Fields

↓

Generate SQL

↓

Execute Insert

↓

Return Result
```

---

# Generated SQL

```sql
INSERT INTO customer
(
   code,
   name,
   email
)
VALUES
(
   ?,
   ?,
   ?
)
```

---

# Deliverable

Create records dynamically.

---

# Day 4 - Dynamic Update Engine

---

# Goal

Modify records.

---

# Endpoint

```http
PUT /api/data/{object}/{id}
```

---

# Example

```http
PUT /api/data/CUSTOMER/10
```

Payload:

```json
{
   "NAME":"Updated Customer"
}
```

Generated SQL:

```sql
UPDATE customer
SET
    name=?
WHERE id=?
```

---

# Deliverable

Update records dynamically.

---

# Day 5 - Dynamic Delete Engine

---

# Goal

Delete records.

---

# Endpoint

```http
DELETE /api/data/{object}/{id}
```

---

# Example

```http
DELETE /api/data/CUSTOMER/10
```

Generated SQL:

```sql
DELETE
FROM customer
WHERE id=?
```

---

# Deliverable

Delete records dynamically.

---

# Day 6 - Runtime Validation Engine

---

# Goal

Apply metadata validations.

---

# Required Rules

Validate:

```text
Mandatory Fields

Maximum Length

Data Type

Unique Fields
```

---

# Mandatory Example

Field:

```text
CODE
```

Required.

Payload:

```json
{
   "NAME":"ABC"
}
```

Result:

```json
{
   "error":"Field CODE is required"
}
```

---

# Length Example

Field:

```text
CODE

length=5
```

Payload:

```json
{
   "CODE":"ABCDEFGHI"
}
```

Error:

```json
{
   "error":"Maximum length exceeded"
}
```

---

# Deliverable

Metadata-driven validation.

---

# Day 7 - Dynamic Object Browser

---

# Goal

Prepare Angular for dynamic forms next week.

---

# Create Generic Browse Screen

Path:

```text
/data/CUSTOMER
```

---

# Runtime Process

Angular requests:

```http
GET /api/runtime/object/CUSTOMER
```

Response:

```json
{
   "object":"CUSTOMER",
   "fields":[
      {
         "code":"CODE"
      },
      {
         "code":"NAME"
      }
   ]
}
```

---

# Grid Screen

Generate columns automatically.

Display:

```text
Code

Name

Email
```

without custom Angular code.

---

# Deliverable

First dynamic object browser.

---

# New REST APIs

---

## Read

```http
GET /api/data/{object}
```

---

## Read By ID

```http
GET /api/data/{object}/{id}
```

---

## Create

```http
POST /api/data/{object}
```

---

## Update

```http
PUT /api/data/{object}/{id}
```

---

## Delete

```http
DELETE /api/data/{object}/{id}
```

---

## Metadata

```http
GET /api/runtime/object/{object}
```

---

# Technical Decisions

---

## Avoid JPA Entities

Do NOT generate:

```java
CustomerEntity
```

---

Do NOT generate:

```java
CustomerRepository
```

---

Do NOT generate:

```java
CustomerService
```

---

Everything must be runtime-driven.

Use:

```java
JdbcTemplate
```

or

```java
NamedParameterJdbcTemplate
```

---

Reason:

Future:

```text
Thousands of generated tables
```

must work without code generation.

---

# Database Enhancements

Add system columns automatically to every generated table.

---

## Standard Columns

```sql
id UUID PRIMARY KEY

created_at TIMESTAMP

updated_at TIMESTAMP

created_by VARCHAR(100)

updated_by VARCHAR(100)
```

---

# Deliverable Example

Generated Table:

```sql
CREATE TABLE customer
(
   id UUID PRIMARY KEY,

   code VARCHAR(20),

   name VARCHAR(100),

   email VARCHAR(255),

   created_at TIMESTAMP,

   updated_at TIMESTAMP,

   created_by VARCHAR(100),

   updated_by VARCHAR(100)
);
```

---

# Testing

Create:

```text
CUSTOMER
```

---

Fields:

```text
CODE
NAME
EMAIL
```

---

Publish.

---

Test:

```http
POST

/api/data/CUSTOMER
```

---

Create:

```json
{
  "CODE":"C001",
  "NAME":"FIRST CUSTOMER",
  "EMAIL":"admin@test.com"
}
```

---

Verify:

```http
GET

/api/data/CUSTOMER
```

returns:

```json
[
   {
      "CODE":"C001",
      "NAME":"FIRST CUSTOMER"
   }
]
```

---

# End Of Week 3 Success Criteria

The project is successful if:

✅ Metadata Resolver works

✅ Runtime Engine works

✅ Generic CRUD API works

✅ Dynamic SQL generation works

✅ Dynamic Validation works

✅ No generated Java classes exist

✅ No generated Repositories exist

✅ Any metadata table can be queried

✅ Any metadata table can be updated

✅ Records can be created dynamically

✅ Records can be deleted dynamically

✅ Angular can display generated data

---

# Expected Demo At End Of Week 3

Demonstrate:

```text
Dictionary

↓

Create CUSTOMER

↓

Add Fields

↓

Publish

↓

Table Created

↓

POST Customer Record

↓

GET Customer Record

↓

Update Customer Record

↓

Delete Customer Record
```

without writing:

```java
CustomerEntity

CustomerRepository

CustomerService

CustomerController
```

At the end of Week 3, the ERP stops being a metadata repository and becomes a real runtime platform capable of storing and manipulating business data dynamically.