# ERP Platform – MVP (Weeks 1–4 core + Week 2 relations/indexes)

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
./scripts/demo-scripts.sh            # optional: adds a validation script
```
Requires Java 21, Maven, Node 20+, Docker.

## Tests
```bash
cd backend && mvn test                                  # unit + end-to-end (PostgreSQL via Testcontainers, Docker required)
cd frontend && npm test -- --watch=false --browsers=ChromeHeadless
```
Backend: `NamesTest` (pure unit) and `ErpPlatformEndToEndTest` (publish, CRUD, validation, indexes, foreign keys, scripts, menu/favorites/search).
Frontend: `ApiService` and the dynamic grid/form in `ObjectComponent`.

## What works
- Dictionary: tables, fields (STRING, TEXT, INTEGER, DECIMAL, BOOLEAN, DATE, DATETIME), objects
- Indexes (unique / composite) and many-to-one relations; published as CREATE INDEX and FOREIGN KEY (FK only if the target table is published and its field has a unique index)
- Scripts (GraalVM JavaScript) bound to object events BEFORE/AFTER CREATE, UPDATE, DELETE; BEFORE scripts can edit `record` or reject by `throw`; execution history; sandboxed (no host access, statement limit)
- Navigation: modules and functions (auto-created when an object is published), menu = module → function, favorites, recent functions, global search, `/api/runtime/function/{code}` launcher
- Publish: CREATE TABLE / ALTER TABLE ADD COLUMN from metadata, publication log
- Runtime: `/api/data/{OBJECT}` generic CRUD + search, validation (required, length, type), no entities/repositories
- UI: dynamic grid + dynamic form per object, menu generated from published objects

## Not yet (next in the plan)
Windows/screens (visual layout), entry-point layers (partner/customer), Keycloak auth,
roles & permissions (weeks 8–10). Dropping/renaming columns on republish is not supported yet.
