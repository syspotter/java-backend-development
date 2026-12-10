# shop-oauth

Code for the lesson "OAuth2 Login & Resource Server with Spring Boot".
Spring Boot 4.2, Spring Security 7, Java 25. Three applications, each started from its own folder:

```bash
cd auth-server && mvn -q spring-boot:run     # port 9000, start first
cd orders-api  && mvn -q spring-boot:run     # port 8081
cd shop-web    && mvn -q spring-boot:run     # port 8080
```

Browser: open http://127.0.0.1:8080 (not localhost), log in as asha / asha-pass, approve the scopes.
Client credentials: `bash client-credentials.sh`.
