# DevOps lab

This repository extends the ESPRIT project with a Jenkins pipeline, Docker Compose,
Minikube manifests, and monitoring.

## Jenkins

Create a Pipeline job with **Pipeline script from SCM**, the Git repository that
contains this work, and script path `Jenkinsfile`. The Linux agent needs Java 21,
Maven, Git, Docker with Compose v2 and Buildx, and curl. Install the Jenkins
Pipeline, Git, JUnit, Credentials Binding, Timestamper, Blue Ocean, SonarQube
Scanner, and Prometheus plugins. For a VM using the Jenkins system service,
the service account needs Docker access.

Create `/var/lib/jenkins/devops/runtime.env` readable by the Jenkins service
account only. It holds `MYSQL_PASSWORD`, `MYSQL_ROOT_PASSWORD`, and
`GRAFANA_ADMIN_PASSWORD`. Use unique random alphanumeric values and keep this
file out of Git. Preserve the MySQL values while reusing an initialized volume.

The first run can build and deploy locally using the default parameters.
`RUN_SONAR` expects a Jenkins SonarQube server named `SonarQube`, a project
key of `devops-backend`, the server token stored in Jenkins Credentials, and
the SonarQube webhook targeting `http://JENKINS_HOST:8080/sonarqube-webhook/`.
Enable this parameter for the Quality Gate demonstration.

For Docker Hub, add the username and token to Jenkins as credential
`dockerhub`. Set `PUSH_IMAGES` and `DOCKERHUB_NAMESPACE` when running Jenkins.
The same image references are used throughout that run.

## Minikube

Start Minikube with the Docker driver as the Jenkins service account, and
make sure its kubeconfig selects this lab cluster. Run Jenkins with
`DEPLOY_KUBERNETES` enabled. For a local image build, the deploy script loads
the images into Minikube. With Docker Hub publication enabled, the images must
be pullable by Minikube.

From the VM, inspect the cluster with `kubectl -n devops get pods,svc,pvc`. Open
`http://$(minikube ip):30080` in the VM or forward the frontend service. Test the
API through the frontend at `/api/entreprise/all` and directly through backend
NodePort 30081.

## Monitoring

Run Node Exporter on the VM on port 9100, enable the Jenkins Prometheus endpoint,
and leave the Compose app reachable on 8081 for the Spring Boot metrics. Start
the monitoring stack with:

```bash
docker compose --env-file /var/lib/jenkins/devops/runtime.env \
  -f monitoring/compose.yaml up -d
```

Prometheus targets are shown at `http://VM_IP:9090/targets`. Grafana is at
`http://VM_IP:3000` and loads the **DevOps - Gestion des projets** dashboard.
Alertmanager is at `http://VM_IP:9093`. The lab webhook receives firing and
resolved notifications within the monitoring network. View them with:

```bash
docker compose --env-file /var/lib/jenkins/devops/runtime.env \
  -f monitoring/compose.yaml logs alert-receiver
```
