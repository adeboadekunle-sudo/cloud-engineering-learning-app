package com.cloudpath.learn.data

private fun cap(id: String, name: String, cat: String, aws: String, azure: String, gcp: String, note: String) =
    Capability(id, name, cat, aws, azure, gcp, note)

object Comparisons {
    val capabilities: List<Capability> = listOf(
        // Foundations & governance
        cap("region", "Geographic area", "Foundations", "Region", "Region", "Region", "Azure pairs many regions for coordinated updates and geo-replication; AWS and Google regions are independent."),
        cap("zone", "Isolated location in a region", "Foundations", "Availability Zone", "Availability zone", "Zone", "On every cloud, some services are zonal (VMs, disks) and some regional – check before assuming redundancy."),
        cap("edge", "Edge network", "Foundations", "Edge locations (CloudFront PoPs)", "Microsoft global network / Front Door PoPs", "Google edge PoPs", "Google routes traffic over its private backbone by default (Premium Tier); AWS uses Global Accelerator for similar behaviour."),
        cap("account", "Billing & isolation unit", "Governance", "Account", "Subscription", "Project", "Google projects are lightweight and disposable; AWS accounts are a strong security boundary; Azure subscriptions sit under a single Entra tenant."),
        cap("hierarchy", "Resource hierarchy", "Governance", "Organizations → OUs → accounts", "Management groups → subscriptions → resource groups", "Organization → folders → projects", "Only Azure has resource groups as a mandatory container; Google IAM policies inherit down the whole hierarchy."),
        cap("guardrail", "Organisation guardrails", "Governance", "Service Control Policies (SCPs)", "Azure Policy", "Organization Policy", "SCPs never grant permissions, they only limit; Azure Policy can also audit, modify or deploy missing settings; Org Policy uses predefined and custom constraints."),
        cap("tags", "Resource metadata", "Governance", "Tags", "Tags", "Labels (and tags for policy)", "Google 'labels' are for organisation and billing; Google 'tags' are a separate resource used in IAM and firewall conditions."),
        cap("budgets", "Budgets & alerts", "Governance", "AWS Budgets", "Cost Management budgets", "Cloud Billing budgets", "AWS Budgets actions can stop instances; Azure budgets trigger action groups; Google budgets publish to Pub/Sub for automation."),
        cap("costmgmt", "Cost analysis", "Governance", "Cost Explorer / Data Exports", "Cost Management + Billing", "Cloud Billing reports / BigQuery export", "Google's billing export to BigQuery makes SQL cost analysis easy; AWS uses Data Exports with Athena."),
        cap("cli", "Command-line tool", "Tools", "AWS CLI (aws)", "Azure CLI (az) / Azure PowerShell", "Google Cloud CLI (gcloud)", "az and gcloud both have interactive login; aws uses profiles (configure sso)."),
        cap("shell", "Browser shell", "Tools", "AWS CloudShell", "Azure Cloud Shell", "Cloud Shell", "All three come pre-authenticated with the CLI installed – ideal for labs."),

        // Identity & security
        cap("iam", "Identity administration", "Identity", "IAM", "Microsoft Entra ID and Azure RBAC", "Cloud IAM", "AWS uses JSON policies on identities and resources; Azure assigns roles to principals at a scope; Google binds roles to principals on resources with inheritance."),
        cap("sso", "Workforce single sign-on", "Identity", "IAM Identity Center", "Microsoft Entra ID", "Cloud Identity / Workforce Identity Federation", "Entra ID is a full identity provider; AWS and Google commonly federate to an external IdP (often Entra ID or Okta)."),
        cap("workload-id", "Workload identity", "Identity", "IAM roles (instance profiles, task roles, Pod Identity)", "Managed identities", "Service accounts", "Google service accounts are themselves resources with their own IAM; avoid downloading their keys."),
        cap("federation", "Keyless external federation", "Identity", "IAM OIDC/SAML identity providers", "Entra workload identity federation", "Workload Identity Federation", "All three let GitHub Actions or another cloud exchange an OIDC token for short-lived credentials."),
        cap("kms", "Key management", "Security", "AWS KMS", "Azure Key Vault (keys) / Managed HSM", "Cloud KMS", "Key Vault holds keys, secrets and certificates in one vault; AWS and Google split keys and secrets into separate services."),
        cap("secrets", "Secrets storage", "Security", "Secrets Manager / Parameter Store", "Azure Key Vault (secrets)", "Secret Manager", "Secrets Manager has built-in rotation for AWS databases; Key Vault rotation uses Event Grid + functions; Secret Manager rotation uses Pub/Sub notifications."),
        cap("certs", "TLS certificates", "Security", "AWS Certificate Manager", "Key Vault certificates / App Service managed certificates", "Certificate Manager / Google-managed SSL certificates", "All three can issue free managed public certificates for their load balancers or app platforms."),
        cap("threat", "Threat detection", "Security", "Amazon GuardDuty", "Microsoft Defender for Cloud", "Security Command Center", "Defender for Cloud combines posture and workload protection; AWS splits these across Security Hub, GuardDuty and Inspector."),
        cap("posture", "Security posture", "Security", "AWS Security Hub", "Defender for Cloud (secure score)", "Security Command Center", "Azure scores posture as a percentage; Security Hub scores against standards like CIS and AWS Foundational Best Practices."),
        cap("vuln", "Vulnerability scanning", "Security", "Amazon Inspector", "Defender for Servers / Containers", "Artifact Analysis / SCC", "All three scan container images in their registries; Inspector and Defender also scan running VMs."),
        cap("waf", "Web application firewall", "Security", "AWS WAF", "Azure Web Application Firewall", "Cloud Armor", "Azure WAF attaches to Application Gateway or Front Door; Cloud Armor attaches to Google's external load balancers."),
        cap("ddos", "DDoS protection", "Security", "AWS Shield (Standard free, Advanced paid)", "Azure DDoS Protection", "Cloud Armor (incl. Adaptive Protection)", "Basic network DDoS protection is included on all three; advanced tiers add response teams and cost protection."),
        cap("audit", "Audit logging", "Security", "AWS CloudTrail", "Activity Log / Entra audit logs", "Cloud Audit Logs", "Google Admin Activity logs are always on; Data Access logs are mostly off by default. AWS keeps 90 days of event history; create a trail for long-term retention."),
        cap("siem", "SIEM", "Security", "Security Lake + partner SIEM / OpenSearch", "Microsoft Sentinel", "Google Security Operations", "Sentinel and Google SecOps are native SIEMs; AWS centralises data in Security Lake for your chosen SIEM."),
        cap("config", "Configuration compliance", "Security", "AWS Config", "Azure Policy / Resource Graph", "Cloud Asset Inventory", "Azure Policy both enforces and audits; AWS Config records configuration history and evaluates rules."),

        // Networking
        cap("vnet", "Virtual network", "Networking", "VPC", "Virtual Network (VNet)", "VPC", "Google VPCs are global (subnets in many regions); AWS VPCs and Azure VNets are regional."),
        cap("subnet", "Subnet scope", "Networking", "One Availability Zone", "Whole region (all zones)", "Whole region (all zones)", "On AWS you need a subnet per AZ; on Azure and Google one subnet spans the region's zones. AWS and Azure reserve 5 IPs per subnet, Google reserves 4."),
        cap("fw", "Instance firewall", "Networking", "Security groups", "Network security groups (NSGs)", "VPC firewall rules / firewall policies", "Security groups are allow-only; NSGs and Google firewall rules support allow and deny with priorities. Google targets rules by network tag or service account."),
        cap("nacl", "Subnet-level filtering", "Networking", "Network ACLs (stateless)", "NSG associated to a subnet (stateful)", "Firewall rules apply network-wide by target", "Only AWS has a separate stateless subnet ACL; remember return-traffic rules for NACLs."),
        cap("nat", "Outbound internet for private resources", "Networking", "NAT Gateway (per AZ)", "Azure NAT Gateway", "Cloud NAT (on a Cloud Router)", "Cloud NAT is a distributed, software-defined service with no gateway instance; AWS NAT gateways live in one AZ – deploy one per AZ."),
        cap("lb7", "Layer-7 load balancer", "Networking", "Application Load Balancer", "Application Gateway (regional) / Front Door (global)", "Application Load Balancer (global or regional)", "Google's global external Application LB uses one anycast IP worldwide; on Azure global L7 is Front Door."),
        cap("lb4", "Layer-4 load balancer", "Networking", "Network Load Balancer", "Azure Load Balancer", "Network Load Balancer (passthrough or proxy)", "Azure Load Balancer Standard is zone-redundant and secure by default (closed to inbound until allowed by an NSG)."),
        cap("dns", "DNS", "Networking", "Route 53", "Azure DNS / Traffic Manager", "Cloud DNS", "Route 53 combines DNS with routing policies and health checks; Azure separates DNS (Azure DNS) from DNS-based traffic routing (Traffic Manager)."),
        cap("cdn", "Content delivery network", "Networking", "CloudFront", "Azure Front Door", "Cloud CDN / Media CDN", "Front Door combines CDN, global load balancing and WAF in one service."),
        cap("peering", "Network peering", "Networking", "VPC peering", "VNet peering", "VPC Network Peering / Shared VPC", "Peering is non-transitive everywhere. Google Shared VPC lets many projects use one central network."),
        cap("hub", "Network hub", "Networking", "Transit Gateway / Cloud WAN", "Virtual WAN / hub-spoke VNets", "Network Connectivity Center", "Hubs provide transitive routing between many networks and on-premises sites."),
        cap("private-svc", "Private access to services", "Networking", "VPC endpoints / PrivateLink", "Private Endpoint (Private Link)", "Private Service Connect / Private Google Access", "AWS gateway endpoints for S3/DynamoDB are free; Azure Private Endpoints and interface endpoints are billed per hour and GB."),
        cap("vpn", "Site-to-site VPN", "Networking", "AWS Site-to-Site VPN", "VPN Gateway", "Cloud VPN (HA VPN)", "Use two tunnels for redundancy on all three."),
        cap("dedicated", "Dedicated private connection", "Networking", "AWS Direct Connect", "ExpressRoute", "Cloud Interconnect", "Dedicated links give consistent latency; providers offer partner options for smaller bandwidths."),

        // Compute
        cap("vm", "Virtual machines", "Compute", "Amazon EC2", "Azure Virtual Machines", "Compute Engine", "EC2 uses instance families (m, c, r…); Azure uses VM series (B, D, E, F…); Google also offers custom machine types with any vCPU/memory mix."),
        cap("vm-image", "Machine images", "Compute", "AMIs (EC2 Image Builder)", "Azure Compute Gallery images (Azure VM Image Builder)", "Custom images / machine images", "AMIs are regional – copy them to use in another region; Compute Gallery and Google images can be shared and replicated more broadly."),
        cap("bootstrap", "Instance bootstrap", "Compute", "User data (cloud-init)", "Custom data (cloud-init) / VM extensions", "Startup scripts (metadata)", "Google startup scripts run on every boot; EC2 user data runs once by default."),
        cap("autoscale", "Autoscaling VM groups", "Compute", "Auto Scaling groups", "Virtual Machine Scale Sets", "Managed instance groups (MIGs)", "Google regional MIGs spread across zones automatically; ASGs span the subnets (AZs) you choose."),
        cap("spot", "Spare-capacity VMs", "Compute", "Spot Instances", "Azure Spot VMs", "Spot VMs", "Interruption notice: about 2 minutes on AWS, about 30 seconds on Azure and Google."),
        cap("remote", "Remote access without open ports", "Compute", "Systems Manager Session Manager", "Azure Bastion", "Identity-Aware Proxy TCP forwarding", "Bastion is a managed jump service in your VNet; Session Manager uses an agent; IAP tunnels through Google's proxy with IAM checks."),
        cap("fleet", "Fleet management & patching", "Compute", "AWS Systems Manager", "Azure Update Manager / Automation", "VM Manager (OS Config)", "Systems Manager also manages on-premises servers; Azure uses Azure Arc for that."),
        cap("paas-web", "Web app platform", "Compute", "AWS Elastic Beanstalk", "Azure App Service", "App Engine", "App Service is the most widely used of the three and supports containers, deployment slots and built-in auth."),
        cap("containers-serverless", "Serverless containers", "Compute", "Amazon ECS on AWS Fargate", "Azure Container Apps", "Cloud Run", "Cloud Run and Container Apps scale HTTP services to zero; ECS services keep their desired task count running."),
        cap("k8s", "Managed Kubernetes", "Compute", "Amazon EKS", "Azure Kubernetes Service (AKS)", "Google Kubernetes Engine (GKE)", "EKS charges per cluster-hour; AKS has a free control-plane tier; GKE has a management fee with a free-tier credit. Hands-off node modes: GKE Autopilot, EKS Auto Mode, AKS Automatic."),
        cap("functions", "Serverless functions", "Compute", "AWS Lambda", "Azure Functions", "Cloud Run functions", "Lambda runs up to 15 minutes; Azure limits depend on the hosting plan (Consumption caps at 10 minutes); Cloud Run functions are built on Cloud Run (HTTP up to 60 minutes)."),
        cap("registry", "Container registry", "Compute", "Amazon ECR", "Azure Container Registry", "Artifact Registry", "Artifact Registry also stores language packages (npm, Maven, Python); ACR geo-replication requires the Premium tier."),

        // Storage & databases
        cap("object", "Object storage", "Storage", "Amazon S3", "Azure Blob Storage", "Cloud Storage", "Azure blobs live inside a storage account whose redundancy (LRS/ZRS/GRS) you choose; Google buckets can be regional, dual-region or multi-region; S3 buckets are regional and multi-AZ."),
        cap("block", "Block storage", "Storage", "Amazon EBS", "Azure Managed Disks", "Persistent Disk / Hyperdisk", "EBS volumes are zonal; Azure offers zone-redundant (ZRS) disks; Google offers regional persistent disks replicated across two zones."),
        cap("file", "File storage", "Storage", "Amazon EFS / FSx", "Azure Files / Azure NetApp Files", "Filestore", "EFS is NFS for Linux; Azure Files supports SMB and NFS; FSx and NetApp Files cover Windows and enterprise NAS needs."),
        cap("archive", "Archive storage", "Storage", "S3 Glacier storage classes", "Archive access tier", "Archive storage class", "Azure Archive needs rehydration (hours) before reading; Google Archive data is readable in milliseconds but has retrieval fees and a 365-day minimum."),
        cap("backup", "Backup service", "Storage", "AWS Backup", "Azure Backup", "Backup and DR Service", "All support policies, vaults and cross-region copies; lock vaults to prevent deletion."),
        cap("transfer", "Bulk data transfer", "Storage", "DataSync / Snowball", "AzCopy / Azure Data Box", "Storage Transfer Service / Transfer Appliance", "Use offline appliances when network transfer would take weeks."),
        cap("sql", "Managed relational database", "Databases", "Amazon RDS", "Azure SQL Database / Azure Database for PostgreSQL & MySQL", "Cloud SQL", "Azure SQL Database is a PaaS SQL Server engine with serverless and Hyperscale tiers; RDS and Cloud SQL run standard engines with HA standbys."),
        cap("sql-cloudnative", "Cloud-native relational", "Databases", "Amazon Aurora", "Azure SQL Hyperscale / Azure Cosmos DB for PostgreSQL", "AlloyDB / Spanner", "Spanner provides globally distributed, strongly consistent SQL – no direct equivalent elsewhere."),
        cap("nosql", "NoSQL document / key-value", "Databases", "Amazon DynamoDB", "Azure Cosmos DB", "Firestore / Bigtable", "Cosmos DB offers several APIs (NoSQL, MongoDB, Cassandra…) and five consistency levels; DynamoDB offers eventual or strong reads."),
        cap("cache", "In-memory cache", "Databases", "Amazon ElastiCache", "Azure Cache for Redis / Azure Managed Redis", "Memorystore", "All offer Redis-compatible engines; check cluster mode and zone redundancy options."),
        cap("warehouse", "Data warehouse", "Data & AI", "Amazon Redshift", "Microsoft Fabric / Azure Synapse Analytics", "BigQuery", "BigQuery is serverless with no cluster to size; Redshift offers provisioned and serverless; Fabric bundles lakehouse, warehouse and Power BI."),

        // Integration
        cap("queue", "Message queue", "Integration", "Amazon SQS", "Service Bus queues / Storage queues", "Pub/Sub (pull) / Cloud Tasks", "Service Bus adds sessions, transactions and duplicate detection; Pub/Sub is a topic-based service that also serves queue-like pull subscriptions."),
        cap("pubsub", "Publish/subscribe", "Integration", "Amazon SNS", "Service Bus topics / Event Grid", "Pub/Sub", "Pub/Sub retains messages and supports ordering keys and exactly-once delivery for pull subscriptions."),
        cap("eventbus", "Event routing", "Integration", "Amazon EventBridge", "Azure Event Grid", "Eventarc", "EventBridge includes a schema registry and Scheduler; Event Grid is push-based with filtering; Eventarc routes events to Cloud Run and functions."),
        cap("stream", "Event streaming", "Integration", "Kinesis Data Streams / Amazon MSK", "Azure Event Hubs", "Pub/Sub / Managed Service for Apache Kafka", "Event Hubs exposes a Kafka-compatible endpoint."),
        cap("workflow", "Workflow orchestration", "Integration", "AWS Step Functions", "Logic Apps / Durable Functions", "Workflows", "Logic Apps is low-code with hundreds of connectors; Step Functions and Workflows are defined as code (JSON/YAML)."),
        cap("apigw", "API gateway", "Integration", "Amazon API Gateway", "Azure API Management", "API Gateway / Apigee", "API Management and Apigee are full API-management platforms (developer portals, monetisation); Amazon API Gateway focuses on serverless APIs."),
        cap("scheduler", "Scheduled jobs", "Integration", "EventBridge Scheduler", "Functions timer trigger / Logic Apps", "Cloud Scheduler", "All support cron expressions; use them to stop non-production resources overnight."),

        // DevOps & operations
        cap("iac-native", "Native infrastructure as code", "DevOps", "CloudFormation / CDK / SAM", "ARM templates / Bicep", "Infrastructure Manager (Terraform)", "CloudFormation and ARM track state for you; Google's native option runs Terraform for you."),
        cap("tf-state", "Terraform remote state", "DevOps", "s3 backend", "azurerm backend (Blob Storage)", "gcs backend (Cloud Storage)", "All three backends support state locking – enable it."),
        cap("ci", "Build service", "DevOps", "AWS CodeBuild", "Azure Pipelines", "Cloud Build", "GitHub Actions works with all three using OIDC federation."),
        cap("cd", "Deployment orchestration", "DevOps", "CodePipeline / CodeDeploy", "Azure Pipelines (stages & environments)", "Cloud Deploy", "Cloud Deploy and CodeDeploy natively support canary releases for their targets."),
        cap("monitor", "Metrics & alerts", "Operations", "Amazon CloudWatch", "Azure Monitor", "Cloud Monitoring", "CloudWatch keeps metrics up to 15 months; Azure platform metrics default to 93 days."),
        cap("logs", "Log analytics", "Operations", "CloudWatch Logs Insights", "Log Analytics (KQL)", "Cloud Logging / Log Analytics", "Azure's Kusto Query Language (KQL) is also used by Sentinel and Defender – worth learning."),
        cap("trace", "Tracing / APM", "Operations", "AWS X-Ray / CloudWatch Application Signals", "Application Insights", "Cloud Trace", "All accept OpenTelemetry data, so instrument once and choose the backend later."),

        // Reliability & cost
        cap("dr", "VM disaster recovery", "Reliability", "AWS Elastic Disaster Recovery", "Azure Site Recovery", "Backup and DR Service", "Site Recovery and Elastic Disaster Recovery continuously replicate servers for minutes-level RPO."),
        cap("discounts", "Commitment discounts", "Cost", "Savings Plans / Reserved Instances", "Azure savings plan for compute / Reservations", "Committed use discounts", "Google also gives automatic sustained use discounts on eligible machine types; Azure Hybrid Benefit reuses Windows/SQL licences."),
        cap("calc", "Pricing calculator", "Cost", "AWS Pricing Calculator", "Azure pricing calculator", "Google Cloud Pricing Calculator", "Export estimates and keep them with your ADRs."),
        cap("rightsize", "Rightsizing advice", "Cost", "Compute Optimizer / Trusted Advisor", "Azure Advisor", "Recommender (Active Assist)", "All analyse utilisation and suggest smaller or different instance types."),
        cap("waf-framework", "Architecture framework", "Architecture", "AWS Well-Architected Framework", "Azure Well-Architected Framework", "Google Cloud Architecture Framework", "All cover security, reliability, cost, operations and performance; AWS adds sustainability as a sixth pillar."),

        // Data & AI
        cap("etl", "Data integration / ETL", "Data & AI", "AWS Glue", "Azure Data Factory / Fabric Data Factory", "Dataflow / Dataproc / Data Fusion", "Dataflow runs Apache Beam for unified batch and streaming."),
        cap("bi", "Business intelligence", "Data & AI", "Amazon QuickSight", "Power BI", "Looker / Looker Studio", "Power BI is the most widely used BI tool and integrates with all clouds."),
        cap("governance", "Data governance", "Data & AI", "Lake Formation / Amazon DataZone", "Microsoft Purview", "Dataplex", "Purview also covers Microsoft 365 data – broader than cloud data lakes."),
        cap("genai", "Foundation models", "Data & AI", "Amazon Bedrock", "Azure OpenAI in Azure AI Foundry", "Vertex AI (Gemini, Model Garden)", "Each offers models from several vendors; check data-residency and data-use terms per model."),
        cap("ml", "ML platform", "Data & AI", "Amazon SageMaker AI", "Azure Machine Learning", "Vertex AI", "All support training, model registry, pipelines and managed endpoints."),
        cap("docai", "Document extraction", "Data & AI", "Amazon Textract", "Azure AI Document Intelligence", "Document AI", "Prebuilt models handle invoices, receipts and IDs; custom models learn your forms."),

        // Migration & hybrid
        cap("discovery", "Migration discovery & planning", "Migration", "Application Discovery Service / Migration Hub", "Azure Migrate", "Migration Center", "Azure Migrate is a single hub for discovery, assessment and migration."),
        cap("servermig", "Server migration", "Migration", "AWS Application Migration Service", "Azure Migrate (server migration)", "Migrate to Virtual Machines", "All use continuous block-level replication with a short final cutover."),
        cap("dbmig", "Database migration", "Migration", "AWS Database Migration Service", "Azure Database Migration Service", "Database Migration Service", "Homogeneous migrations are simpler; heterogeneous ones need schema conversion tools."),
        cap("hybrid", "Hybrid management", "Migration", "AWS Outposts / Systems Manager hybrid nodes", "Azure Arc / Azure Local", "Google Distributed Cloud / GKE Enterprise", "Azure Arc projects on-prem and other-cloud servers and Kubernetes into Azure management."),
    )

