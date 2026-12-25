package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AllInclusive
import androidx.compose.material.icons.outlined.DataObject
import androidx.compose.material.icons.outlined.DeviceHub
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.ui.graphics.Color

val containersCourse = course(
    "containers", "Containers on AWS: Docker, ECR & ECS",
    "Package apps with Docker and run them on Amazon ECS and AWS Fargate.",
    Level.Beginner, Track.Automation, Icons.Outlined.Inventory2, Color(0xFFED7100),
    listOf("Docker images", "Amazon ECR", "ECS task definitions", "Fargate"),
) {
    aws("Amazon ECR", "Amazon ECS", "AWS Fargate", "Application Load Balancer", "CloudWatch Logs", "Secrets Manager")
    exam("Solutions Architect – Associate · Developer – Associate")
    lesson("why-containers", "Containers vs VMs – and your options on AWS", 6) {
        p("""A container packages an app with its dependencies and runs as an isolated process sharing the host kernel. VMs (EC2) virtualise hardware and run a full OS. Containers start in milliseconds and pack densely.""")
        table("Run containers on…", "You manage", "Choose when", rows = listOf(
            listOf("Amazon ECS on Fargate", "Task definitions only", "Simplest serverless containers – the default choice"),
            listOf("Amazon ECS on EC2", "Instances + tasks", "GPUs, specific instance types, maximum cost control"),
            listOf("Amazon EKS", "Kubernetes workloads", "You need Kubernetes APIs, tooling or portability"),
            listOf("AWS Lambda (container images)", "Function code", "Event-driven, short-running tasks"),
        ))
        tip("For most new container workloads on AWS, start with ECS on Fargate – no servers or cluster control plane to manage.")
        takeaways(
            "Containers share the kernel; VMs run full operating systems.",
            "ECS + Fargate is the simplest way to run containers on AWS.",
        )
    }
    lesson("dockerfile", "Dockerfiles & images", 9) {
        p("""A Dockerfile is a recipe for an image. Each instruction creates a cached layer, so order from least to most frequently changing. Use multi-stage builds to keep runtime images small – and consider ARM64 images to run on cheaper Graviton/Fargate ARM.""")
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
            EXPOSE 3000
            CMD ["node", "dist/server.js"]
        """)
        code("bash", """
            docker build -t orders:1.0 .
            docker buildx build --platform linux/arm64 -t orders:1.0-arm64 .
            docker run -d -p 3000:3000 orders:1.0 && curl localhost:3000/health
        """)
        takeaways(
            "Multi-stage builds → small images.",
            "Copy dependency manifests before source to maximise caching.",
            "Run as non-root; build ARM64 images for Graviton savings.",
        )
    }
    lesson("registries", "Amazon ECR", 7) {
        p("""Amazon Elastic Container Registry (ECR) is AWS's private image registry, integrated with IAM, ECS, EKS and Lambda.""")
        code("bash", """
            ACCOUNT=123456789012; REGION=eu-west-2
            REPO=${'$'}ACCOUNT.dkr.ecr.${'$'}REGION.amazonaws.com/orders

            aws ecr create-repository --repository-name orders \
              --image-scanning-configuration scanOnPush=true
            aws ecr get-login-password --region ${'$'}REGION |
              docker login --username AWS --password-stdin ${'$'}ACCOUNT.dkr.ecr.${'$'}REGION.amazonaws.com
            docker tag orders:1.0 ${'$'}REPO:1.0
            docker push ${'$'}REPO:1.0
        """)
        bullets(
            "Turn on scan on push (or Amazon Inspector enhanced scanning) for vulnerabilities.",
            "Lifecycle policies delete untagged and old images automatically.",
            "Make tags immutable so a tag always means the same image.",
            "Tag images with the Git commit SHA for traceability.",
        )
        takeaways(
            "ECR = private, IAM-secured registry for AWS workloads.",
            "Scan, use lifecycle policies and immutable tags.",
        )
    }
    lesson("ecs-fargate", "Running containers on ECS & Fargate", 10) {
        bullets(
            "Cluster – a logical grouping of services and tasks.",
            "Task definition – the blueprint: image, CPU/memory, ports, environment, secrets, log configuration and IAM roles.",
            "Task – a running instance of a task definition.",
            "Service – keeps N tasks running, replaces failed ones, registers them with a load balancer and handles rolling deployments.",
            "Task role – permissions for your app (e.g. read S3). Execution role – lets ECS pull from ECR and write logs.",
        )
        code("json", """
            {
              "family": "orders",
              "requiresCompatibilities": ["FARGATE"],
              "networkMode": "awsvpc",
              "cpu": "512", "memory": "1024",
              "runtimePlatform": { "cpuArchitecture": "ARM64", "operatingSystemFamily": "LINUX" },
              "executionRoleArn": "arn:aws:iam::123456789012:role/ecsTaskExecutionRole",
              "taskRoleArn": "arn:aws:iam::123456789012:role/orders-task",
              "containerDefinitions": [{
                "name": "orders",
                "image": "123456789012.dkr.ecr.eu-west-2.amazonaws.com/orders:1.0",
                "portMappings": [{ "containerPort": 3000 }],
                "secrets": [{ "name": "DB_PASSWORD", "valueFrom": "arn:aws:secretsmanager:eu-west-2:123456789012:secret:prod/app/db" }],
                "logConfiguration": { "logDriver": "awslogs",
                  "options": { "awslogs-group": "/ecs/orders", "awslogs-region": "eu-west-2", "awslogs-stream-prefix": "app" } }
              }]
            }
        """)
        code("bash", """
            aws ecs register-task-definition --cli-input-json file://taskdef.json
            aws ecs update-service --cluster prod --service orders \
              --task-definition orders --force-new-deployment
            aws ecs wait services-stable --cluster prod --services orders
        """)
        tip("Run Fargate tasks in private subnets behind an ALB, enable the deployment circuit breaker for automatic rollback, and scale with Service Auto Scaling on CPU or request count.")
        takeaways(
            "Task definition = blueprint; service = keeps tasks running behind a load balancer.",
            "Task role for app permissions, execution role for pulling images and logging.",
            "Fargate removes server management entirely.",
        )
    }
    q("Which AWS service stores private container images?", "Amazon ECR", "Amazon EBS", "AWS CodeArtifact", "Amazon S3 Glacier", answer = 0,
        why = "Elastic Container Registry is AWS's managed Docker/OCI registry.")
    q("What runs ECS tasks without you managing any EC2 instances?", "EC2 launch type", "AWS Fargate", "Elastic Beanstalk", "AWS Batch on EC2", answer = 1,
        why = "Fargate is serverless compute for containers.")
    q("Your container needs to read from S3. Where do you grant that permission?", "Execution role", "Task role", "ECR repository policy", "Security group", answer = 1,
        why = "The task role gives the application permissions; the execution role is for ECS itself (pull images, write logs).")
    q("Which ECS object keeps a desired number of tasks running behind a load balancer?", "Task definition", "Service", "Cluster", "Capacity provider", answer = 1,
        why = "An ECS service maintains the desired count and integrates with ELB.")
    q("Why use a multi-stage Dockerfile?", "To run multiple apps", "To produce a smaller runtime image", "To skip caching", "To support Windows only", answer = 1,
        why = "Build tools stay in the build stage; only artifacts are copied into the final image.")
}

