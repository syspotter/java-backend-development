#!/bin/bash
# Run with Redis (docker compose up -d) and the application (mvn spring-boot:run) started.
set -u
API=localhost:8080/api/products
get() {
  curl -s -w "  (HTTP %{http_code}, %{time_total}s)\n" "$API/$1"
}
redis() {
  docker exec redis redis-cli "$@"
}

echo "== 1. Read product 1 three times"
get 1; get 1; get 1
sleep 0.2

echo "== 2. What Redis holds"
redis KEYS '*'
redis GET products::1
redis TTL products::1

echo "== 3. Change the price, then read again"
curl -s -X PUT $API/1/price -H 'Content-Type: application/json' -d '{"pricePaise":44900}'; echo
sleep 0.2
get 1
redis GET products::1

echo "== 4. Delete it"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X DELETE $API/1
sleep 0.2
redis EXISTS products::1
get 1

echo "== 5. A missing product, twice"
get 99; get 99
