#!/bin/bash
# Run with the application started: mvn spring-boot:run
set -u
API=localhost:8080/api/products
# Prints the status line, the Location header and the body of a response.
call() {
  curl -s -i "$@" | tr -d '\r' | grep -E '^(HTTP/|Location:)|^[{[]'
}
json=(-H 'Content-Type: application/json')

echo "== 1. List all products"
call $API
echo "== 2. List products up to 150 rupees"
call "$API?maxPrice=15000"
echo "== 3. Get one product"
call $API/1
echo "== 4. Create a product"
call -X POST $API "${json[@]}" -d '{"name":"Desk Lamp","pricePaise":89900}'
echo "== 5. Replace it"
call -X PUT $API/4 "${json[@]}" -d '{"name":"LED Desk Lamp","pricePaise":99900}'
echo "== 6. Delete it"
call -X DELETE $API/4
echo "== 7. Get it again"
call $API/4
echo "== 8. Send broken JSON"
call -X POST $API "${json[@]}" -d '{"name":'
