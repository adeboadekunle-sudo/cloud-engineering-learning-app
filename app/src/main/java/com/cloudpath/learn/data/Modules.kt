package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.Color

/** The 16-module multi-cloud curriculum (AWS · Azure · Google Cloud). */
object Modules {
    val all: List<Course> by lazy { listOf(
        course("m01", "Cloud foundations", "On-premises vs cloud, service models, regions and resilience.",
            Level.Beginner, Track.Foundations, Icons.Outlined.Cloud, Color(0xFF2F6FED),
            listOf("Cloud concepts", "Service models", "Regions & zones", "Shared responsibility")) {
            number(1)
            topics("On-premises versus cloud", "Service models (IaaS, PaaS, SaaS, serverless)", "Regions and availability zones", "Shared responsibility", "Resilience")
            include(lessonOnPrem)
            include(cloudFundamentals, "what-is-cloud", "service-models", "global-infra", "shared-responsibility")
            include(lessonResilience)
            quizFrom(cloudFundamentals, 0, 1, 2, 5)
            q("Which is typical of on-premises infrastructure?", "Pay only for what you use", "Up-front capital spend sized for peak", "Capacity in minutes", "Provider-managed facilities", answer = 1,
                why = "On-premises requires buying capacity in advance, usually sized for peak load.")
            q("What is Google Cloud's equivalent of an AWS Availability Zone?", "Region", "Zone", "Project", "Edge PoP", answer = 1,
                why = "Google Cloud regions contain zones – isolated locations within the region.")
            q("Which design choice most improves resilience?", "One large VM", "Stateless instances spread across zones", "Storing sessions on local disk", "Manual recovery runbooks only", answer = 1,
                why = "Stateless, multi-zone instances can be replaced automatically when one fails.")
        },
        course("m02", "Accounts and governance", "Accounts, subscriptions and projects; policies, tags and budgets.",
            Level.Beginner, Track.Foundations, Icons.Outlined.AccountTree, Color(0xFF0F766E),
            listOf("Resource hierarchy", "Guardrail policies", "Tagging", "Budgets")) {
            number(2)
            topics("AWS accounts, Azure subscriptions, Google Cloud projects", "Resource organisation", "Policies and guardrails", "Tagging and labels", "Budgets and spending alerts")
            include(lessonAccountStructures)
            include(cloudFundamentals, "aws-account")
            include(lessonPoliciesTags)
            quizFrom(cloudFundamentals, 3, 4)
            q("What is the correct Azure hierarchy from top to bottom?", "Subscription → management group → resource group", "Management group → subscription → resource group → resource", "Resource group → subscription → tenant", "Tenant → resource → subscription", answer = 1,
                why = "Management groups contain subscriptions, which contain resource groups, which contain resources.")
            q("In Google Cloud, which unit holds resources, IAM policies and billing linkage?", "Folder", "Project", "Label", "Zone", answer = 1,
                why = "Projects are the base container for resources and are linked to a billing account.")
            q("Which Azure service enforces rules such as 'only these regions are allowed'?", "Azure RBAC", "Azure Policy", "Azure Monitor", "Entra ID", answer = 1,
                why = "Azure Policy evaluates and can deny non-compliant resources; RBAC controls who can act.")
            q("What happens when a cloud budget threshold is reached by default?", "Resources are deleted", "An alert is sent; spending continues", "The account is suspended", "Prices are reduced", answer = 1,
                why = "Budgets notify; capping spend requires your own automation.")
            q("Google Cloud's name for key/value metadata on resources is…", "Tags only", "Labels", "Annotations", "Stickers", answer = 1,
                why = "Google Cloud uses labels for resource metadata; 'tags' there are a separate IAM/firewall feature.")
        },
        course("m03", "Identity and access", "Users, groups, roles, service identities, least privilege, federation and secrets.",
            Level.Intermediate, Track.Foundations, Icons.Outlined.Badge, Color(0xFFDD344C),
            listOf("IAM / Entra ID / Cloud IAM", "Least privilege", "Workload identities", "Federation")) {
            number(3)
            topics("Users and groups", "Roles and policies", "Service identities (roles, managed identities, service accounts)", "Least privilege", "Federation and single sign-on", "Secrets")
            include(securityCourse, "iam")
            include(lessonIdentityMulti)
            quizFrom(securityCourse, 0, 1)
            q("What gives an Azure VM an identity without storing secrets?", "Access keys", "A managed identity", "A storage SAS token", "A shared password", answer = 1,
                why = "Managed identities let Azure resources obtain Entra tokens automatically.")
            q("An Azure role assignment combines a principal, a role definition and…", "A region", "A scope", "A tag", "A VNet", answer = 1,
                why = "Scope (management group, subscription, resource group or resource) defines where the role applies.")
            q("In Google Cloud, what should a VM use to call other Google APIs?", "A downloaded user password", "An attached service account", "A basic Owner role for everyone", "An API key in metadata", answer = 1,
                why = "Attach a service account with least-privilege roles; avoid long-lived keys.")
            q("What lets GitHub Actions deploy to a cloud without stored keys?", "OIDC workload identity federation", "Root credentials", "Hard-coded tokens", "Public buckets", answer = 0,
                why = "All three clouds can trust an external OIDC issuer and issue short-lived credentials.")
            q("A request is denied on AWS. Where do you first look for details?", "The CloudTrail AccessDenied event", "The billing console", "Route 53", "The AMI catalogue", answer = 0,
                why = "CloudTrail records the principal, action and resource that were denied.")
        },
        course("m04", "Networking", "IP addressing, virtual networks, routing, firewalls, DNS, load balancing and private connectivity.",
            Level.Intermediate, Track.Foundations, Icons.Outlined.Hub, Color(0xFF8C4FFF),
            listOf("CIDR & subnets", "VPC / VNet / VPC", "Firewalls", "Load balancing & DNS", "Private connectivity")) {
            number(4)
            topics("IP addressing and CIDR", "Virtual networks and subnets", "Routing and gateways", "Firewalls", "DNS", "Load balancing", "Private connectivity and hybrid links")
            include(networkingCourse, "cidr", "vpc", "lb-dns")
            include(lessonPrivateConnectivity)
            quizFrom(networkingCourse, 0, 1, 2, 3, 4, 5)
            q("Which cloud's VPC networks are global, with regional subnets?", "AWS", "Azure", "Google Cloud", "None", answer = 2,
                why = "A Google Cloud VPC spans regions; AWS VPCs and Azure VNets are regional.")
            q("Azure Network Security Groups support…", "Allow rules only", "Allow and deny rules evaluated by priority", "Only layer-7 rules", "Only IPv6", answer = 1,
                why = "NSG rules have priorities and can allow or deny; they are stateful.")
            q("Which service is Azure's closest equivalent to AWS Transit Gateway?", "Azure Virtual WAN", "Azure Front Door", "Azure Bastion", "Azure DNS", answer = 0,
                why = "Virtual WAN provides a managed hub for connecting many VNets and branches.")
        },
        course("m05", "Compute", "Virtual machines, images, scaling, containers and serverless computing.",
            Level.Beginner, Track.Infrastructure, Icons.Outlined.Memory, Color(0xFFED7100),
            listOf("VMs & images", "Autoscaling", "Containers", "Kubernetes", "Serverless functions")) {
            number(5)
            topics("Virtual machines and instance types", "Images and bootstrapping", "Scaling", "Containers", "Managed Kubernetes", "Serverless computing")
            include(computeStorageCourse, "vms")
            include(linuxCourse, "fs-perms", "processes")
            include(containersCourse, "why-containers", "ecs-fargate")
            include(kubernetesCourse, "architecture")
            include(serverlessCourse, "functions")
            include(lessonHostingCompared)
            quizFrom(computeStorageCourse, 0)
            quizFrom(linuxCourse, 1, 2)
            quizFrom(containersCourse, 1)
            quizFrom(serverlessCourse, 0)
            q("Which is Google Cloud's equivalent of an AWS Auto Scaling group?", "Instance template only", "Managed instance group", "Cloud Run job", "Sole-tenant node", answer = 1,
                why = "Managed instance groups create identical VMs from a template and autoscale them.")
            q("Which services run HTTP containers that can scale to zero?", "EC2 and Azure VMs", "Cloud Run and Azure Container Apps", "Dedicated Hosts", "Bare-metal servers", answer = 1,
                why = "Both are serverless container platforms with scale-to-zero.")
            q("Azure's equivalent of AWS Lambda is…", "Azure Batch", "Azure Functions", "Logic Apps only", "Azure Arc", answer = 1,
                why = "Azure Functions is Azure's event-driven serverless compute.")
        },
        course("m06", "Storage and databases", "Object, block and file storage; relational and NoSQL databases; backup and retention.",
            Level.Beginner, Track.Infrastructure, Icons.Outlined.Storage, Color(0xFF7AA116),
            listOf("Object/block/file", "Relational & NoSQL", "Backup & retention")) {
            number(6)
            topics("Object storage", "Block storage", "File storage", "Relational databases", "NoSQL databases", "Backup and retention")
            include(computeStorageCourse, "storage", "databases")
            include(lessonBackupRetention)
            quizFrom(computeStorageCourse, 1, 2, 3, 4)
            q("Which Azure Blob access tier is cheapest to store but slowest to retrieve?", "Hot", "Cool", "Cold", "Archive", answer = 3,
                why = "Archive is offline storage requiring rehydration before reading.")
            q("Which Google Cloud database is globally distributed and strongly consistent relational?", "Firestore", "Bigtable", "Spanner", "Memorystore", answer = 2,
                why = "Spanner offers horizontally scalable, strongly consistent relational storage.")
            q("What does the 3-2-1 backup rule require?", "3 backups a day", "3 copies, 2 media, 1 off-site", "3 regions, 2 zones, 1 account", "3 admins approve", answer = 1,
                why = "Three copies on two different media with one off-site copy.")
            q("Azure storage redundancy that replicates across zones in one region is…", "LRS", "ZRS", "GRS", "RA-GRS", answer = 1,
                why = "Zone-redundant storage keeps copies across availability zones in the region.")
        },
        course("m07", "Application architecture", "APIs, messaging, events, caching and integration patterns.",
            Level.Intermediate, Track.Infrastructure, Icons.Outlined.Api, Color(0xFFCA8A04),
            listOf("API gateways", "Messaging & events", "Caching", "Integration patterns")) {
            number(7)
            topics("APIs and API gateways", "Messaging and queues", "Events and pub/sub", "Caching", "Integration patterns")
            include(lessonApisCaching)
            include(serverlessCourse, "events", "api-dynamo")
            quizFrom(serverlessCourse, 1, 2, 3, 4)
            q("In the cache-aside pattern, what happens on a cache miss?", "Return an error", "Read the database, then populate the cache", "Write to the cache only", "Flush all keys", answer = 1,
                why = "The application loads from the source of truth and stores the result with a TTL.")
            q("Google Cloud's managed publish/subscribe messaging service is…", "Eventarc only", "Pub/Sub", "Cloud Tasks", "Dataflow", answer = 1,
                why = "Pub/Sub provides asynchronous messaging between publishers and subscribers.")
            q("Which Azure service offers queues and topics with sessions and dead-lettering?", "Event Grid", "Service Bus", "Front Door", "Azure Files", answer = 1,
                why = "Service Bus is Azure's enterprise message broker.")
        },
        course("m08", "Security", "Encryption, key management, logging, threat detection, vulnerability management and incident response.",
            Level.Intermediate, Track.Infrastructure, Icons.Outlined.Shield, Color(0xFFDC2626),
            listOf("Encryption & keys", "Network security", "Threat detection", "Incident response")) {
            number(8)
            topics("Encryption at rest and in transit", "Key management", "Security logging", "Threat detection", "Vulnerability management", "Incident response")
            include(securityCourse, "encryption", "netsec")
            include(lessonVulnIncident)
            quizFrom(securityCourse, 2, 3, 4, 5)
            q("Azure's equivalent of Amazon GuardDuty is…", "Azure Advisor", "Microsoft Defender for Cloud", "Azure Arc", "Azure Policy", answer = 1,
                why = "Defender for Cloud provides threat protection and posture management.")
            q("Credentials have leaked. What is the first action?", "Write a post-mortem", "Revoke/rotate the credentials", "Email all users", "Delete all logs", answer = 1,
                why = "Contain first: disable the credential so it can't be used further.")
            q("Which service is Google Cloud's central security and risk dashboard?", "Cloud Armor", "Security Command Center", "Cloud KMS", "Cloud Build", answer = 1,
                why = "Security Command Center aggregates findings, vulnerabilities and threats.")
            q("Microsoft's cloud-native SIEM is…", "Sentinel", "Purview", "Intune", "Defender for Endpoint", answer = 0,
                why = "Microsoft Sentinel is a SIEM/SOAR built on Log Analytics.")
        },
        course("m09", "Infrastructure as code", "Declarative deployment, modules, configuration, version control and environment promotion.",
            Level.Intermediate, Track.Automation, Icons.Outlined.DataObject, Color(0xFFE7157B),
            listOf("CLI scripting", "CloudFormation/CDK", "Bicep", "Terraform", "Environment promotion")) {
            number(9)
            topics("Scripting with cloud CLIs", "Declarative deployment", "Reusable modules", "Configuration and parameters", "Version control", "Environment promotion")
            include(linuxCourse, "bash")
            include(iacCourse, "concepts", "cloudformation", "workflow", "state")
            include(lessonIacMulti)
            quizFrom(iacCourse, 0, 1, 2, 3, 4)
            q("Bicep files are compiled into…", "Terraform HCL", "ARM templates (JSON)", "YAML pipelines", "PowerShell", answer = 1,
                why = "Bicep is a friendlier language that transpiles to ARM JSON.")
            q("What is the safest way to promote infrastructure to production?", "Edit prod by hand", "Rebuild everything for prod from a different branch", "Apply the same versioned code with prod variables after review", "Copy the dev state file", answer = 2,
                why = "Same code and artifacts, environment-specific parameters, separate state, approval gate.")
            q("Which command previews Azure deployment changes?", "az deployment group what-if", "az vm list", "az login", "az group delete", answer = 0,
                why = "what-if shows the changes a template would make.")
        },
        course("m10", "DevOps and operations", "CI/CD, monitoring, alerts, logs, tracing, change control and rollback.",
            Level.Intermediate, Track.Automation, Icons.Outlined.AllInclusive, Color(0xFF16A34A),
            listOf("Containers & registries", "CI/CD pipelines", "Deployment strategies", "Kubernetes ops", "Observability")) {
            number(10)
            topics("Build artifacts and registries", "CI/CD pipelines", "Change control and approvals", "Deployment strategies and rollback", "Kubernetes deployments", "Monitoring, logs, alerts and tracing")
            include(containersCourse, "dockerfile", "registries")
            include(cicdCourse, "pipelines", "strategies", "gitops")
            include(kubernetesCourse, "workloads", "config-scale")
            include(observabilityCourse, "pillars")
            quizFrom(cicdCourse, 0, 1, 2, 3, 4)
            quizFrom(observabilityCourse, 0, 1, 4)
            q("Azure's equivalent of Amazon CloudWatch is…", "Azure Monitor", "Azure Advisor", "Azure Arc", "Azure Policy", answer = 0,
                why = "Azure Monitor (with Log Analytics and Application Insights) covers metrics, logs and alerts.")
            q("Google Cloud's managed continuous delivery service is…", "Cloud Build only", "Cloud Deploy", "Cloud Scheduler", "Cloud Shell", answer = 1,
                why = "Cloud Deploy manages promotion through delivery pipelines; Cloud Build runs builds.")
        },
        course("m11", "Reliability and recovery", "Availability targets, scaling, backups, recovery objectives and disaster recovery.",
            Level.Advanced, Track.Automation, Icons.Outlined.HealthAndSafety, Color(0xFF0EA5E9),
            listOf("SLOs", "Composite availability", "Scaling", "RTO/RPO & DR")) {
            number(11)
            topics("Availability targets and SLOs", "Composite availability", "Scaling", "Backups", "Recovery objectives (RTO/RPO)", "Disaster recovery strategies")
            include(observabilityCourse, "slos")
            include(lessonScalingAvailability)
            include(architectureCourse, "ha-dr")
            quizFrom(observabilityCourse, 3)
            quizFrom(architectureCourse, 0, 1, 3)
            q("Two components at 99.9% each are called in series. Overall availability is about…", "99.99%", "99.9%", "99.8%", "98%", answer = 2,
                why = "0.999 × 0.999 ≈ 0.998, i.e. 99.8%.")
            q("Azure's service for replicating VMs to another region for DR is…", "Azure Site Recovery", "Azure Migrate only", "Azure Backup only", "Front Door", answer = 0,
                why = "Azure Site Recovery orchestrates replication and failover.")
        },
        course("m12", "Cost and performance", "Pricing models, estimates, rightsizing, usage monitoring and trade-offs.",
            Level.Intermediate, Track.Automation, Icons.Outlined.Savings, Color(0xFF65A30D),
            listOf("Pricing models", "Estimates", "Rightsizing", "Trade-offs")) {
            number(12)
            topics("Pricing models", "Cost estimates and calculators", "Rightsizing", "Usage monitoring", "Cost/performance trade-offs")
            include(architectureCourse, "finops")
            include(lessonPricingCompared)
            quizFrom(computeStorageCourse, 0)
            quizFrom(architectureCourse, 2)
            q("Which discount does Google Cloud apply automatically to eligible VMs that run much of the month?", "Committed use discount", "Sustained use discount", "Spot discount", "Hybrid Benefit", answer = 1,
                why = "Sustained use discounts apply automatically to eligible machine types.")
            q("Azure Hybrid Benefit lets you…", "Use existing Windows Server/SQL Server licences in Azure", "Get free bandwidth", "Run VMs on-premises", "Skip backups", answer = 0,
                why = "It reduces costs by applying eligible on-prem licences with Software Assurance.")
            q("Which cost is most often forgotten in estimates?", "Compute", "Data transfer / egress and NAT processing", "Storage", "Support for IAM", answer = 1,
                why = "Egress, NAT and cross-zone traffic are common surprises.")
        },
        course("m13", "Data and AI services", "Data ingestion, analytics, managed AI services, responsible use and data governance.",
            Level.Intermediate, Track.Architecture, Icons.Outlined.Insights, Color(0xFF9333EA),
            listOf("Ingestion & analytics", "Warehouses", "Managed AI", "Responsible AI", "Data governance")) {
            number(13)
            topics("Data ingestion (batch and streaming)", "Analytics and warehouses", "Managed AI services", "Responsible use of AI", "Data governance")
            include(lessonDataAnalytics)
            include(lessonAiServices)
            q("Which is Google Cloud's serverless data warehouse?", "Bigtable", "BigQuery", "Dataproc", "Spanner", answer = 1,
                why = "BigQuery is a fully managed, serverless warehouse billed on storage and compute/scanned data.")
            q("Azure's streaming ingestion service comparable to Kinesis Data Streams is…", "Event Hubs", "Service Bus", "Logic Apps", "Blob Storage", answer = 0,
                why = "Event Hubs ingests high-volume event streams.")
            q("Which AWS service gives managed access to foundation models?", "Amazon Bedrock", "AWS Glue", "Amazon Athena", "AWS Batch", answer = 0,
                why = "Bedrock provides foundation models through one API.")
            q("Which practice best reduces AI 'hallucinations' in a business app?", "Longer prompts only", "Grounding answers in your own data (RAG) with human review", "Higher temperature", "Removing logging", answer = 1,
                why = "Retrieval grounding plus human oversight improves accuracy for important decisions.")
            q("Partitioning a warehouse table mainly helps by…", "Encrypting data", "Reducing data scanned, so queries are cheaper and faster", "Adding more users", "Making data public", answer = 1,
                why = "Queries prune partitions and scan less.")
        },
        course("m14", "Migration and hybrid cloud", "Discovery, dependencies, migration strategies, connectivity and cutover.",
            Level.Advanced, Track.Architecture, Icons.Outlined.MoveUp, Color(0xFF475569),
            listOf("Discovery", "7 Rs", "Hybrid connectivity", "Cutover planning")) {
            number(14)
            topics("Discovery and inventory", "Dependency mapping", "Migration strategies (the 7 Rs)", "Hybrid connectivity", "Cutover and rollback")
            include(lessonMigration)
            include(lessonHybrid)
            q("Moving a VM to the cloud unchanged is called…", "Refactor", "Rehost", "Repurchase", "Retire", answer = 1,
                why = "Rehost is 'lift and shift'.")
            q("Moving from self-managed MySQL on a VM to a managed database is…", "Replatform", "Retain", "Relocate", "Retire", answer = 0,
                why = "Replatforming makes targeted optimisations without re-architecting.")
            q("Azure's discovery and assessment hub for migrations is…", "Azure Migrate", "Azure Arc", "Azure Advisor", "Azure Monitor", answer = 0,
                why = "Azure Migrate discovers, assesses and migrates servers, databases and apps.")
            q("Google Cloud's dedicated private connection to on-premises is…", "Cloud VPN", "Cloud Interconnect", "Cloud CDN", "Private Google Access", answer = 1,
                why = "Cloud Interconnect provides dedicated or partner links.")
            q("Which is essential before a production cutover?", "Deleting the old system first", "A rehearsed rollback plan and go/no-go criteria", "Raising DNS TTLs", "Skipping tests", answer = 1,
                why = "Rehearsed rollback and clear criteria make cutovers safe.")
        },
        course("m15", "Architecture decisions", "Requirements, constraints, security, cost, resilience and vendor selection.",
            Level.Advanced, Track.Architecture, Icons.Outlined.Architecture, Color(0xFF232F3E),
            listOf("Requirements & constraints", "Well-Architected", "ADRs", "Vendor selection")) {
            number(15)
            topics("Requirements and constraints", "Security, cost and resilience trade-offs", "Well-Architected frameworks", "Architecture decision records", "Vendor and service selection")
            include(architectureCourse, "pillars")
            include(lessonAdrs)
            quizFrom(architectureCourse, 4)
            q("What does an ADR primarily record?", "Server passwords", "One decision with its context, options and consequences", "Meeting minutes", "Sprint velocity", answer = 1,
                why = "ADRs capture why a significant decision was made.")
            q("'We must use the existing Azure enterprise agreement' is a…", "Functional requirement", "Constraint", "Assumption", "Risk", answer = 1,
                why = "It's a fixed limit on the solution space.")
            q("Which does Google publish to guide well-architected designs?", "Google Cloud Architecture Framework", "Google SRE Bible only", "Chrome guidelines", "Material Design", answer = 0,
                why = "Google's Architecture Framework covers the same areas as AWS and Azure Well-Architected.")
        },
        course("m16", "Capstone", "End-to-end design, deployment, demonstration and review.",
            Level.Advanced, Track.Architecture, Icons.Outlined.WorkspacePremium, Color(0xFFB45309),
            listOf("End-to-end design", "Deployment", "Presentation", "Review")) {
            number(16)
            topics("End-to-end design", "Deployment from code", "Demonstration", "Technical presentation", "Review and retrospective")
            include(lessonCapstoneGuide)
            q("Which belongs in a strong capstone presentation?", "Only the final screenshot", "Architecture, key decisions, a live demo and results", "Source code read line by line", "Your exam scores", answer = 1,
                why = "Show reasoning, working software and outcomes.")
            q("Why show a failure and recovery in the demo?", "To waste time", "To prove resilience and operational readiness", "It's required by AWS", "To test the projector", answer = 1,
                why = "Demonstrating recovery shows the system is production-minded.")
            q("What should you do with lab resources after recording your demo?", "Leave them running", "Tear them down to avoid charges", "Make them public", "Delete the code", answer = 1,
                why = "Keep the code and video; delete running resources.")
        },
    ) }

    /** Old course ids → the module that now contains most of their content. */
    val legacy = mapOf(
        "fundamentals" to "m01", "linux" to "m05", "networking" to "m04", "security" to "m08",
        "compute-storage" to "m06", "containers" to "m05", "kubernetes" to "m10", "iac" to "m09",
        "cicd" to "m10", "observability" to "m10", "serverless" to "m07", "architecture" to "m15",
    )
}
