#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:18080}"

TOKEN="$(curl -sS -X POST "${BASE_URL}/api/v1/auth/login" \
  -H 'Content-Type: application/json' \
  -d '{"account":"admin","password":"ChangeMe123!"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["access_token"])')"

AUTH_HEADER="Authorization: Bearer ${TOKEN}"

ORG_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/organizations" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"type":"family","name":"Smoke Family","timezone":"Asia/Shanghai","defaultLocale":"zh-CN","defaultCurrency":"CNY"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

LEDGER_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/ledgers" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d "{\"organizationId\":\"${ORG_ID}\",\"type\":\"family\",\"name\":\"Smoke Ledger\",\"baseCurrency\":\"CNY\",\"visibility\":\"shared\"}" | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

ACCOUNT_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/accounts" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Test Cash","type":"cash","currency":"CNY","initialBalance":"1000.00"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

CATEGORY_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/categories" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"type":"expense","code":"groceries","name":"Groceries"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

CHANNEL_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/notification-channels" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"type":"telegram","name":"Smoke TG","default":true,"config":{"chat_id":"123456","simulate":true}}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

curl -sS -X POST "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/transactions" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -H 'X-Idempotency-Key: smoke-tx-1' \
  -d "{\"accountId\":\"${ACCOUNT_ID}\",\"categoryId\":\"${CATEGORY_ID}\",\"type\":\"expense\",\"direction\":\"out\",\"amount\":\"88.50\",\"currency\":\"CNY\",\"title\":\"Smoke Dinner\",\"description\":\"family dinner\",\"merchantName\":\"Demo\",\"occurredAt\":\"2026-03-20T18:30:00\",\"source\":\"manual\",\"sourceChannel\":\"web\"}" >/dev/null

curl -sS -X POST "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/reminders" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -H 'X-Idempotency-Key: smoke-rem-1' \
  -d "{\"title\":\"Pay rent\",\"content\":\"monthly rent\",\"type\":\"recurring\",\"timezone\":\"Asia/Shanghai\",\"startsAt\":\"2026-03-20T09:00:00\",\"schedule\":{\"scheduleType\":\"monthly\",\"dayOfMonth\":25,\"timeOfDay\":\"09:00:00\"},\"targets\":[{\"channelId\":\"${CHANNEL_ID}\",\"targetType\":\"user\"}]}" >/dev/null

curl -sS "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/reports/monthly?year=2026&month=3" \
  -H "${AUTH_HEADER}" | python3 -m json.tool
