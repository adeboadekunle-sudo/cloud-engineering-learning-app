package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color

internal val projectsPart1 = listOf(
    project("static-site", "Static Website with CDN & HTTPS", "Host a fast, secure portfolio site for pennies a month.",
        Level.Beginner, 3, Icons.Outlined.Language, Color(0xFF2F6FED)) {
        brief("""Your first public cloud deployment: publish a personal portfolio or résumé site from object storage, put a CDN in front of it, serve it over HTTPS on your own domain, and keep the bucket private.""")
        arch("""
            User ──HTTPS──▶ DNS (Route 53)
                              │
                              ▼
                     CDN (CloudFront) + TLS cert (ACM)
                              │  origin access control
                              ▼
                     Private bucket (S3) ◀── aws s3 sync
        """)
        stack("S3", "CloudFront", "ACM", "Route 53", "AWS CLI")
        alsoOn("Azure: Storage static website + Front Door · GCP: Cloud Storage + Cloud CDN + load balancer")
        courses("m01", "m02", "m04", "m05", "m06")
        objectives("Use object storage as a web origin", "Configure a CDN with TLS", "Lock a bucket so only the CDN can read it", "Point a custom domain with DNS")
        step("Build the site", "Create a simple index.html, 404.html and a CSS file. Any static site generator (Hugo, Astro, plain HTML) works.")
        step("Create a private bucket", "Create a bucket in your nearest region. Leave 'Block all public access' ON – the CDN will be the only reader.",
            "aws s3 mb s3://my-portfolio-site-2026 --region eu-west-2\naws s3 sync ./site s3://my-portfolio-site-2026 --delete")
        step("Request a TLS certificate", "In ACM (us-east-1 for CloudFront) request a public certificate for your domain and validate it with a DNS record.")
        step("Create the CDN distribution", "Origin = your bucket with Origin Access Control. Default root object index.html, redirect HTTP→HTTPS, attach the certificate and your domain as an alternate name. Apply the bucket policy the console generates.")
        step("Point your domain", "Create an alias A/AAAA record in Route 53 (or a CNAME at your registrar) to the distribution's domain name.")
        step("Automate publishing", "Write a deploy.sh that syncs the folder and invalidates the CDN cache.",
            "aws s3 sync ./site s3://my-portfolio-site-2026 --delete\naws cloudfront create-invalidation --distribution-id E123ABC --paths '/*'")
        done("https://yourdomain loads with a valid padlock", "Direct bucket URL returns Access Denied", "HTTP redirects to HTTPS", "Custom 404 page works")
        stretch("Deploy automatically from GitHub Actions on push", "Add security headers with a CDN response headers policy", "Add a visitor counter using a serverless function")
    },

    project("linux-server", "Hardened Linux Web Server", "Launch, bootstrap and lock down a VM the professional way.",
        Level.Beginner, 3, Icons.Outlined.Dns, Color(0xFF0F9D8A)) {
        brief("""Launch a virtual machine, bootstrap it automatically with cloud-init, serve a site with Nginx, and harden it: SSH keys only, firewall, automatic security updates and no public SSH.""")
        arch("""
            You ──SSM Session / IAP──▶ VM (Ubuntu, private SSH)
            Internet ──80/443──▶ Security group ──▶ Nginx on VM
                                     cloud-init installs + hardens on first boot
        """)
        stack("EC2", "Ubuntu", "cloud-init", "Nginx", "UFW", "SSM Session Manager")
        alsoOn("Azure: VM + Bastion · GCP: Compute Engine + IAP TCP forwarding")
        courses("m05", "m03", "m08", "m06")
        objectives("Bootstrap servers with user data", "Apply OS hardening", "Access instances without opening port 22")
        step("Write a cloud-init file", "User data runs on first boot. Install Nginx, enable unattended upgrades and the firewall.", """
            #cloud-config
            package_update: true
            packages: [nginx, ufw, fail2ban, unattended-upgrades]
            runcmd:
              - ufw allow 'Nginx Full'
              - ufw --force enable
              - systemctl enable --now nginx fail2ban
              - echo '<h1>Hello from cloud-init</h1>' > /var/www/html/index.html
        """, "yaml")
        step("Create a least-privilege security group", "Allow inbound 80 and 443 from anywhere. Do NOT open 22. Allow all outbound.")
        step("Launch the instance", "Use an Ubuntu LTS image, a small instance type, the security group, the user data above, and an IAM role with AmazonSSMManagedInstanceCore.")
        step("Connect without SSH", "Use Session Manager from the console or CLI to get a shell.", "aws ssm start-session --target i-0abc123def456")
        step("Harden SSH config anyway", "Disable password and root login in /etc/ssh/sshd_config, then restart sshd.",
            "sudo sed -i 's/^#\\?PasswordAuthentication.*/PasswordAuthentication no/; s/^#\\?PermitRootLogin.*/PermitRootLogin no/' /etc/ssh/sshd_config\nsudo systemctl restart ssh")
        step("Verify", "Check services, firewall status and logs.", "systemctl status nginx\nsudo ufw status verbose\njournalctl -u nginx --since today")
        done("Site served on port 80", "Port 22 is closed to the internet", "Shell access works via Session Manager", "Unattended upgrades enabled")
        stretch("Add a free TLS certificate with Certbot", "Bake the setup into a custom image with Packer", "Ship Nginx logs to CloudWatch Logs")
    },

    project("account-baseline", "Secure Cloud Account Baseline", "Set up a new cloud account like a security engineer would.",
        Level.Beginner, 2, Icons.Outlined.AdminPanelSettings, Color(0xFFD64545)) {
        brief("""Before building anything, secure the account: protect the root user, set up SSO-style admin access, enable an audit trail and threat detection, and create a budget alarm so surprises never reach your card.""")
        arch("""
            Root user (MFA, locked away)
            IAM Identity Center ──▶ Admin / ReadOnly permission sets ──▶ You
            CloudTrail (all regions) ──▶ Encrypted log bucket
            GuardDuty ──▶ findings ──▶ email (SNS)
            Budgets ──▶ alert at 80% / 100%
        """)
        stack("IAM", "IAM Identity Center", "CloudTrail", "GuardDuty", "AWS Budgets", "SNS")
        alsoOn("Azure: Entra ID + PIM, Activity Log, Defender for Cloud, Cost Management · GCP: Cloud Identity, Audit Logs, Security Command Center, Budgets")
        courses("m03", "m08", "m01", "m02", "m11", "m12", "m15")
        objectives("Apply least privilege for humans", "Enable audit logging", "Detect threats and cost anomalies early")
        step("Protect the root user", "Enable hardware or app MFA on root, delete any root access keys, and store credentials safely. Use root only for account-level tasks.")
        step("Create admin access via SSO", "Enable IAM Identity Center, create a user for yourself, and assign AdministratorAccess and ReadOnlyAccess permission sets. Use ReadOnly by default.")
        step("Enable an organisation-wide trail", "Create a multi-region CloudTrail writing to an encrypted, versioned S3 bucket with log file validation on.")
        step("Turn on threat detection", "Enable GuardDuty and route HIGH severity findings to your email via EventBridge → SNS.")
        step("Create budget alarms", "Create a monthly cost budget (e.g. 10 USD) with alerts at 80% actual and 100% forecasted.")
        step("Check your posture", "Use IAM Access Analyzer and the IAM credential report to confirm no unused keys or public resources.",
            "aws iam generate-credential-report && aws iam get-credential-report --query Content --output text | base64 -d")
        done("Root has MFA and no access keys", "You sign in via SSO, not an IAM user", "CloudTrail logs appear in the bucket", "A test budget alert email arrives")
        stretch("Enable AWS Config with a conformance pack", "Add a Service Control Policy denying regions you don't use", "Codify the baseline with Terraform")
    },

    project("backup-automation", "Automated Backups to Object Storage", "Script nightly, encrypted, auto-expiring backups.",
        Level.Beginner, 2, Icons.Outlined.Backup, Color(0xFFE08A00)) {
        brief("""Write a production-quality Bash backup script that archives directories and a database dump, uploads them to object storage, and relies on lifecycle rules to move old backups to cheaper tiers and delete them automatically.""")
        arch("""
            cron / systemd timer ──▶ backup.sh
                 tar + pg_dump ──▶ gzip ──▶ s3 cp (SSE-KMS)
            Bucket lifecycle: 30d → Infrequent Access, 90d → Glacier, 365d → delete
        """)
        stack("Bash", "S3", "KMS", "systemd timers", "IAM role")
        alsoOn("Azure: Blob Storage lifecycle management · GCP: Cloud Storage Object Lifecycle")
        courses("m05", "m06", "m03", "m08")
        objectives("Write defensive Bash", "Use storage classes and lifecycle policies", "Schedule jobs reliably")
        step("Create the bucket", "Enable versioning and default encryption with KMS. Block public access.")
        step("Write backup.sh", "Fail fast, timestamp files and report errors via exit codes.", """
            #!/usr/bin/env bash
            set -euo pipefail
            BUCKET=s3://acme-backups
            STAMP=${'$'}(date +%F-%H%M)
            WORK=${'$'}(mktemp -d); trap 'rm -rf "${'$'}WORK"' EXIT
            tar -czf "${'$'}WORK/etc-${'$'}STAMP.tgz" /etc
            pg_dump -Fc appdb > "${'$'}WORK/appdb-${'$'}STAMP.dump"
            aws s3 cp "${'$'}WORK" "${'$'}BUCKET/${'$'}(hostname)/${'$'}STAMP/" --recursive --sse aws:kms
            echo "backup ok ${'$'}STAMP"
        """)
        step("Grant least privilege", "Attach a role allowing only s3:PutObject on the backup prefix and kms:GenerateDataKey on the key.")
        step("Schedule it", "Create a systemd service + timer running daily at 02:00.", """
            # /etc/systemd/system/backup.timer
            [Timer]
            OnCalendar=*-*-* 02:00:00
            Persistent=true
            [Install]
            WantedBy=timers.target
        """, "ini")
        step("Add lifecycle rules", "Transition to Infrequent Access at 30 days, Glacier at 90 and expire at 365. Expire non-current versions after 30 days.")
        step("Test a restore", "Download the latest archive to a scratch directory and restore the dump into a test database. A backup you haven't restored is only a hope.")
        done("Backups appear nightly under a dated prefix", "Objects are KMS-encrypted", "Lifecycle rules visible on the bucket", "A documented successful restore")
        stretch("Send a Slack/email alert on failure", "Replicate the bucket to another region", "Use Object Lock for ransomware protection")
    },

    project("docker-compose", "Containerise a Full-Stack App", "Dockerise an API, database and cache with Compose.",
        Level.Beginner, 3, Icons.Outlined.Inventory2, Color(0xFF1D8FE1)) {
        brief("""Take a small web API (Node, Python or Go), write an optimised multi-stage Dockerfile, and run it locally with PostgreSQL and Redis using Docker Compose – with health checks, volumes and environment-based config.""")
        arch("""
            docker compose
            ├─ api   (your image, port 8080) ──▶ db, cache
            ├─ db    (postgres:16, named volume)
            └─ cache (redis:7)
        """)
        stack("Docker", "Docker Compose", "PostgreSQL", "Redis")
        alsoOn("Runs anywhere Docker runs – the same image later deploys to ECS, Cloud Run, Container Apps or Kubernetes")
        courses("m05", "m10")
        objectives("Write small, secure images", "Wire multi-container apps", "Persist data with volumes")
        step("Write a multi-stage Dockerfile", "Build in one stage, copy only artifacts into a slim runtime image, run as non-root.")
        step("Add a .dockerignore", "Exclude node_modules, .git, tests and local env files to shrink the build context.")
        step("Write compose.yaml", "Define the three services with health checks and dependencies.", """
            services:
              api:
                build: .
                ports: ["8080:8080"]
                environment:
                  DATABASE_URL: postgres://app:app@db:5432/app
                  REDIS_URL: redis://cache:6379
                depends_on:
                  db: { condition: service_healthy }
              db:
                image: postgres:16-alpine
                environment: { POSTGRES_USER: app, POSTGRES_PASSWORD: app, POSTGRES_DB: app }
                volumes: [dbdata:/var/lib/postgresql/data]
                healthcheck: { test: ["CMD", "pg_isready", "-U", "app"], interval: 5s }
              cache:
                image: redis:7-alpine
            volumes: { dbdata: {} }
        """, "yaml")
        step("Run and test", "Bring the stack up and hit the API.", "docker compose up -d --build\ndocker compose ps\ncurl localhost:8080/health")
        step("Scan and slim the image", "Compare image sizes and scan for vulnerabilities.", "docker images\ndocker scout cves myapp:latest   # or: trivy image myapp:latest")
        step("Push to a registry", "Tag with the git SHA and push to ECR, GHCR or Docker Hub.")
        done("docker compose up starts everything healthy", "Data survives docker compose down/up", "Final image < 200 MB and runs as non-root", "No CRITICAL vulnerabilities")
        stretch("Add a reverse proxy (Traefik/Nginx)", "Run integration tests in a CI container", "Deploy the image to a serverless container service")
    },

    project("custom-vpc", "Build a 3-Tier VPC from Scratch", "Design production-grade network isolation by hand.",
        Level.Intermediate, 4, Icons.Outlined.Lan, Color(0xFF5B5BD6)) {
        brief("""Design and build a VPC across two availability zones with public, application and data subnets, internet and NAT gateways, route tables and security groups that only allow traffic tier-to-tier.""")
        arch("""
            VPC 10.0.0.0/16
            AZ-a                         AZ-b
            public 10.0.0.0/24           public 10.0.1.0/24   ── IGW
              └ NAT GW                     └ NAT GW (optional)
            app    10.0.10.0/24          app    10.0.11.0/24   ── 0.0.0.0/0 → NAT
            data   10.0.20.0/24          data   10.0.21.0/24   ── no internet route
            SG chain: alb-sg → app-sg → db-sg
        """)
        stack("VPC", "Subnets", "Route tables", "IGW", "NAT Gateway", "Security groups", "VPC Flow Logs")
        alsoOn("Azure: VNet, subnets, NAT Gateway, NSGs · GCP: VPC, subnets, Cloud NAT, firewall rules")
        courses("m04", "m03", "m08")
        objectives("Plan CIDR ranges", "Control routing per tier", "Chain security groups by reference")
        step("Plan the address space", "Write down the CIDR for every subnet. Leave room to grow and avoid overlap with your home/office network.")
        step("Create the VPC and subnets", "Create 6 subnets (3 tiers × 2 AZs). Enable auto-assign public IP only on public subnets.")
        step("Add gateways and routes", "Attach an Internet Gateway; public route table 0.0.0.0/0 → IGW. Create a NAT Gateway in a public subnet; app route table 0.0.0.0/0 → NAT. Data route table has local routes only.")
        step("Chain security groups", "alb-sg allows 443 from anywhere; app-sg allows 8080 only from alb-sg; db-sg allows 5432 only from app-sg.")
        step("Prove the isolation", "Launch test instances in each tier and verify what can and can't reach what.",
            "# from app instance\ncurl -I https://example.com     # works via NAT\n# from data instance\ncurl -I https://example.com     # should time out")
        step("Enable flow logs", "Turn on VPC Flow Logs to CloudWatch and look for REJECT records from your tests.")
        done("Diagram with every CIDR documented", "App tier has outbound-only internet", "Data tier has no internet path", "Flow logs show rejected traffic")
        stretch("Add VPC endpoints for S3 to avoid NAT charges", "Peer with a second VPC", "Rebuild the whole thing with Terraform (Project 8)")
    },

    project("ha-webapp", "Highly Available Web App", "Load balancer + autoscaling across two AZs that heals itself.",
        Level.Intermediate, 5, Icons.Outlined.Balance, Color(0xFF16A34A)) {
        brief("""Deploy a stateless web app behind an application load balancer with an autoscaling group across two AZs and a Multi-AZ managed database. Then break things on purpose and watch it recover.""")
        arch("""
            Users ──▶ ALB (public subnets, 2 AZs)
                       │ health checks /health
                       ▼
               Auto Scaling Group (min 2, max 6, target CPU 50%)
                       │
                       ▼
               RDS PostgreSQL Multi-AZ (data subnets)
        """)
        stack("ALB", "Auto Scaling", "Launch templates", "RDS Multi-AZ", "CloudWatch")
        alsoOn("Azure: App Gateway + VM Scale Sets + Azure Database Flexible Server (zone-redundant) · GCP: HTTPS LB + Managed Instance Groups + Cloud SQL HA")
        courses("m05", "m06", "m04", "m11", "m12", "m15")
        objectives("Design for failure", "Configure health checks and scaling policies", "Use managed database HA")
        step("Create a launch template", "Use the hardened image or cloud-init from Project 2; app reads DB settings from Parameter Store.")
        step("Create the database", "RDS PostgreSQL, Multi-AZ, in data subnets, db-sg only from app-sg, automated backups 7 days.")
        step("Create the ALB and target group", "HTTPS listener, health check path /health, healthy threshold 2, deregistration delay 30s.")
        step("Create the autoscaling group", "Min 2, desired 2, max 6 across both app subnets, ELB health checks, target tracking at 50% CPU.")
        step("Chaos test", "Terminate an instance and force a DB failover; watch the ASG replace it and the app reconnect.",
            "aws ec2 terminate-instances --instance-ids i-0abc...\naws rds reboot-db-instance --db-instance-identifier app-db --force-failover")
        step("Load test", "Generate traffic and watch it scale out, then back in.", "hey -z 5m -c 50 https://app.example.com/")
        done("App stays up while an instance is terminated", "ASG scales out under load and back in after", "DB failover completes with brief reconnect only", "Dashboard shows request count, latency and healthy hosts")
        stretch("Add a CDN and WAF in front of the ALB", "Use spot instances in a mixed instances policy", "Add an ElastiCache session store")
    },

    project("terraform-iac", "Infrastructure as Code with Terraform", "Rebuild your network and app with modules and remote state.",
        Level.Intermediate, 6, Icons.Outlined.DataObject, Color(0xFF7B42BC)) {
        brief("""Codify the VPC and web tier using Terraform: reusable modules, separate dev/prod environments, remote encrypted state with locking, formatting and validation, and a policy that nothing is ever created by hand again.""")
        arch("""
            infra/
            ├─ modules/
            │   ├─ network/   (vpc, subnets, nat, routes)
            │   └─ web/       (alb, asg, sg)
            └─ envs/
                ├─ dev/  main.tf → modules, backend "s3" key=dev
                └─ prod/ main.tf → modules, backend "s3" key=prod
            State: S3 (versioned, encrypted) + DynamoDB lock table
        """)
        stack("Terraform / OpenTofu", "AWS provider", "S3 backend", "DynamoDB locks", "tflint", "checkov")
        alsoOn("Same patterns with azurerm / google providers; or Bicep / Pulumi")
        courses("m09", "m04")
        objectives("Structure modules and environments", "Manage state safely", "Review changes with plan")
        step("Bootstrap the state backend", "Create a versioned, encrypted bucket and a DynamoDB table with partition key LockID (one-time, can be a tiny separate config).")
        step("Write the network module", "Inputs: cidr, azs, name. Outputs: vpc_id, subnet ids. Use for_each over a map of subnets.", """
            variable "subnets" {
              type = map(object({ cidr = string, az = string, tier = string }))
            }
            resource "aws_subnet" "this" {
              for_each          = var.subnets
              vpc_id            = aws_vpc.this.id
              cidr_block        = each.value.cidr
              availability_zone = each.value.az
              tags = { Name = "${'$'}{var.name}-${'$'}{each.key}", tier = each.value.tier }
            }
        """, "hcl")
        step("Write the web module", "ALB, target group, launch template and ASG, taking subnet ids from the network module outputs.")
        step("Compose environments", "envs/dev and envs/prod call the modules with different sizes; each has its own backend key.")
        step("Plan, review, apply", "Run the full workflow and read every line of the plan.", "terraform fmt -recursive\nterraform validate\ntflint\nterraform plan -out tfplan\nterraform apply tfplan")
        step("Prove reproducibility", "Destroy dev and recreate it from scratch; it should come back identical.", "terraform destroy -auto-approve && terraform apply -auto-approve")
        done("No resources created by hand", "dev and prod differ only by variables", "State is remote, encrypted and locked", "checkov/tflint pass with no high findings")
        stretch("Run plan on PRs and apply on merge (Project 9)", "Add Terratest tests", "Detect drift on a schedule")
    },

    project("cicd-pipeline", "CI/CD Pipeline with Keyless Deploys", "Test, build, scan and deploy a container on every push.",
        Level.Intermediate, 5, Icons.Outlined.RocketLaunch, Color(0xFF0EA5E9)) {
        brief("""Build a GitHub Actions pipeline that runs tests, builds and scans a container image, pushes it to a registry and deploys it – authenticating to the cloud with OIDC, so there are zero long-lived secrets in CI.""")
        arch("""
            git push ──▶ GitHub Actions
                lint → test → docker build → trivy scan
                   │ OIDC token
                   ▼
              assume IAM role (trust: repo:org/app:ref:refs/heads/main)
                   ▼
              push ECR ──▶ deploy ECS service / Cloud Run / App Runner
        """)
        stack("GitHub Actions", "OIDC", "IAM", "ECR", "ECS Fargate", "Trivy")
        alsoOn("Azure: workload identity federation + ACR + Container Apps · GCP: Workload Identity Federation + Artifact Registry + Cloud Run")
        courses("m10", "m05", "m03", "m08")
        objectives("Automate build-test-deploy", "Authenticate CI with short-lived credentials", "Gate releases on quality checks")
        step("Create the OIDC trust", "Add GitHub's OIDC provider to IAM and a role whose trust policy only allows your repository's main branch.")
        step("Write the CI job", "Run lint and unit tests on every pull request.")
        step("Build, scan and push", "Build the image tagged with the commit SHA, fail on CRITICAL vulnerabilities, push to the registry.", """
            - uses: aws-actions/configure-aws-credentials@v4
              with:
                role-to-assume: arn:aws:iam::123456789012:role/gha-deploy
                aws-region: eu-west-2
            - uses: aws-actions/amazon-ecr-login@v2
            - run: docker build -t ${'$'}REGISTRY/app:${'$'}{{ github.sha }} .
            - uses: aquasecurity/trivy-action@0.28.0
              with: { image-ref: "${'$'}{{ env.REGISTRY }}/app:${'$'}{{ github.sha }}", severity: CRITICAL, exit-code: "1" }
            - run: docker push ${'$'}REGISTRY/app:${'$'}{{ github.sha }}
        """, "yaml")
        step("Deploy", "Update the ECS task definition with the new image and wait for the service to stabilise (or gcloud run deploy / az containerapp update).")
        step("Add environments and approval", "Use GitHub Environments: auto-deploy to staging, require a manual approval for production.")
        step("Roll back", "Practice rolling back by redeploying the previous image SHA.")
        done("No cloud keys stored in GitHub secrets", "PRs are blocked when tests fail", "Merges to main deploy automatically to staging", "Production deploys need approval and are traceable to a commit")
        stretch("Canary deployment with automatic rollback on alarms", "Cache Docker layers to speed up builds", "Generate an SBOM and sign images with cosign")
    },

    project("serverless-api", "Serverless REST API", "A to-do API with functions, a NoSQL table and auth – no servers.",
        Level.Intermediate, 4, Icons.Outlined.Api, Color(0xFFCA8A04)) {
        brief("""Build a CRUD REST API using API Gateway, Lambda and DynamoDB, defined as code with AWS SAM (or Serverless Framework). Add JWT auth, structured logs and per-function least-privilege permissions.""")
        arch("""
            Client ──JWT──▶ API Gateway (HTTP API) ──▶ Lambda (one per route)
                                   │ Cognito authorizer          │
                                                                 ▼
                                                     DynamoDB table (PK userId, SK todoId)
        """)
        stack("API Gateway", "Lambda", "DynamoDB", "Cognito", "AWS SAM", "CloudWatch")
        alsoOn("Azure: API Management + Functions + Cosmos DB · GCP: API Gateway + Cloud Functions + Firestore")
        courses("m05", "m07", "m03", "m08", "m06")
        objectives("Design a single-table data model", "Deploy functions as code", "Secure APIs with JWTs")
        step("Model the data", "Partition key userId, sort key todoId – every query is scoped to a user, which keeps reads cheap and isolated.")
        step("Write the template", "Define the table and functions in template.yaml.", """
            Resources:
              TodosTable:
                Type: AWS::Serverless::SimpleTable
              CreateTodo:
                Type: AWS::Serverless::Function
                Properties:
                  Handler: app.create
                  Runtime: python3.12
                  Policies: [DynamoDBCrudPolicy: { TableName: !Ref TodosTable }]
                  Events:
                    Api: { Type: HttpApi, Properties: { Path: /todos, Method: post } }
        """, "yaml")
        step("Implement handlers", "Create, list, get, update and delete. Validate input and return proper status codes (201, 400, 404).")
        step("Add authentication", "Create a Cognito user pool and attach a JWT authorizer; read the user id from the token claims, never from the request body.")
        step("Deploy and test", "Deploy with SAM and call the API.", "sam build && sam deploy --guided\ncurl -H \"Authorization: Bearer TOKEN\" https://abc.execute-api.eu-west-2.amazonaws.com/todos")
        step("Observe", "Log structured JSON, enable X-Ray tracing and check cold-start durations.")
        done("All 5 endpoints work with valid JWTs and reject without", "Each function only has access to the table", "Whole stack deploys from one command", "Idle cost is effectively zero")
        stretch("Add a web front end on Project 1's site", "Add DynamoDB Streams to send notifications", "Load test and tune memory size for cost/perf")
    },
)
