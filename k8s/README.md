# Kubernetes (Ateliers 7 & 8) - Minikube

| Fichier | Contenu |
|---|---|
| `frontend-deployment.yaml` | Deployment + Service NodePort 30080 (Angular / Nginx) |
| `mysql-deployment.yaml` | PV + PVC (1Gi, /data/mysql) + Deployment mysql:8.0 + Service ClusterIP 3306 |
| `spring-deployment.yaml` | ConfigMap + Secret (base64) + Deployment Spring Boot (2 replicas) + Service NodePort 30081 |
| `Dockerfile.frontend` | Image frontend multi-stage pour Kubernetes (API sur le port 30081) |

## Construire les images (depuis la racine du dépôt)
```bash
cd backend && mvn clean package -DskipTests && cd ..
docker build -t thestoo/backend:1.0 backend
docker build -f k8s/Dockerfile.frontend -t thestoo/frontend:1.0 .
docker push thestoo/backend:1.0 && docker push thestoo/frontend:1.0
# (sans Docker Hub : minikube image load thestoo/backend:1.0 thestoo/frontend:1.0)
```

## Déployer
```bash
minikube start --driver=docker --cpus=2 --memory=4096
kubectl create namespace devops
kubectl apply -f k8s/frontend-deployment.yaml
kubectl apply -f k8s/mysql-deployment.yaml
kubectl apply -f k8s/spring-deployment.yaml
kubectl get pods -n devops
kubectl get svc -n devops
```

## Accéder depuis Windows (WSL + driver Docker)
```bash
kubectl port-forward -n devops svc/frontend-service 30080:80     # http://localhost:30080
kubectl port-forward -n devops svc/spring-service 30081:8080     # http://localhost:30081/entreprise/all
```
