package com.cloudpath.learn.data

/* New multi-cloud lessons for modules 1–8. */

val lessonOnPrem = newLesson("onprem-vs-cloud", "On-premises vs cloud – and the big three", 8) {
    p("""On-premises means you own the building, power, cooling, servers, network and the people to run them. You buy capacity up front, wait weeks for hardware and pay whether you use it or not. Cloud means renting those capabilities on demand from a provider and paying for what you use.""")
    table("", "On-premises", "Public cloud", rows = listOf(
        listOf("Spending", "Up-front capital (CapEx)", "Pay-as-you-go operating cost (OpEx)"),
        listOf("Capacity", "Sized for peak, often idle", "Elastic – scale with demand"),
        listOf("Lead time", "Weeks to months", "Minutes"),
        listOf("Operations", "You run everything", "Provider runs facilities and hardware"),
        listOf("Control", "Total, including hardware", "Configurable, within provider limits"),
        listOf("Global reach", "Build or lease new sites", "Deploy to another region"),
    ))
    h("The three hyperscalers")
    bullets(
        "Amazon Web Services (AWS) – the largest and broadest service catalogue; strong in startups and enterprises alike.",
        "Microsoft Azure – deep integration with Microsoft 365, Entra ID, Windows Server and SQL Server; popular with enterprises already on Microsoft.",
        "Google Cloud – strengths in data analytics (BigQuery), Kubernetes (GKE originated from Google's Borg experience) and AI (Vertex AI, Gemini).",
    )
    p("""The core concepts – compute, storage, networks, identity – are the same on all three. Names and some behaviours differ, which is exactly what this app's comparison sheets teach.""")
    tip("Employers care that you understand the concepts and can map them across platforms. Learn one cloud deeply, then learn the differences.")
    takeaways(
        "Cloud trades capital expense and fixed capacity for elastic, metered services.",
        "AWS, Azure and Google Cloud share the same building blocks with different names and behaviours.",
    )
}

val lessonResilience = newLesson("resilience", "Resilience fundamentals", 7) {
    p("""Resilience is a system's ability to keep working – or recover quickly – when parts fail. In the cloud, failure is normal: disks die, instances are retired, zones have incidents. You design for it.""")
    bullets(
        "Redundancy – run at least two of everything important, in different failure domains (zones).",
        "Statelessness – keep app servers stateless so any instance can be replaced; store state in managed databases or object storage.",
        "Health checks & self-healing – load balancers and autoscaling replace unhealthy instances automatically.",
        "Loose coupling – queues and events stop one slow component from taking down others.",
        "Graceful degradation – serve a reduced experience (cached data, read-only mode) rather than an error page.",
        "Backups and tested restores – resilience against mistakes and corruption, not just hardware failure.",
    )
    h("Failure domains on each platform")
    table("Scope", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Data centre group", "Availability Zone", "Availability zone", "Zone"),
        listOf("Geography", "Region", "Region (with region pairs)", "Region"),
        listOf("Zone-redundant default?", "Service-dependent", "Service-dependent (choose zone-redundant)", "Service-dependent (regional vs zonal resources)"),
    ))
    takeaways(
        "Assume components fail; design so failures don't become outages.",
        "Spread across zones, keep compute stateless, automate recovery.",
    )
}

val lessonAccountStructures = newLesson("account-structures", "Accounts, subscriptions & projects", 10) {
    p("""Every cloud has a container that holds resources, sets a security boundary and collects the bill – and a hierarchy above it for governing many of them.""")
    table("Level", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Top of hierarchy", "Organization (management account)", "Microsoft Entra tenant + root management group", "Organization (tied to a domain)"),
        listOf("Grouping", "Organizational units (OUs)", "Management groups", "Folders"),
        listOf("Billing & isolation unit", "Account", "Subscription", "Project"),
        listOf("Resource grouping", "Tags (and CloudFormation stacks)", "Resource groups (every resource lives in exactly one)", "Labels; resources belong to a project"),
    ))
    h("How they behave differently")
    bullets(
        "AWS: an account is a hard isolation boundary. Best practice is many accounts (per workload and environment) under AWS Organizations, set up with AWS Control Tower.",
        "Azure: identity lives in the Entra tenant, above subscriptions. Resource groups are a lifecycle unit – deleting a resource group deletes everything in it.",
        "Google Cloud: projects are cheap and disposable; IAM policies inherit downwards from organization → folder → project → resource.",
        "Policies set high in the hierarchy (SCPs, Azure Policy on management groups, Organization Policy on folders) apply to everything beneath.",
    )
    h("A sensible learning setup")
    code("text", """
        AWS      Organization ─ OU: Sandbox ─ account: learning-dev
        Azure    Tenant ─ Management group: Learning ─ subscription: learning ─ resource group: rg-lab-01
        Google   Organization (or no-org) ─ Folder: Learning ─ project: learning-lab-01
    """)
    tip("Use one sandbox account/subscription/project per experiment where possible – cleaning up is then a single delete.")
    takeaways(
        "Account ≈ subscription ≈ project: the unit of isolation and billing.",
        "Hierarchies (OUs, management groups, folders) carry inherited policy.",
        "Azure resource groups and Google projects make clean-up easy.",
    )
}

