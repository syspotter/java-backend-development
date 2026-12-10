# shop-mongo

A REST API on MongoDB with Spring Data MongoDB, Spring Boot 4.2 and Java 25.

1. Start MongoDB: `docker compose up -d`
2. Start the application: `mvn spring-boot:run` (it adds four sample products to an empty database)
3. In a second terminal: `bash try-it.sh`
4. Run the tests (they start their own MongoDB with Testcontainers, so Docker must be running): `mvn test`
