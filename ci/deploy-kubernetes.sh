#!/usr/bin/env bash
set -euo pipefail

: "${BACKEND_IMAGE:?Set BACKEND_IMAGE}"
: "${FRONTEND_IMAGE:?Set FRONTEND_IMAGE}"
: "${DEVOPS_ENV_FILE:?Set DEVOPS_ENV_FILE}"

# The lab env file contains shell-safe MYSQL_PASSWORD and MYSQL_ROOT_PASSWORD values.
source "$DEVOPS_ENV_FILE"
: "${MYSQL_PASSWORD:?Set MYSQL_PASSWORD}"
: "${MYSQL_ROOT_PASSWORD:?Set MYSQL_ROOT_PASSWORD}"

kubectl create namespace devops --dry-run=client -o yaml | kubectl apply --server-side -f -
kubectl -n devops create secret generic spring-secret \
  --from-literal=SPRING_DATASOURCE_USERNAME=spring \
  --from-literal="SPRING_DATASOURCE_PASSWORD=$MYSQL_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply --server-side -f -
kubectl -n devops create secret generic mysql-root \
  --from-literal="MYSQL_ROOT_PASSWORD=$MYSQL_ROOT_PASSWORD" \
  --dry-run=client -o yaml | kubectl apply --server-side -f -

if [[ "${PUBLISHED:-false}" != true ]]; then
  minikube image load "$BACKEND_IMAGE"
  minikube image load "$FRONTEND_IMAGE"
fi

kubectl apply -f k8s/mysql-deployment.yaml
kubectl -n devops rollout status deployment/mysql --timeout=300s
overlay=$(mktemp -d)
trap 'rm -rf "$overlay"' EXIT
cp k8s/spring-deployment.yaml k8s/frontend-deployment.yaml "$overlay/"
cat > "$overlay/kustomization.yaml" <<EOF
apiVersion: kustomize.config.k8s.io/v1beta1
kind: Kustomization
resources:
  - spring-deployment.yaml
  - frontend-deployment.yaml
images:
  - name: devops-backend
    newName: ${BACKEND_IMAGE%:*}
    newTag: "${BACKEND_IMAGE##*:}"
  - name: devops-frontend
    newName: ${FRONTEND_IMAGE%:*}
    newTag: "${FRONTEND_IMAGE##*:}"
EOF
kubectl apply -k "$overlay"
kubectl -n devops rollout status deployment/backend --timeout=300s
kubectl -n devops rollout status deployment/frontend --timeout=180s

kubectl -n devops get pods,services,pvc
curl -fsS --retry 5 --retry-all-errors "http://$(minikube ip):30080/api/entreprise/all"
