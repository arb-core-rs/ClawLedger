# ClawLedger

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
