package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeviceHub
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.ui.graphics.Color

val containersCourse = course(
    "containers", "Containers on Every Cloud",
    "Package apps with Docker and run them on serverless container platforms.",
    Level.Beginner, Track.Automation, Icons.Outlined.Inventory2, Color(0xFFED7100),
    listOf("Docker images", "Container registries", "Serverless containers"),
) {
    lesson("why-containers", "Containers vs VMs – and your options on each cloud", 7) {
        p("""A container packages an app with its dependencies and runs as an isolated process sharing the host's kernel. VMs virtualise hardware and run a full OS. Containers start in seconds and pack densely – and the same image runs on every cloud.""")
        table("Run containers on…", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Serverless containers (simplest)", "ECS on Fargate", "Azure Container Apps", "Cloud Run"),
            listOf("Managed Kubernetes", "EKS", "AKS", "GKE (Standard / Autopilot)"),
            listOf("Single container or job", "ECS run-task on Fargate", "Azure Container Instances", "Cloud Run jobs"),
            listOf("Web-app PaaS with containers", "Elastic Beanstalk", "App Service (containers)", "App Engine flexible"),
            listOf("Functions from container images", "Lambda container images", "Functions on Container Apps", "Cloud Run functions"),
        ))
        h("How the serverless options differ")
        bullets(
            "Cloud Run and Container Apps scale HTTP services to zero and bill per use; deploy with a single command.",
            "ECS on Fargate keeps the desired number of tasks running and needs a cluster, task definition and service – more setup, more control over networking.",
            "Container Apps is built on Kubernetes with KEDA autoscaling and optional Dapr – scale on queue length or events, not just HTTP.",
        )
        tip("For most new web services, start with the serverless container platform on your chosen cloud. Move to Kubernetes when you have many services and need its ecosystem.")
        takeaways(
            "Containers share the kernel; VMs run full operating systems.",
            "Fargate, Container Apps and Cloud Run are the serverless container platforms.",
        )
    }
    lesson("dockerfile", "Dockerfiles & images", 9) {
        p("""A Dockerfile is a recipe for an image. Each instruction creates a cached layer, so order from least to most frequently changing. Multi-stage builds keep runtime images small. Images are cloud-neutral – build once, run anywhere.""")
        code("Dockerfile", """
            # ---- build stage ----
            FROM node:22-alpine AS build
            WORKDIR /app
            COPY package*.json ./
            RUN npm ci
            COPY . .
            RUN npm run build

            # ---- runtime stage ----
            FROM node:22-alpine
            WORKDIR /app
            ENV NODE_ENV=production
            COPY --from=build /app/dist ./dist
            COPY --from=build /app/node_modules ./node_modules
            USER node
            EXPOSE 8080
            CMD ["node", "dist/server.js"]
        """)
        h("Build locally – or let the cloud build it")
        code("bash", """
            docker build -t orders:1.0 .
            docker buildx build --platform linux/amd64,linux/arm64 -t orders:1.0 .   # multi-arch

            aws codebuild start-build --project-name orders                         # AWS CodeBuild
            az acr build -r acr<suffix> -t orders:1.0 .                             # Azure Container Registry Tasks
            gcloud builds submit --tag europe-west2-docker.pkg.dev/PROJECT_ID/apps/orders:1.0   # Cloud Build
        """)
        bullets(
            "Listen on the port the platform gives you: Cloud Run sets the PORT variable (default 8080); Container Apps and ECS use the target/container port you configure.",
            "Build multi-arch images to use cheaper ARM capacity: Graviton (AWS), Cobalt/Ampere (Azure), Axion (Google).",
            "Run as a non-root user and keep images minimal (alpine, distroless).",
        )
        takeaways(
            "Multi-stage builds give small, secure images that run on any cloud.",
            "Each cloud can build images for you: CodeBuild, ACR Tasks, Cloud Build.",
        )
    }
    lesson("registries", "Container registries", 8) {
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Registry", "Amazon ECR", "Azure Container Registry", "Artifact Registry"),
            listOf("Image address", "<account>.dkr.ecr.<region>.amazonaws.com/orders", "<name>.azurecr.io/orders", "<region>-docker.pkg.dev/<project>/<repo>/orders"),
            listOf("Scanning", "ECR scanning / Amazon Inspector", "Defender for Containers", "Artifact Analysis"),
            listOf("Other artefacts", "Images and OCI artefacts", "Images, Helm charts, OCI artefacts", "Images plus npm, Maven, Python, Go packages"),
            listOf("Geo-replication", "Cross-region replication rules", "Premium tier", "Multi-region repositories"),
        ))
        code("bash", """
            # AWS
            aws ecr create-repository --repository-name orders --image-scanning-configuration scanOnPush=true
            aws ecr get-login-password --region eu-west-2 | docker login --username AWS \
              --password-stdin <ACCOUNT_ID>.dkr.ecr.eu-west-2.amazonaws.com

            # Azure
            az acr create -g rg-lab -n acr<suffix> --sku Standard
            az acr login -n acr<suffix>

            # Google Cloud
            gcloud artifacts repositories create apps --repository-format=docker --location=europe-west2
            gcloud auth configure-docker europe-west2-docker.pkg.dev

            # then on any cloud: docker tag + docker push to the registry address
        """)
        bullets(
            "Tag images with the Git commit SHA and deploy by digest for traceability.",
            "Use retention/cleanup policies: ECR lifecycle policies, ACR retention and purge tasks, Artifact Registry cleanup policies.",
            "Grant pull access to workload identities only (task execution role, managed identity with AcrPull, service account with Artifact Registry Reader).",
        )
        takeaways(
            "ECR, ACR and Artifact Registry are private, identity-secured registries.",
            "Scan, clean up old images and tag immutably.",
        )
    }
    lesson("ecs-fargate", "Running serverless containers", 11) {
        p("""Deploy the same container to each cloud's serverless container platform. The concepts line up: a service keeps instances running behind HTTPS, scales them, and runs them with an identity.""")
        table("Concept", "ECS on Fargate", "Azure Container Apps", "Cloud Run", rows = listOf(
            listOf("Blueprint", "Task definition", "Container app (template)", "Service configuration"),
            listOf("Running unit", "Task", "Replica", "Instance"),
            listOf("Version", "Task definition revision", "Revision", "Revision"),
            listOf("HTTPS endpoint", "Behind an ALB you configure", "Built-in ingress", "Built-in URL"),
            listOf("Scale to zero", "No (desired count)", "Yes", "Yes"),
            listOf("App identity", "Task role", "Managed identity", "Service account"),
            listOf("Secrets", "Secrets Manager/SSM refs in task definition", "Container Apps secrets / Key Vault refs", "Secret Manager refs"),
        ))
        h("Deploy")
        code("bash", """
            # AWS – register a task definition, then create a service (behind an ALB in production)
            aws ecs register-task-definition --cli-input-json file://taskdef.json
            aws ecs create-service --cluster prod --service-name orders --task-definition orders \
              --desired-count 2 --launch-type FARGATE \
              --network-configuration "awsvpcConfiguration={subnets=[<SUBNET_A>,<SUBNET_B>],securityGroups=[<SG_ID>]}"

            # Azure – one command creates the environment, app and HTTPS ingress
            az containerapp up -n orders -g rg-lab --image acr<suffix>.azurecr.io/orders:1.0 \
              --ingress external --target-port 8080

            # Google Cloud – one command, public HTTPS URL
            gcloud run deploy orders --image=europe-west2-docker.pkg.dev/PROJECT_ID/apps/orders:1.0 \
              --region=europe-west2 --allow-unauthenticated --service-account=orders@PROJECT_ID.iam.gserviceaccount.com
        """)
        h("Scaling and operations")
        bullets(
            "ECS: Service Auto Scaling on CPU, memory or ALB request count; deployment circuit breaker rolls back failed deployments.",
            "Container Apps: scale rules on HTTP concurrency, CPU or events (KEDA – queues, Kafka); min/max replicas.",
            "Cloud Run: scales on concurrent requests per instance (default up to 80); set min instances to avoid cold starts.",
            "Logs go to CloudWatch Logs, Log Analytics and Cloud Logging respectively.",
        )
        tip("Run containers with their own least-privilege identity and in private networking where possible: ECS in private subnets behind an ALB, Container Apps in a VNet-integrated environment, Cloud Run with VPC egress and ingress restrictions.")
        takeaways(
            "Task definition ≈ container app ≈ Cloud Run service; task ≈ replica ≈ instance.",
            "Container Apps and Cloud Run include HTTPS and scale to zero; ECS needs an ALB and keeps a desired count.",
        )
    }
    q("Which services store private container images?", "ECR, Azure Container Registry, Artifact Registry", "EBS, Managed Disks, Persistent Disk", "S3 Glacier, Archive tier, Archive class", "CloudTrail, Activity Log, Audit Logs", answer = 0,
        why = "These are the managed container registries of the three clouds.")
    q("Which are the serverless container platforms?", "EC2, Azure VMs, Compute Engine", "ECS on Fargate, Azure Container Apps, Cloud Run", "EKS, AKS, GKE Standard nodes only", "Lambda, Functions, Cloud Run functions", answer = 1,
        why = "They run containers without managing servers or clusters.")
    q("A container must read cloud storage. What do you give it?", "Account keys in an environment variable", "A task role / managed identity / service account with read access", "Owner on the subscription", "A public bucket", answer = 1,
        why = "Workload identities give scoped, short-lived credentials.")
    q("Which platforms scale HTTP containers to zero by default?", "ECS services on Fargate", "Container Apps and Cloud Run", "All three", "None", answer = 1,
        why = "ECS keeps its desired task count; Container Apps and Cloud Run can scale to zero.")
    q("Why use a multi-stage Dockerfile?", "To run several apps", "To produce a smaller runtime image", "To skip caching", "It's required by Cloud Run", answer = 1,
        why = "Build tools stay in the build stage; only artefacts are copied into the final image.")
}

