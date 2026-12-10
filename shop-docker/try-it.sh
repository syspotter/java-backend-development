#!/bin/bash
# Needs Docker running. Builds three images, runs them, then removes the containers.
set -u
wait_ready() {
  for i in $(seq 1 60); do curl -sf "localhost:$1/actuator/health/readiness" > /dev/null && return; sleep 0.5; done
  echo "port $1 did not become ready"
}
started() {
  docker logs "$1" 2>&1 | grep -o 'Started ShopDockerApplication in [0-9.]* seconds'
}

echo "== 1. Build the naive image (needs the jar on the host)"
mvn -q package -DskipTests
docker build -q -f Dockerfile.naive -t shop-docker:naive .

echo "== 2. Build the multi-stage image (Maven runs inside Docker)"
docker build -q -t shop-docker:optimized .

echo "== 3. Build an image with Cloud Native Buildpacks"
mvn -q spring-boot:build-image -Dspring-boot.build-image.imageName=shop-docker:buildpacks > /dev/null && echo done

echo "== 4. Image sizes"
docker images shop-docker --format '{{.Tag}}\t{{.Size}}'

echo "== 5. Layers of the optimized image, newest first"
docker history shop-docker:optimized --format '{{.Size}}\t{{.CreatedBy}}' | head -9 | cut -c1-100

echo "== 6. Start all three and compare startup times"
docker run -d --name shop-naive -p 8081:8080 shop-docker:naive > /dev/null
docker run -d --name shop-optimized -p 8082:8080 shop-docker:optimized > /dev/null
docker run -d --name shop-buildpacks -p 8083:8080 shop-docker:buildpacks > /dev/null
wait_ready 8081; wait_ready 8082; wait_ready 8083
for c in shop-naive shop-optimized shop-buildpacks; do echo "$c: $(started $c)"; done

echo "== 7. Who runs the JVM, and what it sees"
curl -s localhost:8081/api/info; echo
curl -s localhost:8082/api/info; echo

echo "== 8. With limits and configuration from the environment"
docker run -d --name shop-limited -p 8084:8080 --memory 512m --cpus 1 \
  -e SHOP_GREETING="Hello from a 512 MB container" shop-docker:optimized > /dev/null
wait_ready 8084
curl -s localhost:8084/api/info; echo
curl -s localhost:8084/actuator/health/liveness; echo
docker stats --no-stream --format '{{.Name}}\t{{.MemUsage}}' shop-naive shop-optimized shop-buildpacks shop-limited

echo "== 9. Stop and remove the containers"
docker rm -f shop-naive shop-optimized shop-buildpacks shop-limited > /dev/null && echo removed
