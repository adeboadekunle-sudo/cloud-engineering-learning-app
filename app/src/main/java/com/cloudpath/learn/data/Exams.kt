package com.cloudpath.learn.data

private fun eq(domain: Int, prompt: String, vararg options: String, answer: Int, why: String) =
    ExamQuestion(domain, Question(prompt, options.toList(), answer, why))

object Exams {
    val all: List<Exam> = listOf(
        Exam("aws-clf", Platform.AWS, "CLF-C02", "AWS Certified Cloud Practitioner", Level.Beginner,
            "Foundational understanding of AWS cloud concepts, core services, security, and billing.",
            "Anyone new to AWS – technical or non-technical. A great first certification.",
            listOf(ExamDomain("Cloud Concepts", "24%"), ExamDomain("Security and Compliance", "30%"),
                ExamDomain("Cloud Technology and Services", "34%"), ExamDomain("Billing, Pricing, and Support", "12%")),
            listOf("m01", "m02", "m03", "m05", "m06", "m08", "m12"),
            listOf(
                "Week 1 – Modules 1–2: cloud concepts, global infrastructure, accounts and billing.",
                "Week 2 – Modules 3, 5, 6: IAM, compute, storage and databases.",
                "Week 3 – Modules 8 and 12: security services, pricing models and cost tools.",
                "Week 4 – Practice exams here until you score 80%+, review every explanation, then book.",
            ),
            listOf(
                "Six advantages of cloud: variable expense, economies of scale, stop guessing capacity, speed and agility, no data-centre spend, go global in minutes.",
                "Shared responsibility: AWS secures OF the cloud, you secure IN the cloud.",
                "IAM best practices: MFA on root, least privilege, roles for workloads, no root access keys.",
                "AWS Artifact gives on-demand access to compliance reports.",
                "Pricing: On-Demand, Savings Plans/Reserved Instances, Spot (up to ~90% off), Dedicated Hosts.",
                "Billing tools: Pricing Calculator (estimate), Cost Explorer (analyse), Budgets (alert), Organizations (consolidated billing).",
                "Well-Architected has six pillars including sustainability.",
            ),
            listOf(
                eq(0, "Which is an advantage of cloud computing described by AWS?", "Trade variable expense for capital expense", "Stop guessing capacity", "Increase data-centre spend", "Lock in fixed capacity", answer = 1, why = "Elastic capacity means you no longer forecast and over-provision."),
                eq(0, "Which Well-Architected pillar focuses on recovering from failures and meeting demand?", "Security", "Reliability", "Cost Optimization", "Sustainability", answer = 1, why = "Reliability covers recovery, scaling and change management."),
                eq(0, "A company keeps some workloads on-premises and connects them to AWS. Which deployment model is this?", "Public", "Hybrid", "Private", "Multi-tenant", answer = 1, why = "Hybrid combines on-premises and cloud resources."),
                eq(0, "Which AWS concept consists of multiple isolated Availability Zones?", "Edge location", "Region", "Local Zone", "VPC", answer = 1, why = "A Region contains multiple AZs."),
                eq(1, "Which is the customer's responsibility under the shared responsibility model?", "Physical security of data centres", "Configuring security groups", "Hypervisor patching", "Hardware replacement", answer = 1, why = "Customers configure their own network and access controls."),
                eq(1, "Where can you download AWS compliance reports such as SOC reports?", "AWS Artifact", "AWS Config", "Amazon Inspector", "AWS Trusted Advisor", answer = 0, why = "AWS Artifact provides on-demand compliance documentation."),
                eq(1, "Which service uses machine learning to detect threats from CloudTrail, VPC Flow Logs and DNS logs?", "Amazon Macie", "Amazon GuardDuty", "AWS Shield", "AWS WAF", answer = 1, why = "GuardDuty is AWS's threat detection service."),
                eq(1, "What should you do with the root user?", "Use it for daily tasks", "Enable MFA and avoid using it", "Share it with administrators", "Create access keys for it", answer = 1, why = "Protect root with MFA; use it only for the few tasks that need it."),
                eq(1, "Which service provides DDoS protection at no additional cost?", "AWS Shield Standard", "AWS Shield Advanced", "Amazon Inspector", "AWS Firewall Manager", answer = 0, why = "Shield Standard is automatically included."),
                eq(2, "Which service stores objects with 11 nines of durability?", "Amazon EBS", "Amazon S3", "Amazon EFS", "Instance store", answer = 1, why = "S3 is designed for 99.999999999% durability."),
                eq(2, "Which service runs code without provisioning servers?", "Amazon EC2", "AWS Lambda", "Amazon Lightsail", "AWS Outposts", answer = 1, why = "Lambda is serverless compute billed per request and duration."),
                eq(2, "Which service is a fully managed NoSQL key-value database?", "Amazon RDS", "Amazon Redshift", "Amazon DynamoDB", "Amazon Aurora", answer = 2, why = "DynamoDB is serverless NoSQL."),
                eq(2, "Which service caches content at edge locations to reduce latency for global users?", "Amazon CloudFront", "AWS Direct Connect", "Amazon Route 53", "Elastic Load Balancing", answer = 0, why = "CloudFront is AWS's CDN."),
                eq(2, "Which provides a dedicated private network connection from on-premises to AWS?", "Site-to-Site VPN", "AWS Direct Connect", "Internet Gateway", "VPC peering", answer = 1, why = "Direct Connect is a dedicated link that doesn't traverse the internet."),
                eq(3, "Which tool estimates the cost of an architecture before you build it?", "Cost Explorer", "AWS Pricing Calculator", "AWS Budgets", "Cost and Usage Report", answer = 1, why = "The Pricing Calculator models costs in advance."),
                eq(3, "Which service enables consolidated billing across multiple accounts?", "AWS Organizations", "AWS IAM", "AWS Control Tower only", "Amazon Connect", answer = 0, why = "Organizations consolidates billing and can share volume discounts."),
                eq(3, "A steady workload will run 24/7 for three years. What is most cost-effective?", "On-Demand", "Spot Instances", "Savings Plans or Reserved Instances", "Dedicated Hosts", answer = 2, why = "Commitments give large discounts for predictable usage."),
            ), "roi905rA8Zw"),

        Exam("aws-saa", Platform.AWS, "SAA-C03", "AWS Certified Solutions Architect – Associate", Level.Intermediate,
            "Design secure, resilient, high-performing and cost-optimised architectures on AWS.",
            "Engineers with hands-on AWS experience who design and build solutions. The most popular AWS certification.",
            listOf(ExamDomain("Design Secure Architectures", "30%"), ExamDomain("Design Resilient Architectures", "26%"),
                ExamDomain("Design High-Performing Architectures", "24%"), ExamDomain("Design Cost-Optimized Architectures", "20%")),
            listOf("m03", "m04", "m05", "m06", "m07", "m08", "m11", "m12", "m15"),
            listOf(
                "Weeks 1–2 – Modules 3, 4, 8: IAM, VPC design, encryption and security services.",
                "Weeks 3–4 – Modules 5, 6, 7: compute, storage, databases, decoupling with SQS/SNS/EventBridge.",
                "Week 5 – Modules 11, 12, 15: HA/DR, cost optimisation, Well-Architected.",
                "Week 6 – Build Projects 6, 7 and 10; take practice exams until consistently 80%+.",
            ),
            listOf(
                "Questions are scenario-based – look for keywords: 'most cost-effective', 'least operational overhead', 'highly available'.",
                "Prefer managed and serverless services when the question asks for least operational overhead.",
                "Multi-AZ = high availability; read replicas = read scaling; cross-Region = disaster recovery.",
                "Decouple with SQS; fan out with SNS; route events with EventBridge.",
                "S3 classes: Standard, Intelligent-Tiering, Standard-IA, One Zone-IA, Glacier Instant/Flexible/Deep Archive.",
                "Private access to S3/DynamoDB: gateway endpoints (free).",
                "Encryption with audit and key control: SSE-KMS with customer managed keys.",
            ),
            listOf(
                eq(0, "An application on EC2 must read from S3. What is the most secure approach?", "Store access keys on the instance", "Attach an IAM role via an instance profile", "Make the bucket public", "Use root credentials", answer = 1, why = "Roles provide temporary, automatically rotated credentials."),
                eq(0, "Data in S3 must be encrypted and every key use audited. Which option?", "SSE-S3", "SSE-KMS with a customer managed key", "Client-side encryption with no logging", "No encryption", answer = 1, why = "KMS logs key use in CloudTrail and gives control over the key policy."),
                eq(0, "Instances in private subnets must reach S3 without internet access. Which solution?", "NAT gateway", "S3 gateway VPC endpoint", "Internet gateway", "Elastic IP", answer = 1, why = "Gateway endpoints route privately and have no hourly charge."),
                eq(0, "No account in the organization may use regions outside the EU. What enforces this?", "IAM user policies in each account", "Service Control Policy", "Security group rules", "AWS Shield", answer = 1, why = "SCPs set maximum permissions across accounts."),
                eq(1, "A production MySQL database needs automatic failover with minimal data loss. Which option?", "Read replica in the same AZ", "RDS Multi-AZ deployment", "Daily snapshots", "Larger instance", answer = 1, why = "Multi-AZ maintains a synchronous standby with automatic failover."),
                eq(1, "Order intake must keep working when the processing service is slow or down. What do you add?", "A bigger instance", "An SQS queue between them", "A second NAT gateway", "CloudFront", answer = 1, why = "SQS buffers requests and decouples the components."),
                eq(1, "Traffic must move to a standby Region when the primary is unhealthy. Which option?", "Route 53 failover routing with health checks", "Route 53 simple routing", "An ALB in one Region", "VPC peering", answer = 0, why = "Failover records use health checks to switch to the secondary."),
                eq(1, "How do you make a stateless web tier highly available?", "Single large instance", "Auto Scaling group across multiple AZs behind an ALB", "Instances in one AZ with EBS snapshots", "Elastic IP on one instance", answer = 1, why = "Spreading across AZs with health-checked load balancing survives AZ failure."),
                eq(2, "A read-heavy relational workload is overloading the primary database. What helps most with least change?", "Add read replicas or a cache", "Move to Glacier", "Increase EBS size", "Use Spot", answer = 0, why = "Offload reads to replicas or ElastiCache."),
                eq(2, "Many Linux EC2 instances across AZs need a shared file system. Which service?", "Amazon EBS", "Amazon EFS", "S3 Glacier", "Instance store", answer = 1, why = "EFS is a managed NFS file system accessible across AZs."),
                eq(2, "Global users experience slow downloads of static assets from S3. Best fix?", "Move the bucket", "Serve through CloudFront", "Use larger EC2", "Enable versioning", answer = 1, why = "CloudFront caches content at edge locations."),
                eq(2, "Which database offers single-digit millisecond key-value access at any scale?", "Amazon RDS", "Amazon DynamoDB", "Amazon Redshift", "Amazon Neptune", answer = 1, why = "DynamoDB delivers consistent low latency at scale (with DAX for microseconds)."),
                eq(3, "Data is accessed rarely but must be available in milliseconds when needed. Cheapest suitable class?", "S3 Standard", "S3 Standard-IA", "S3 Glacier Deep Archive", "EBS gp3", answer = 1, why = "Standard-IA costs less to store with millisecond retrieval."),
                eq(3, "Batch jobs can be interrupted and restarted. Cheapest compute?", "On-Demand", "Spot Instances", "Dedicated Hosts", "Reserved Instances", answer = 1, why = "Spot offers deep discounts for interruptible work."),
                eq(3, "Object access patterns are unknown and change over time. Which class minimises cost automatically?", "S3 Intelligent-Tiering", "S3 One Zone-IA", "S3 Standard", "Glacier Flexible Retrieval", answer = 0, why = "Intelligent-Tiering moves objects between tiers based on access."),
                eq(3, "Private instances download large amounts from S3 through a NAT gateway and costs are high. Fix?", "Add a second NAT gateway", "Add an S3 gateway endpoint", "Use a bigger instance", "Enable S3 versioning", answer = 1, why = "Gateway endpoints remove NAT data processing charges for S3."),
            ), "c3Cn4xYfxJY"),

        Exam("az-900", Platform.Azure, "AZ-900", "Microsoft Certified: Azure Fundamentals", Level.Beginner,
            "Foundational knowledge of cloud concepts, core Azure services, and Azure management and governance.",
            "Anyone starting with Azure, including non-technical roles.",
            listOf(ExamDomain("Describe cloud concepts", "25–30%"), ExamDomain("Describe Azure architecture and services", "35–40%"),
                ExamDomain("Describe Azure management and governance", "30–35%")),
            listOf("m01", "m02", "m03", "m04", "m05", "m06", "m12"),
            listOf(
                "Week 1 – Module 1 and the Azure parts of Module 2: cloud concepts, subscriptions, resource groups, management groups.",
                "Week 2 – Modules 3–6 focusing on Azure services: Entra ID, VNets, VMs, App Service, Functions, Blob Storage.",
                "Week 3 – Governance and cost: Azure Policy, locks, tags, Cost Management, Advisor, pricing and TCO calculators.",
                "Week 4 – Practice here, then review Microsoft Learn's free AZ-900 path and practice assessment.",
            ),
            listOf(
                "Hierarchy: management groups → subscriptions → resource groups → resources.",
                "Every resource belongs to exactly one resource group.",
                "Availability zones = separate data centres in a region; region pairs support DR.",
                "Microsoft Entra ID handles identity; Azure RBAC authorises actions at a scope.",
                "Azure Policy enforces rules; resource locks (CanNotDelete/ReadOnly) prevent accidental changes.",
                "Pricing calculator estimates Azure costs; the TCO calculator compares on-prem vs Azure.",
                "Azure Advisor gives free recommendations for cost, security, reliability, performance and operational excellence.",
            ),
            listOf(
                eq(0, "Which is a benefit of the consumption-based model?", "Pay for what you use", "Fixed monthly hardware cost", "Must buy capacity up front", "No scaling", answer = 0, why = "You pay only for resources you consume."),
                eq(0, "Microsoft 365 is an example of…", "IaaS", "PaaS", "SaaS", "On-premises", answer = 2, why = "Complete software delivered as a service."),
                eq(0, "Under shared responsibility, what is always the customer's responsibility?", "Physical hosts", "Information and data", "Physical network", "Data-centre power", answer = 1, why = "Customers always own their data, devices, accounts and identities."),
                eq(0, "The ability to add resources to meet increased demand is called…", "Reliability", "Scalability", "Governance", "Manageability", answer = 1, why = "Scalability adjusts resources to demand."),
                eq(0, "Which model combines on-premises and public cloud?", "Private cloud", "Hybrid cloud", "Public cloud only", "Community cloud", answer = 1, why = "Hybrid cloud spans both environments."),
                eq(1, "Every Azure resource must belong to a…", "Management group", "Resource group", "Availability set", "Region pair", answer = 1, why = "Resources always live in exactly one resource group."),
                eq(1, "Physically separate locations within one Azure region are…", "Region pairs", "Availability zones", "Geographies", "Edge zones", answer = 1, why = "Availability zones have independent power, cooling and networking."),
                eq(1, "Which service runs code in response to events without managing servers?", "Azure Virtual Machines", "Azure Functions", "Azure Virtual Desktop", "Azure Arc", answer = 1, why = "Functions is Azure's serverless compute."),
                eq(1, "Which service stores large amounts of unstructured data such as images and video?", "Azure Files", "Azure Blob Storage", "Azure SQL Database", "Azure Queue Storage", answer = 1, why = "Blob Storage is object storage."),
                eq(1, "Which provides a private connection from on-premises to Azure that doesn't use the public internet?", "VPN Gateway", "ExpressRoute", "Azure DNS", "Azure Bastion", answer = 1, why = "ExpressRoute uses a private connection via a connectivity provider."),
                eq(1, "Which service provides identity, MFA and single sign-on?", "Microsoft Entra ID", "Azure Policy", "Azure Monitor", "Azure Key Vault", answer = 0, why = "Entra ID is Microsoft's cloud identity service."),
                eq(2, "You must restrict which VM sizes can be deployed. Use…", "Azure RBAC", "Azure Policy", "Resource locks", "Tags", answer = 1, why = "Policy enforces rules on resource properties."),
                eq(2, "You must prevent a production resource group from being deleted accidentally. Use…", "A CanNotDelete resource lock", "A tag", "Azure Advisor", "A budget", answer = 0, why = "Locks block deletion even by users with permissions."),
                eq(2, "Which tool estimates the monthly cost of Azure services you plan to use?", "TCO calculator", "Pricing calculator", "Azure Monitor", "Service Health", answer = 1, why = "The pricing calculator estimates Azure costs; TCO compares with on-prem."),
                eq(2, "Which service provides personalised best-practice recommendations including cost savings?", "Azure Advisor", "Azure Arc", "Microsoft Purview", "Azure Blueprints", answer = 0, why = "Advisor analyses usage and configuration."),
                eq(2, "Which service shows Azure outages and planned maintenance affecting your resources?", "Azure Service Health", "Azure Policy", "Cost Management", "Azure DNS", answer = 0, why = "Service Health provides personalised service issue alerts."),
            ), "NKEFWyqJ5XA"),

        Exam("az-104", Platform.Azure, "AZ-104", "Microsoft Certified: Azure Administrator Associate", Level.Intermediate,
            "Implement, manage and monitor identity, governance, storage, compute and virtual networks in Azure.",
            "Administrators and cloud engineers who run Azure environments day to day.",
            listOf(ExamDomain("Manage Azure identities and governance", "20–25%"), ExamDomain("Implement and manage storage", "15–20%"),
                ExamDomain("Deploy and manage Azure compute resources", "20–25%"), ExamDomain("Implement and manage virtual networking", "15–20%"),
                ExamDomain("Monitor and maintain Azure resources", "10–15%")),
            listOf("m02", "m03", "m04", "m05", "m06", "m09", "m10", "m11"),
            listOf(
                "Weeks 1–2 – Modules 2–3: Entra ID users/groups, RBAC, Azure Policy, locks, tags, management groups.",
                "Weeks 3–4 – Modules 4 and 6: VNets, NSGs, peering, DNS, load balancers; storage accounts, redundancy, SAS, AzCopy.",
                "Week 5 – Modules 5 and 9: VMs, scale sets, App Service, containers, Bicep/ARM deployments.",
                "Week 6 – Modules 10–11: Azure Monitor, Log Analytics, alerts, Backup and Site Recovery. Do every lab on Azure.",
            ),
            listOf(
                "RBAC: Owner, Contributor, Reader and service-specific roles; assignments inherit down from the scope.",
                "Resource groups don't pass their tags to resources by default – use Azure Policy to inherit tags.",
                "Storage redundancy: LRS (one data centre), ZRS (zones), GRS/RA-GRS (second region), GZRS/RA-GZRS.",
                "SAS tokens grant time-limited, scoped storage access; prefer user-delegation SAS.",
                "Availability sets protect against rack/maintenance failures within a data centre; zones protect against data-centre failure.",
                "NSG rules: priority 100–4096, lower number wins; default rules allow VNet and load-balancer traffic.",
                "Azure Bastion gives RDP/SSH over TLS without public IPs on VMs.",
                "Alerts use action groups to notify (email, SMS, webhook) or run automation.",
            ),
            listOf(
                eq(0, "A user must manage VMs but not the virtual network or storage account they use. Which built-in role?", "Owner", "Virtual Machine Contributor", "Network Contributor", "Reader", answer = 1, why = "VM Contributor manages VMs without access to the VNet or storage account they connect to."),
                eq(0, "Apply the same policy to 20 subscriptions with the least effort.", "Assign it in each subscription", "Assign it at a management group containing them", "Use resource locks", "Use tags", answer = 1, why = "Assignments at a management group apply to all subscriptions beneath."),
                eq(0, "Resources must automatically carry their resource group's 'costCentre' tag. What do you use?", "Nothing – tags inherit automatically", "An Azure Policy that inherits the tag", "A resource lock", "Azure Advisor", answer = 1, why = "Tags aren't inherited by default; a policy with modify effect can add them."),
                eq(1, "Grant a partner read access to one blob for 24 hours without sharing account keys.", "Make the container public", "A shared access signature (SAS)", "Give them the storage account key", "Add them as Owner", answer = 1, why = "SAS tokens provide scoped, time-limited access."),
                eq(1, "Storage must survive the loss of a data centre within the region. Minimum redundancy?", "LRS", "ZRS", "No redundancy", "Premium LRS", answer = 1, why = "ZRS replicates synchronously across availability zones."),
                eq(1, "Which command-line tool copies large amounts of data to Blob Storage?", "AzCopy", "Robocopy only", "az vm copy", "Storage Explorer only", answer = 0, why = "AzCopy is designed for high-performance blob and file transfers."),
                eq(2, "Deploy and autoscale a group of identical VMs.", "Availability set", "Virtual Machine Scale Set", "Proximity placement group", "Dedicated host", answer = 1, why = "Scale sets create and scale identical VMs."),
                eq(2, "An availability set protects VMs from…", "A region outage", "Rack-level hardware failures and planned maintenance in one data centre", "Accidental deletion", "Data corruption", answer = 1, why = "Fault and update domains spread VMs across racks and maintenance batches."),
                eq(2, "Which command deploys a Bicep file to a resource group?", "az deployment group create", "az group deploy", "az bicep run", "az vm create --template", answer = 0, why = "az deployment group create --template-file main.bicep."),
                eq(2, "Deploy a new web app version, test it, then swap it into production with no downtime.", "Deployment slots", "Scale up", "Backup and restore", "A second region", answer = 0, why = "App Service slots allow staging and swap."),
                eq(3, "Connect two VNets in different regions privately.", "Global VNet peering", "Service endpoints", "Azure DNS", "NAT gateway", answer = 0, why = "Global peering connects VNets across regions over the Microsoft backbone."),
                eq(3, "Which resource filters traffic to and from a subnet?", "Route table", "Network security group", "Public IP", "Private DNS zone", answer = 1, why = "NSGs allow or deny traffic by rules and priorities."),
                eq(3, "VMs in several VNets must resolve names in a private domain such as corp.internal.", "Azure Private DNS zone linked to the VNets", "Public DNS zone", "Traffic Manager", "Front Door", answer = 0, why = "Private DNS zones resolve names inside linked VNets."),
                eq(3, "Admins need RDP/SSH to VMs that have no public IP addresses.", "Azure Bastion", "VPN to each VM", "Load balancer NAT rules with public IPs", "Azure Firewall only", answer = 0, why = "Bastion provides browser-based RDP/SSH over TLS."),
                eq(4, "Where do you run KQL queries over collected logs?", "Log Analytics workspace", "Storage account", "Recovery Services vault", "Key Vault", answer = 0, why = "Azure Monitor Logs stores data in Log Analytics workspaces queried with KQL."),
                eq(4, "An alert must email the on-call team and call a webhook. Configure…", "An action group", "A resource lock", "A management group", "A policy initiative", answer = 0, why = "Action groups define notifications and actions for alerts."),
                eq(4, "Which resource stores VM backups created by Azure Backup?", "Recovery Services vault", "Log Analytics workspace", "Storage queue", "Key Vault", answer = 0, why = "Recovery Services vaults hold backup data and policies."),
            ), "10PbGbTUSAg"),

        Exam("gcp-cdl", Platform.GCP, "Cloud Digital Leader", "Google Cloud Certified – Cloud Digital Leader", Level.Beginner,
            "Foundational knowledge of cloud concepts and how Google Cloud products support digital transformation.",
            "Business and technical professionals starting with Google Cloud.",
            listOf(ExamDomain("Digital transformation with Google Cloud"), ExamDomain("Exploring data transformation with Google Cloud"),
                ExamDomain("Innovating with Google Cloud artificial intelligence"), ExamDomain("Modernize infrastructure and applications with Google Cloud"),
                ExamDomain("Trust and security with Google Cloud"), ExamDomain("Scaling with Google Cloud operations")),
            listOf("m01", "m02", "m05", "m08", "m12", "m13"),
            listOf(
                "Week 1 – Modules 1–2: cloud value, resource hierarchy, projects and billing.",
                "Week 2 – Module 13: BigQuery, Pub/Sub, Looker, Vertex AI and responsible AI.",
                "Week 3 – Modules 5, 8 and 12: Compute Engine, GKE, Cloud Run, security model, pricing and SRE ideas.",
                "Week 4 – Practice here plus Google Cloud Skills Boost's Cloud Digital Leader learning path.",
            ),
            listOf(
                "Hierarchy: organization → folders → projects → resources; IAM policies inherit downwards.",
                "BigQuery: serverless data warehouse; Looker: BI; Pub/Sub: messaging/streaming ingest.",
                "Vertex AI: unified ML and generative AI platform (Gemini models); pre-trained APIs for vision, speech, documents.",
                "Modernisation options: Compute Engine (VMs), GKE (Kubernetes), Cloud Run (serverless containers).",
                "Security: defence in depth, encryption by default, IAM least privilege, Cloud Armor, Security Command Center.",
                "Operations: Google SRE practices – SLOs, error budgets, blameless post-mortems; Cloud Monitoring and Logging.",
                "Pricing: sustained use discounts (automatic), committed use discounts, Spot VMs.",
            ),
            listOf(
                eq(0, "Which financial shift does cloud adoption typically bring?", "OpEx to CapEx", "CapEx to OpEx", "No change", "Only higher fixed costs", answer = 1, why = "Pay-as-you-go turns capital purchases into operating expense."),
                eq(0, "What is a Google Cloud project used for?", "Only billing reports", "Organising resources, IAM and billing linkage", "Defining VM sizes", "Storing logs only", answer = 1, why = "Projects are the base unit for resources, APIs, IAM and billing."),
                eq(1, "Which service is a serverless data warehouse for analytics at scale?", "Cloud SQL", "BigQuery", "Firestore", "Memorystore", answer = 1, why = "BigQuery runs SQL analytics without managing infrastructure."),
                eq(1, "Which service ingests streaming event data from many sources?", "Pub/Sub", "Cloud Storage Archive", "Cloud DNS", "Cloud Armor", answer = 0, why = "Pub/Sub is a scalable messaging and ingestion service."),
                eq(1, "Which product provides business intelligence and dashboards?", "Looker", "Dataproc", "Cloud Build", "Spanner", answer = 0, why = "Looker is Google Cloud's BI platform."),
                eq(2, "Which platform builds, deploys and manages ML models and gives access to Gemini?", "Vertex AI", "Cloud Functions", "Bigtable", "Cloud CDN", answer = 0, why = "Vertex AI is the unified AI platform."),
                eq(2, "A company wants to extract fields from invoices without training a model. Use…", "Document AI pre-trained processors", "Compute Engine", "Cloud SQL", "Cloud NAT", answer = 0, why = "Pre-trained Document AI processors parse common documents."),
                eq(3, "Which service runs stateless containers serverlessly and scales to zero?", "Compute Engine", "Cloud Run", "Bare Metal Solution", "Filestore", answer = 1, why = "Cloud Run is serverless containers."),
                eq(3, "Which service provides managed Kubernetes?", "GKE", "App Engine", "Dataflow", "Cloud Functions", answer = 0, why = "Google Kubernetes Engine."),
                eq(3, "Moving VMs to the cloud with minimal changes is called…", "Refactoring", "Lift and shift (rehost)", "Repurchasing", "Retiring", answer = 1, why = "Rehosting moves workloads as-is."),
                eq(4, "Under shared responsibility, who manages access to the customer's data?", "Google", "The customer", "The ISP", "Nobody", answer = 1, why = "Customers control identities and data access."),
                eq(4, "Which principle grants only the permissions needed to do a job?", "Defence in depth", "Least privilege", "Zero downtime", "Data residency", answer = 1, why = "Least privilege limits the blast radius of mistakes and attacks."),
                eq(4, "Which service protects web apps from DDoS and common web attacks?", "Cloud Armor", "Cloud Scheduler", "Cloud Shell", "Cloud Source", answer = 0, why = "Cloud Armor provides WAF and DDoS protection at the edge."),
                eq(5, "Which service collects metrics and sends alerts?", "Cloud Monitoring", "Cloud Storage", "Artifact Registry", "Cloud Deploy", answer = 0, why = "Cloud Monitoring tracks metrics, uptime checks and alerting."),
                eq(5, "In SRE, the acceptable amount of unreliability below 100% is the…", "Error budget", "Latency budget", "Billing threshold", "Quota", answer = 0, why = "Error budget = 100% − SLO."),
                eq(5, "Which discount applies automatically to eligible VMs that run for much of the month?", "Committed use discount", "Sustained use discount", "Spot pricing", "Free tier", answer = 1, why = "Sustained use discounts are automatic for eligible machine types."),
            ), "UGRDM86MBIQ"),

        Exam("gcp-ace", Platform.GCP, "Associate Cloud Engineer", "Google Cloud Certified – Associate Cloud Engineer", Level.Intermediate,
            "Deploy applications, monitor operations and manage enterprise solutions on Google Cloud using the console and CLI.",
            "Cloud engineers with hands-on Google Cloud experience.",
            listOf(ExamDomain("Setting up a cloud solution environment"), ExamDomain("Planning and implementing a cloud solution"),
                ExamDomain("Ensuring successful operation of a cloud solution"), ExamDomain("Configuring access and security")),
            listOf("m02", "m03", "m04", "m05", "m06", "m09", "m10"),
            listOf(
                "Week 1 – Module 2–3 on Google Cloud: projects, billing, folders, IAM roles and service accounts.",
                "Weeks 2–3 – Modules 4–6: VPCs, firewall rules, Compute Engine, MIGs, GKE, Cloud Run, Cloud Storage, Cloud SQL, Spanner.",
                "Week 4 – Modules 9–10: Terraform/Infrastructure Manager, Cloud Build, Cloud Logging and Monitoring.",
                "Week 5 – Do every lab with gcloud; practise here and with Google Cloud Skills Boost.",
            ),
            listOf(
                "gcloud config set project PROJECT_ID sets the default project; gcloud config configurations manage profiles.",
                "Enable APIs before use: gcloud services enable SERVICE.googleapis.com.",
                "Custom-mode VPCs give you control of subnets; VPCs are global, subnets regional.",
                "Firewall rules target instances by network tag or service account; implied rules deny ingress, allow egress.",
                "Storage classes: Standard, Nearline (30-day min), Coldline (90-day), Archive (365-day).",
                "Regional managed instance groups spread VMs across zones and autohealing uses health checks.",
                "Prefer predefined roles over basic roles; attach service accounts rather than using keys.",
                "IAP TCP forwarding allows SSH to VMs without external IPs.",
            ),
            listOf(
                eq(0, "Which command sets the default project for gcloud?", "gcloud projects use ID", "gcloud config set project ID", "gcloud init --project-only", "gcloud set default ID", answer = 1, why = "gcloud config set project stores the default in the active configuration."),
                eq(0, "Departments need separate projects that inherit department-wide IAM policies.", "Use labels", "Create a folder per department", "Use one project", "Create separate organizations", answer = 1, why = "Folders group projects and pass down policies."),
                eq(0, "Before creating Cloud Run services in a new project you must…", "Enable the Cloud Run API", "Create a VPC peering", "Buy a CUD", "Create a bucket", answer = 0, why = "APIs must be enabled per project (gcloud services enable run.googleapis.com)."),
                eq(0, "How do you link a project to a billing account from the CLI?", "gcloud billing projects link", "gcloud projects billing set", "gcloud config set billing", "gsutil billing", answer = 0, why = "gcloud billing projects link PROJECT --billing-account=ID."),
                eq(1, "Deploy a stateless container that scales to zero with the least management.", "Compute Engine", "Cloud Run", "GKE Standard", "Bare Metal Solution", answer = 1, why = "Cloud Run is fully managed and scales to zero."),
                eq(1, "VMs must autoscale and survive a zone failure.", "Zonal unmanaged instance group", "Regional managed instance group", "Single VM with snapshots", "Sole-tenant node", answer = 1, why = "Regional MIGs distribute instances across zones."),
                eq(1, "Create a VPC where you define every subnet yourself.", "--subnet-mode=auto", "--subnet-mode=custom", "--legacy", "--global-subnets", answer = 1, why = "Custom mode creates no subnets automatically."),
                eq(1, "Backups are read about once a quarter. Cheapest suitable storage class?", "Standard", "Nearline", "Coldline", "Archive", answer = 2, why = "Coldline suits data accessed less than once per quarter (90-day minimum)."),
                eq(1, "Which database is relational, horizontally scalable and globally consistent?", "Cloud SQL", "Spanner", "Firestore", "Bigtable", answer = 1, why = "Spanner provides global, strongly consistent SQL."),
                eq(1, "Which command creates a GKE Autopilot cluster?", "gcloud container clusters create-auto", "gcloud gke create --autopilot", "kubectl create cluster", "gcloud compute clusters create", answer = 0, why = "create-auto creates an Autopilot cluster."),
                eq(2, "Where do you search and filter application logs?", "Cloud Logging (Logs Explorer)", "Cloud Storage console", "IAM", "Cloud DNS", answer = 0, why = "Logs Explorer queries Cloud Logging."),
                eq(2, "Notify the team when VM CPU stays above 80%.", "Create an alerting policy in Cloud Monitoring", "Create a firewall rule", "Use a label", "Add an IAM binding", answer = 0, why = "Alerting policies watch metrics and notify channels."),
                eq(2, "Which command changes the number of instances in a managed instance group?", "gcloud compute instance-groups managed resize", "gcloud compute instances scale", "gcloud mig set-size", "kubectl scale", answer = 0, why = "resize sets the target size of a MIG."),
                eq(3, "An app on Compute Engine needs to read Cloud Storage. Best approach?", "Embed a user's credentials", "Attach a service account with a storage read role", "Make the bucket public", "Use basic Owner role", answer = 1, why = "Attached service accounts provide automatic, scoped credentials."),
                eq(3, "Which is preferred for production access control?", "Basic roles (Owner/Editor)", "Predefined roles such as roles/storage.objectViewer", "Sharing one user account", "Project-wide Editor for everyone", answer = 1, why = "Predefined roles are more granular than basic roles."),
                eq(3, "GitHub Actions must deploy without stored service account keys.", "Workload Identity Federation", "API keys", "A shared password", "Public buckets", answer = 0, why = "WIF exchanges GitHub's OIDC token for short-lived credentials."),
                eq(3, "Admins need SSH to VMs without external IP addresses.", "IAP TCP forwarding", "Cloud NAT", "Cloud CDN", "VPC peering", answer = 0, why = "Identity-Aware Proxy tunnels SSH after an IAM check."),
            ), "OlAmyf8_4O4"),
    )