val lessonPoliciesTags = newLesson("policies-tags-budgets", "Policies, tagging & budgets", 9) {
    h("Guardrails")
    table("Purpose", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Restrict what can be done", "Service Control Policies (SCPs)", "Azure Policy (deny effect)", "Organization Policy constraints"),
        listOf("Detect non-compliance", "AWS Config rules", "Azure Policy (audit effect)", "Security Command Center / policy analysis"),
        listOf("Landing-zone setup", "Control Tower", "Azure landing zones", "Google Cloud setup / Fabric FAST blueprints"),
    ))
    p("""Typical guardrails: allow only approved regions, require encryption, block public storage, require specific tags, deny expensive instance types in sandboxes.""")
    h("Tags and labels")
    bullets(
        "AWS and Azure call them tags (key/value). Google Cloud calls them labels; Google also has separate 'tags' used for IAM and firewall conditions.",
        "Standard keys: owner, environment, cost-centre, application, data-classification.",
        "Activate tags for cost allocation (AWS cost allocation tags; Azure and Google show tags/labels in cost reports).",
        "Enforce them: AWS tag policies, Azure Policy 'require a tag', Google Organization Policy or CI checks.",
    )
    h("Budgets")
    code("bash", """
        # AWS – create a monthly budget (JSON files define the amount and email)
        aws budgets create-budget --account-id 123456789012 \
          --budget file://budget.json --notifications-with-subscribers file://notify.json

        # Azure – budgets are usually created in Cost Management (portal) or via Bicep/Terraform

        # Google Cloud
        gcloud billing budgets create --billing-account=000000-AAAAAA-BBBBBB \
          --display-name="learning" --budget-amount=10USD \
          --threshold-rule=percent=0.5 --threshold-rule=percent=0.9
    """)
    tip("By default, budgets on all three clouds only alert – spending continues. To act automatically, use AWS Budgets actions (apply a policy or stop EC2/RDS instances), Azure budget action groups, or Google budget notifications to Pub/Sub that trigger a function.")
    takeaways(
        "Guardrails prevent; detective controls report.",
        "Tag/label everything for ownership and cost.",
        "Budgets alert by default – automate a response if you need a cap.",
    )
}

val lessonIdentityMulti = newLesson("identity-multicloud", "Federation, secrets & troubleshooting access", 11) {
    p("""The previous lesson compared how AWS, Azure and Google Cloud model permissions. This one covers what you do with them day to day: connect external identities without keys, keep secrets out of code, and work out why a request was denied.""")
    h("Federation")
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Workforce SSO", "IAM Identity Center (SAML/OIDC to your IdP)", "Microsoft Entra ID (is the IdP)", "Cloud Identity / Workforce Identity Federation"),
        listOf("Workloads outside the cloud (CI, other clouds)", "IAM OIDC identity provider + role trust policy", "Workload identity federation (federated credential on an app or managed identity)", "Workload Identity Federation (pool + provider)"),
        listOf("Trust condition example", "token.actions.githubusercontent.com:sub = repo:org/app:ref:refs/heads/main", "Subject: repo:org/app:ref:refs/heads/main", "attribute.repository == \"org/app\""),
    ))
    p("""In every case an external token (from GitHub Actions, another cloud or your IdP) is exchanged for short-lived cloud credentials – no stored keys.""")
    h("Secrets")
    bullets(
        "Store credentials in AWS Secrets Manager, Azure Key Vault or Google Secret Manager.",
        "Grant each workload identity read access to only the secrets it needs.",
        "Enable rotation where supported (built in for AWS databases; event-driven with Key Vault and Secret Manager).",
        "Block keys at the source: SCPs or IAM policies denying access-key creation, Entra app credential policies, Google's Organization Policy to disable service account key creation.",
    )
    h("Troubleshooting a denied request")
    bullets(
        "Read the exact error: which principal, which action/permission, which resource.",
        "AWS: find the AccessDenied event in CloudTrail and test with the IAM policy simulator; check identity and resource policies, permission boundaries and SCPs – an explicit deny anywhere wins.",
        "Azure: list role assignments at every scope (az role assignment list --assignee <id> --all); check the Activity Log for Azure Policy denies; data-plane access (e.g. blobs) needs data roles like Storage Blob Data Reader, not just Contributor.",
        "Google Cloud: run the Policy Troubleshooter (gcloud policy-troubleshoot iam …) and check Cloud Audit Logs; look for inherited bindings, IAM deny policies and Organization Policy constraints.",
    )
    code("bash", """
        aws iam simulate-principal-policy --policy-source-arn <ROLE_ARN> --action-names s3:PutObject --resource-arns <OBJECT_ARN>
        az role assignment list --assignee <PRINCIPAL_ID> --all --output table
        gcloud policy-troubleshoot iam //storage.googleapis.com/projects/_/buckets/<BUCKET> \
          --principal-email=<SERVICE_ACCOUNT> --permission=storage.objects.create
    """)
    tip("A classic Azure gotcha: Owner or Contributor on a storage account manages the account but doesn't grant reading blobs with Entra ID – add a Storage Blob Data role.")
    takeaways(
        "Federation exchanges external tokens for short-lived credentials on every cloud.",
        "Secrets live in a vault and are read by workload identities.",
        "Diagnose denials from the error, the audit log and each cloud's policy tools.",
    )
}

