#!/usr/bin/env bash
# Builds the CUSTOMER example through the API (backend must be running).
set -e
A=http://localhost:8080/api
j() { curl -sS -H 'Content-Type: application/json' "$@"; }
T=$(j -X POST $A/meta/tables -d '{"code":"CUSTOMER","label":"Customer"}' | sed -E 's/.*"id":"([^"]+)".*/\1/')
f() { j -X POST $A/meta/fields -d "{\"tableId\":\"$T\",\"code\":\"$1\",\"label\":\"$2\",\"fieldType\":\"$3\",\"fieldLength\":$4,\"mandatory\":$5}" >/dev/null; }
f CODE "Code" STRING 20 true
f NAME "Name" STRING 80 true
f EMAIL "Email" STRING 255 false
f CREDIT_LIMIT "Credit limit" DECIMAL null false
f ACTIVE "Active" BOOLEAN null false
O=$(j -X POST $A/meta/objects -d "{\"code\":\"CUSTOMER\",\"label\":\"Customers\",\"tableId\":\"$T\",\"menuGroup\":\"Sales\"}" | sed -E 's/.*"id":"([^"]+)".*/\1/')
j -X POST $A/publish/object/$O; echo
j -X POST $A/data/CUSTOMER -d '{"CODE":"C001","NAME":"First customer","EMAIL":"admin@test.com","ACTIVE":true}'; echo
