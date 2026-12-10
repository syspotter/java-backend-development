#!/bin/bash
# Run with the application started: mvn spring-boot:run
set -u
estimate() {
  curl -s -w "  (%{time_total}s)\n" "localhost:8080/api/delivery-estimate?pincode=560001"
}
mode() {
  curl -s -X POST "localhost:8080/fake-shipping/mode/$1"; echo
}
state() {
  curl -s localhost:8080/actuator/circuitbreakers; echo
}

echo "== 1. Shipping works"
mode ok
estimate

echo "== 2. Shipping fails: retries, fallback, then the circuit opens"
mode fail
estimate
estimate
state

echo "== 3. While open, calls fail fast without reaching shipping"
estimate
estimate

echo "== 4. Shipping recovers; after 5 s the circuit lets trial calls through"
mode ok
sleep 5
estimate
estimate
state

echo "== 5. Slow answers open the circuit too"
mode slow
for i in 1 2 3 4 5; do estimate; done
estimate
mode ok