val kubernetesCourse = course(
    "kubernetes", "Kubernetes on Amazon EKS",
    "Run Kubernetes the AWS way with EKS, Karpenter, load balancing and Pod Identity.",
    Level.Intermediate, Track.Automation, Icons.Outlined.DeviceHub, Color(0xFF326CE5),
    listOf("Kubernetes objects", "EKS architecture", "AWS Load Balancer Controller", "Pod Identity & Karpenter"),
) {
    aws("Amazon EKS", "EKS managed node groups", "EKS Auto Mode", "Karpenter", "AWS Load Balancer Controller", "EKS Pod Identity", "Amazon ECR", "CloudWatch Container Insights")
    exam("Certified Kubernetes Administrator (CKA) · DevOps Engineer – Professional")
    lesson("architecture", "Kubernetes & EKS architecture", 9) {
        p("""Kubernetes schedules containers across a cluster and continuously reconciles actual state to the desired state you declare in YAML. Amazon EKS runs the Kubernetes control plane for you – highly available across multiple AZs, patched and scaled by AWS.""")
        table("Layer", "Who runs it on EKS", rows = listOf(
            listOf("Control plane (API server, etcd, scheduler)", "AWS"),
            listOf("Managed node groups (EC2)", "You choose instance types; AWS handles provisioning and updates"),
            listOf("Karpenter / EKS Auto Mode", "Just-in-time node provisioning and lifecycle"),
            listOf("Fargate profiles", "Serverless pods – no nodes at all"),
            listOf("Your workloads", "You"),
        ))
        code("bash", """
            eksctl create cluster --name prod --region eu-west-2 \
              --version 1.31 --nodegroup-name default --node-type m7g.large --nodes 3
            aws eks update-kubeconfig --name prod --region eu-west-2
            kubectl get nodes -o wide
        """)
        tip("Pods get real VPC IP addresses via the Amazon VPC CNI, so plan subnets with plenty of free IPs (often /20 or larger for EKS).")
        takeaways(
            "EKS = managed, multi-AZ Kubernetes control plane.",
            "Nodes via managed node groups, Karpenter/Auto Mode or Fargate.",
            "Pods use VPC IPs – size subnets generously.",
        )
    }
    lesson("workloads", "Pods, Deployments & Services on EKS", 10) {
        bullets(
            "Pod – smallest deployable unit; Deployment – rolling updates for stateless apps.",
            "Service – stable endpoint for pods (ClusterIP inside the cluster).",
            "Ingress – HTTP routing; on EKS the AWS Load Balancer Controller turns an Ingress into an ALB (and a LoadBalancer Service into an NLB).",
        )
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
                      image: 123456789012.dkr.ecr.eu-west-2.amazonaws.com/orders:1.0
                      ports: [{ containerPort: 3000 }]
                      resources: { requests: { cpu: 250m, memory: 256Mi }, limits: { memory: 512Mi } }
                      readinessProbe: { httpGet: { path: /health, port: 3000 } }
            ---
            apiVersion: v1
            kind: Service
            metadata: { name: orders }
            spec: { selector: { app: orders }, ports: [{ port: 80, targetPort: 3000 }] }
            ---
            apiVersion: networking.k8s.io/v1
            kind: Ingress
            metadata:
              name: orders
              annotations:
                alb.ingress.kubernetes.io/scheme: internet-facing
                alb.ingress.kubernetes.io/target-type: ip
            spec:
              ingressClassName: alb
              rules: [{ http: { paths: [{ path: /, pathType: Prefix,
                backend: { service: { name: orders, port: { number: 80 } } } }] } }]
        """)
        code("bash", """
            kubectl apply -f orders.yaml
            kubectl get ingress orders     # shows the ALB DNS name
            kubectl rollout status deploy/orders
            kubectl rollout undo deploy/orders
        """)
        takeaways(
            "Deployments manage pods; Services give them stable endpoints.",
            "AWS Load Balancer Controller maps Ingress → ALB.",
        )
    }
    lesson("config-scale", "Scaling, permissions & Helm on EKS", 9) {
        bullets(
            "EKS Pod Identity (or IRSA) – give a Kubernetes service account an IAM role so pods call AWS APIs without keys.",
            "Horizontal Pod Autoscaler – scales replicas on CPU/memory (requires metrics-server).",
            "Karpenter – watches for unschedulable pods and launches right-sized EC2 nodes (including Spot and Graviton) in seconds.",
            "Helm – package manager for Kubernetes; most add-ons (LB controller, metrics-server, external-dns) install via Helm or as EKS add-ons.",
            "Secrets – sync from AWS Secrets Manager with the Secrets Store CSI driver or External Secrets Operator.",
            "Observability – CloudWatch Container Insights for cluster, node and pod metrics and logs.",
        )
        code("bash", """
            aws eks create-pod-identity-association --cluster-name prod \
              --namespace default --service-account orders \
              --role-arn arn:aws:iam::123456789012:role/orders-s3-read
            kubectl autoscale deploy orders --cpu-percent=60 --min=3 --max=15
            helm repo add eks https://aws.github.io/eks-charts
            helm install aws-load-balancer-controller eks/aws-load-balancer-controller \
              -n kube-system --set clusterName=prod
        """)
        tip("Upgrade EKS versions regularly – each Kubernetes version has a limited standard support window, and extended support costs extra.")
        takeaways(
            "Pod Identity = IAM roles for pods, no keys.",
            "HPA scales pods; Karpenter scales nodes.",
            "Helm packages and installs apps and add-ons.",
        )
    }
    q("What does AWS manage in Amazon EKS?", "Your application pods", "The Kubernetes control plane", "Your Helm charts", "Nothing", answer = 1,
        why = "EKS runs a highly available control plane (API server, etcd) across multiple AZs.")
    q("Which component turns a Kubernetes Ingress into an Application Load Balancer?", "kube-proxy", "AWS Load Balancer Controller", "CoreDNS", "Karpenter", answer = 1,
        why = "The AWS Load Balancer Controller provisions ALBs for Ingresses and NLBs for Services.")
    q("How should pods get permission to read S3?", "Node instance role for everything", "EKS Pod Identity / IRSA role for the service account", "Access keys in a ConfigMap", "Public bucket", answer = 1,
        why = "Pod Identity/IRSA gives least-privilege temporary credentials per service account.")
    q("Which tool launches right-sized EC2 nodes when pods can't be scheduled?", "HPA", "Karpenter", "Helm", "kubectl", answer = 1,
        why = "Karpenter provisions nodes just-in-time based on pending pod requirements.")
    q("What is the smallest deployable unit in Kubernetes?", "Container", "Pod", "Node", "Service", answer = 1,
        why = "Kubernetes schedules Pods, which wrap one or more containers.")
}

val iacCourse = course(
    "iac", "Infrastructure as Code on AWS",
    "Define AWS infrastructure with CloudFormation, the AWS CDK and Terraform.",
    Level.Intermediate, Track.Automation, Icons.Outlined.DataObject, Color(0xFFE7157B),
    listOf("CloudFormation", "AWS CDK", "Terraform AWS provider", "Remote state"),
) {
    aws("AWS CloudFormation", "AWS CDK", "AWS SAM", "Terraform AWS provider", "S3 (state)", "DynamoDB (locks)", "CloudFormation StackSets")
    exam("AWS operations Associate exam · DevOps Engineer – Professional · HashiCorp Terraform Associate")
    lesson("concepts", "IaC on AWS: your options", 7) {
        p("""Infrastructure as Code means AWS resources are defined in files, reviewed in pull requests and deployed automatically. Console clicks create drift and can't be reviewed or reproduced.""")
        table("Tool", "Language", "Strengths", rows = listOf(
            listOf("AWS CloudFormation", "YAML/JSON", "Native, no state to manage, drift detection, StackSets for many accounts"),
            listOf("AWS CDK", "TypeScript, Python, Java, Go…", "Real programming language, high-level constructs; synthesises CloudFormation"),
            listOf("AWS SAM", "YAML (CloudFormation extension)", "Concise serverless apps (Lambda, API Gateway)"),
            listOf("Terraform / OpenTofu", "HCL", "Multi-cloud, huge ecosystem; you manage state"),
        ))
        bullets(
            "Repeatable environments (dev, staging, prod) from the same code.",
            "Every change reviewed and recorded in Git.",
            "Disaster recovery: rebuild from code.",
        )
        takeaways(
            "CloudFormation/CDK/SAM are AWS-native; Terraform is multi-cloud.",
            "Pick one per codebase and never click-ops production.",
        )
    }
    lesson("cloudformation", "CloudFormation & the AWS CDK", 10) {
        p("""CloudFormation deploys a template as a stack. You update by changing the template; review the change set first to see what will be added, modified or replaced.""")
        code("yaml", """
            AWSTemplateFormatVersion: "2010-09-09"
            Parameters:
              Env: { Type: String, AllowedValues: [dev, prod] }
            Resources:
              LogsBucket:
                Type: AWS::S3::Bucket
                Properties:
                  BucketName: !Sub "acme-logs-${'$'}{Env}-${'$'}{AWS::AccountId}"
                  VersioningConfiguration: { Status: Enabled }
                  PublicAccessBlockConfiguration:
                    BlockPublicAcls: true
                    BlockPublicPolicy: true
                    IgnorePublicAcls: true
                    RestrictPublicBuckets: true
            Outputs:
              BucketArn: { Value: !GetAtt LogsBucket.Arn }
        """, )
        code("bash", """
            aws cloudformation deploy --template-file logs.yaml \
              --stack-name logs-dev --parameter-overrides Env=dev
            aws cloudformation detect-stack-drift --stack-name logs-dev
        """)
        h("The same thing in the AWS CDK (TypeScript)")
        code("typescript", """
            import * as cdk from 'aws-cdk-lib';
            import * as s3 from 'aws-cdk-lib/aws-s3';

            export class LogsStack extends cdk.Stack {
              constructor(scope: cdk.App, id: string, props?: cdk.StackProps) {
                super(scope, id, props);
                new s3.Bucket(this, 'Logs', {
                  versioned: true,
                  blockPublicAccess: s3.BlockPublicAccess.BLOCK_ALL,
                  encryption: s3.BucketEncryption.S3_MANAGED,
                  enforceSSL: true,
                });
              }
            }
        """)
        code("bash", "npx cdk bootstrap   # once per account/region\nnpx cdk diff\nnpx cdk deploy")
        tip("Enable termination protection on production stacks and set DeletionPolicy: Retain on stateful resources like databases and buckets.")
        takeaways(
            "Stacks, change sets and drift detection are CloudFormation's core.",
            "CDK synthesises CloudFormation from real code with secure defaults.",
        )
    }
    lesson("workflow", "Terraform with the AWS provider", 10) {
        code("hcl", """
            terraform {
              required_providers {
                aws = { source = "hashicorp/aws", version = "~> 5.0" }
              }
            }

            provider "aws" {
              region = "eu-west-2"
              default_tags { tags = { project = "orders", managed_by = "terraform" } }
            }

            module "vpc" {
              source  = "terraform-aws-modules/vpc/aws"
              version = "~> 5.0"
              name    = "prod"
              cidr    = "10.0.0.0/16"
              azs             = ["eu-west-2a", "eu-west-2b"]
              public_subnets  = ["10.0.0.0/24", "10.0.1.0/24"]
              private_subnets = ["10.0.10.0/24", "10.0.11.0/24"]
              enable_nat_gateway = true
            }
        """)
        code("bash", """
            terraform init && terraform fmt && terraform validate
            terraform plan -out tfplan
            terraform apply tfplan
        """)
        tip("default_tags in the AWS provider tags every resource automatically – a huge win for cost allocation.")
        takeaways(
            "The AWS provider maps HCL resources to AWS APIs.",
            "Community modules (terraform-aws-modules) speed up common patterns.",
            "init → plan → apply; always read the plan.",
        )
    }
    lesson("state", "Terraform state on AWS & best practices", 8) {
        p("""Terraform's state file maps code to real AWS resources. For teams, store it in S3 with versioning and encryption, and lock it so two applies can't run at once.""")
        code("hcl", """
            terraform {
              backend "s3" {
                bucket       = "acme-tf-state"
                key          = "network/prod.tfstate"
                region       = "eu-west-2"
                encrypt      = true
                use_lockfile = true   # S3-native locking (newer Terraform); older setups use a DynamoDB table
              }
            }
        """)
        bullets(
            "State can contain secrets – restrict bucket access and encrypt with KMS.",
            "Separate state per environment and per component to limit blast radius.",
            "Run plan in CI on every PR and apply on merge, using an OIDC role – not keys.",
            "Use Infracost and checkov in PRs to catch cost and security issues.",
        )
        takeaways(
            "S3 backend + locking + encryption is the AWS standard.",
            "Small, separate states; plan in CI; apply via pipeline.",
        )
    }
    q("What does AWS CloudFormation deploy a template as?", "A pipeline", "A stack", "A bundle", "A workspace", answer = 1,
        why = "CloudFormation provisions and manages resources as a stack.")
    q("How do you preview CloudFormation changes before applying them?", "Drift detection", "A change set", "StackSets", "Rollback triggers", answer = 1,
        why = "Change sets show what will be added, modified or replaced.")
    q("What does the AWS CDK produce when you synthesise an app?", "Terraform HCL", "A CloudFormation template", "A Docker image", "A Lambda layer", answer = 1,
        why = "CDK apps synthesise to CloudFormation templates that CloudFormation deploys.")
    q("Where is Terraform state typically stored for AWS teams?", "On a laptop", "In an S3 bucket with locking and encryption", "In the Git repo", "In CloudWatch Logs", answer = 1,
        why = "The S3 backend is shared, versioned and lockable.")
    q("Which detects resources changed outside CloudFormation?", "Change sets", "Drift detection", "Stack policies", "Outputs", answer = 1,
        why = "Drift detection compares the stack's expected configuration with actual resources.")
}

