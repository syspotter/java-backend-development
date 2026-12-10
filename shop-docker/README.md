# shop-docker

Packaging a Spring Boot 4.2 application (Java 25) as a container image three ways:
a naive Dockerfile, a multi-stage layered Dockerfile with an AOT cache, and Cloud Native Buildpacks.

With Docker running: `bash try-it.sh`

Or step by step:
- `docker build -t shop-docker:optimized .`
- `docker run -p 8080:8080 shop-docker:optimized`
- `curl localhost:8080/api/info`
