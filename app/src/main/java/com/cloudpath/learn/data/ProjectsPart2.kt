package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color

internal val projectsPart2 = listOf(
    project("event-pipeline", "Event-Driven Image Pipeline", "Upload a photo, get thumbnails – decoupled with queues.",
        Level.Intermediate, 4, Icons.Outlined.PhotoLibrary, Color(0xFFDB2777)) {
        brief("""Build an asynchronous pipeline: images uploaded to a bucket emit events into a queue, a function resizes them into thumbnails and writes metadata to a table. Failures go to a dead-letter queue instead of disappearing.""")
        arch("""
            Upload ──▶ uploads bucket ──ObjectCreated──▶ SQS queue ──▶ Lambda (resize)
                                                            │ after 3 fails      │
                                                            ▼                    ▼
                                                           DLQ        thumbnails bucket + DynamoDB metadata
        """)
        stack("S3 events", "SQS", "Lambda", "DynamoDB", "Pillow / sharp", "CloudWatch alarms")
        alsoOn("Azure: Blob events → Event Grid → Service Bus → Functions · GCP: Cloud Storage → Pub/Sub → Cloud Run functions")
        courses("m05", "m07", "m06", "m10", "m11")
        objectives("Decouple producers and consumers", "Handle retries and poison messages", "Make processing idempotent")
        step("Create buckets and queues", "An uploads bucket, a thumbnails bucket, a main queue and a DLQ with maxReceiveCount = 3.")
        step("Wire bucket notifications", "Send s3:ObjectCreated:* events for the uploads/ prefix to the queue (update the queue policy to allow S3).")
        step("Write the resize function", "Read the event from each SQS record, download, resize to 200px and 800px, upload, and write metadata.", """
            def handler(event, ctx):
                for rec in event["Records"]:
                    s3evt = json.loads(rec["body"])["Records"][0]["s3"]
                    key = s3evt["object"]["key"]
                    if table.get_item(Key={"key": key}).get("Item"):
                        continue                      # idempotent: already processed
                    img = Image.open(download(key))
                    for size in (200, 800):
                        upload(thumb(img, size), f"thumbs/{size}/{key}")
                    table.put_item(Item={"key": key, "w": img.width, "h": img.height})
        """, "python")
        step("Connect the queue to the function", "Add an SQS event source mapping with batch size 10 and partial batch failure reporting.")
        step("Test failure handling", "Upload a corrupt 'image' and confirm it lands in the DLQ after three attempts.")
        step("Alarm on the DLQ", "Create a CloudWatch alarm when ApproximateNumberOfMessagesVisible on the DLQ > 0.")
        done("Uploading a JPG produces two thumbnails within seconds", "Duplicate events don't create duplicate work", "Bad files end up in the DLQ and trigger an alarm", "A burst of 500 uploads is processed without errors")
        stretch("Add image moderation with a managed AI service", "Fan out with SNS to a second consumer", "Redrive DLQ messages after a fix")
    },

    project("kind-k8s", "Kubernetes on Your Laptop", "Run a microservice on a local multi-node cluster with kind.",
        Level.Intermediate, 4, Icons.Outlined.DeviceHub, Color(0xFF326CE5)) {
        brief("""Learn Kubernetes without a cloud bill: create a multi-node cluster with kind, deploy a two-service app with Deployments, Services, ConfigMaps, Secrets, probes and an Ingress, then practise rolling updates and rollbacks.""")
        arch("""
            kind cluster (1 control-plane, 2 workers)
            ingress-nginx ──▶ Service web ──▶ Deployment web (3 pods)
                                                │
                                                ▼
                                      Service api ──▶ Deployment api (2 pods)
            ConfigMap + Secret mounted as env
        """)
        stack("kind", "kubectl", "ingress-nginx", "Docker", "k9s (optional)")
        alsoOn("Alternatives: minikube, k3d, Docker Desktop Kubernetes")
        courses("m05", "m10")
        objectives("Write core Kubernetes manifests", "Use probes, requests and limits", "Perform rolling updates and rollbacks")
        step("Create the cluster", "Define a 3-node cluster with port mappings for ingress.", """
            # kind.yaml
            kind: Cluster
            apiVersion: kind.x-k8s.io/v1alpha4
            nodes:
              - role: control-plane
                extraPortMappings: [{ containerPort: 80, hostPort: 80 }]
              - role: worker
              - role: worker
        """, "yaml")
        step("Install ingress", "Install ingress-nginx for kind and wait for it to be ready.",
            "kind create cluster --config kind.yaml\nkubectl apply -f https://raw.githubusercontent.com/kubernetes/ingress-nginx/main/deploy/static/provider/kind/deploy.yaml")
        step("Deploy the API and web tiers", "Write Deployments with readiness/liveness probes and resource requests, plus ClusterIP Services.")
        step("Externalise config", "Move settings into a ConfigMap and the API key into a Secret, referenced via envFrom.")
        step("Expose with Ingress", "Route / to web and /api to api; test at http://localhost.")
        step("Roll out and roll back", "Change the image tag, watch the rolling update, then undo it.",
            "kubectl set image deploy/api api=myapi:2.0\nkubectl rollout status deploy/api\nkubectl rollout undo deploy/api")
        done("All pods Ready across both workers", "App reachable via Ingress at localhost", "Killing a pod is self-healed", "A bad release is rolled back with one command")
        stretch("Package the app as a Helm chart", "Add a NetworkPolicy so only web can reach api", "Add an HPA with metrics-server")
    },

    project("managed-k8s", "Production Kubernetes on a Managed Service", "EKS/AKS/GKE with Ingress, TLS, autoscaling and Helm.",
        Level.Advanced, 8, Icons.Outlined.CloudQueue, Color(0xFF2563EB)) {
        brief("""Provision a managed Kubernetes cluster with Terraform and run a real workload: cloud load-balanced Ingress with automatic TLS, horizontal pod autoscaling, cluster autoscaling, workload identity for cloud access, and everything deployed through Helm.""")
        arch("""
            Terraform ──▶ EKS cluster (private nodes, 2+ AZs, managed node group)
            Add-ons: AWS Load Balancer Controller · cert-manager · external-dns · metrics-server · Karpenter
            Internet ──▶ ALB (Ingress) ──▶ app Service ──▶ Pods (HPA 2–10)
                                         Pod ──IRSA/Pod Identity──▶ S3 bucket
        """)
        stack("EKS", "Terraform", "Helm", "AWS LB Controller", "cert-manager", "external-dns", "Karpenter")
        alsoOn("Azure: AKS + Application Gateway for Containers + Workload Identity · GCP: GKE Autopilot + Gateway API + Workload Identity")
        courses("m05", "m10", "m09", "m03", "m08")
        objectives("Run Kubernetes on a managed control plane", "Automate ingress, DNS and certificates", "Give pods cloud permissions without keys")
        step("Provision the cluster", "Use the community terraform-aws-modules/eks module with private node subnets from Project 8's VPC.")
        step("Install platform add-ons", "Install the load balancer controller, cert-manager, external-dns and metrics-server via Helm.",
            "helm repo add eks https://aws.github.io/eks-charts\nhelm install aws-load-balancer-controller eks/aws-load-balancer-controller -n kube-system --set clusterName=prod")
        step("Package your app as a Helm chart", "Templates for Deployment, Service, Ingress, HPA and ServiceAccount; values-dev.yaml and values-prod.yaml.")
        step("Configure workload identity", "Create an IAM role trusted by the pod's service account and annotate it; the app reads S3 with no keys.")
        step("Autoscale pods and nodes", "HPA on CPU 60%; Karpenter (or Cluster Autoscaler) adds nodes when pods are pending.")
        step("Load test and observe", "Drive traffic, watch pods then nodes scale, then scale back down.", "kubectl get hpa -w\nkubectl get nodes -w")
        done("App served at https://app.yourdomain with a valid cert, DNS created automatically", "Pods access S3 via workload identity – no secrets", "HPA and node autoscaling both observed", "Cluster fully reproducible from Terraform + Helm")
        stretch("Add Pod Security Standards and NetworkPolicies", "Use spot nodes for non-critical workloads", "Upgrade the cluster version with zero downtime")
    },

    project("gitops", "GitOps Delivery with Argo CD", "Let Git drive your clusters – with drift correction.",
        Level.Advanced, 5, Icons.Outlined.Sync, Color(0xFFEA580C)) {
        brief("""Adopt pull-based delivery: Argo CD watches a config repository and keeps dev and prod clusters (or namespaces) in sync. CI only updates image tags in Git – it never touches the cluster.""")
        arch("""
            app repo ──CI──▶ build image ──▶ PR: bump tag in config repo
            config repo
            ├─ apps/app/base (kustomize)
            └─ apps/app/overlays/{dev,prod}
                       ▲ pull & reconcile
            Argo CD (in cluster) ──▶ dev namespace (auto-sync) / prod (manual sync)
        """)
        stack("Argo CD", "Kustomize", "GitHub", "Kubernetes")
        alsoOn("Alternative: Flux CD. Works on kind, EKS, AKS or GKE")
        courses("m10", "m05")
        objectives("Separate app and config repositories", "Model environments with overlays", "Use Git for deploy, audit and rollback")
        step("Install Argo CD", "Install into the argocd namespace and log in to the UI.",
            "kubectl create ns argocd\nkubectl apply -n argocd -f https://raw.githubusercontent.com/argoproj/argo-cd/stable/manifests/install.yaml\nkubectl -n argocd port-forward svc/argocd-server 8443:443")
        step("Structure the config repo", "A Kustomize base plus dev and prod overlays that change replicas, resources and image tag.")
        step("Create Applications", "One Argo CD Application per environment; dev with automated sync + selfHeal + prune, prod manual.", """
            apiVersion: argoproj.io/v1alpha1
            kind: Application
            metadata: { name: app-dev, namespace: argocd }
            spec:
              project: default
              source: { repoURL: https://github.com/you/config, path: apps/app/overlays/dev, targetRevision: main }
              destination: { server: https://kubernetes.default.svc, namespace: dev }
              syncPolicy: { automated: { prune: true, selfHeal: true } }
        """, "yaml")
        step("Connect CI", "After building an image, CI opens a PR that bumps the tag in overlays/dev (kustomize edit set image).")
        step("Test drift correction", "kubectl scale the deployment by hand and watch Argo CD revert it.")
        step("Promote and roll back", "Promote to prod by PR; roll back with git revert.")
        done("Cluster state matches Git at all times", "Manual changes are auto-reverted in dev", "Prod changes only happen via merged PRs", "Rollback = git revert")
        stretch("App-of-apps pattern for platform add-ons", "Argo Rollouts canary releases", "Argo CD Image Updater for automatic tag bumps")
    },

    project("monitoring-stack", "Monitoring & Alerting Stack", "Prometheus, Grafana and actionable alerts for your services.",
        Level.Intermediate, 5, Icons.Outlined.MonitorHeart, Color(0xFFE11D48)) {
        brief("""Instrument an application and its platform with Prometheus metrics, build a Grafana dashboard around the four golden signals, and define SLO-based alerts routed to Slack or email through Alertmanager.""")
        arch("""
            app /metrics ─┐
            node-exporter ├──scrape──▶ Prometheus ──rules──▶ Alertmanager ──▶ Slack / email
            kube-state  ──┘                │
                                           ▼
                                        Grafana dashboards (latency, traffic, errors, saturation)
        """)
        stack("Prometheus", "Grafana", "Alertmanager", "kube-prometheus-stack", "PromQL")
        alsoOn("Managed: Amazon Managed Prometheus + Grafana, Azure Monitor managed Prometheus, Google Managed Prometheus")
        courses("m10", "m11", "m05")
        objectives("Expose and scrape metrics", "Write PromQL for golden signals", "Alert on SLO burn, not noise")
        step("Install the stack", "Deploy kube-prometheus-stack with Helm into a monitoring namespace (works on kind).",
            "helm repo add prometheus-community https://prometheus-community.github.io/helm-charts\nhelm install mon prometheus-community/kube-prometheus-stack -n monitoring --create-namespace")
        step("Instrument the app", "Add a Prometheus client library; expose http_requests_total and a request duration histogram; create a ServiceMonitor.")
        step("Write golden-signal queries", "Build panels for rate, error ratio, p95 latency and CPU/memory saturation.", """
            sum(rate(http_requests_total[5m]))
            sum(rate(http_requests_total{code=~"5.."}[5m])) / sum(rate(http_requests_total[5m]))
            histogram_quantile(0.95, sum by (le) (rate(http_request_duration_seconds_bucket[5m])))
        """, "promql")
        step("Define an SLO alert", "99.5% availability; alert when the error budget burns 14× faster than allowed over 1h and 5m windows.")
        step("Route alerts", "Configure Alertmanager receivers for Slack/email with grouping and inhibition.")
        step("Fire a test incident", "Make the app return 500s and confirm an alert reaches you with a runbook link.")
        done("Dashboard shows all four golden signals", "A synthetic outage pages within 5 minutes", "No alerts fire during normal operation", "Each alert links to a runbook")
        stretch("Add Loki for logs alongside metrics", "Blackbox exporter for external uptime probes", "Dashboards as code with Grafana provisioning")
    },

    project("otel-tracing", "Distributed Tracing with OpenTelemetry", "Follow one request through every microservice.",
        Level.Advanced, 6, Icons.Outlined.Timeline, Color(0xFF9333EA)) {
        brief("""Instrument three services with OpenTelemetry, send traces, metrics and logs through an OpenTelemetry Collector to a tracing backend, and use the traces to find and fix an injected latency problem.""")
        arch("""
            frontend ──▶ orders ──▶ payments
               │ OTLP     │ OTLP     │ OTLP
               └──────────┴──────────┴──▶ OTel Collector ──▶ Jaeger / Tempo (traces)
                                                     └──▶ Prometheus (metrics), Loki (logs)
            trace_id propagated via W3C traceparent header
        """)
        stack("OpenTelemetry SDKs", "OTel Collector", "Jaeger or Grafana Tempo", "Docker Compose / Kubernetes")
        alsoOn("Managed backends: AWS X-Ray, Azure Application Insights, Google Cloud Trace – all accept OTLP")
        courses("m10", "m11", "m05")
        objectives("Instrument code vendor-neutrally", "Propagate context across services", "Correlate traces with logs")
        step("Run the backend", "Start Jaeger (or Tempo + Grafana) and an OTel Collector with Docker Compose.")
        step("Configure the Collector", "Receive OTLP, batch, and export to the tracing backend.", """
            receivers: { otlp: { protocols: { grpc: {}, http: {} } } }
            processors: { batch: {} }
            exporters:
              otlp/jaeger: { endpoint: jaeger:4317, tls: { insecure: true } }
            service:
              pipelines:
                traces: { receivers: [otlp], processors: [batch], exporters: [otlp/jaeger] }
        """, "yaml")
        step("Auto-instrument the services", "Use zero-code instrumentation agents (Java agent, opentelemetry-instrument for Python, Node auto-instrumentations).",
            "OTEL_SERVICE_NAME=orders OTEL_EXPORTER_OTLP_ENDPOINT=http://collector:4317 opentelemetry-instrument python app.py")
        step("Add custom spans and attributes", "Wrap business logic in spans with attributes like order.id and payment.provider.")
        step("Correlate logs", "Inject trace_id and span_id into structured logs so you can jump from a log line to its trace.")
        step("Find the bottleneck", "Add an artificial 800 ms delay in payments; locate it in the trace waterfall and fix it.")
        done("One trace shows spans from all three services", "Logs contain trace ids", "The injected slowdown is identified from traces alone", "Sampling configured (e.g. 10% + all errors)")
        stretch("Tail-based sampling in the Collector", "Generate RED metrics from spans (spanmetrics connector)", "Deploy the Collector as a DaemonSet on Kubernetes")
    },

    project("secrets-rotation", "Secrets Management & Rotation", "Remove every hard-coded password and rotate them automatically.",
        Level.Intermediate, 3, Icons.Outlined.Key, Color(0xFF0D9488)) {
        brief("""Move an application's database password and API keys out of code and environment files into a secrets manager, retrieve them at runtime via a role, enable automatic rotation, and add secret scanning to CI so leaks are caught before merge.""")
        arch("""
            App (role) ──GetSecretValue──▶ Secrets Manager ──KMS──▶ encrypted secret
                                                │ every 30 days
                                                ▼
                                     Rotation Lambda ──▶ RDS: ALTER USER ... PASSWORD
            CI: gitleaks scan on every PR
        """)
        stack("Secrets Manager", "KMS", "RDS", "IAM", "gitleaks")
        alsoOn("Azure Key Vault · GCP Secret Manager · HashiCorp Vault dynamic DB credentials · Kubernetes External Secrets Operator")
        courses("m03", "m08", "m10")
        objectives("Centralise secrets", "Fetch secrets with identity, not keys", "Rotate without downtime")
        step("Find existing secrets", "Scan the repository history for leaked credentials.", "gitleaks detect --source . --verbose")
        step("Create the secret", "Store the DB credentials as a JSON secret encrypted with a customer-managed KMS key.",
            "aws secretsmanager create-secret --name prod/app/db --kms-key-id alias/app --secret-string '{\"username\":\"app\",\"password\":\"CHANGE_ME\"}'")
        step("Read it at runtime", "Grant the app role secretsmanager:GetSecretValue on that one secret; fetch and cache it on startup.")
        step("Enable rotation", "Turn on managed rotation for RDS every 30 days using the alternating-users strategy for zero downtime.")
        step("Handle rotation in the app", "On authentication failure, refresh the cached secret and retry once.")
        step("Block future leaks", "Add gitleaks to CI and a pre-commit hook; rotate anything that was ever committed.")
        done("No secrets in code, images or env files", "App works across a forced rotation", "Access to the secret is limited to one role and audited in CloudTrail", "CI fails when a fake key is committed")
        stretch("Use Vault dynamic credentials with short TTLs", "Sync secrets into Kubernetes with External Secrets Operator", "Alert on GetSecretValue from unexpected principals")
    },

    project("cost-finops", "FinOps: Tagging, Budgets & Auto-Shutdown", "Cut a dev account's bill by 50% and prove it.",
        Level.Intermediate, 3, Icons.Outlined.Savings, Color(0xFF65A30D)) {
        brief("""Bring cost visibility and control to an account: enforce a tagging standard, build a cost dashboard by team and environment, set anomaly detection, and save money by scheduling non-production resources off outside working hours and right-sizing.""")
        arch("""
            Tag policy (owner, env, cost-center) ──▶ Cost allocation tags
            Cost Explorer / CUR ──▶ dashboard by tag
            EventBridge Scheduler 19:00 ──▶ Lambda: stop env=dev instances/RDS
            EventBridge Scheduler 07:00 ──▶ Lambda: start them
            Cost Anomaly Detection ──▶ email
        """)
        stack("Tag policies", "Cost Explorer", "Budgets", "Cost Anomaly Detection", "EventBridge Scheduler", "Lambda", "Compute Optimizer")
        alsoOn("Azure: Azure Policy tags + Cost Management + Automation start/stop · GCP: labels + Billing export to BigQuery + Instance schedules")
        courses("m11", "m12", "m15", "m05", "m07")
        objectives("Make cost visible and attributable", "Automate savings", "Measure the impact")
        step("Define the tagging standard", "Required: owner, env, cost-center, app. Enforce with a tag policy or a policy-as-code check in CI.")
        step("Activate cost allocation tags", "Activate the tags in Billing, then group Cost Explorer by env and owner.")
        step("Find waste", "Look for idle and orphaned resources.", """
            aws ec2 describe-volumes --filters Name=status,Values=available --query 'Volumes[].VolumeId'
            aws ec2 describe-addresses --query 'Addresses[?AssociationId==null].PublicIp'
            aws compute-optimizer get-ec2-instance-recommendations
        """)
        step("Schedule non-prod", "A small function stops tagged env=dev instances and databases at 19:00 and starts them at 07:00 on weekdays (~65% fewer hours).")
        step("Right-size and commit", "Apply Compute Optimizer recommendations; model a Savings Plan for the steady baseline.")
        step("Report the result", "Compare a week before and after; write a one-page summary with the savings.")
        done("≥ 95% of resources carry required tags", "Dev resources stop nightly and weekends", "Anomaly alert configured", "Documented before/after cost reduction")
        stretch("Build a CUR + Athena + QuickSight dashboard", "Add Infracost to Terraform PRs", "Move suitable workloads to Graviton/ARM")
    },

    project("multi-region-dr", "Multi-Region Disaster Recovery", "Survive a full region outage with DNS failover.",
        Level.Advanced, 8, Icons.Outlined.Public, Color(0xFF475569)) {
        brief("""Implement a warm-standby DR strategy: replicate data to a second region, keep a scaled-down copy of the stack running there, use health-checked DNS to fail over, and run a timed game day to measure your real RTO and RPO.""")
        arch("""
                         Route 53 failover routing + health checks
                          │ primary                     │ secondary
                          ▼                             ▼
            eu-west-2: ALB → ASG (full)       eu-west-1: ALB → ASG (min 1)
                 Aurora Global DB writer  ─────▶  Aurora reader (promotable)
                 S3 bucket  ── cross-region replication ──▶  S3 replica
        """)
        stack("Route 53", "Aurora Global Database", "S3 CRR", "Terraform", "ALB", "Auto Scaling")
        alsoOn("Azure: Front Door / Traffic Manager + geo-replication · GCP: global load balancer + Cloud SQL cross-region replicas")
        courses("m11", "m12", "m15", "m09", "m04")
        objectives("Pick a DR strategy from RTO/RPO", "Replicate data across regions", "Test failover for real")
        step("Set targets", "Agree on RTO (e.g. 15 min) and RPO (e.g. 1 min). Document why warm standby fits.")
        step("Make infra region-agnostic", "Parameterise Project 8's Terraform by region and deploy a second, scaled-down stack.")
        step("Replicate data", "Convert the DB to an Aurora Global Database and enable S3 cross-region replication with replica KMS keys.")
        step("Configure DNS failover", "Primary and secondary failover records with health checks on /health of each ALB; low TTL (60s).")
        step("Write the runbook", "Step-by-step: detect, decide, promote DB, scale secondary ASG, verify, communicate, fail back.",
            "aws rds failover-global-cluster --global-cluster-identifier app-global --target-db-cluster-identifier arn:...:cluster:app-euw1")
        step("Run a game day", "Simulate a primary outage, follow the runbook, and time every step. Record actual RTO and RPO.")
        done("Secondary region serves traffic after failover", "Measured RTO and RPO meet targets", "Runbook updated with lessons learned", "Fail-back completed")
        stretch("Automate failover with Step Functions", "Use ARC (Application Recovery Controller) routing controls", "Try active/active with DynamoDB global tables")
    },

    project("capstone", "Capstone: Production-Ready Platform", "Combine everything into one portfolio-defining system.",
        Level.Advanced, 15, Icons.Outlined.WorkspacePremium, Color(0xFFB45309)) {
        brief("""Design, build and document a complete production-grade platform for a real app of your choice. This is the project you show employers: it proves you can take a system from an empty account to secure, observable, automated, cost-aware production.""")
        arch("""
            Secure account baseline (P3) + Terraform everything (P8)
                     │
            VPC multi-AZ (P6) ──▶ Managed Kubernetes or serverless (P13 / P10)
                     │
            CI/CD with OIDC (P9) + GitOps (P14)  ──▶  dev → staging → prod
                     │
            Secrets Manager (P17) · Monitoring + SLOs (P15) · Tracing (P16)
                     │
            Backups + DR plan (P4 / P19) · Budgets + tags (P18)
        """)
        stack("Your choice of AWS, Azure or GCP", "Terraform", "Containers", "CI/CD", "Observability", "Security tooling")
        alsoOn("Provider-agnostic – pick the cloud you're targeting for jobs")
        courses("m11", "m12", "m15", "m09", "m10", "m03", "m08")
        objectives("Make and justify architecture decisions", "Integrate every core cloud skill", "Produce portfolio-quality documentation")
        step("Write a design document", "Requirements, architecture diagram, trade-offs, Well-Architected review, RTO/RPO and estimated monthly cost.")
        step("Write Architecture Decision Records", "One short ADR per major choice (e.g. 'Kubernetes vs serverless', 'Aurora vs DynamoDB').")
        step("Build the foundation", "Account baseline, network and state backend – all in Terraform, all through pull requests.")
        step("Ship the application", "Containerised or serverless, with CI/CD, environments, approvals and keyless auth.")
        step("Operate it", "Dashboards, SLOs, alerts, tracing, runbooks, backups and a tested restore.")
        step("Harden and optimise", "Run checkov/Prowler, fix high findings, apply tagging, budgets and right-sizing.")
        step("Publish", "A public GitHub repo with README, diagram, ADRs, screenshots and a 3-minute demo video. Then tear down to save cost.")
        done("Whole platform recreated from code in under an hour", "Zero long-lived credentials anywhere", "SLO dashboard and a fired test alert", "Restore and failover both demonstrated", "README good enough to hand to a new teammate")
        stretch("Write a blog post about one hard problem you solved", "Add a chaos experiment (AWS FIS / Chaos Mesh)", "Present it in a mock design interview")
    },
)

object Projects {
    val all: List<Project> = (projectsPart1 + projectsPart2).mapIndexed { i, p -> p.copy(number = i + 1) }
    fun byId(id: String) = all.first { it.id == id }
}
