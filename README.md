# Spring Boot + Kubernetes Example

A minimal, production-friendly Spring Boot (Java 21) app with Docker and Kubernetes manifests (probes, ConfigMap/Secret, HPA, Ingress).

## Features
- Spring Boot 3.x, Actuator (liveness/readiness), Prometheus metrics
- Config via ConfigMap (`GREETING`) and Secret (`SECRET_TOKEN`)
- Multi-stage Dockerfile
- K8s: Deployment, Service, Ingress (nginx), HPA, Namespace, Kustomize
- Resource requests/limits (HPA-ready)

## Build & Run (Local)
```bash
# 1) Build jar
./mvnw -q -DskipTests package || mvn -q -DskipTests package

# 2) Run locally
java -jar target/k8s-demo-1.0.0.jar
# Test
curl -s http://localhost:8080/api/hello | jq
```

## Build the image
```bash
# Using Docker
docker build -t your-registry/springboot-k8s-example:1.0.0 .
# Or using Spring Boot build-image (Buildpacks; requires Docker daemon running)
mvn spring-boot:build-image -DskipTests -Dspring-boot.build-image.imageName=your-registry/springboot-k8s-example:1.0.0
```

## Push
```bash
docker push your-registry/springboot-k8s-example:1.0.0
```

## Deploy to Kubernetes (with Kustomize)
```bash
# If on minikube, you can skip pushing by loading the image directly:
# minikube image load your-registry/springboot-k8s-example:1.0.0

# Enable nginx ingress on minikube:
# minikube addons enable ingress

# Apply all manifests
kubectl apply -k k8s

# Watch
kubectl -n demo get pods,svc,ingress,hpa
```

## Test in cluster
```bash
# Add host to /etc/hosts (or your OS equivalent)
# 127.0.0.1 demo.local

# If using minikube:
minikube ip
# Map demo.local to that IP.

curl -s http://demo.local/api/hello
```

## Tweak config
- Edit `k8s/configmap.yaml` to change `GREETING`
- Update the Secret by running:
```bash
kubectl -n demo create secret generic k8s-demo-secret --from-literal=SECRET_TOKEN='my-new-token' -o yaml --dry-run=client | kubectl apply -f -
```

## Notes
- HPA requires metrics-server in your cluster.
- Actuator probes are enabled via `management.endpoint.health.probes.enabled=true`.
- Prometheus scraping (optional): the app exposes `/actuator/prometheus`.
