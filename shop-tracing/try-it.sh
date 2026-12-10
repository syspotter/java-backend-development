#!/bin/bash
# Run with Zipkin (docker compose up -d), inventory-service and order-service started.
set -u
order() {
  curl -s -X POST localhost:8080/api/orders -H 'Content-Type: application/json' -d "$1"; echo
}

echo "== 1. Three orders"
FIRST=$(order '{"sku":"BOOK-1","quantity":2}')
echo "$FIRST"
order '{"sku":"PEN-7","quantity":1}'
order '{"sku":"BOOK-1","quantity":12}'
TRACE=$(echo "$FIRST" | sed -E 's/.*"traceId":"([^"]+)".*/\1/')
sleep 3

echo "== 2. Services Zipkin has seen"
curl -s localhost:9411/api/v2/services; echo

echo "== 3. The spans of the first order's trace ($TRACE)"
curl -s "localhost:9411/api/v2/trace/$TRACE" | perl -ne '
  while (/\{"traceId"(.*?)"localEndpoint":\{"serviceName":"([^"]+)"/g) {
    my ($span, $service) = ($1, $2); my %f;
    while ($span =~ /"(parentId|id|kind|name|duration)":"?([^,"]*)"?/g) { $f{$1} = $2 }
    printf "%-17s %-7s %-24s id=%s parent=%-16s %6.1f ms\n",
      $service, $f{kind} // "-", $f{name}, $f{id}, $f{parentId} // "-", $f{duration} / 1000;
  }'

echo "== 4. The order.pricing metric"
curl -s localhost:8080/actuator/metrics/order.pricing; echo