    fun byId(id: String) = all.first { it.id == id }
}

/* ---------------- Flashcards ---------------- */

data class Flashcard(val front: String, val back: String)
data class Deck(val id: String, val title: String, val subtitle: String, val cards: List<Flashcard>)

object Flashcards {
    val decks: List<Deck> by lazy {
        listOf(
            Deck("services", "Service mapping", "Name the equivalent on the other clouds",
                Comparisons.capabilities.map { c ->
                    Flashcard("${c.name}\n\nAWS: ${c.aws}", "Azure: ${c.azure}\n\nGoogle Cloud: ${c.gcp}\n\n${c.note}")
                }),
            Deck("glossary", "Cloud glossary", "Key terms and definitions",
                glossary.map { Flashcard(it.term, it.definition) }),
        ) + Exams.all.map { e ->
            Deck("exam-${e.id}", "${e.code} questions", e.name,
                e.questions.map { Flashcard(it.question.prompt, it.question.options[it.question.answer] + "\n\n" + it.question.explanation) })
        }
    }
    fun byId(id: String) = decks.first { it.id == id }
}

/* ---------------- CLI cheat sheet ---------------- */

data class CliTask(val task: String, val aws: String, val azure: String, val gcp: String) {
    fun on(p: Platform) = when (p) { Platform.AWS -> aws; Platform.Azure -> azure; Platform.GCP -> gcp }
}

