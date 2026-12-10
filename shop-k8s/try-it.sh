#!/bin/bash
# Needs Docker and a local Kubernetes cluster, such as the one built into Docker Desktop.
set -u
K="kubectl -n shop"
pods() {
  $K get pods -l app=shop -o custom-columns='POD:.metadata.name,READY:.status.containerStatuses[0].ready,RESTARTS:.status.containerStatuses[0].restartCount'
}
FORWARDS=()
forward() { # forward local port $1 to target $2 and wait until it answers
  $K port-forward "$2" "$1:${3:-80}" > /dev/null 2>&1 &
  FORWARDS+=($!); disown
  for i in $(seq 1 20); do curl -s "localhost:$1/actuator/health" > /dev/null && return; sleep 0.5; done
}

echo "== 1. Build the image"
docker build -q -t shop-k8s:1.0 .
if kubectl config current-context | grep -q '^kind-'; then kind load docker-image shop-k8s:1.0 > /dev/null; fi

echo "== 2. Apply the manifests and wait for the rollout"
kubectl apply -f k8s/namespace.yaml
kubectl apply -f k8s/
$K rollout status deployment/shop --timeout=120s
pods

echo "== 3. Call the Service"
forward 8080 service/shop
curl -s localhost:8080/api/info; echo

echo "== 4. The Secret is only base64-encoded"
$K get secret shop-secrets -o jsonpath='{.data.shop\.payment\.api-key}'; echo
$K get secret shop-secrets -o jsonpath='{.data.shop\.payment\.api-key}' | base64 --decode; echo

echo "== 5. Take one pod out of the load balancer"
POD=$($K get pods -l app=shop -o jsonpath='{.items[0].metadata.name}')
forward 8081 "pod/$POD" 8080
curl -s -X POST localhost:8081/api/maintenance/on; echo
sleep 12
pods
$K get events --field-selector involvedObject.name=$POD,reason=Unhealthy -o custom-columns='MESSAGE:.message' | tail -1
curl -s -X POST localhost:8081/api/maintenance/off; echo
sleep 8
pods

echo "== 6. Change the ConfigMap, then restart to pick it up"
kubectl -n shop patch configmap shop-config --type merge -p '{"data":{"greeting":"Hello again from Kubernetes","shop.discount-percent":"15"}}'
curl -s localhost:8080/api/info; echo
$K rollout restart deployment/shop
$K rollout status deployment/shop --timeout=120s
kill "${FORWARDS[@]}" 2> /dev/null; FORWARDS=()
forward 8082 service/shop
curl -s localhost:8082/api/info; echo
pods

echo "== 7. Clean up"
kill "${FORWARDS[@]}" 2> /dev/null; FORWARDS=()
kubectl delete namespace shop