val lessonPrivateConnectivity = newLesson("private-connectivity", "Firewalls, private connectivity & hybrid links", 11) {
    h("Firewalls compared")
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Instance-level", "Security groups (stateful, allow-only)", "NSGs on NIC or subnet (stateful, allow + deny, priorities)", "VPC firewall rules / network firewall policies (stateful, allow + deny, priorities)"),
        listOf("Subnet-level", "Network ACLs (stateless)", "NSG on subnet", "Rules target instances by network tag or service account"),
        listOf("Managed firewall", "AWS Network Firewall", "Azure Firewall", "Cloud NGFW"),
    ))
    h("Connecting networks")
    table("Need", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Two networks", "VPC peering", "VNet peering", "VPC Network Peering / Shared VPC"),
        listOf("Hub for many", "Transit Gateway", "Virtual WAN / hub-spoke", "Network Connectivity Center"),
        listOf("Private access to a service", "PrivateLink / VPC endpoints", "Private Endpoint (Private Link)", "Private Service Connect / Private Google Access"),
        listOf("VPN to on-prem", "Site-to-Site VPN", "VPN Gateway", "Cloud VPN"),
        listOf("Dedicated line", "Direct Connect", "ExpressRoute", "Cloud Interconnect"),
    ))
    h("Design differences that trip people up")
    bullets(
        "Google Cloud VPCs are global – one VPC can have subnets in many regions. AWS VPCs and Azure VNets are regional.",
        "AWS subnets live in one AZ; Azure and Google subnets span all zones in their region.",
        "AWS and Azure reserve 5 addresses per subnet; Google Cloud reserves 4.",
        "Peering is non-transitive on all three – use a hub (Transit Gateway, Virtual WAN, NCC) or Shared VPC for many-to-many.",
    )
    takeaways(
        "Every cloud has stateful instance firewalls; only AWS separates stateless subnet ACLs.",
        "Private endpoints keep traffic to cloud services off the internet.",
        "Global vs regional networks is the biggest design difference.",
    )
}

val lessonHostingCompared = newLesson("hosting-compared", "Three ways to host an app – on three clouds", 9) {
    p("""The same web app can run on virtual machines, containers or serverless. Each step up removes operational work and some control.""")
    table("Model", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("VMs + autoscaling", "EC2 + Auto Scaling group", "VMs + Virtual Machine Scale Sets", "Compute Engine + managed instance groups"),
        listOf("Managed containers", "ECS on AWS Fargate", "Azure Container Apps / App Service", "Cloud Run"),
        listOf("Kubernetes", "EKS", "AKS", "GKE (Standard or Autopilot)"),
        listOf("Functions", "Lambda", "Azure Functions", "Cloud Run functions"),
    ))
    h("How to choose")
    table("Factor", "VMs", "Containers (serverless)", "Functions", rows = listOf(
        listOf("Ops effort", "High – patching, scaling", "Low", "Lowest"),
        listOf("Startup / scale-to-zero", "Minutes; no", "Seconds; often yes", "Milliseconds–seconds; yes"),
        listOf("Long-running / stateful", "Best", "Good", "Limited (time limits)"),
        listOf("Cost at low traffic", "Pay while running", "Can be near zero", "Near zero"),
        listOf("Portability", "High", "High (OCI images)", "Lower (provider triggers)"),
    ))
    bullets(
        "Cloud Run and Azure Container Apps scale HTTP containers to zero – a great default for web APIs.",
        "Kubernetes earns its complexity when you run many services and need its ecosystem.",
        "Functions shine for event handlers and glue code.",
    )
    takeaways(
        "VMs → containers → functions: less to manage, less low-level control.",
        "Serverless containers are a strong default for new web services on any cloud.",
    )
}