val kubernetesCourse = course(
    "kubernetes", "Managed Kubernetes: EKS, AKS & GKE",
    "Run Kubernetes on each cloud's managed service.",
    Level.Intermediate, Track.Automation, Icons.Outlined.DeviceHub, Color(0xFF326CE5),
    listOf("Kubernetes objects", "EKS / AKS / GKE", "Ingress", "Workload identity & autoscaling"),
) {
    lesson("architecture", "Kubernetes & the managed services", 10) {
        p("""Kubernetes schedules containers across a cluster and continuously reconciles actual state to the desired state you declare in YAML. All three clouds run the control plane (API server, etcd, scheduler) for you.""")
        table("", "Amazon EKS", "Azure AKS", "Google GKE", rows = listOf(
            listOf("Control plane fee", "Per cluster-hour", "Free tier available (Standard tier adds SLA)", "Management fee, free-tier credit for one cluster"),
            listOf("Managed nodes", "Managed node groups", "Node pools", "Node pools (Standard)"),
            listOf("Hands-off nodes", "EKS Auto Mode / Fargate", "AKS Automatic / virtual nodes", "Autopilot"),
            listOf("Pod networking", "VPC CNI – pods get VPC IPs", "Azure CNI (overlay or VNet IPs)", "VPC-native – pods get alias IPs"),
            listOf("Create a cluster", "eksctl / aws eks create-cluster", "az aks create", "gcloud container clusters create(-auto)"),
        ))
        code("bash", """
            # AWS
            eksctl create cluster --name prod --region eu-west-2 --nodes 3
            aws eks update-kubeconfig --name prod --region eu-west-2

            # Azure
            az aks create -g rg-lab -n aks-prod --node-count 3 --generate-ssh-keys
            az aks get-credentials -g rg-lab -n aks-prod

            # Google Cloud
            gcloud container clusters create-auto gke-prod --region=europe-west2
            gcloud container clusters get-credentials gke-prod --region=europe-west2

            kubectl get nodes      # the same from here on, on every cloud
        """)
        tip("Plan IP space: pods consume network addresses on EKS (VPC CNI) and VPC-native GKE, so size subnets generously; Azure CNI Overlay avoids this on AKS.")
        takeaways(
            "Kubernetes itself is identical; the managed services differ in pricing, node management and networking.",
            "GKE Autopilot, EKS Auto Mode and AKS Automatic manage nodes for you.",
        )
    }
    lesson("workloads", "Deployments, Services & Ingress", 10) {
        p("""Kubernetes manifests are portable: the same Deployment and Service run on EKS, AKS and GKE. Only the Ingress controller and its annotations are cloud-specific.""")
        code("yaml", """
            apiVersion: apps/v1
            kind: Deployment
            metadata: { name: orders }
            spec:
              replicas: 3
              selector: { matchLabels: { app: orders } }
              template:
                metadata: { labels: { app: orders } }
                spec:
                  serviceAccountName: orders
                  containers:
                    - name: orders
                      image: <REGISTRY>/orders:1.0
                      ports: [{ containerPort: 8080 }]
                      resources: { requests: { cpu: 250m, memory: 256Mi }, limits: { memory: 512Mi } }
                      readinessProbe: { httpGet: { path: /health, port: 8080 } }
            ---
            apiVersion: v1
            kind: Service
            metadata: { name: orders }
            spec: { selector: { app: orders }, ports: [{ port: 80, targetPort: 8080 }] }
        """)
        h("Exposing it over HTTP")
        table("", "EKS", "AKS", "GKE", rows = listOf(
            listOf("Common ingress", "AWS Load Balancer Controller → ALB (ingressClassName: alb)", "Application routing add-on (managed NGINX) or Application Gateway for Containers", "GKE Ingress / Gateway API → Google Cloud Load Balancing"),
            listOf("LoadBalancer Service", "NLB", "Azure Load Balancer", "Network Load Balancer"),
            listOf("Enable", "Install the controller (Helm or add-on)", "az aks approuting enable", "Built in"),
        ))
        code("bash", """
            kubectl apply -f orders.yaml
            kubectl rollout status deploy/orders
            kubectl rollout undo deploy/orders      # same on every cloud
        """)
        takeaways(
            "Deployments, Services and probes are identical across clouds.",
            "Ingress is the cloud-specific part: ALB controller, application routing/AGC, GKE Ingress/Gateway.",
        )
    }
    lesson("config-scale", "Workload identity, autoscaling & Helm", 10) {
        table("", "EKS", "AKS", "GKE", rows = listOf(
            listOf("Pod → cloud permissions", "EKS Pod Identity / IRSA", "Microsoft Entra Workload ID", "Workload Identity Federation for GKE"),
            listOf("Node autoscaling", "Karpenter / Auto Mode / Cluster Autoscaler", "Cluster autoscaler / node auto-provisioning", "Cluster autoscaler / Autopilot / node auto-provisioning"),
            listOf("Secrets from vault", "Secrets Store CSI driver (AWS provider)", "Secrets Store CSI driver (Key Vault provider)", "Secret Manager add-on / CSI driver"),
            listOf("Monitoring", "CloudWatch Container Insights", "Container insights + managed Prometheus", "Cloud Monitoring + Managed Service for Prometheus"),
            listOf("GitOps option", "Argo CD / Flux (install)", "Flux GitOps extension", "Config Sync"),
        ))
        code("bash", """
            # Pod identity setup (one line each to start)
            aws eks create-pod-identity-association --cluster-name prod --namespace default \
              --service-account orders --role-arn arn:aws:iam::<ACCOUNT_ID>:role/orders
            az aks update -g rg-lab -n aks-prod --enable-oidc-issuer --enable-workload-identity
            gcloud projects add-iam-policy-binding PROJECT_ID --role=roles/storage.objectViewer \
              --member="principal://iam.googleapis.com/projects/<PROJECT_NUMBER>/locations/global/workloadIdentityPools/PROJECT_ID.svc.id.goog/subject/ns/default/sa/orders"

            # Portable from here
            kubectl autoscale deploy orders --cpu-percent=60 --min=3 --max=15
            helm upgrade --install orders ./charts/orders -f values-prod.yaml
        """)
        bullets(
            "HPA scales pods on every cloud; the node autoscaler adds capacity when pods are pending.",
            "Helm charts and Kustomize overlays deploy the same app to any cluster.",
            "Upgrade regularly: each provider supports a Kubernetes version for a limited time and charges extra for extended support.",
        )
        takeaways(
            "Each cloud maps Kubernetes service accounts to cloud identities – no keys in pods.",
            "HPA + node autoscaling + Helm work the same everywhere.",
        )
    }
    q("What do EKS, AKS and GKE manage for you?", "Your application code", "The Kubernetes control plane", "Your Helm charts", "Nothing", answer = 1,
        why = "All three run a managed control plane; you run workloads.")
    q("Which Kubernetes objects are fully portable between EKS, AKS and GKE?", "Ingress annotations", "Deployments and Services", "Node pool settings", "Cloud load balancer IDs", answer = 1,
        why = "Core objects are identical; ingress controllers and annotations differ.")
    q("How should pods get cloud permissions?", "Node-wide admin roles", "Pod Identity/IRSA, Entra Workload ID, or GKE Workload Identity Federation", "Keys in a ConfigMap", "Public resources", answer = 1,
        why = "Each maps a Kubernetes service account to a least-privilege cloud identity.")
    q("Which GKE mode manages nodes for you and bills per pod resources?", "Standard", "Autopilot", "Sole-tenant", "Bare metal", answer = 1,
        why = "Autopilot manages nodes; EKS Auto Mode and AKS Automatic are comparable.")
    q("What is the smallest deployable unit in Kubernetes?", "Container", "Pod", "Node", "Service", answer = 1,
        why = "Kubernetes schedules Pods, which wrap one or more containers.")
}

