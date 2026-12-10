#!/bin/bash
# Run with MongoDB (docker compose up -d) and the application (mvn spring-boot:run) started.
set -u
API=localhost:8080/api/products
json=(-H 'Content-Type: application/json')

echo "== 1. Books, cheapest first"
curl -s "$API?category=books"; echo
echo "== 2. Products tagged java, and products up to 150 rupees"
curl -s "$API?tag=java" | grep -o '"name":"[^"]*"' | paste -sd ' ' -
curl -s "$API?maxPrice=15000" | grep -o '"name":"[^"]*"' | paste -sd ' ' -
echo "== 3. By author, through a nested field"
curl -s "$API/by-author?name=Ravi%20Iyer" | grep -o '"name":"[^"]*"'
echo "== 4. Create a product"
CREATED=$(curl -s -X POST $API "${json[@]}" \
  -d '{"name":"Desk Lamp","category":"lamps","pricePaise":89900,"tags":["led"],"attributes":{"watts":"9"}}')
echo "$CREATED"
ID=$(echo "$CREATED" | sed -E 's/.*"id":"([^"]+)".*/\1/')
echo "== 5. Add a review, then read the product"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X POST $API/$ID/reviews "${json[@]}" \
  -d '{"author":"meera","stars":5,"text":"Bright and quiet"}'
curl -s $API/$ID; echo
echo "== 6. Statistics per category"
curl -s $API/stats; echo
echo "== 7. The stored document and the indexes, in mongosh"
docker exec mongo mongosh shop --quiet --eval "
  printjson(db.products.findOne({ name: 'Desk Lamp' }));
  printjson(db.products.getIndexes().map(i => i.name));"
echo "== 8. Delete it, twice"
curl -s -o /dev/null -w "HTTP %{http_code}\n" -X DELETE $API/$ID
curl -s -X DELETE $API/$ID; echo