val lessonBackupRetention = newLesson("backup-retention", "Backup, retention & data protection", 8) {
    bullets(
        "3-2-1 rule: 3 copies of data, on 2 different media/services, 1 off-site (another region or account).",
        "Snapshots are not enough on their own if they live in the same account a compromised admin can delete – copy backups to an isolated account/subscription/project.",
        "Immutability: S3 Object Lock, Azure immutable blob storage, Google Cloud Storage bucket lock/retention policies, and backup vault locks protect against ransomware.",
        "Retention: keep what regulation and the business require – and delete the rest (cost and privacy).",
        "Test restores regularly and time them – that's your real recovery time.",
    )
    table("Capability", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Central backup service", "AWS Backup", "Azure Backup (Recovery Services / Backup vaults)", "Backup and DR Service"),
        listOf("Object versioning", "S3 Versioning", "Blob versioning + soft delete", "Object Versioning + soft delete"),
        listOf("Storage tiers for archives", "S3 Glacier classes", "Cool / Cold / Archive tiers", "Nearline / Coldline / Archive"),
        listOf("Redundancy choice", "Per-service (S3 is multi-AZ by default)", "LRS / ZRS / GRS / GZRS", "Region / dual-region / multi-region"),
    ))
    takeaways(
        "Follow 3-2-1 and keep one copy isolated and immutable.",
        "Automate lifecycle and retention; test restores.",
    )
}

val lessonApisCaching = newLesson("apis-caching", "APIs, caching & integration patterns", 9) {
    h("API gateways")
    p("""An API gateway is the front door for APIs: routing, authentication, rate limiting, request validation, caching and usage plans.""")
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("API gateway", "Amazon API Gateway", "Azure API Management", "API Gateway / Apigee"),
        listOf("In-memory cache", "ElastiCache (Redis/Valkey)", "Azure Cache for Redis / Azure Managed Redis", "Memorystore"),
        listOf("CDN", "CloudFront", "Front Door", "Cloud CDN"),
        listOf("Workflow orchestration", "Step Functions", "Logic Apps / Durable Functions", "Workflows"),
    ))
    h("Caching patterns")
    bullets(
        "Cache-aside: app checks the cache, on a miss reads the database and writes the result to the cache with a TTL. Most common.",
        "Write-through: write to cache and database together – fresher cache, slower writes.",
        "CDN/edge caching: cache static and cacheable API responses close to users with Cache-Control headers.",
        "Invalidation is the hard part – prefer short TTLs and versioned keys.",
    )
    h("Integration patterns")
    bullets(
        "Synchronous request/response (REST, gRPC) – simple, but couples availability.",
        "Asynchronous messaging (queues) – smooths spikes and isolates failures.",
        "Publish/subscribe (topics, event buses) – one event, many consumers.",
        "Orchestration (a workflow service directs steps) vs choreography (services react to events).",
    )
    takeaways(
        "Gateways secure and manage APIs; caches cut latency and database load.",
        "Choose sync for simple reads, async for resilience and scale.",
    )
}

val lessonVulnIncident = newLesson("vuln-incident", "Vulnerability management & incident response", 10) {
    h("Vulnerability management")
    bullets(
        "Inventory: you can't patch what you don't know exists – use tags, asset inventory and Config/Resource Graph/Cloud Asset Inventory.",
        "Scan: hosts, container images and functions continuously (Amazon Inspector, Microsoft Defender for Cloud, Google Artifact Analysis / Security Command Center).",
        "Prioritise by severity and exposure: an internet-facing critical vulnerability first.",
        "Remediate by rebuilding images and redeploying, not hand-patching servers.",
        "Track posture: Security Hub, Defender for Cloud secure score, Security Command Center findings.",
    )
    h("Incident response lifecycle (NIST)")
    bullets(
        "Preparation – logging on, runbooks written, access for responders, contacts known.",
        "Detection & analysis – alerts from GuardDuty / Defender / SCC, logs in CloudTrail / Activity Log / Cloud Audit Logs.",
        "Containment – isolate: restrictive security group/NSG/firewall rule, disable or rotate credentials, snapshot disks for forensics.",
        "Eradication & recovery – remove the cause, rebuild from known-good images, restore data.",
        "Post-incident – blameless review, fix root causes, update runbooks.",
    )
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Threat detection", "GuardDuty", "Microsoft Defender for Cloud", "Security Command Center"),
        listOf("SIEM", "Security Lake + partner / OpenSearch", "Microsoft Sentinel", "Google Security Operations"),
        listOf("Audit log", "CloudTrail", "Activity Log", "Cloud Audit Logs"),
    ))
    tip("When credentials leak: revoke first, investigate second. Every minute a key stays active is a minute it can be used.")
    takeaways(
        "Inventory → scan → prioritise → rebuild.",
        "Prepare before incidents; contain fast; learn after.",
    )
}
