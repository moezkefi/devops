#!/usr/bin/env bash
set -euo pipefail

if [[ "$(uname -m)" != x86_64 ]] || [[ ! -r /etc/os-release ]]; then
  echo "This lab installer targets an x86_64 Ubuntu VM." >&2
  exit 1
fi
source /etc/os-release
if [[ "$ID" != ubuntu ]]; then
  echo "This lab installer targets an x86_64 Ubuntu VM." >&2
  exit 1
fi

sudo apt-get update
sudo apt-get install -y ca-certificates curl git openjdk-21-jdk maven prometheus-node-exporter
if dpkg-query -W -f='${db:Status-Status}' docker-ce 2>/dev/null | grep -qx installed; then
  sudo apt-get install -y docker-compose-plugin docker-buildx-plugin
else
  sudo apt-get install -y docker.io docker-compose-v2 docker-buildx
fi
sudo systemctl enable --now docker prometheus-node-exporter

if ! dpkg-query -W -f='${db:Status-Status}' jenkins 2>/dev/null | grep -qx installed; then
  keyring=/etc/apt/keyrings/jenkins-keyring.asc
  sudo install -d -m 755 /etc/apt/keyrings
  curl -fsSL https://pkg.jenkins.io/debian-stable/jenkins.io-2026.key | sudo tee "$keyring" >/dev/null
  printf 'deb [signed-by=%s] https://pkg.jenkins.io/debian-stable binary/\n' "$keyring" |
    sudo tee /etc/apt/sources.list.d/jenkins.list >/dev/null
  sudo apt-get update
  sudo apt-get install -y jenkins
fi

service_user=$(systemctl show jenkins --property User --value)
sudo usermod -aG docker "${service_user:-jenkins}"
sudo systemctl enable jenkins
sudo systemctl restart jenkins

tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
cd "$tmp"
kube_version=$(curl -fsSL https://dl.k8s.io/release/stable.txt)
kube_url="https://dl.k8s.io/release/$kube_version/bin/linux/amd64/kubectl"
curl -fsSLO "$kube_url"
curl -fsSLO "$kube_url.sha256"
printf '%s  kubectl\n' "$(cat kubectl.sha256)" | sha256sum --check
sudo install -m 0755 kubectl /usr/local/bin/kubectl

minikube_url=https://storage.googleapis.com/minikube/releases/latest/minikube-linux-amd64
curl -fsSLO "$minikube_url"
curl -fsSLO "$minikube_url.sha256"
printf '%s  minikube-linux-amd64\n' "$(cat minikube-linux-amd64.sha256)" | sha256sum --check
sudo install -m 0755 minikube-linux-amd64 /usr/local/bin/minikube

docker compose version
kubectl version --client
minikube version
systemctl is-active jenkins docker prometheus-node-exporter
