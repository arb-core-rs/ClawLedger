# ClawLedger

Languages:

- English
- [简体中文](README.zh-CN.md)
- [Русский](README.ru-RU.md)

ClawLedger is a lightweight ledger and reminders backend designed for OpenClaw-driven workflows.

Current MVP includes:

- user login
- organizations and ledgers
- accounts and categories
- transaction creation and listing
- one-time and recurring reminders
- notification channels
- monthly reports
- internal OpenClaw APIs
- reminder scheduling and outbox claiming

## Positioning

ClawLedger is built for:

- individuals
- families
- small teams
- OpenClaw-driven automation workflows

It focuses on:

- structured ledger data
- reliable reminders
- auditability
- controlled API access
- a clean boundary between the AI agent and the database

## Stack

- Java 21
- Spring Boot 3.4
- PostgreSQL
- Redis
- Flyway

## Local Run

Start infrastructure:

```bash
sudo docker compose up -d
```

Run the app:

```bash
./mvnw spring-boot:run
```

Health check:

```bash
curl http://localhost:18080/actuator/health
```

Default seeded login:

- account: `admin`
- password: `ChangeMe123!`

## Test

```bash
./mvnw test
```

## Smoke Test

Run the bundled smoke test after the app is up:

```bash
bash scripts/smoke_test.sh
```

Run the internal OpenClaw smoke flow:

```bash
bash scripts/openclaw_internal_smoke.sh
```

## Community

Contribution guide:

- [English / 中文 / Русский](CONTRIBUTING.md)

Project goals:

- multilingual open source community
- production-safe backend boundaries
- OpenClaw integration through APIs only
- reliable reminders and reporting
