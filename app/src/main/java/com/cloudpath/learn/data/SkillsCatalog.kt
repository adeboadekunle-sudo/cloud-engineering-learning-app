package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color

object Skills {
    val all: List<Skill> = listOf(
        skill("linux", "Linux & Shell Scripting", SkillCategory.Technical, Icons.Outlined.Terminal, Color(0xFF0F9D8A)) {
            summary("Operate and automate Linux servers from the command line.")
            why("Most cloud workloads, containers and CI runners run on Linux. When something breaks at 2am you'll be in a shell reading logs, checking processes and fixing permissions – and automating the fix in Bash so it never needs a human again.")
            levels(
                "Navigate the filesystem, read logs, use chmod/chown, install packages, run basic commands with sudo.",
                "Manage services with systemd, debug with ss/ps/journalctl/df, write robust Bash scripts with error handling, use jq/grep/awk in pipelines.",
                "Tune performance (CPU, memory, I/O, networking), harden hosts to a benchmark, build golden images, and automate fleet-wide changes.",
            )
            tools("Bash", "systemd", "journalctl", "ssh / SSM", "jq", "awk / sed", "cloud-init")
            onTheJob("A web server returns 502 errors after a deploy.",
                "Check the service (systemctl status), read recent logs (journalctl -u app --since '10 min ago'), confirm it is listening (ss -tlnp) and that the disk isn't full (df -h). Fix, then add the check to a health script.")
            onTheJob("Every new VM needs the same agents and config.",
                "Write a cloud-init/user-data script (or bake an image with Packer) so instances configure themselves on boot – no manual SSH.")
            onTheJob("You need a daily report of large files on 50 servers.",
                "Write a Bash script with set -euo pipefail, run it via SSM Run Command or Ansible, and collect output as JSON with jq.")
            practice(
                "Do the OverTheWire 'Bandit' wargame levels 0–20.",
                "Rebuild Project 2 (Hardened Linux Web Server) without notes.",
                "Write a script that backs up a directory, rotates old backups, and exits non-zero on failure.",
                "Break a test VM on purpose (stop a service, fill the disk, chmod a key) and fix it from logs alone.",
            )
            cv("Automated provisioning of 40+ Ubuntu servers with cloud-init and Bash, cutting setup time from 2 hours to 5 minutes per host.")
            interview("A server is slow. Walk me through how you'd investigate.", "What does chmod 640 mean?", "How do you make a Bash script fail safely?")
            courses("m05"); projects("linux-server", "backup-automation")
        },
        skill("networking", "Cloud Networking", SkillCategory.Technical, Icons.Outlined.Hub, Color(0xFF5B5BD6)) {
            summary("Design and troubleshoot virtual networks, routing, DNS and load balancing.")
            why("Networking is the #1 source of 'it can't connect' tickets. Engineers who can read a route table and a security group in seconds are the ones teams rely on.")
            levels(
                "Explain IP addresses, CIDR, public vs private subnets, DNS records and what a load balancer does.",
                "Build a multi-AZ VPC with public/private/data tiers, NAT, security groups and DNS; troubleshoot connectivity methodically.",
                "Design hub-and-spoke / transit networks, hybrid connectivity (VPN, Direct Connect), private endpoints and multi-region traffic management.",
            )
            tools("VPC / VNet", "Route tables", "Security groups", "Route 53 / Cloud DNS", "ALB / NLB", "dig / curl / traceroute", "Flow logs")
            onTheJob("An app in a private subnet can't reach a third-party API.",
                "Trace the path: instance SG egress → subnet route table (is 0.0.0.0/0 → NAT?) → NAT in a public subnet → IGW. Check NACLs and DNS resolution. Use flow logs to confirm where packets are rejected.")
            onTheJob("Two teams need their VPCs connected but both used 10.0.0.0/16.",
                "Overlapping CIDRs can't be peered. Re-IP one side, or use PrivateLink / NAT-based connectivity. Then introduce an IP address plan (IPAM) so it never happens again.")
            onTheJob("Migrating a website to a new load balancer with no downtime.",
                "Lower the DNS TTL a day before, stand up the new target, test via hosts file, switch the record, monitor, then raise TTL again.")
            practice(
                "Subnet 10.0.0.0/16 into 6 subnets by hand, then check with a CIDR calculator.",
                "Complete Project 6 (3-Tier VPC) and prove isolation with test instances.",
                "Use dig +trace on your own domain and explain each hop.",
            )
            cv("Designed a multi-AZ, three-tier VPC architecture with private data tier and VPC endpoints, reducing NAT data charges by 35%.")
            interview("What makes a subnet public?", "Security group vs NACL?", "What happens when you type a URL into a browser?")
            courses("m04"); projects("custom-vpc", "ha-webapp", "static-site")
        },
        skill("security", "Cloud Security & IAM", SkillCategory.Technical, Icons.Outlined.Shield, Color(0xFFD64545)) {
            summary("Control access, protect data and detect threats across cloud accounts.")
            why("Most cloud breaches are misconfigurations: leaked keys, public buckets, over-permissive roles. Security is every cloud engineer's job, not just the security team's.")
            levels(
                "Explain shared responsibility, least privilege, MFA and encryption at rest/in transit.",
                "Write least-privilege IAM policies, use roles instead of keys, manage secrets, configure security groups and audit logging.",
                "Design multi-account guardrails (SCPs/policies), detection and response pipelines, policy-as-code and zero-trust access.",
            )
            tools("IAM / Entra ID", "KMS / Key Vault", "Secrets Manager", "CloudTrail", "GuardDuty / Defender", "checkov / Prowler", "OIDC federation")
            onTheJob("A developer asks for admin access 'just to get unblocked'.",
                "Ask what action is failing, check the CloudTrail AccessDenied event, and grant only that permission on that resource – or a time-limited elevated role.")
            onTheJob("An access key is found committed to a public repo.",
                "Deactivate the key immediately, check CloudTrail for its usage, rotate any affected secrets, then add secret scanning to CI and move the workload to a role.")
            onTheJob("Auditors ask you to prove all data is encrypted.",
                "Enable default encryption on storage, use an AWS Config/Policy rule to detect non-compliant resources, and export the compliance report.")
            practice(
                "Complete Project 3 (Secure Account Baseline) on a fresh account.",
                "Use IAM Access Analyzer to generate a least-privilege policy from real activity.",
                "Run Prowler or checkov against your Terraform and fix every HIGH finding.",
            )
            cv("Eliminated all long-lived access keys by migrating CI and workloads to OIDC and IAM roles; enforced MFA and SSO for 60 engineers.")
            interview("How would you give an EC2 instance access to S3?", "What is the shared responsibility model?", "How do you rotate a database password without downtime?")
            courses("m03", "m08", "m01", "m02"); projects("account-baseline", "secrets-rotation", "cicd-pipeline")
        },
        skill("compute-data", "Compute, Storage & Databases", SkillCategory.Technical, Icons.Outlined.Storage, Color(0xFFE08A00)) {
            summary("Choose and operate the right compute, storage and database services.")
            why("Picking the wrong service is expensive and slow to undo. Knowing the trade-offs – VMs vs containers vs functions, object vs block, SQL vs NoSQL – is core to every design conversation.")
            levels(
                "Launch VMs, create buckets and managed databases; explain storage types and pricing models.",
                "Right-size instances, configure autoscaling, lifecycle policies, backups, read replicas and Multi-AZ.",
                "Design data architectures for scale (caching, partitioning, global tables), performance-tune databases and plan capacity.",
            )
            tools("EC2 / VMs", "Auto Scaling", "S3 / Blob", "EBS / Disks", "RDS / Aurora", "DynamoDB / Cosmos DB", "Redis")
            onTheJob("The database CPU hits 95% every Monday morning.",
                "Check slow-query logs and top queries, add missing indexes, add a read replica for reporting queries, and cache hot reads in Redis before scaling up.")
            onTheJob("Storage costs keep growing month on month.",
                "Analyse buckets by size and access, add lifecycle rules to move cold data to infrequent/archive tiers and expire old versions.")
            practice(
                "Complete Project 7 (Highly Available Web App) and run the chaos tests.",
                "Model a to-do app in DynamoDB single-table design (Project 10).",
                "Restore a database snapshot to a point in time and time how long it takes.",
            )
            cv("Introduced read replicas and Redis caching for a PostgreSQL backend, reducing p95 API latency from 900 ms to 180 ms.")
            interview("When would you choose DynamoDB over PostgreSQL?", "Object vs block storage?", "How does an autoscaling group decide to scale?")
            courses("m05", "m06"); projects("ha-webapp", "serverless-api", "backup-automation")
        },
        skill("programming", "Programming (Python or Go)", SkillCategory.Technical, Icons.Outlined.Code, Color(0xFF3776AB)) {
            summary("Write maintainable code to automate infrastructure and build tooling.")
            why("Modern cloud engineering is software engineering applied to infrastructure. You'll write Lambda functions, automation scripts, CLI tools, tests and glue code against cloud SDKs.")
            levels(
                "Write scripts with variables, loops, functions, files and HTTP calls; read others' code.",
                "Use cloud SDKs (boto3, Azure/GCP SDKs), write modules with tests, handle errors and retries, package and lint code.",
                "Build reliable internal tools/services, write Kubernetes operators or Terraform providers, review code for performance and security.",
            )
            tools("Python + boto3", "Go", "pytest", "virtualenv / uv", "REST & JSON", "Git")
            onTheJob("Unused EBS volumes are wasting money across 12 accounts.",
                "Write a Python script with boto3 that assumes a role in each account, lists unattached volumes older than 14 days, snapshots and deletes them, and posts a summary to Slack. Schedule it with EventBridge.")
            onTheJob("The team keeps tagging resources inconsistently.",
                "Write a small CLI/CI check that reads Terraform plan JSON and fails if required tags are missing.")
            practice(
                "Rewrite one of your Bash scripts in Python with argparse, logging and tests.",
                "Build the Lambda handlers for Project 10 with unit tests.",
                "Solve 20 'easy' problems on Exercism in Python or Go.",
            )
            cv("Built a Python cost-hygiene tool (boto3) that runs across 12 AWS accounts and saved ~£4k/month by cleaning idle resources.")
            interview("How would you paginate through all S3 objects with boto3?", "How do you handle retries for a flaky API?", "Walk me through a script you're proud of.")
            courses("m05", "m07"); projects("serverless-api", "event-pipeline", "cost-finops")
        },
        skill("git", "Git & Version Control", SkillCategory.Technical, Icons.Outlined.AccountTree, Color(0xFFF05032)) {
            summary("Collaborate on code and infrastructure through branches and pull requests.")
            why("Everything – app code, Terraform, Kubernetes manifests, pipelines – lives in Git. GitOps makes Git the control plane for production.")
            levels(
                "Clone, commit, push, pull, branch and open a pull request.",
                "Rebase, resolve conflicts, write clear commit messages, review PRs, use protected branches and tags.",
                "Design branching/release strategies, monorepo tooling, signed commits and repository governance at scale.",
            )
            tools("Git", "GitHub / GitLab", "Pull requests", "pre-commit hooks", "Conventional commits")
            onTheJob("A bad change reached production.",
                "Identify the commit with git log / git bisect, revert it with git revert (keeping history), and deploy the revert through the normal pipeline.")
            onTheJob("Two engineers changed the same Terraform file.",
                "Rebase onto main, resolve the conflict carefully, re-run terraform plan to make sure the result is what both intended.")
            practice(
                "Keep every project in this app in a public GitHub repo with meaningful commits.",
                "Practise interactive rebase and conflict resolution with learngitbranching.js.org.",
                "Add pre-commit hooks (fmt, lint, secret scan) to a repo.",
            )
            cv("Introduced trunk-based development with protected branches, required reviews and automated checks across 8 infrastructure repos.")
            interview("Merge vs rebase?", "How do you undo a commit that's already pushed?", "What makes a good pull request?")
            courses("m10"); projects("gitops", "terraform-iac")
        },

        skill("containers", "Containers & Docker", SkillCategory.Platform, Icons.Outlined.Inventory2, Color(0xFF1D8FE1)) {
            summary("Package applications into small, secure, portable images.")
            why("Containers are the standard unit of deployment – on Kubernetes, ECS, Cloud Run and in CI. Good images make every later stage faster and safer.")
            levels(
                "Run containers, write a basic Dockerfile, use docker compose locally.",
                "Write multi-stage, non-root, minimal images; push to registries; scan for vulnerabilities; debug running containers.",
                "Optimise build caching at scale, sign images and generate SBOMs, design base-image strategy for an organisation.",
            )
            tools("Docker", "Compose", "ECR / ACR / Artifact Registry", "Trivy", "BuildKit", "distroless")
            onTheJob("CI builds take 12 minutes because the image rebuilds from scratch.",
                "Reorder the Dockerfile so dependency manifests are copied before source, enable BuildKit layer caching in CI and use a slimmer base image.")
            onTheJob("A security scan flags 40 CVEs in a production image.",
                "Move to a minimal/distroless base, update dependencies, rebuild and rescan; add a CI gate that fails on CRITICAL findings.")
            practice("Complete Project 5 (Containerise a Full-Stack App).", "Shrink an existing image by 50% and document how.", "Debug a crashing container using docker logs, exec and inspect.")
            cv("Reduced container image sizes by 70% with multi-stage builds and distroless bases, cutting deploy time by 40%.")
            interview("Container vs VM?", "How do you keep images small and secure?", "What is a multi-stage build?")
            courses("m05", "m10"); projects("docker-compose", "cicd-pipeline", "kind-k8s")
        },
        skill("kubernetes", "Kubernetes", SkillCategory.Platform, Icons.Outlined.DeviceHub, Color(0xFF326CE5)) {
            summary("Deploy, scale and operate containerised workloads on Kubernetes.")
            why("Kubernetes is the dominant platform for running containers at scale, and one of the most requested skills in cloud and DevOps job adverts.")
            levels(
                "Explain pods, deployments and services; use kubectl get/describe/logs; deploy a manifest.",
                "Write manifests with probes, resources, ConfigMaps/Secrets and Ingress; use Helm; debug CrashLoopBackOff and pending pods.",
                "Run production clusters: autoscaling, upgrades, RBAC, network policies, multi-tenancy, operators and cost control.",
            )
            tools("kubectl", "Helm", "Kustomize", "EKS / AKS / GKE", "k9s", "Karpenter", "Argo CD")
            onTheJob("Pods are stuck in CrashLoopBackOff after a release.",
                "kubectl describe pod to see events and exit codes, kubectl logs --previous for the crash, check config/secret references and probes; roll back with kubectl rollout undo while you fix.")
            onTheJob("Pods stay Pending during a traffic spike.",
                "describe shows Insufficient CPU – check requests are realistic, ensure cluster/node autoscaling is configured, and add an HPA so replicas scale with load.")
            practice("Complete Project 12 (kind) then Project 13 (managed Kubernetes).", "Do the Kubernetes the Hard Way walkthrough once.", "Time yourself debugging 5 deliberately broken deployments.")
            cv("Migrated 15 services from VMs to EKS with Helm and HPA, improving resource utilisation by 45% and enabling zero-downtime releases.")
            interview("What happens when you run kubectl apply?", "Liveness vs readiness probe?", "How would you debug a pod that can't reach a service?")
            courses("m05", "m10"); projects("kind-k8s", "managed-k8s", "gitops")
        },
        skill("iac", "Infrastructure as Code", SkillCategory.Platform, Icons.Outlined.DataObject, Color(0xFF7B42BC)) {
            summary("Define, review and deploy infrastructure through code.")
            why("Click-ops doesn't scale and can't be reviewed. IaC makes environments reproducible, auditable and recoverable – it's assumed knowledge in almost every cloud role.")
            levels(
                "Write simple Terraform resources, run init/plan/apply, understand state.",
                "Build reusable modules, remote state with locking, multiple environments, and run plan/apply in CI.",
                "Design module libraries and policy-as-code for an organisation, manage large state refactors and drift detection.",
            )
            tools("Terraform / OpenTofu", "CloudFormation / Bicep", "Pulumi", "tflint", "checkov", "Infracost")
            onTheJob("Someone changed a security group in the console and production broke.",
                "Run terraform plan to reveal the drift, restore the intended state with apply, then restrict console write access and add scheduled drift detection.")
            onTheJob("Every team copies the same 300 lines of VPC code.",
                "Extract a versioned network module with sensible defaults and inputs, publish it, and migrate teams one at a time with terraform state mv / moved blocks.")
            practice("Complete Project 8 (Terraform) and destroy/recreate dev.", "Write a module with variables validation and examples.", "Add Infracost and checkov to your Terraform PRs.")
            cv("Codified 100% of production infrastructure in Terraform modules with CI plan/apply, reducing environment build time from 3 days to 40 minutes.")
            interview("What is Terraform state and why lock it?", "How do you handle secrets in IaC?", "Declarative vs imperative?")
            courses("m09"); projects("terraform-iac", "multi-region-dr", "capstone")
        },
        skill("cicd", "CI/CD & Automation", SkillCategory.Platform, Icons.Outlined.AllInclusive, Color(0xFF16A34A)) {
            summary("Automate build, test, security checks and deployment.")
            why("Teams that deploy small changes often and safely outperform those that don't. Pipelines are where quality, security and speed are enforced.")
            levels(
                "Explain CI vs CD; edit an existing pipeline; read failing job logs.",
                "Build pipelines with tests, scans, artifacts, environments, approvals and keyless (OIDC) cloud auth.",
                "Design progressive delivery (canary, feature flags), reusable pipeline templates and DORA-metric improvement programmes.",
            )
            tools("GitHub Actions", "GitLab CI", "Jenkins", "Argo CD", "OIDC", "Trivy", "Feature flags")
            onTheJob("Releases happen monthly and often break.",
                "Automate the build and tests on every PR, deploy to staging automatically, add smoke tests and a one-click production deploy – then shrink batch size so each release carries less risk.")
            onTheJob("CI stores AWS keys as secrets.",
                "Replace them with OIDC federation to a role scoped to the repository and branch, then delete the keys.")
            practice("Complete Project 9 (CI/CD with OIDC).", "Add a canary step with automatic rollback.", "Measure your pipeline duration and cut it in half.")
            cv("Built GitHub Actions pipelines with OIDC, image scanning and staged approvals, increasing deploy frequency from monthly to daily.")
            interview("How would you design a pipeline for a microservice?", "Blue/green vs canary?", "How do you keep secrets out of CI?")
            courses("m10"); projects("cicd-pipeline", "gitops", "static-site")
        },
        skill("observability", "Observability & Incident Response", SkillCategory.Platform, Icons.Outlined.MonitorHeart, Color(0xFFDB2777)) {
            summary("Measure system health, alert on what matters and lead incidents calmly.")
            why("You can't run what you can't see. Being the person who finds the root cause quickly – and prevents it recurring – is how engineers earn trust.")
            levels(
                "Read dashboards and logs; explain metrics, logs and traces.",
                "Instrument services, build golden-signal dashboards, write actionable alerts and SLOs, participate in on-call.",
                "Design org-wide observability, lead major incidents, run blameless post-mortems and drive reliability roadmaps.",
            )
            tools("Prometheus", "Grafana", "CloudWatch / Azure Monitor", "OpenTelemetry", "Loki / ELK", "PagerDuty")
            onTheJob("You're paged: error rate is 12% on checkout.",
                "Acknowledge, check what changed (recent deploys), look at error-rate and latency by service, use traces to find the failing dependency, mitigate first (roll back / failover), communicate status, then investigate root cause.")
            onTheJob("The team is drowning in noisy alerts.",
                "Inventory alerts, delete ones nobody acts on, convert cause-based alerts (CPU) into symptom/SLO burn-rate alerts, and attach a runbook to each.")
            practice("Complete Projects 15 and 16.", "Write a post-mortem for a failure you caused in a lab.", "Define SLIs/SLOs for one of your projects.")
            cv("Introduced SLO-based alerting and runbooks, cutting pages by 60% and mean time to recovery from 90 to 25 minutes.")
            interview("Tell me about an incident you handled.", "What is an error budget?", "Metrics vs logs vs traces?")
            courses("m10", "m11"); projects("monitoring-stack", "otel-tracing")
        },
        skill("architecture", "Cloud Architecture & Reliability", SkillCategory.Platform, Icons.Outlined.Architecture, Color(0xFF475569)) {
            summary("Design systems that are secure, resilient, performant and cost-effective.")
            why("Senior roles are judged on design decisions. Being able to reason about trade-offs and explain them is what moves you from implementer to architect.")
            levels(
                "Describe regions/AZs, HA vs DR, and the Well-Architected pillars.",
                "Design multi-AZ systems, choose services with justified trade-offs, set RTO/RPO, write architecture decision records.",
                "Design multi-region, event-driven platforms; lead design reviews; balance cost, risk and delivery speed across teams.",
            )
            tools("Well-Architected Tool", "Diagrams (draw.io / Excalidraw)", "ADRs", "Load testing", "Chaos engineering")
            onTheJob("Product asks: 'Can we survive an AWS region outage?'",
                "Clarify business RTO/RPO and budget, propose options (backup/restore → active/active) with cost and complexity for each, recommend one, and document it as an ADR.")
            onTheJob("A design review for a new service.",
                "Walk through each Well-Architected pillar, identify single points of failure, data flows, security boundaries and cost drivers, and agree actions.")
            practice("Complete Project 19 (Multi-Region DR) and the Capstone.", "Write 3 ADRs for decisions in your projects.", "Practise system design questions out loud with a timer.")
            cv("Designed a warm-standby multi-region architecture achieving a measured 12-minute RTO and 1-minute RPO for a payments platform.")
            interview("Design a URL shortener on AWS.", "How would you make this system highly available?", "Tell me about a trade-off you made.")
            courses("m11", "m12", "m15", "m01", "m02"); projects("multi-region-dr", "ha-webapp", "capstone")
        },
        skill("serverless", "Serverless & Event-Driven Design", SkillCategory.Platform, Icons.Outlined.Bolt, Color(0xFFCA8A04)) {
            summary("Build scalable systems from functions, queues and managed services.")
            why("Serverless removes server management and scales to zero, and event-driven designs decouple teams and absorb spikes – both increasingly common in modern stacks.")
            levels(
                "Explain FaaS, triggers and queues; deploy a simple function.",
                "Build APIs and pipelines with functions, queues, DLQs and IaC; make consumers idempotent; monitor cold starts and costs.",
                "Design large event-driven architectures with event buses, schemas, sagas/orchestration and cross-account flows.",
            )
            tools("Lambda / Functions", "API Gateway", "SQS / Service Bus", "SNS / EventBridge", "Step Functions", "SAM / Serverless Framework")
            onTheJob("Order processing slows down and times out during sales.",
                "Put a queue between the API and the processor, return 202 Accepted immediately, process asynchronously with concurrency limits and a DLQ, and notify the user when done.")
            practice("Complete Projects 10 and 11.", "Add a Step Functions workflow with retries and a compensation step.")
            cv("Re-architected order processing as an event-driven SQS + Lambda pipeline, handling 20× peak traffic with zero timeouts.")
            interview("When is serverless a bad fit?", "How do you make a consumer idempotent?", "What is a dead-letter queue for?")
            courses("m05", "m07"); projects("serverless-api", "event-pipeline")
        },
        skill("finops", "Cost Management (FinOps)", SkillCategory.Platform, Icons.Outlined.Savings, Color(0xFF65A30D)) {
            summary("Make cloud spend visible, attributable and efficient.")
            why("Cloud bills are a top concern for every business. Engineers who design for cost and can show savings stand out immediately.")
            levels(
                "Read a cloud bill, set budgets and alerts, explain on-demand vs reserved vs spot.",
                "Tag for allocation, right-size, schedule non-prod, use savings plans and lifecycle policies, estimate costs in design.",
                "Run FinOps practice: unit economics, showback/chargeback, commitment strategy and cost-aware architecture reviews.",
            )
            tools("Cost Explorer / Cost Management", "Budgets", "Compute Optimizer", "Infracost", "Tag policies", "CUR + Athena")
            onTheJob("The monthly bill jumped 30% with no new features.",
                "Group cost by service, account and tag to find the spike, check for anomalies (forgotten test cluster, NAT data, logs ingestion), fix it, then add an anomaly alert.")
            practice("Complete Project 18 (FinOps).", "Estimate the monthly cost of your Capstone before building it, then compare with the real bill.")
            cv("Led a cost-optimisation initiative (tagging, right-sizing, scheduling, savings plans) that reduced cloud spend by 38% (£210k/year).")
            interview("How would you reduce our cloud bill?", "How do you decide between reserved and spot?", "What hidden costs do people miss?")
            courses("m11", "m12", "m15"); projects("cost-finops", "capstone")
        },

        skill("troubleshooting", "Troubleshooting & Problem Solving", SkillCategory.Professional, Icons.Outlined.Troubleshoot, Color(0xFF0EA5E9)) {
            summary("Find root causes systematically instead of guessing.")
            why("Every cloud role involves debugging unfamiliar systems under pressure. A repeatable method beats memorised answers.")
            levels(
                "Reproduce the problem, read error messages carefully, search docs effectively.",
                "Form and test hypotheses one at a time, use logs/metrics/traces to narrow scope, divide-and-conquer across layers.",
                "Debug complex distributed failures, coach others in the method and turn findings into systemic fixes.",
            )
            tools("Logs & metrics", "curl / dig / tcpdump", "Traces", "git bisect", "A notebook")
            onTheJob("'The app is slow' – with no other detail.",
                "Clarify: which page, since when, for whom? Check what changed. Follow the request path layer by layer (DNS → LB → app → DB), compare against a baseline, change one thing at a time and write down what you tried.")
            practice("For every lab failure, write: symptom → hypothesis → test → result → fix.", "Try SadServers.com scenarios to practise under time pressure.")
            cv("Diagnosed an intermittent cross-AZ latency issue using flow logs and tracing, restoring p99 latency SLO within 2 hours.")
            interview("Tell me about the hardest bug you've fixed.", "A website is down – where do you start?")
            projects("linux-server", "custom-vpc", "monitoring-stack")
        },
        skill("communication", "Communication & Documentation", SkillCategory.Professional, Icons.Outlined.Forum, Color(0xFF9333EA)) {
            summary("Explain technical work clearly to engineers and non-engineers.")
            why("Design docs, runbooks, PR descriptions, incident updates and stakeholder conversations decide whether good engineering gets adopted.")
            levels(
                "Write clear commit messages, tickets and README files.",
                "Write design docs, runbooks and post-mortems; give status updates during incidents; explain trade-offs to non-technical stakeholders.",
                "Influence across teams through RFCs, presentations and mentoring; set documentation standards.",
            )
            tools("Markdown", "Architecture diagrams", "ADRs", "Runbooks", "Slack / Teams updates")
            onTheJob("Your manager asks why the migration is late.",
                "Lead with the impact and new date, then the cause, the options you considered and what you need from them. Keep jargon out; offer detail if asked.")
            onTheJob("You built a new deployment process.",
                "Write a README with purpose, quick start, diagrams and troubleshooting, and record a 3-minute demo so others actually adopt it.")
            practice("Write a README and diagram for every project in this app.", "Explain one project to a non-technical friend in 2 minutes.", "Publish a short blog post about something you learned.")
            cv("Authored runbooks and onboarding docs that cut new-engineer ramp-up time from 6 weeks to 3.")
            interview("Explain Kubernetes to a non-technical person.", "Tell me about a time you disagreed with a technical decision.")
            projects("capstone", "multi-region-dr")
        },
        skill("collaboration", "Collaboration & Ways of Working", SkillCategory.Professional, Icons.Outlined.Groups, Color(0xFFEA580C)) {
            summary("Work effectively in agile, cross-functional and on-call teams.")
            why("Cloud engineers sit between developers, security, finance and operations. How you collaborate determines how much you can get done.")
            levels(
                "Take tickets through to done, ask for help early, give and receive code review respectfully.",
                "Estimate and break down work, pair with developers, share on-call, run blameless reviews.",
                "Lead initiatives across teams, build platforms other teams love using, mentor others.",
            )
            tools("Scrum / Kanban", "Jira / Linear", "Pull request reviews", "Pairing", "Blameless post-mortems")
            onTheJob("Developers keep bypassing the platform you built.",
                "Interview them about their pain points, treat the platform as a product, fix the top friction, and measure adoption.")
            onTheJob("Reviewing a teammate's risky Terraform change.",
                "Ask questions rather than dictate, point to the specific risk in the plan, suggest a safer alternative and approve once addressed.")
            practice("Contribute a fix or docs improvement to an open-source cloud project.", "Pair-build a project with a friend and review each other's PRs.")
            cv("Partnered with 6 product teams to onboard them to a self-service deployment platform, reducing lead time for changes by 70%.")
            interview("Tell me about a time you helped a team adopt a new tool.", "How do you handle conflicting priorities?")
            projects("gitops", "capstone")
        },
    )

    fun byId(id: String) = all.first { it.id == id }
    fun forProject(projectId: String) = all.filter { projectId in it.projectIds }
    fun forCourse(courseId: String) = all.filter { courseId in it.courseIds }
}