val iacCourse = course(
    "iac", "Infrastructure as Code on Every Cloud",
    "CloudFormation/CDK, Bicep, Infrastructure Manager and Terraform.",
    Level.Intermediate, Track.Automation, Icons.Outlined.DataObject, Color(0xFFE7157B),
    listOf("Native IaC tools", "Terraform providers", "Remote state"),
) {
    lesson("concepts", "Infrastructure as code: your options", 8) {
        p("""Infrastructure as code (IaC) means cloud resources are defined in files, reviewed in pull requests and deployed automatically. Console clicks create drift and can't be reviewed or reproduced.""")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Native declarative", "CloudFormation (YAML/JSON)", "Bicep (compiles to ARM JSON)", "Infrastructure Manager (runs Terraform)"),
            listOf("Real programming languages", "AWS CDK", "Pulumi", "Pulumi"),
            listOf("Serverless shortcut", "AWS SAM", "Azure Developer CLI (azd) templates", "Cloud Run YAML / gcloud"),
            listOf("Who tracks state", "CloudFormation stacks", "Azure Resource Manager (no state file)", "Infrastructure Manager stores Terraform state"),
            listOf("Multi-cloud option", "Terraform / OpenTofu / Pulumi", "Terraform / OpenTofu / Pulumi", "Terraform / OpenTofu / Pulumi"),
        ))
        bullets(
            "Repeatable environments (dev, test, prod) from the same code.",
            "Every change reviewed and recorded in Git.",
            "Disaster recovery: rebuild from code.",
            "Google's legacy Deployment Manager is being retired – use Infrastructure Manager or Terraform.",
        )
        takeaways(
            "Each cloud has a native option; Terraform works on all three.",
            "Pick one tool per codebase and never click-ops production.",
        )
    }
    lesson("cloudformation", "Native IaC: CloudFormation/CDK, Bicep & Infrastructure Manager", 12) {
        p("""Here is the same private, versioned storage bucket in each provider's native tool, plus how to preview and deploy it.""")
        h("AWS CloudFormation")
        code("yaml", """
            Resources:
              Files:
                Type: AWS::S3::Bucket
                Properties:
                  VersioningConfiguration: { Status: Enabled }
                  PublicAccessBlockConfiguration:
                    BlockPublicAcls: true
                    BlockPublicPolicy: true
                    IgnorePublicAcls: true
                    RestrictPublicBuckets: true
        """)
        code("bash", "aws cloudformation deploy --template-file files.yaml --stack-name files-dev\naws cloudformation detect-stack-drift --stack-name files-dev")
        p("""AWS CDK expresses the same in TypeScript or Python (new s3.Bucket(this, 'Files', { versioned: true, blockPublicAccess: BLOCK_ALL })) and synthesises CloudFormation.""")
        h("Azure Bicep")
        code("bicep", """
            param location string = resourceGroup().location
            resource sa 'Microsoft.Storage/storageAccounts@2023-05-01' = {
              name: 'stfiles${'$'}{uniqueString(resourceGroup().id)}'
              location: location
              sku: { name: 'Standard_ZRS' }
              kind: 'StorageV2'
              properties: { allowBlobPublicAccess: false, minimumTlsVersion: 'TLS1_2' }
            }
            resource blob 'Microsoft.Storage/storageAccounts/blobServices@2023-05-01' = {
              parent: sa
              name: 'default'
              properties: { isVersioningEnabled: true }
            }
        """)
        code("bash", "az deployment group what-if -g rg-lab --template-file main.bicep\naz deployment group create -g rg-lab --template-file main.bicep")
        h("Google Cloud Infrastructure Manager (Terraform)")
        code("hcl", """
            resource "google_storage_bucket" "files" {
              name                        = "files-dev-<suffix>"
              location                    = "EUROPE-WEST2"
              uniform_bucket_level_access = true
              public_access_prevention    = "enforced"
              versioning { enabled = true }
            }
        """)
        code("bash", """
            gcloud infra-manager deployments apply projects/PROJECT_ID/locations/europe-west2/deployments/files-dev \
              --local-source=. --service-account=projects/PROJECT_ID/serviceAccounts/iac@PROJECT_ID.iam.gserviceaccount.com
        """)
        h("Preview, drift and protection")
        table("", "CloudFormation", "Bicep / ARM", "Infrastructure Manager", rows = listOf(
            listOf("Preview", "Change sets", "what-if", "Terraform plan (previews)"),
            listOf("Drift", "Drift detection", "what-if against live state", "terraform plan shows drift"),
            listOf("Protect", "Termination protection, DeletionPolicy: Retain", "Resource locks, deployment stacks deny settings", "prevent_destroy lifecycle, deletion protection flags"),
        ))
        takeaways(
            "CloudFormation stacks, Bicep deployments and Infrastructure Manager deployments are the native units.",
            "Always preview: change sets, what-if, plan.",
        )
    }
    lesson("workflow", "Terraform on AWS, Azure & Google Cloud", 11) {
        p("""Terraform uses the same workflow on every cloud – only the provider block and resource types change.""")
        code("hcl", """
            terraform {
              required_providers {
                aws     = { source = "hashicorp/aws",     version = "~> 5.0" }
                azurerm = { source = "hashicorp/azurerm", version = "~> 4.0" }
                google  = { source = "hashicorp/google",  version = "~> 6.0" }
              }
            }

            provider "aws"     { region = "eu-west-2" }
            provider "azurerm" {
              features {}
              subscription_id = var.subscription_id
            }
            provider "google"  {
              project = var.project_id
              region  = "europe-west2"
            }
        """)
        table("Resource", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Network", "aws_vpc", "azurerm_virtual_network", "google_compute_network"),
            listOf("Subnet", "aws_subnet", "azurerm_subnet", "google_compute_subnetwork"),
            listOf("VM", "aws_instance", "azurerm_linux_virtual_machine", "google_compute_instance"),
            listOf("Bucket", "aws_s3_bucket", "azurerm_storage_account + container", "google_storage_bucket"),
            listOf("Module registry", "terraform-aws-modules", "Azure Verified Modules", "terraform-google-modules"),
        ))
        code("bash", """
            terraform init && terraform fmt && terraform validate
            terraform plan -out tfplan
            terraform apply tfplan
        """)
        bullets(
            "Apply default tags/labels: default_tags in the AWS provider; tags on resources (or Azure Policy) on Azure; default_labels in the Google provider.",
            "Authenticate with the CLIs locally (aws sso login, az login, gcloud auth application-default login) and with OIDC federation in CI.",
            "Always read the plan – '-/+' means destroy and recreate, which can mean data loss.",
        )
        takeaways(
            "One workflow – init, plan, apply – on all three clouds.",
            "Provider blocks and resource names are the only cloud-specific parts.",
        )
    }
    lesson("state", "Terraform remote state & best practices", 9) {
        p("""Terraform's state file maps code to real resources. Teams must store it remotely, encrypted and locked so two applies can't collide.""")
        code("hcl", """
            # AWS
            terraform {
              backend "s3" {
                bucket       = "acme-tf-state"
                key          = "network/prod.tfstate"
                region       = "eu-west-2"
                encrypt      = true
                use_lockfile = true
              }
            }

            # Azure (a blob lease provides locking)
            terraform {
              backend "azurerm" {
                resource_group_name  = "rg-tfstate"
                storage_account_name = "sttfstate<suffix>"
                container_name       = "tfstate"
                key                  = "network/prod.tfstate"
              }
            }

            # Google Cloud (locking built in)
            terraform {
              backend "gcs" {
                bucket = "acme-tf-state"
                prefix = "network/prod"
              }
            }
        """)
        bullets(
            "State can contain secrets – restrict access and encrypt (KMS, storage account encryption/CMK, CMEK).",
            "Enable versioning on the state bucket/container so you can recover from mistakes.",
            "Separate state per environment and component to limit blast radius; keep state in a dedicated account/subscription/project.",
            "Run plan on every pull request and apply on merge, using keyless CI credentials.",
            "Add Infracost and checkov/tflint to pull requests to catch cost and security issues on any cloud.",
        )
        takeaways(
            "Remote backends: s3, azurerm, gcs – all support locking.",
            "Small, separate states; plan in CI; apply via pipeline.",
        )
    }
    q("What is Azure's native, concise IaC language?", "CloudFormation", "Bicep", "HCL only", "Deployment Manager", answer = 1,
        why = "Bicep compiles to ARM templates and is Azure's recommended native IaC language.")
    q("How do you preview changes before deploying?", "CloudFormation change sets, Azure what-if, terraform plan", "Only by deploying to production", "Drift detection", "Resource locks", answer = 0,
        why = "Each tool can show proposed changes before applying them.")
    q("What does the AWS CDK produce when you synthesise an app?", "Terraform HCL", "A CloudFormation template", "A Bicep file", "A container image", answer = 1,
        why = "CDK apps synthesise to CloudFormation templates.")
    q("Which Terraform backends store state on the three clouds?", "s3, azurerm, gcs", "local only", "git", "consul only", answer = 0,
        why = "Each cloud's object storage can hold locked, encrypted Terraform state.")
    q("What is 'drift'?", "Slow deployments", "Real infrastructure differing from what the code defines", "Region latency", "A module type", answer = 1,
        why = "Drift appears when resources are changed outside IaC, for example in the console.")
}

