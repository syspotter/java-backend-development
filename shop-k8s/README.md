# shop-k8s

Deploying a Spring Boot 4.2 application (Java 25) to Kubernetes with a ConfigMap, a Secret and health probes.

Needs Docker and a local Kubernetes cluster. In Docker Desktop: Settings → Kubernetes → Enable Kubernetes.
With kind, the script loads the image into the cluster automatically.

Run `bash try-it.sh`. It builds the image, deploys it to the namespace `shop`, tries the probes and
configuration, and deletes the namespace at the end.
