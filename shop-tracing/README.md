# shop-tracing

Distributed tracing across two Spring Boot 4.2 services with Micrometer Tracing (Brave) and Zipkin.

1. Start Zipkin: `docker compose up -d` (UI at http://localhost:9411)
2. In `inventory-service`: `mvn spring-boot:run` (port 8081)
3. In `order-service`: `mvn spring-boot:run` (port 8080)
4. In a fourth terminal: `bash try-it.sh`
5. Tests: `mvn test` in `order-service`
