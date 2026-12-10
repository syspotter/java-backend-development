#!/bin/bash
# Run with auth-server (9000) and orders-api (8081) started.
set -u
echo "== 1. report-job asks for a token, with no user involved"
RESPONSE=$(curl -s -u report-job:report-job-secret \
  -d grant_type=client_credentials -d scope=orders:read \
  http://localhost:9000/oauth2/token)
echo "$RESPONSE" | sed -E 's/"access_token":"([^"]{20})[^"]*"/"access_token":"\1..."/'
TOKEN=$(echo "$RESPONSE" | sed -E 's/.*"access_token":"([^"]+)".*/\1/')

echo "== 2. The orders API with that token"
curl -s -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/orders; echo

echo "== 3. The orders API without a token"
curl -s -i http://localhost:8081/api/orders | grep -E "^HTTP|^WWW-Authenticate"

echo "== 4. Discovery documents the other apps read at startup"
curl -s http://localhost:9000/.well-known/openid-configuration | tr ',' '\n' | grep -E '"(issuer|authorization_endpoint|token_endpoint|jwks_uri)"'
curl -s http://localhost:9000/oauth2/jwks | sed -E 's/"n":"([^"]{16})[^"]*"/"n":"\1..."/'; echo