val cicdCourse = course(
    "cicd", "CI/CD on Every Cloud",
    "Build, test and deploy safely with keyless authentication on AWS, Azure and Google Cloud.",
    Level.Intermediate, Track.Automation, Icons.Outlined.AllInclusive, Color(0xFF3F8624),
    listOf("Pipelines & OIDC", "Deployment strategies", "GitOps"),
) {
    lesson("pipelines", "Pipelines with keyless cloud authentication", 11) {
        bullets(
            "Continuous integration – build and test every commit.",
            "Continuous delivery – every change is deployable; production needs an approval.",
            "Continuous deployment – every passing change reaches production automatically.",
        )
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Build", "CodeBuild (buildspec.yml)", "Azure Pipelines (azure-pipelines.yml)", "Cloud Build (cloudbuild.yaml)"),
            listOf("Orchestrate / release", "CodePipeline + CodeDeploy", "Azure Pipelines stages & environments", "Cloud Deploy delivery pipelines"),
            listOf("GitHub Actions login", "aws-actions/configure-aws-credentials", "azure/login (federated credential)", "google-github-actions/auth (Workload Identity Federation)"),
        ))
        h("GitHub Actions: keyless login to each cloud")
        code("yaml", """
            permissions: { id-token: write, contents: read }
            steps:
              # AWS – assume an IAM role trusted for this repo
              - uses: aws-actions/configure-aws-credentials@v4
                with: { role-to-assume: "arn:aws:iam::<ACCOUNT_ID>:role/github-deploy", aws-region: eu-west-2 }

              # Azure – app registration / managed identity with a federated credential
              - uses: azure/login@v2
                with:
                  client-id: ${'$'}{{ secrets.AZURE_CLIENT_ID }}
                  tenant-id: ${'$'}{{ secrets.AZURE_TENANT_ID }}
                  subscription-id: ${'$'}{{ secrets.AZURE_SUBSCRIPTION_ID }}

              # Google Cloud – workload identity pool + provider
              - uses: google-github-actions/auth@v2
                with:
                  workload_identity_provider: projects/<NUMBER>/locations/global/workloadIdentityPools/github/providers/github
                  service_account: deployer@PROJECT_ID.iam.gserviceaccount.com
        """)
        tip("The Azure IDs above aren't secrets – they identify the app – but storing them as secrets keeps workflows tidy. No passwords or keys are stored for any cloud.")
        takeaways(
            "OIDC federation gives keyless CI access on all three clouds.",
            "Native pipelines: CodePipeline/CodeBuild, Azure Pipelines, Cloud Build/Cloud Deploy.",
        )
    }
    lesson("strategies", "Deployment strategies & rollback", 9) {
        table("Strategy", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Rolling", "ECS rolling update / ASG instance refresh", "VM Scale Set rolling upgrade / AKS rolling update", "MIG rolling update / GKE rolling update"),
            listOf("Blue/green", "CodeDeploy (ECS, EC2)", "App Service deployment slots (swap)", "Cloud Deploy / two MIGs behind the LB"),
            listOf("Canary / traffic split", "CodeDeploy canary for Lambda & ECS", "Container Apps revision traffic weights", "Cloud Run revision traffic split / Cloud Deploy canary"),
            listOf("Feature flags", "AWS AppConfig", "Azure App Configuration feature flags", "Firebase Remote Config / third-party flags"),
        ))
        code("bash", """
            # Send 10% of traffic to the new revision
            az containerapp ingress traffic set -n orders -g rg-lab --revision-weight orders--v2=10 orders--v1=90
            gcloud run services update-traffic orders --region=europe-west2 --to-revisions=orders-v2=10
            # AWS: configure a CodeDeploy deployment group with CodeDeployDefault.LambdaCanary10Percent5Minutes
        """)
        bullets(
            "Automatic rollback: CodeDeploy alarms, ECS deployment circuit breaker, Cloud Deploy verification and rollback, Azure Pipelines gates on Azure Monitor alerts.",
            "Instant manual rollback: swap App Service slots back, shift Container Apps or Cloud Run traffic to the previous revision.",
        )
        takeaways(
            "Every cloud supports rolling, blue/green and canary releases.",
            "Revision traffic splitting makes canaries easy on Container Apps and Cloud Run.",
        )
    }
    lesson("gitops", "GitOps on EKS, AKS & GKE", 8) {
        p("""GitOps makes Git the source of truth. An agent inside the cluster pulls manifests from Git and reconciles the cluster to match. CI only builds the image and updates the tag in Git – it never needs cluster credentials.""")
        table("", "EKS", "AKS", "GKE", rows = listOf(
            listOf("Agent", "Argo CD or Flux (Helm install)", "Flux via the GitOps (k8s-configuration) extension", "Config Sync (or Argo CD/Flux)"),
            listOf("Set up", "helm install argo-cd …", "az k8s-configuration flux create …", "Enable Config Sync in GKE / Fleet"),
            listOf("Image source", "ECR", "ACR", "Artifact Registry"),
        ))
        bullets(
            "Pull-based – nothing outside the cluster needs kubectl access.",
            "Every change is a commit – audit and roll back with git revert.",
            "Drift is corrected automatically on every cloud.",
        )
        takeaways(
            "Git → agent (Argo CD, Flux, Config Sync) → cluster.",
            "GitOps works identically on all three because it targets the Kubernetes API.",
        )
    }
    q("How should a CI pipeline authenticate to AWS, Azure or Google Cloud?", "Long-lived keys in CI secrets", "OIDC federation to a cloud identity", "A shared admin password", "Root/owner credentials", answer = 1,
        why = "Federation issues short-lived credentials without stored keys on all three clouds.")
    q("Which is Google Cloud's managed build service?", "CodeBuild", "Azure Pipelines", "Cloud Build", "Cloud Scheduler", answer = 2,
        why = "Cloud Build runs builds; Cloud Deploy handles releases.")
    q("How do you send 10% of traffic to a new Cloud Run revision?", "gcloud run services update-traffic --to-revisions=NEW=10", "Delete the old revision", "Change DNS TTL", "Resize the instance", answer = 0,
        why = "Cloud Run splits traffic between revisions natively, like Container Apps.")
    q("What can trigger an automatic rollback?", "A Git tag", "A failing health check or monitoring alarm", "A storage upload", "A DNS change", answer = 1,
        why = "CodeDeploy alarms, Cloud Deploy verification and pipeline gates roll back on failure signals.")
    q("In GitOps, what is the source of truth?", "The cluster", "Git", "The CI server", "The registry", answer = 1,
        why = "Desired state lives in Git; agents reconcile clusters to it.")
}
