#!/bin/bash
# Start the app first:  mvn -q spring-boot:run
# Then run this script in another terminal:  bash try-it.sh
set -u
BASE=http://localhost:8080

echo "== 1. Ask for a token with a wrong password"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -u asha:wrong -X POST $BASE/api/auth/token

echo "== 2. Ask for a token as asha"
RESPONSE=$(curl -s -u asha:asha-pass -X POST $BASE/api/auth/token)
echo "$RESPONSE"
TOKEN=$(echo "$RESPONSE" | sed -E 's/.*"accessToken":"([^"]+)".*/\1/')

echo "== 3. Call /api/orders without a token"
curl -s -i $BASE/api/orders | grep -E "^HTTP|^WWW-Authenticate"

echo "== 4. Call /api/orders with the token"
curl -s -H "Authorization: Bearer $TOKEN" $BASE/api/orders; echo

echo "== 5. Call /api/admin/report as asha"
curl -s -i -H "Authorization: Bearer $TOKEN" $BASE/api/admin/report | grep -E "^HTTP|^WWW-Authenticate"

echo "== 6. Call /api/orders with a tampered token"
BAD="${TOKEN%?}x"
curl -s -i -H "Authorization: Bearer $BAD" $BASE/api/orders | grep -E "^HTTP|^WWW-Authenticate"

echo "== 7. Admin report as meera"
ADMIN=$(curl -s -u meera:meera-pass -X POST $BASE/api/auth/token | sed -E 's/.*"accessToken":"([^"]+)".*/\1/')
curl -s -H "Authorization: Bearer $ADMIN" $BASE/api/admin/report; echo