    private val byId = capabilities.associateBy { it.id }
    fun get(id: String) = byId.getValue(id)
    val categories get() = capabilities.map { it.category }.distinct()

    private fun lc(vararg ids: String, diffs: List<String>) = LessonComparison(ids.toList(), diffs)

    /** Lesson key → service mapping and behaviour/design differences. */
    val byLesson: Map<String, LessonComparison> = mapOf(
        "m01/onprem-vs-cloud" to lc("vm", "object", "vnet", "iam", diffs = listOf(
            "The building blocks match across all three; the biggest differences are in identity, networking scope and account structure.",
            "Azure integrates tightly with Microsoft 365 and Entra ID; Google leads with data/AI and global networking; AWS has the widest service range.")),
        "fundamentals/what-is-cloud" to lc("cli", "shell", "account", diffs = listOf(
            "Every action is an API call on all three clouds – consoles, CLIs and IaC call the same APIs.",
            "Azure groups everything into subscriptions and resource groups; Google into projects; AWS into accounts.")),
        "fundamentals/service-models" to lc("vm", "paas-web", "containers-serverless", "functions", diffs = listOf(
            "Azure App Service is a mature PaaS used for many enterprise apps; Google App Engine and AWS Elastic Beanstalk play similar roles.",
            "Serverless containers (Cloud Run, Container Apps) blur PaaS and FaaS – any container, scale to zero.")),
        "fundamentals/global-infra" to lc("region", "zone", "edge", "cdn", diffs = listOf(
            "Azure pairs regions for staged updates and geo-redundant storage; AWS and Google regions are independent.",
            "Not every region has every service or zone – check availability before designing.")),
        "fundamentals/shared-responsibility" to lc("audit", "threat", "iam", diffs = listOf(
            "The model is the same on all three: provider secures the platform, you secure identities, data and configuration.",
            "Default audit logging differs: Google always logs admin activity; AWS keeps 90 days of event history until you create a trail; Azure keeps the Activity Log for 90 days.")),
        "m01/resilience" to lc("zone", "autoscale", "lb7", "backup", diffs = listOf(
            "Google regional resources (regional MIGs, regional disks) build zone redundancy in; on AWS you place resources in each AZ yourself.",
            "Azure services often have a 'zone-redundant' option you must select at creation time.")),
        "m02/account-structures" to lc("hierarchy", "account", "guardrail", "tags", diffs = listOf(
            "Azure resource groups are a lifecycle boundary – delete the group to delete everything inside.",
            "Google IAM bindings on a folder apply to every project beneath it.",
            "AWS recommends many accounts; Azure many subscriptions; Google many projects – isolation by default.")),
        "fundamentals/aws-account" to lc("sso", "cli", "shell", "budgets", diffs = listOf(
            "Azure: sign in with Entra ID (az login); Google: gcloud auth login and gcloud config set project.",
            "Root-user protection is AWS-specific; on Azure protect Global Administrators with PIM, on Google protect Organization Admins and super admins.")),
        "m02/policies-tags-budgets" to lc("guardrail", "tags", "budgets", "costmgmt", diffs = listOf(
            "Azure Policy can automatically add missing tags (modify effect); SCPs can only deny.",
            "Google labels are lowercase-only keys and values.")),
        "security/iam" to lc("iam", "workload-id", "sso", "guardrail", diffs = listOf(
            "AWS evaluates explicit deny > allow > implicit deny across many policy types; Azure RBAC is additive allow (with rare deny assignments); Google has allow policies plus optional IAM deny policies.",
            "Azure separates directory roles (Entra) from resource roles (RBAC).")),
        "m03/identity-multicloud" to lc("iam", "workload-id", "federation", "secrets", diffs = listOf(
            "Azure managed identities and Google service accounts are the equivalents of AWS IAM roles for workloads.",
            "Key Vault stores secrets, keys and certificates together; AWS and Google use separate services.")),
        "networking/cidr" to lc("vnet", "subnet", diffs = listOf(
            "AWS and Azure reserve 5 addresses per subnet; Google reserves 4.",
            "Google subnets can be expanded later without recreation; AWS subnets cannot be resized.")),
        "networking/vpc" to lc("vnet", "subnet", "nat", "private-svc", "peering", diffs = listOf(
            "Azure VNets have outbound internet by default for VMs (being retired for new VNets in favour of explicit NAT); AWS private subnets need a NAT gateway; Google needs Cloud NAT for VMs without external IPs.",
            "Google VPCs are global; AWS and Azure need one network per region plus peering.")),
        "networking/lb-dns" to lc("lb7", "lb4", "dns", "cdn", "certs", diffs = listOf(
            "Google's global Application Load Balancer gives one IP for all regions; on AWS you combine regional ALBs with Route 53 or Global Accelerator.",
            "Azure splits L7 into regional Application Gateway and global Front Door.")),
        "m04/private-connectivity" to lc("fw", "nacl", "hub", "private-svc", "vpn", "dedicated", diffs = listOf(
            "Only AWS separates stateless subnet ACLs from stateful security groups.",
            "Google firewall rules are attached to the VPC and target instances by tag or service account; Azure NSGs attach to subnets or NICs.")),
        "compute-storage/vms" to lc("vm", "autoscale", "vm-image", "discounts", "spot", diffs = listOf(
            "Google offers custom machine types and automatic sustained use discounts; AWS and Azure use fixed sizes.",
            "Spot interruption notice is about 2 minutes on AWS and about 30 seconds on Azure and Google.")),
        "linux/fs-perms" to lc("vm", "remote", "shell", diffs = listOf(
            "Default Linux users differ: ec2-user/ubuntu on AWS, the admin user you choose on Azure, your Google account name via OS Login on Google Cloud.",
            "Google OS Login and Azure Entra login tie SSH access to IAM.")),
        "linux/processes" to lc("bootstrap", "fleet", "remote", diffs = listOf(
            "Google startup scripts run on every boot; EC2 user data runs on first boot by default; Azure custom data is processed by cloud-init on first boot.",
            "Azure VM extensions (e.g. Custom Script Extension) run post-deployment configuration.")),
        "containers/why-containers" to lc("containers-serverless", "k8s", "registry", diffs = listOf(
            "Cloud Run and Container Apps are the simplest container platforms; ECS on Fargate needs a cluster, task definition and service.",
            "The same OCI image runs on all three – containers are the most portable compute choice.")),
        "containers/ecs-fargate" to lc("containers-serverless", "registry", "workload-id", "logs", diffs = listOf(
            "Cloud Run deploys straight from source or an image with one command; ECS requires task definitions and services.",
            "Container Apps adds Dapr and KEDA-based event scaling out of the box.")),
        "kubernetes/architecture" to lc("k8s", "autoscale", "registry", diffs = listOf(
            "GKE Autopilot bills per pod resource request with nodes fully managed; EKS Auto Mode and AKS Automatic offer comparable managed-node modes.",
            "Control-plane pricing differs: EKS per cluster-hour, AKS free tier, GKE management fee with free-tier credit.")),
        "serverless/functions" to lc("functions", "eventbus", "scheduler", diffs = listOf(
            "Maximum run time differs: Lambda 15 minutes, Azure Functions depends on plan, Cloud Run functions up to 60 minutes for HTTP.",
            "Azure Durable Functions add stateful orchestration inside the functions runtime.")),
        "m05/hosting-compared" to lc("vm", "autoscale", "containers-serverless", "k8s", "functions", diffs = listOf(
            "Serverless containers are the most consistent cross-cloud model – the same image runs on Cloud Run, Container Apps and Fargate.",
            "Function triggers are provider-specific, so functions are the least portable option.")),
        "compute-storage/storage" to lc("object", "block", "file", "archive", diffs = listOf(
            "Azure Blob redundancy is chosen per storage account (LRS/ZRS/GRS/GZRS); S3 is multi-AZ by default; Google picks location type per bucket.",
            "Archive behaviour differs: Azure Archive requires rehydration; Google Archive is immediately readable with retrieval fees.")),
        "compute-storage/databases" to lc("sql", "sql-cloudnative", "nosql", "cache", diffs = listOf(
            "Google Spanner offers global, strongly consistent relational scale – unique among the three.",
            "Cosmos DB offers five consistency levels and multiple APIs; DynamoDB and Firestore have simpler models.")),
        "m06/backup-retention" to lc("backup", "archive", "object", "dr", diffs = listOf(
            "Immutability features: S3 Object Lock, Azure immutable blob policies, Google bucket lock/retention policies.",
            "Azure GRS and Google dual/multi-region buckets replicate across regions automatically; on AWS you configure S3 Cross-Region Replication.")),
        "m07/apis-caching" to lc("apigw", "cache", "cdn", "workflow", diffs = listOf(
            "Azure API Management and Apigee are full API-management suites; Amazon API Gateway is optimised for serverless backends.",
            "Azure Front Door combines CDN, global load balancing and WAF.")),
        "serverless/events" to lc("queue", "pubsub", "eventbus", "stream", "workflow", diffs = listOf(
            "Google Pub/Sub covers queues, pub/sub and streaming in one service; AWS and Azure split these across several services.",
            "Azure Service Bus supports sessions, transactions and duplicate detection for enterprise messaging.")),
        "serverless/api-dynamo" to lc("apigw", "functions", "nosql", diffs = listOf(
            "Equivalent stacks: API Management + Functions + Cosmos DB on Azure; API Gateway + Cloud Run functions + Firestore on Google.",
            "Cloud Run can serve the whole API as one container without a separate gateway for simple cases.")),
        "security/encryption" to lc("kms", "secrets", "certs", diffs = listOf(
            "Azure Key Vault combines keys, secrets and certificates; enable soft delete (on by default) and purge protection.",
            "All three encrypt data at rest by default with provider-managed keys; customer-managed keys add control and audit.")),
        "security/netsec" to lc("fw", "nacl", "waf", "ddos", "audit", "threat", diffs = listOf(
            "Default stance differs: AWS security groups allow no inbound; Azure NSGs allow traffic within the VNet by default; Google's implied rules deny all ingress and allow all egress.",
            "Azure Firewall and Google Cloud NGFW are managed, stateful network firewalls like AWS Network Firewall.")),
        "m08/vuln-incident" to lc("vuln", "posture", "threat", "siem", "audit", diffs = listOf(
            "Microsoft Sentinel and Google SecOps are native SIEMs; on AWS you typically centralise in Security Lake and use a partner SIEM.",
            "Defender for Cloud covers AWS and Google accounts too – a multi-cloud option.")),
        "linux/bash" to lc("cli", "shell", "fleet", diffs = listOf(
            "Output filtering: aws uses --query (JMESPath); az also uses --query (JMESPath); gcloud uses --format and --filter.",
            "All three CLIs can output JSON for jq.")),
        "iac/concepts" to lc("iac-native", "cli", diffs = listOf(
            "Terraform is the common language across all three; native tools are CloudFormation/CDK, Bicep and Infrastructure Manager.",
            "Bicep has no state file – Azure Resource Manager is the source of truth.")),
        "iac/cloudformation" to lc("iac-native", diffs = listOf(
            "Bicep is Azure's concise native language (compiles to ARM JSON); deploy with az deployment group create.",
            "Preview changes: CloudFormation change sets, Azure what-if, terraform plan on Google.")),
        "iac/workflow" to lc("iac-native", "tf-state", "cli", diffs = listOf(
            "Provider blocks differ: aws needs a region; azurerm needs features {} and a subscription; google needs a project and region.",
            "Community module registries exist for all three (terraform-aws-modules, Azure Verified Modules, terraform-google-modules).")),
        "iac/state" to lc("tf-state", diffs = listOf(
            "Backends: s3 (S3 lockfile or DynamoDB locking), azurerm (blob lease locking), gcs (object locking).",
            "Keep state in a separate, locked-down account/subscription/project.")),
        "m09/iac-multicloud" to lc("iac-native", "tf-state", "ci", diffs = listOf(
            "Azure deployment scopes (resource group, subscription, management group) determine where a Bicep template deploys.",
            "Google Infrastructure Manager runs Terraform as a managed service with state handled for you.")),
        "containers/dockerfile" to lc("registry", "ci", diffs = listOf(
            "Cloud Build, Azure Pipelines and CodeBuild all build images; GitHub Actions works with every registry.",
            "Build multi-arch images to use ARM instances on any cloud (Graviton, Cobalt/Ampere, Axion/Tau T2A).")),
        "containers/registries" to lc("registry", "vuln", diffs = listOf(
            "Login differs: aws ecr get-login-password; az acr login; gcloud auth configure-docker REGION-docker.pkg.dev.",
            "Artifact Registry also hosts language packages; ACR offers geo-replication on Premium.")),
        "cicd/pipelines" to lc("ci", "cd", "federation", diffs = listOf(
            "Azure Pipelines (Azure DevOps) is a full CI/CD suite; on Google, Cloud Build handles CI and Cloud Deploy handles CD.",
            "OIDC federation from GitHub Actions is supported by all three clouds.")),
        "cicd/strategies" to lc("cd", "lb7", "dns", diffs = listOf(
            "Azure App Service deployment slots and Container Apps revisions enable blue/green and traffic splitting; Cloud Run splits traffic between revisions natively.",
            "AWS CodeDeploy automates canary/linear shifting for Lambda and ECS.")),
        "cicd/gitops" to lc("k8s", "registry", "cd", diffs = listOf(
            "AKS offers a Flux-based GitOps extension; GKE has Config Sync; on EKS you install Argo CD or Flux.",
            "GitOps works the same on all three because it targets the Kubernetes API.")),
        "kubernetes/workloads" to lc("k8s", "lb7", diffs = listOf(
            "Ingress controllers differ: AWS Load Balancer Controller (ALB), Application Gateway for Containers or NGINX on AKS, GKE Ingress/Gateway (Google Cloud Load Balancing).",
            "Manifests (Deployments, Services) are identical across clouds.")),
        "kubernetes/config-scale" to lc("k8s", "workload-id", "secrets", "autoscale", diffs = listOf(
            "Pod identities: EKS Pod Identity/IRSA, AKS Workload ID (Entra), GKE Workload Identity Federation.",
            "Node autoscaling: Karpenter/Auto Mode on EKS, cluster autoscaler or node auto-provisioning on AKS, cluster autoscaler or Autopilot on GKE.")),
        "observability/pillars" to lc("monitor", "logs", "trace", "audit", diffs = listOf(
            "Azure uses KQL for logs (Log Analytics), which is also used by Sentinel; CloudWatch Logs Insights and Cloud Logging have their own query languages.",
            "All three accept OpenTelemetry – instrument once, export anywhere.")),
        "observability/slos" to lc("monitor", "logs", diffs = listOf(
            "Google Cloud Monitoring has built-in SLO monitoring and burn-rate alerts; AWS uses CloudWatch Application Signals SLOs; Azure uses Azure Monitor alerts and workbooks.",
            "Alert routing: SNS (AWS), action groups (Azure), notification channels (Google).")),
        "m11/scaling-availability" to lc("autoscale", "zone", "sql", diffs = listOf(
            "Google regional managed instance groups distribute across zones automatically.",
            "Provider SLAs differ by service and require multi-zone deployment for the higher figures – read the SLA pages.")),
        "architecture/ha-dr" to lc("dr", "backup", "dns", "region", diffs = listOf(
            "Azure Site Recovery and AWS Elastic Disaster Recovery replicate VMs continuously; Google uses Backup and DR Service and regional/multi-region services.",
            "Global load balancing on Google and Front Door on Azure can fail over without DNS changes.")),
        "architecture/finops" to lc("costmgmt", "budgets", "rightsize", "discounts", diffs = listOf(
            "Google exports detailed billing to BigQuery; AWS uses Data Exports + Athena; Azure exports to storage and Power BI.",
            "Azure Advisor and Google Recommender are free and enabled by default.")),
        "m12/pricing-compared" to lc("discounts", "spot", "calc", "rightsize", diffs = listOf(
            "Only Google applies automatic sustained use discounts; Azure Hybrid Benefit reuses existing Microsoft licences.",
            "Egress pricing differs by provider and tier – include it in every estimate.")),
        "m13/data-analytics" to lc("stream", "etl", "warehouse", "bi", "governance", diffs = listOf(
            "BigQuery is fully serverless; Redshift and Fabric need capacity decisions (provisioned, serverless or capacity units).",
            "Microsoft Fabric unifies lake, warehouse, pipelines and Power BI in one SaaS product.")),
        "m13/ai-services" to lc("genai", "ml", "docai", diffs = listOf(
            "Model choice differs: Bedrock hosts many vendors' models; Azure AI Foundry includes OpenAI and other models; Vertex AI offers Gemini plus Model Garden.",
            "Check region availability and data-handling terms for each model – they vary by provider and model.")),
        "m14/migration-strategies" to lc("discovery", "servermig", "dbmig", "transfer", diffs = listOf(
            "Azure Migrate is a single hub; AWS uses Migration Hub plus separate services; Google uses Migration Center plus migration tools.",
            "All three offer funding/credit programmes for large migrations – ask your account team.")),
        "m14/hybrid-cutover" to lc("hybrid", "vpn", "dedicated", "dns", diffs = listOf(
            "Azure Arc is the broadest hybrid management plane (servers, Kubernetes, SQL anywhere); GKE Enterprise focuses on Kubernetes fleets; AWS Outposts brings AWS hardware on-premises.",
            "Hybrid DNS: Route 53 Resolver endpoints, Azure DNS Private Resolver, Cloud DNS forwarding zones.")),
        "architecture/pillars" to lc("waf-framework", diffs = listOf(
            "Azure's Well-Architected Framework has five pillars; AWS has six (adds sustainability); Google's Architecture Framework covers similar areas plus system design.",
            "All three provide free review tools or assessments.")),
        "m15/adrs-vendor" to lc("waf-framework", "iac-native", diffs = listOf(
            "Lock-in risk is highest with provider-specific data and AI services; lowest with containers, Terraform and open formats.",
            "Enterprise agreements, existing licences and team skills often decide vendor selection as much as features.")),
        "m16/capstone-guide" to lc("iac-native", "monitor", "guardrail", "costmgmt", diffs = listOf(
            "Pick one primary cloud for the build and document the equivalent design on the other two.",
            "Reviewers look for consistent principles – least privilege, automation, observability – not specific services.")),
    )

    fun forLesson(l: Lesson): LessonComparison? = byLesson[l.key]
    fun forModule(m: Course): List<Capability> = m.lessons.flatMap { forLesson(it)?.capabilityIds.orEmpty() }.distinct().map { get(it) }
}
