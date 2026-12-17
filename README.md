# FAL Traceability

A small prototype of a traceability system for a helicopter Final Assembly
Line (FAL), built to explore how digital tools support quality and
traceability in aerospace manufacturing.

Each helicopter is a work order that moves through fixed stations
(STRUCTURE, ENGINE, AVIONICS, FINAL_TESTS). Every action is recorded as an
immutable audit event: who did it, where and when. An open non-conformity
blocks the work order from advancing until Quality resolves it — a quality
gate enforced by the backend, not just hidden in the UI.

## Stack

- **Backend:** Java 21, Spring Boot, Spring Security with JWT and roles
  (OPERATOR / QUALITY), Spring Data JPA, Liquibase migrations, PostgreSQL
- **Frontend:** Angular 22 (standalone components, signals, functional
  guards and HTTP interceptor)
- **Tests:** JUnit 5 and Mockito unit tests for the business rules
- **Deployment:** Docker Compose (PostgreSQL, backend, frontend behind nginx)

## Business rules

- Stations cannot be skipped; completing one requires installing a part,
  recorded by serial number.
- A part serial number can only be installed once, anywhere.
- An open non-conformity blocks advancement (HTTP 409) until resolved.
- Only the QUALITY role can resolve non-conformities (HTTP 403 otherwise).
- Traceability events are append-only: they are created, never edited or
  deleted.

## Run it

You need Docker and a JWT signing secret (Base64, at least 32 bytes):

    $env:JWT_SECRET = "<your base64 secret>"
    docker compose up --build

Then open http://localhost:4200 and sign in with a demo user:

- `operator1` / `operator123` (OPERATOR)
- `quality1` / `quality123` (QUALITY)

## Run the tests

    ./mvnw test -Dtest=WorkOrderServiceTest

## What I would do differently in production

- Deploy on OpenShift instead of Docker Compose, with secrets managed by
  the platform and users coming from the corporate directory instead of
  seeded demo accounts.
- Publish domain events to a message broker (for example Solace) so other
  shop-floor systems can react to station completions and
  non-conformities in real time.
- Store sensor and test-bench readings as time series (for example
  InfluxDB) and link them to the work order timeline.
- Digitally sign traceability events so the audit trail is tamper-evident.
- Serve the frontend and API behind a single reverse proxy with relative
  URLs instead of a hard-coded localhost API address.
