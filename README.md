# Java Backend Development

Runnable example projects for the [**Master Java Backend Development**](https://www.syspotter.com/courses/java-backend-development)
course. Read the lessons at **[syspotter.com/courses/java-backend-development](https://www.syspotter.com/courses/java-backend-development)**.

Each folder is a complete, independent project that goes with one lesson: it builds on its own, has its own
`README.md`, and most come with a `try-it.sh` script that runs the lesson's demo and prints the output shown
in the article.

All projects use **Java 25**, **Spring Boot 4.2** (Spring Framework 7) and **Maven**.

## Projects

Listed in course order.

| #   | Lesson                                                                   | Folder                               | What it shows                                                                                                  | Needs                    |
| --- | ------------------------------------------------------------------------ | ------------------------------------ | -------------------------------------------------------------------------------------------------------------- | ------------------------ |
| 50  | What Is Spring? IoC & Dependency Injection Explained                     | [`shop-ioc`](shop-ioc)               | The Spring container without Spring Boot: beans, `@Primary`, `@Qualifier`, scopes, lifecycle                   | JDK, Maven               |
| 51  | Beans, ApplicationContext & Java-Based Configuration                     | [`shop-config`](shop-config)         | `@Configuration` and `@Bean`, full and lite mode, `@Import`, `BeanRegistrar`                                   | JDK, Maven               |
| 54  | Spring AOP: Aspect-Oriented Programming                                  | [`shop-aop`](shop-aop)               | Timing and audit aspects, the five advice types, self-invocation                                               | JDK, Maven               |
| 60  | Building Your First REST API                                             | [`shop-api`](shop-api)               | CRUD endpoints, status codes, `Location` header, Problem Details, MockMvc tests                                | JDK, Maven               |
| 76  | JWT Authentication in Spring Boot                                        | [`shop-jwt`](shop-jwt)               | Issuing and validating signed JWTs, scopes, Spring Security resource server                                    | JDK, Maven               |
| 78  | OAuth2 Login & Resource Server with Spring Boot                          | [`shop-oauth`](shop-oauth)           | Authorization server, login with the authorization code flow, resource server, client credentials (three apps) | JDK, Maven               |
| 79  | Unit Testing with JUnit 5 & Mockito                                      | [`shop-testing`](shop-testing)       | JUnit Jupiter, parameterized and nested tests, Mockito mocks, captors, AssertJ                                 | JDK, Maven               |
| 83  | Caching with Redis in Spring Boot                                        | [`shop-cache`](shop-cache)           | `@Cacheable`, `@CachePut`, `@CacheEvict`, TTL, JSON values in Redis                                            | JDK, Maven, Docker       |
| 84  | Building REST APIs with Spring Data MongoDB                              | [`shop-mongo`](shop-mongo)           | Documents, derived and JSON queries, `$push`, aggregation, Testcontainers                                      | JDK, Maven, Docker       |
| 85  | Kafka with Spring Boot: Producers & Consumers                            | [`shop-kafka`](shop-kafka)           | Keys and partitions, consumer groups, retries, dead-letter topic, embedded Kafka tests                         | JDK, Maven, Docker       |
| 89  | Fault Tolerance with Resilience4j Circuit Breakers                       | [`shop-resilience`](shop-resilience) | Circuit breaker states, retry, fallback, slow-call detection, Actuator                                         | JDK, Maven               |
| 90  | Distributed Tracing & Observability with Micrometer and Zipkin           | [`shop-tracing`](shop-tracing)       | Trace propagation across two services, custom observations, Zipkin (two apps)                                  | JDK, Maven, Docker       |
| 92  | Dockerizing a Spring Boot Application                                    | [`shop-docker`](shop-docker)         | Naive vs multi-stage layered Dockerfile, AOT cache, Buildpacks, JVM limits                                     | Docker, Maven            |
| 95  | Deploying Spring Boot to Kubernetes: ConfigMaps, Secrets & Health Probes | [`shop-k8s`](shop-k8s)               | ConfigMaps, Secrets, startup/liveness/readiness probes, graceful shutdown                                      | Docker, local Kubernetes |

## Requirements

- **JDK 25** or newer
- **Maven 3.9** or newer
- **Docker** (Docker Desktop on macOS and Windows) for the projects that run Redis, MongoDB, Kafka or
  Zipkin in a container, use Testcontainers, or build images
- **A local Kubernetes cluster** for `shop-k8s`: the one built into Docker Desktop (Settings → Kubernetes)
  or [kind](https://kind.sigs.k8s.io/)

## Running a project

```bash
cd shop-api               # any project folder
mvn test                  # run its tests
mvn spring-boot:run       # start it (port 8080 unless its README says otherwise)
bash try-it.sh            # in a second terminal: run the lesson's demo
```

Projects that need a database, broker or tracing server include a `compose.yaml`. Start it first with
`docker compose up -d` and stop it afterwards with `docker compose down`. Each project's own `README.md`
has the exact steps, ports and sample users.

## Notes

- The projects are teaching examples. Keys, passwords and secrets in them, such as the JWT signing key or the
  Kubernetes Secret, are demo values; never reuse them, and never commit real secrets.
- Each project is independent: there is no parent build, so open or build one folder at a time.