val cicdCourse = course(
    "cicd", "CI/CD on AWS",
    "Build, test and deploy to AWS automatically – safely and without stored keys.",
    Level.Intermediate, Track.Automation, Icons.Outlined.AllInclusive, Color(0xFF3F8624),
    listOf("GitHub Actions + OIDC", "CodePipeline & CodeBuild", "CodeDeploy strategies", "GitOps on EKS"),
) {
    aws("AWS CodePipeline", "AWS CodeBuild", "AWS CodeDeploy", "IAM OIDC providers", "Amazon ECR", "Amazon ECS", "Amazon EKS", "AppConfig")
    exam("Developer – Associate · DevOps Engineer – Professional")
    lesson("pipelines", "Pipelines: GitHub Actions + OIDC and CodePipeline", 10) {
        bullets(
            "Continuous Integration – build and test every commit.",
            "Continuous Delivery – every change is deployable; production needs an approval.",
            "Continuous Deployment – every passing change goes to production automatically.",
        )
        p("""Two common AWS setups: GitHub Actions authenticating to AWS with OIDC (no stored keys), or AWS-native CodePipeline orchestrating CodeBuild (build/test) and CodeDeploy/ECS/CloudFormation (deploy).""")
        code("yaml", """
            # .github/workflows/deploy.yml
            on: { push: { branches: [main] } }
            permissions: { id-token: write, contents: read }
            jobs:
              deploy:
                runs-on: ubuntu-latest
                steps:
                  - uses: actions/checkout@v4
                  - uses: aws-actions/configure-aws-credentials@v4
                    with:
                      role-to-assume: arn:aws:iam::123456789012:role/github-deploy
                      aws-region: eu-west-2
                  - uses: aws-actions/amazon-ecr-login@v2
                  - run: |
                      docker build -t ${'$'}ECR/orders:${'$'}{{ github.sha }} .
                      docker push ${'$'}ECR/orders:${'$'}{{ github.sha }}
        """)
        code("yaml", """
            # buildspec.yml for AWS CodeBuild
            version: 0.2
            phases:
              install:  { runtime-versions: { nodejs: 22 } }
              build:    { commands: [ "npm ci", "npm test", "npm run build" ] }
            artifacts: { files: [ "dist/**/*", "appspec.yml" ] }
        """)
        tip("The IAM role's trust policy should only allow your repo and branch (token.actions.githubusercontent.com:sub = repo:org/app:ref:refs/heads/main).")
        takeaways(
            "OIDC federation = keyless CI access to AWS.",
            "CodeBuild runs buildspec.yml; CodePipeline chains stages.",
        )
    }
    lesson("strategies", "Deployment strategies with CodeDeploy, ECS & Lambda", 8) {
        table("Strategy", "On AWS", "Trade-off", rows = listOf(
            listOf("Rolling", "ECS rolling update, ASG instance refresh", "Simple; mixed versions briefly"),
            listOf("Blue/Green", "CodeDeploy for ECS/EC2 – shift ALB traffic to a new task set", "Instant rollback; double capacity briefly"),
            listOf("Canary / Linear", "CodeDeploy for Lambda aliases (e.g. 10% for 5 min) or Route 53 weighted", "Low risk; needs good alarms"),
            listOf("Feature flags", "AWS AppConfig feature flags", "Decouples deploy from release"),
        ))
        bullets(
            "Attach CloudWatch alarms to deployments so CodeDeploy rolls back automatically.",
            "ECS deployment circuit breaker rolls back failed rolling deployments.",
        )
        takeaways(
            "Blue/green and canary minimise user impact.",
            "Automatic rollback on alarms is the safety net.",
        )
    }
    lesson("gitops", "GitOps on Amazon EKS", 7) {
        p("""GitOps makes Git the source of truth. Argo CD or Flux runs inside your EKS cluster, pulls manifests from Git and reconciles the cluster to match. CI only builds the image and updates the tag in Git – it never needs cluster credentials.""")
        bullets(
            "Pull-based – nothing outside the cluster needs kubectl access.",
            "Every change is a commit – audit and roll back with git revert.",
            "Drift is corrected automatically.",
        )
        takeaways(
            "Git → Argo CD/Flux → EKS.",
            "CI builds and pushes to ECR; Git changes trigger deploys.",
        )
    }
    q("How should GitHub Actions authenticate to AWS?", "IAM user keys in repo secrets", "OIDC federation to an IAM role", "Root credentials", "A shared password", answer = 1,
        why = "OIDC issues short-lived credentials without storing keys.")
    q("Which file tells AWS CodeBuild what to run?", "appspec.yml", "buildspec.yml", "template.yaml", "taskdef.json", answer = 1,
        why = "CodeBuild reads build commands from buildspec.yml.")
    q("Which service can shift Lambda alias traffic 10% at a time with automatic rollback?", "CodeBuild", "CodeDeploy", "CodeArtifact", "CloudFormation drift detection", answer = 1,
        why = "CodeDeploy supports canary and linear traffic shifting for Lambda and ECS.")
    q("What triggers an automatic CodeDeploy rollback?", "A Git tag", "A CloudWatch alarm", "An S3 upload", "A Route 53 record", answer = 1,
        why = "Deployments can be configured to roll back when associated alarms fire.")
    q("In GitOps on EKS, what is the source of truth?", "The cluster", "Git", "CodePipeline", "ECR", answer = 1,
        why = "Desired state lives in Git; Argo CD/Flux reconcile the cluster to it.")
}
