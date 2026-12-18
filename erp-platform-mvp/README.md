# ERP Platform – MVP (Weeks 1–4 core)

Metadata-driven ERP inspired by Sage X3: define a table, fields and an object in the
dictionary, click **Publish**, and you get a PostgreSQL table, a REST API, a grid, a form
and a menu entry – with no per-object code.

## Run
```bash
docker compose up -d                 # PostgreSQL 17
cd backend && mvn spring-boot:run    # API on :8080  (Swagger: /swagger-ui.html)
./setup-frontend.sh                  # creates the Angular app (once)
cd frontend && npm start             # UI on :4200
./scripts/demo.sh                    # optional: builds the CUSTOMER example
```
Requires Java 21, Maven, Node 20+, Docker.

## What works
- Dictionary: tables, fields (STRING, TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME), objects
- Publish: CREATE TABLE / ALTER TABLE ADD COLUMN from metadata, publication log
- Runtime: `/api/data/{OBJECT}` generic CRUD + search, validation (required, length, type), no entities/repositories
- UI: dynamic grid + dynamic form per object, menu generated from published objects

## Not yet (next in the plan)
Relations, indexes, windows/screens/functions, actions, scripts, entry points, Keycloak auth,
roles & permissions (weeks 2, 5–10). Dropping/renaming columns on republish is not supported yet.
