#!/usr/bin/env bash
set -euo pipefail

BASE_URL="${BASE_URL:-http://localhost:18080}"
INTERNAL_TOKEN="${INTERNAL_TOKEN:-clawledger-internal-token}"
USER_ID="${USER_ID:-00000000-0000-0000-0000-000000000001}"

TOKEN="$(curl -sS -X POST "${BASE_URL}/api/v1/auth/login" \
  -H 'Content-Type: application/json' \
  -d '{"account":"admin","password":"ChangeMe123!"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["access_token"])')"

AUTH_HEADER="Authorization: Bearer ${TOKEN}"

ORG_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/organizations" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"type":"family","name":"Internal Smoke Family","timezone":"Asia/Shanghai","defaultLocale":"zh-CN","defaultCurrency":"CNY"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

LEDGER_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/ledgers" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d "{\"organizationId\":\"${ORG_ID}\",\"type\":\"family\",\"name\":\"Internal Smoke Ledger\",\"baseCurrency\":\"CNY\",\"visibility\":\"shared\"}" | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

ACCOUNT_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/accounts" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"name":"Internal Cash","type":"cash","currency":"CNY","initialBalance":"1000.00"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

CATEGORY_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/ledgers/${LEDGER_ID}/categories" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"type":"expense","code":"internal-food","name":"Internal Food"}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

CHANNEL_ID="$(curl -sS -X POST "${BASE_URL}/api/v1/notification-channels" \
  -H "${AUTH_HEADER}" \
  -H 'Content-Type: application/json' \
  -d '{"type":"telegram","name":"Internal TG","default":true,"config":{"chat_id":"20002","simulate":true}}' | \
  python3 -c 'import sys,json; print(json.load(sys.stdin)["data"]["id"])')"

curl -sS -X POST "${BASE_URL}/api/v1/internal/openclaw/transactions" \
  -H "X-Internal-Token: ${INTERNAL_TOKEN}" \
  -H 'Content-Type: application/json' \
  -H 'X-Idempotency-Key: openclaw-internal-tx-1' \
  -d "{\"userId\":\"${USER_ID}\",\"ledgerId\":\"${LEDGER_ID}\",\"payload\":{\"accountId\":\"${ACCOUNT_ID}\",\"categoryId\":\"${CATEGORY_ID}\",\"type\":\"expense\",\"direction\":\"out\",\"amount\":\"19.90\",\"currency\":\"CNY\",\"title\":\"Internal TG expense\",\"description\":\"created by internal api\",\"merchantName\":\"OpenClaw\",\"occurredAt\":\"2026-03-20T19:00:00\",\"sourceChannel\":\"telegram\"}}" | python3 -m json.tool

curl -sS -X POST "${BASE_URL}/api/v1/internal/openclaw/reminders" \
  -H "X-Internal-Token: ${INTERNAL_TOKEN}" \
  -H 'Content-Type: application/json' \
  -H 'X-Idempotency-Key: openclaw-internal-rem-1' \
  -d "{\"userId\":\"${USER_ID}\",\"ledgerId\":\"${LEDGER_ID}\",\"title\":\"Internal reminder\",\"content\":\"created by OpenClaw internal api\",\"type\":\"recurring\",\"timezone\":\"Asia/Shanghai\",\"startsAt\":\"2026-03-20T09:00:00\",\"schedule\":{\"scheduleType\":\"monthly\",\"dayOfMonth\":28,\"timeOfDay\":\"08:30:00\"},\"targets\":[{\"channelId\":\"${CHANNEL_ID}\",\"targetType\":\"user\"}]}" | python3 -m json.tool

curl -sS "${BASE_URL}/api/v1/internal/openclaw/reports/summary?ledgerId=${LEDGER_ID}&userId=${USER_ID}&year=2026&month=3" \
  -H "X-Internal-Token: ${INTERNAL_TOKEN}" | python3 -m json.tool