object CliSheet {
    val tasks = listOf(
        CliTask("Sign in", "aws sso login --profile dev", "az login", "gcloud auth login"),
        CliTask("Who am I?", "aws sts get-caller-identity", "az account show", "gcloud auth list"),
        CliTask("Set the default scope", "export AWS_PROFILE=dev AWS_REGION=eu-west-2", "az account set --subscription <SUB_ID>", "gcloud config set project <PROJECT_ID>"),
        CliTask("List virtual machines", "aws ec2 describe-instances --output table", "az vm list --output table", "gcloud compute instances list"),
        CliTask("Stop a VM", "aws ec2 stop-instances --instance-ids <ID>", "az vm deallocate -g <RG> -n <VM>", "gcloud compute instances stop <VM> --zone <ZONE>"),
        CliTask("Create a bucket / container", "aws s3 mb s3://<BUCKET>", "az storage container create --account-name <ACCOUNT> -n <NAME> --auth-mode login", "gcloud storage buckets create gs://<BUCKET> --location=<REGION>"),
        CliTask("Upload a file", "aws s3 cp file.txt s3://<BUCKET>/", "az storage blob upload --account-name <ACCOUNT> -c <CONTAINER> -f file.txt -n file.txt --auth-mode login", "gcloud storage cp file.txt gs://<BUCKET>/"),
        CliTask("List networks", "aws ec2 describe-vpcs", "az network vnet list --output table", "gcloud compute networks list"),
        CliTask("Deploy a container", "aws ecs update-service --cluster <C> --service <S> --force-new-deployment", "az containerapp up -n <APP> -g <RG> --image <IMAGE>", "gcloud run deploy <SERVICE> --image <IMAGE> --region <REGION>"),
        CliTask("Get Kubernetes credentials", "aws eks update-kubeconfig --name <CLUSTER>", "az aks get-credentials -g <RG> -n <CLUSTER>", "gcloud container clusters get-credentials <CLUSTER> --region <REGION>"),
        CliTask("Read a secret", "aws secretsmanager get-secret-value --secret-id <NAME>", "az keyvault secret show --vault-name <VAULT> -n <NAME>", "gcloud secrets versions access latest --secret=<NAME>"),
        CliTask("Tail / read logs", "aws logs tail <LOG_GROUP> --follow", "az monitor log-analytics query -w <WORKSPACE_ID> --analytics-query \"<KQL>\"", "gcloud logging read \"severity>=ERROR\" --limit 20"),
        CliTask("Deploy infrastructure code", "aws cloudformation deploy --template-file t.yaml --stack-name <STACK>", "az deployment group create -g <RG> --template-file main.bicep", "terraform apply   (or gcloud infra-manager deployments apply)"),
        CliTask("Enable a service/API", "(not needed – services are available by default)", "az provider register -n Microsoft.ContainerService", "gcloud services enable run.googleapis.com"),
        CliTask("Delete a whole environment", "aws cloudformation delete-stack --stack-name <STACK>", "az group delete -n <RG> --yes", "gcloud projects delete <PROJECT_ID>"),
        CliTask("Get help", "aws ec2 help", "az vm --help", "gcloud compute instances --help"),
    )
}
