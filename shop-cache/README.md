# shop-cache

Caching with Redis in Spring Boot 4.2 (Java 25).

1. Start Redis: `docker compose up -d`
2. Start the application: `mvn spring-boot:run`
3. In a second terminal: `bash try-it.sh`
4. Tests use an in-memory cache, so Redis does not need to run: `mvn test`
