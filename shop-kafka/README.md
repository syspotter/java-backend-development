# shop-kafka

Kafka producers and consumers with Spring Boot 4.2 and Java 25.

1. Start Kafka: `docker compose up -d`
2. Start the application: `mvn spring-boot:run`
3. In a second terminal: `bash try-it.sh`
4. Tests use an embedded broker, so Kafka does not need to run: `mvn test`

Stop Kafka with `docker compose down`.
