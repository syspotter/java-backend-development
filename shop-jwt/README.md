# shop-jwt

Code for the lesson "JWT Authentication in Spring Boot".

Spring Boot 4.2, Spring Security 7, Java 25. Users: `asha` / `asha-pass` (orders:read)
and `meera` / `meera-pass` (orders:read, admin).

```bash
mvn test                 # 7 MockMvc tests
mvn -q spring-boot:run   # start the API on port 8080
bash try-it.sh           # in a second terminal: the curl walkthrough
```
