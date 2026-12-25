package com.cloudpath.learn.data

object Catalog {
    /** The 16-module multi-cloud curriculum. */
    val courses: List<Course> get() = Modules.all

    /** Original AWS courses whose lessons are reused inside modules. */
    val legacyCourses: List<Course> by lazy { listOf(
        cloudFundamentals, linuxCourse, networkingCourse, securityCourse, computeStorageCourse,
        containersCourse, kubernetesCourse, iacCourse, cicdCourse,
        observabilityCourse, serverlessCourse, architectureCourse,
    ) }

    fun course(id: String): Course = courses.firstOrNull { it.id == id }
        ?: courses.first { it.id == Modules.legacy[id] }

    /** Find a lesson by its progress key, returning the module that contains it. */
    fun findLesson(key: String): Pair<Course, Lesson>? {
        for (m in courses) m.lessons.firstOrNull { it.key == key }?.let { return m to it }
        return null
    }

    val allLessons: List<Lesson> get() = courses.flatMap { it.lessons }
    val totalLessons get() = allLessons.size
}

data class Term(val term: String, val definition: String, val category: String)

val glossary = listOf(
    Term("Availability Zone", "One or more isolated data centres within a region with independent power and networking.", "Infrastructure"),
    Term("Autoscaling", "Automatically adding or removing capacity based on demand or health.", "Compute"),
    Term("Bastion host", "A hardened server used as a gateway for admin access to private networks.", "Security"),
    Term("Blue/green deployment", "Running two identical environments and switching traffic from old (blue) to new (green).", "DevOps"),
    Term("Canary release", "Rolling a change out to a small subset of users before everyone.", "DevOps"),
    Term("CDN", "Content Delivery Network – caches content at edge locations close to users.", "Networking"),
    Term("CIDR", "Classless Inter-Domain Routing notation for IP ranges, e.g. 10.0.0.0/16.", "Networking"),
    Term("Cold start", "Extra latency when a serverless platform initialises a new execution environment.", "Serverless"),
    Term("Container", "A lightweight, isolated process packaging an app and its dependencies.", "Containers"),
    Term("Control plane", "Components that manage a system's state, e.g. the Kubernetes API server and etcd.", "Containers"),
    Term("Dead-letter queue", "A queue that holds messages that could not be processed successfully.", "Serverless"),
    Term("Drift", "When real infrastructure differs from what is defined in code.", "IaC"),
    Term("Egress", "Data leaving a network or cloud provider – often billed.", "Networking"),
    Term("Elasticity", "The ability to scale resources up and down quickly with demand.", "Fundamentals"),
    Term("Error budget", "The allowed amount of unreliability: 100% minus the SLO.", "Observability"),
    Term("etcd", "Distributed key-value store holding Kubernetes cluster state.", "Containers"),
    Term("FinOps", "Practice of bringing financial accountability to variable cloud spend.", "Architecture"),
    Term("GitOps", "Operating model using Git as the source of truth, reconciled by agents.", "DevOps"),
    Term("Helm", "Package manager for Kubernetes that templates manifests into charts.", "Containers"),
    Term("Hybrid cloud", "A mix of on-premises/private and public cloud working together.", "Fundamentals"),
    Term("IaaS", "Infrastructure as a Service – rent VMs, storage and networks.", "Fundamentals"),
    Term("IAM", "Identity and Access Management – who can do what on which resource.", "Security"),
    Term("Idempotent", "An operation that produces the same result no matter how many times it runs.", "Architecture"),
    Term("Infrastructure as Code", "Managing infrastructure via versioned, machine-readable definition files.", "IaC"),
    Term("Internet Gateway", "VPC component that enables traffic between subnets and the internet.", "Networking"),
    Term("KMS", "Key Management Service – creates and controls encryption keys.", "Security"),
    Term("Least privilege", "Granting only the minimum permissions needed for a task.", "Security"),
    Term("Load balancer", "Distributes incoming traffic across multiple healthy targets.", "Networking"),
    Term("NACL", "Network Access Control List – stateless subnet-level firewall.", "Security"),
    Term("NAT Gateway", "Lets private resources make outbound internet connections without being reachable inbound.", "Networking"),
    Term("Object storage", "Flat, HTTP-accessible storage for unstructured data such as S3.", "Storage"),
    Term("OIDC federation", "Exchanging an identity token for short-lived cloud credentials without stored keys.", "Security"),
    Term("OpenTelemetry", "Vendor-neutral standard for generating metrics, logs and traces.", "Observability"),
    Term("PaaS", "Platform as a Service – deploy code without managing servers or OS.", "Fundamentals"),
    Term("Pod", "Smallest deployable unit in Kubernetes; one or more containers.", "Containers"),
    Term("Region", "A geographic area containing multiple availability zones.", "Infrastructure"),
    Term("RPO", "Recovery Point Objective – maximum acceptable data loss.", "Architecture"),
    Term("RTO", "Recovery Time Objective – maximum acceptable downtime.", "Architecture"),
    Term("SaaS", "Software as a Service – complete applications delivered over the internet.", "Fundamentals"),
    Term("Security group", "Stateful virtual firewall attached to instances or network interfaces.", "Security"),
    Term("Serverless", "Running code without managing servers; scales automatically, billed per use.", "Serverless"),
    Term("Shared responsibility", "Provider secures the cloud; customer secures what they run in it.", "Security"),
    Term("SLA / SLO / SLI", "Agreement / objective / indicator – the hierarchy of reliability targets.", "Observability"),
    Term("Spot instance", "Discounted spare capacity that the provider can reclaim at short notice.", "Compute"),
    Term("Subnet", "A range of IP addresses within a VPC, tied to one availability zone.", "Networking"),
    Term("Terraform state", "File mapping Terraform configuration to real-world resources.", "IaC"),
    Term("VPC", "Virtual Private Cloud – an isolated virtual network in the cloud.", "Networking"),
    Term("WAF", "Web Application Firewall – filters malicious HTTP traffic.", "Security"),
    Term("Amazon EC2", "Elastic Compute Cloud – resizable virtual servers on AWS.", "AWS"),
    Term("Amazon S3", "Simple Storage Service – object storage designed for 11 nines of durability.", "AWS"),
    Term("Amazon VPC", "Your logically isolated virtual network in an AWS Region.", "AWS"),
    Term("AMI", "Amazon Machine Image – the template used to launch EC2 instances.", "AWS"),
    Term("ARN", "Amazon Resource Name – the unique identifier of an AWS resource, e.g. arn:aws:s3:::my-bucket.", "AWS"),
    Term("IAM role", "An AWS identity with permissions that users, services or workloads assume to get temporary credentials.", "AWS"),
    Term("Instance profile", "Container that passes an IAM role to an EC2 instance.", "AWS"),
    Term("IAM Identity Center", "AWS's single sign-on service for workforce access to accounts and apps.", "AWS"),
    Term("AWS Organizations", "Central management of multiple AWS accounts with consolidated billing and SCPs.", "AWS"),
    Term("SCP", "Service Control Policy – an Organizations guardrail limiting what accounts can do.", "AWS"),
    Term("AWS Lambda", "Serverless functions that run code in response to events, billed per request and duration.", "AWS"),
    Term("Amazon ECS", "Elastic Container Service – AWS's container orchestrator.", "AWS"),
    Term("AWS Fargate", "Serverless compute engine for ECS and EKS containers – no instances to manage.", "AWS"),
    Term("Amazon EKS", "Elastic Kubernetes Service – managed Kubernetes control plane on AWS.", "AWS"),
    Term("Amazon ECR", "Elastic Container Registry – private container image registry.", "AWS"),
    Term("Amazon RDS", "Relational Database Service – managed PostgreSQL, MySQL, MariaDB, Oracle and SQL Server.", "AWS"),
    Term("Amazon Aurora", "AWS's cloud-native MySQL/PostgreSQL-compatible database with storage replicated across 3 AZs.", "AWS"),
    Term("Amazon DynamoDB", "Serverless key-value and document database with single-digit-millisecond performance.", "AWS"),
    Term("Amazon CloudWatch", "Monitoring service for metrics, logs, alarms and dashboards.", "AWS"),
    Term("AWS CloudTrail", "Records AWS API activity for audit and investigation.", "AWS"),
    Term("AWS CloudFormation", "AWS-native infrastructure as code using YAML/JSON templates deployed as stacks.", "AWS"),
    Term("AWS CDK", "Cloud Development Kit – define AWS infrastructure in TypeScript, Python and more; synthesises CloudFormation.", "AWS"),
    Term("Amazon Route 53", "AWS's DNS service and domain registrar with health checks and routing policies.", "AWS"),
    Term("Amazon CloudFront", "AWS's content delivery network (CDN).", "AWS"),
    Term("Application Load Balancer", "Layer 7 Elastic Load Balancer for HTTP/HTTPS with path- and host-based routing.", "AWS"),
    Term("VPC endpoint", "Private connection from a VPC to AWS services without internet or NAT.", "AWS"),
    Term("Transit Gateway", "Regional hub that connects many VPCs and on-premises networks.", "AWS"),
    Term("Savings Plans", "1- or 3-year commitment to a $/hour spend on compute in exchange for lower prices.", "AWS"),
    Term("Amazon SQS", "Simple Queue Service – fully managed message queues.", "AWS"),
    Term("Amazon EventBridge", "Serverless event bus that routes events between AWS services, SaaS and your apps.", "AWS"),
    Term("Microsoft Entra ID", "Microsoft's cloud identity service (formerly Azure Active Directory).", "Azure"),
    Term("Azure subscription", "The Azure billing and isolation unit that holds resource groups.", "Azure"),
    Term("Resource group", "Azure container for related resources; deleting it deletes everything inside.", "Azure"),
    Term("Management group", "Azure container above subscriptions used to apply policy and access at scale.", "Azure"),
    Term("Azure RBAC", "Role-based access control: a role assignment = principal + role + scope.", "Azure"),
    Term("Managed identity", "An Entra identity for Azure resources that removes the need for stored secrets.", "Azure"),
    Term("Network security group (NSG)", "Azure stateful firewall rules with priorities, attached to subnets or NICs.", "Azure"),
    Term("Azure Policy", "Service that enforces and audits rules on Azure resources.", "Azure"),
    Term("Bicep", "Azure's concise infrastructure-as-code language that compiles to ARM templates.", "Azure"),
    Term("Azure Monitor", "Azure's platform for metrics, logs (Log Analytics) and alerts.", "Azure"),
    Term("Google Cloud project", "The base Google Cloud container for resources, APIs, IAM and billing.", "Google Cloud"),
    Term("Folder", "Google Cloud grouping of projects that inherits and passes down policies.", "Google Cloud"),
    Term("Service account", "A Google Cloud identity used by workloads rather than people.", "Google Cloud"),
    Term("Organization Policy", "Google Cloud guardrails (constraints) applied to the resource hierarchy.", "Google Cloud"),
    Term("Cloud Run", "Google Cloud's serverless platform for containers; scales to zero.", "Google Cloud"),
    Term("BigQuery", "Google Cloud's serverless data warehouse.", "Google Cloud"),
    Term("Pub/Sub", "Google Cloud's global messaging and event-ingestion service.", "Google Cloud"),
    Term("GKE Autopilot", "GKE mode where Google manages nodes and you pay per pod resources.", "Google Cloud"),
    Term("Workload Identity Federation", "Lets external workloads (e.g. GitHub Actions) access Google Cloud without keys.", "Google Cloud"),
    Term("7 Rs", "Migration strategies: retire, retain, rehost, relocate, replatform, repurchase, refactor.", "Migration"),
    Term("ADR", "Architecture decision record – a short document capturing one decision and its consequences.", "Architecture"),
    Term("Zero trust", "Security model that never trusts by location; verifies every request.", "Security"),
)
