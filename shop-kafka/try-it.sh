#!/bin/bash
# Run with Kafka (docker compose up -d) and the application (mvn spring-boot:run) started.
set -u
order() {
  curl -s -X POST localhost:8080/api/orders -H 'Content-Type: application/json' -d "$1"; echo
}
echo "== 1. Four orders, two from asha"
order '{"customerId":"asha","amountPaise":125000}'
order '{"customerId":"meera","amountPaise":49900}'
order '{"customerId":"ravi","amountPaise":15000}'
order '{"customerId":"asha","amountPaise":82000}'

echo "== 2. An order the shipping listener rejects"
order '{"customerId":"kiran","amountPaise":0}'
sleep 5

echo "== 3. The records as stored in Kafka"
docker exec kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 \
  --topic orders --from-beginning --max-messages 5 --timeout-ms 10000 \
  --formatter-property print.partition=true --formatter-property print.key=true 2>/dev/null

echo "== 4. The orders topic"
docker exec kafka /opt/kafka/bin/kafka-topics.sh --bootstrap-server localhost:9092 --describe --topic orders

echo "== 5. Where each consumer group has read up to"
for group in shipping billing; do
  docker exec kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 \
    --describe --group $group | awk 'NF {print $1, $2, $3, $4, $5, $6}'
done
