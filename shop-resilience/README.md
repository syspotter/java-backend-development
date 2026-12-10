# shop-resilience

A Resilience4j circuit breaker and retry around a call to a shipping service, with Spring Boot 4.2 and Java 25.
`FakeShippingService` stands in for the remote service inside the same application.

1. Start the application: `mvn spring-boot:run`
2. In a second terminal: `bash try-it.sh`
3. Run the tests: `mvn test`
