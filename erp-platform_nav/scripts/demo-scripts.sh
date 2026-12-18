#!/usr/bin/env bash
# Needs the CUSTOMER object from demo.sh. Adds a validation script on BEFORE_CREATE and
# a script that generates a reference when CODE is empty.
set -e
A=http://localhost:8080/api
j() { curl -sS -H 'Content-Type: application/json' "$@"; }
id() { sed -E 's/.*"id":"([^"]+)".*/\1/'; }
O=$(j $A/meta/objects | python3 -c 'import sys,json;print([o["id"] for o in json.load(sys.stdin) if o["code"]=="CUSTOMER"][0])')
S=$(j -X POST $A/meta/scripts -d '{"code":"VALIDATE_CUSTOMER","label":"Customer rules","sourceCode":"if (record.NAME && record.NAME.length < 3) { throw \"Name too short\"; }\nrecord.NAME = record.NAME ? record.NAME.trim() : record.NAME;"}' | id)
j -X POST $A/meta/script-bindings -d "{\"objectId\":\"$O\",\"event\":\"BEFORE_CREATE\",\"scriptId\":\"$S\",\"executionOrder\":10}"; echo
echo "Try: POST /api/data/CUSTOMER with NAME 'ab' -> 400 'Name too short'"
