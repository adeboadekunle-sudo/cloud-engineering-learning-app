package com.cloudpath.learn.data

/**
 * Curated YouTube lectures. Every id was checked against YouTube's oEmbed API (exists, embeddable,
 * channel and title match) when the catalogue was built.
 */
data class VideoLecture(
    val id: String,
    val title: String,
    val channel: String,
    val fullCourse: Boolean = false,
) {
    val thumbnail get() = "https://i.ytimg.com/vi/$id/hqdefault.jpg"
    val watchUrl get() = "https://www.youtube.com/watch?v=$id"
}

private fun v(id: String, title: String, channel: String) = VideoLecture(id, title, channel)
private fun full(id: String, title: String, channel: String) = VideoLecture(id, title, channel, fullCourse = true)

object Videos {
    /** Lesson key ("courseId/lessonId") → lectures for that lesson. */
    val byLesson: Map<String, List<VideoLecture>> = mapOf(
        // ---- multi-cloud lessons ----
        "m01/onprem-vs-cloud" to listOf(
            v("wGZVmi1gLjY", "On-Premises vs Cloud Explained", "igmGuru"),
            v("v4UXfT89QOI", "AWS vs Azure vs Google Cloud: Which Should You Learn First?", "Learn IT Free"),
        ),
        "m01/resilience" to listOf(
            v("38ixiVHoZ8M", "Design for Failure: Assume Every Component Fails", "SystemsArchitect"),
            v("wUzSeSfu1XA", "Everything Fails, All the Time: Designing for Resilience", "AWS Events"),
        ),
        "m02/account-structures" to listOf(
            v("X0ib65MBUeY", "Azure Management Groups & Resource Hierarchy", "Cloud360 Training"),
            v("zeX1_EcuYVM", "Google Cloud Resource Hierarchy Explained", "SITEBOOSTERS"),
        ),
        "m02/policies-tags-budgets" to listOf(v("PfrJA6vHGKI", "Introduction to Azure Policy", "Atmosera")),
        "m03/identity-multicloud" to listOf(
            v("1kSur3me2jU", "Azure RBAC: Roles, Scope & Access Control Explained", "Bits&Breach"),
            v("QaBoehob18Q", "GCP IAM Basics: Users, Roles & Service Accounts", "Tech with Nikhitha"),
        ),
        "m04/private-connectivity" to listOf(
            v("eqozmGV5P4A", "Network Security Groups Simply: Azure NSG Tutorial", "Kamal Rathnayake"),
            v("l4D2Wouc1lk", "Google Cloud VPC, Firewall Policy & Routes", "TheCloudBaba"),
        ),
        "m05/hosting-compared" to listOf(v("hI8PVJBpHTY", "AWS vs Azure vs Google Cloud: The Ultimate Comparison", "CodeLucky")),
        "m06/backup-retention" to listOf(v("FheYEyLVj1Y", "What is 3-2-1 Backup & Why is it Important?", "CrashPlan")),
        "m07/apis-caching" to listOf(
            v("GYpxZ0ZkmSA", "API Gateway Explained", "Bikki Mahato"),
            v("ETvLl-8bPbo", "Caching for System Design: Redis, CDN, Cache Patterns", "System Design Lab"),
        ),
        "m08/vuln-incident" to listOf(v("4MGVTpXAAmo", "Incident Response Lifecycle Explained", "Cyber connect")),
        "m09/iac-multicloud" to listOf(
            v("a3g9btPQ6gA", "How to Manage Multiple Terraform Environments", "Spacelift"),
            v("fApo9tHaXPU", "Mastering Multi-Environment Terraform Projects", "Prashant Dey"),
        ),
        "m11/scaling-availability" to listOf(v("OH9ZjeQ-8W0", "Scalability and High Availability: Vertical vs Horizontal Scaling", "Cloud Champ")),
        "m12/pricing-compared" to listOf(v("5runDINev1w", "Committed Use Discounts and Sustained Use Discounts", "Google Cloud Tech")),
        "m13/data-analytics" to listOf(v("yGWu80QXHU8", "What is Google BigQuery? The Basics in 5 Minutes", "theDataHouse")),
        "m13/ai-services" to listOf(
            v("FAgmR9VV0GQ", "Amazon Bedrock for Beginners – From First Prompt to AI Agent", "AWS Developers"),
            v("YR7j63AYDCk", "What is Vertex AI? Unified AI Platform Explained", "Implovate"),
        ),
        "m14/migration-strategies" to listOf(v("dxP7k3bIWv4", "7 Cloud Migration Strategies (7Rs)", "Oleksiy Pototskyy")),
        "m14/hybrid-cutover" to listOf(
            v("h_WE-ZFDZJQ", "Hybrid Cloud Architecture: Introduction", "IBM Technology"),
            v("Fp2In_la9DE", "Hybrid Cloud Architecture Part 1: Connectivity", "IBM Technology"),
        ),
        "m15/adrs-vendor" to listOf(
            v("7Gqn2dbt_JY", "Architecture Decision Records (ADR) – The Basics", "Saxion Media Xpert Centre"),
            v("GhB7vz3sg-0", "Architectural Decision Records: How Architects Should Use Them", "Go Cloud Architects"),
        ),
        "m16/capstone-guide" to listOf(v("HeHOgF4rttc", "How to Structure a Technical Presentation", "Writing and Presenting as an Engineer or Scientist")),
        // ---- reused AWS lessons ----
        "fundamentals/what-is-cloud" to listOf(v("M988_fsOSWo", "Cloud Computing in 6 Minutes", "Simplilearn")),
        "fundamentals/service-models" to listOf(
            v("XRdmfo4M_YA", "IaaS Explained", "IBM Technology"),
            v("QAbqJzd0PEE", "PaaS Explained", "IBM Technology"),
            v("20QUNgFIrK0", "Software as a Service (SaaS) Explained", "IBM Technology"),
        ),
        "fundamentals/shared-responsibility" to listOf(v("xli1FOWg52s", "Who's Really Responsible for Cloud Security?", "ITCubed")),
        "fundamentals/global-infra" to listOf(
            v("Fi1KaVrWYTE", "Regions, Availability Zones & Edge Locations in 3 Minutes", "Tiny Technical Tutorials"),
            v("jDswRTgzKI0", "Azure Regions & Availability Zones", "Azure Bites"),
            v("UP6L6jCGM8o", "Google Cloud Global Infrastructure: Regions & Zones", "CodeFlow Daily"),
        ),
        "fundamentals/aws-account" to listOf(
            v("4yJp5-jGGNk", "AWS IAM Identity Center Overview Demo", "Amazon Web Services"),
            v("q01kayedxTo", "Configure the AWS CLI with SSO Credentials", "DevOps Steps"),
            v("azC_2rJ4HV8", "Azure CLI for Beginners: The Complete Guide", "Sanjeev Thiyagarajan"),
            v("CMMMM6J8QdQ", "gcloud init Explained: CLI, Auth, Project & Region", "Code, Engineering & Beyond"),
        ),

        "linux/fs-perms" to listOf(
            v("42iQKuQodW4", "Linux Directories Explained in 100 Seconds", "Fireship"),
            v("JX2lCWYtydM", "Linux File Permissions: What chmod 755 Means", "My CS"),
        ),
        "linux/processes" to listOf(v("3kl62YSU9XA", "Manage Linux Services with systemctl and journalctl", "Akamai Developers")),
        "linux/bash" to listOf(v("I4EWvMFj37g", "Bash in 100 Seconds", "Fireship")),

        "networking/cidr" to listOf(v("s_Ntt6eTn94", "Subnet Mask Explained", "PowerCert Animated Videos")),
        "networking/vpc" to listOf(
            v("uNMIfdNJt74", "VPC, Public & Private Subnets, Route Tables, Internet & NAT Gateways", "Server Gyan"),
            v("1DkDQs8P2cQ", "Azure Virtual Network: VNet, Subnets & NSGs", "BestITCourses"),
            v("SUUch0z4grQ", "Understanding Google Cloud VPC Firewall Rules", "Cybrec"),
        ),
        "networking/lb-dns" to listOf(
            v("1fN2UDbtGDQ", "Load Balancer Explained", "PowerCert Animated Videos"),
            v("ZL-1wZNAyOk", "Route 53 Routing Policies: Simple, Geolocation, Latency, Weighted, Failover", "Mangaldeep Dey"),
            v("mpQZVYPuDGU", "How a DNS Server Works", "PowerCert Animated Videos"),
            v("HnUDtycXSNE", "DNS Records Explained", "PowerCert Animated Videos"),
        ),

        "security/iam" to listOf(
            v("SoLW3NKO5Ec", "IAM for Beginners: Users, Groups, Roles & Policies", "AWS with Jaymit"),
            v("qawynTNB-fE", "Role-Based Access Control (RBAC) on Azure", "Atmosera"),
            v("APo1J_m01mE", "Service Accounts and Roles on Google Cloud", "New Techs coding"),
        ),
        "security/encryption" to listOf(
            v("TS0UhSfzy_4", "AWS KMS for Beginners: Encryption, Keys & Secrets", "DheerajTechInsight"),
            v("yg6gtHZgZkk", "Azure Key Vault Explained: Secrets, Keys, Certificates & Managed Identity", "JKCloudPro"),
            v("ULhBEAlP4CE", "Google Cloud Secret Manager Explained Simply", "learnwithVishnu"),
        ),
        "security/netsec" to listOf(
            v("MOpm_5xtkjk", "Security Groups vs Network ACLs: Trace the Request and Reply", "From Bytes Up"),
            v("yn6CPQ9RioA", "Zero Trust Explained in 4 Minutes", "IBM Technology"),
            v("GHVEiWTpkt8", "Azure NSG in 10 Minutes", "Cloud Forge Lab"),
        ),

        "compute-storage/vms" to listOf(
            v("-t148tYgnJU", "EC2 Pricing Simply Explained: On-Demand, Spot, Reserved, Savings Plans", "Tiny Technical Tutorials"),
            v("aJUsPKBymD4", "EC2 Auto Scaling Groups Explained", "ExamPro"),
            v("yEBGaisDOlA", "Introduction to Azure Virtual Machine Scale Sets", "ITOpsTalk"),
            v("46V3uFXLaaI", "Compute Engine: Autoscaling with Managed Instance Groups", "Google Cloud Tech"),
        ),
        "compute-storage/storage" to listOf(
            v("bYrIuwSGfss", "Amazon S3 Storage Classes Explained", "Everything at Cloud"),
            v("gMzVi7Z8zBo", "Introduction to the Amazon S3 Glacier Storage Classes", "Amazon Web Services"),
            v("XqSXgNC8M6M", "File vs Block vs Object Storage", "SNIAVideo"),
            v("yY4NgeKh5mw", "Azure Blob Storage Tiers: Hot, Cool, Cold and Archive", "EduTechGyan"),
            v("JDEhUWJHY7c", "Google Cloud Storage Classes: Standard, Nearline, Coldline, Archive", "SITEBOOSTERS"),
        ),
        "compute-storage/databases" to listOf(
            v("zJlABNrr5rw", "Amazon RDS, Aurora & DynamoDB Explained", "Cloud Subscribers"),
            v("tnJBLauoQZc", "How to Choose a Database on AWS: RDS, Aurora, DynamoDB, Redshift", "Boyuan Qian - QAI"),
            v("FzlpwoeSrE0", "NoSQL vs SQL – Which Should You Use?", "freeCodeCamp.org"),
            v("u3XMlFRuCNo", "Global Databases: Cosmos DB vs Azure SQL Database", "3Cloud"),
            v("JLy3OhaADcA", "Which Google Cloud Database? Cloud SQL vs Spanner vs Firestore", "CodeFlow Daily"),
        ),

        "containers/why-containers" to listOf(v("cjXI-yxqGTI", "Containers vs VMs: What's the Difference?", "IBM Technology")),
        "containers/dockerfile" to listOf(v("Gjnup-PuquQ", "Docker in 100 Seconds", "Fireship")),
        "containers/registries" to listOf(v("rc9s-24UJiA", "Docker Registries: Everything You Should Know", "LeonDevs")),
        "containers/ecs-fargate" to listOf(
            v("Hc7PJmDrLAk", "AWS ECS Fargate in Under 10 Minutes", "Clear Cloud"),
            v("FXZHOxvLB5g", "Fargate with ECS: Deploy Microservices with a Load Balancer", "Infra with Serge"),
            v("6JryE0Hh_Fw", "Introduction to Azure Container Apps", "Will Velida"),
            v("Ka7QhdMlTK8", "Google Cloud Run Explained: Revisions, Autoscaling, IAM & Billing", "KumarAbhishek008"),
        ),

        "kubernetes/architecture" to listOf(
            v("fSpsC_M9iWc", "Amazon EKS Explained", "Amazon Web Services"),
            v("PziYflu8cB8", "Kubernetes Explained in 100 Seconds", "Fireship"),
            v("c4nTKMU6fBU", "Azure Kubernetes Service (AKS) Overview", "John Savill's Technical Training"),
            v("_JKsv2BtAnY", "Introducing GKE Autopilot", "Google Cloud Tech"),
        ),
        "kubernetes/workloads" to listOf(v("s_o8dwzRlu4", "Kubernetes Crash Course for Absolute Beginners", "TechWorld with Nana")),
        "kubernetes/config-scale" to listOf(v("-ykwb1d0DXU", "What is Helm? Helm and Helm Charts Explained", "TechWorld with Nana")),

        "iac/concepts" to listOf(v("WDgw0gAlkJY", "What is Infrastructure as Code?", "Akamai Developers")),
        "iac/cloudformation" to listOf(
            v("t97jZch4lMY", "AWS CloudFormation Tutorial & Demo", "Simplilearn"),
            v("D4Asp5g4fp8", "AWS CDK Crash Course for Beginners", "Be A Better Dev"),
            v("hksEWvk9p-0", "Azure Bicep Beginner Tutorial", "Tech With Tilan"),
            v("HPHG9nQQOdg", "Azure Bicep Explained", "SSW TV"),
        ),
        "iac/workflow" to listOf(v("tomUWcQ0P3k", "Terraform in 100 Seconds", "Fireship")),
        "iac/state" to listOf(v("l5k1ai_GBDE", "Terraform Explained in 15 Minutes", "TechWorld with Nana")),

        "cicd/pipelines" to listOf(
            v("AknbizcLq4w", "CI/CD Explained", "TechWorld with Nana"),
            v("oFZuOygo1qs", "AWS CodePipeline with GitHub and CodeBuild", "S3CloudHub"),
            v("ephgz22zuqM", "Introduction to Azure DevOps Pipelines", "Dami Onadeinde"),
            v("HfxsqiBjPKA", "Cloud Build Explained: CI/CD on Google Cloud", "CodeFlow Daily"),
        ),
        "cicd/strategies" to listOf(v("nW8nwK5Mck4", "Deployment Strategies: Blue-Green vs Canary vs Rolling vs A/B", "Server Gyan")),
        "cicd/gitops" to listOf(v("MeU5_k9ssrs", "Argo CD Tutorial for Beginners: GitOps for Kubernetes", "TechWorld with Nana")),

        "observability/pillars" to listOf(
            v("dQPXBohP0hw", "CloudWatch for Beginners: Metrics, Alarms, Dashboards & Logs", "DheerajTechInsight"),
            v("AV8chz4TOgU", "Observability Explained in 5 Minutes", "Connected Cookie"),
            v("daGL_rL0l_0", "Azure Monitor vs Log Analytics vs Application Insights", "Joyjeet Majumdar"),
            v("qqVXDpe2NZY", "Observability on Google Cloud: Cloud Logging and Monitoring", "multicloud architect"),
        ),
        "observability/slos" to listOf(v("NpE9nNmI9g4", "SLA vs SLO vs SLI: All You Need to Know", "Lightstep")),

        "serverless/functions" to listOf(
            v("lDGAE9fpHpk", "How AWS Lambda Actually Works (Animated)", "CodeAnimated"),
            v("SUKVjo2kdCQ", "Azure Functions Explained: Triggers & Bindings", "Skilltech Club"),
            v("V_fI2eAC5g4", "Cloud Run Functions Explained", "TechTrapture"),
        ),
        "serverless/api-dynamo" to listOf(
            v("7bgUF6YESxA", "Build a CRUD REST API with Lambda, API Gateway & DynamoDB (Python)", "Tech with Hitch"),
            v("2WuLSLdgvDw", "REST API with API Gateway, Lambda & DynamoDB via the AWS CDK", "Coner Murphy"),
            v("AL2rAmWFZjM", "Cloud Run in a Minute", "Google Cloud Tech"),
        ),
        "serverless/events" to listOf(
            v("xErwDaOc-Gs", "What is a Message Queue?", "IBM Technology"),
            v("qF5rLxejIM8", "Google Cloud Pub/Sub Explained: Topics & Subscriptions", "CodeFlow Daily"),
        ),

        "architecture/pillars" to listOf(
            v("MpDJ6TCWKjk", "What is the AWS Well-Architected Framework?", "Tech With Lucy"),
            v("FP2_0d82ju0", "Azure Well-Architected Framework Overview", "LA NET LTD"),
        ),
        "architecture/ha-dr" to listOf(
            v("B7IL7AuOxFQ", "Disaster Recovery on AWS: RPO, RTO & DR Strategies", "Peace Of Code"),
            v("94LDYjBhz5c", "Overview of Azure Site Recovery", "Microsoft Azure"),
        ),
        "architecture/finops" to listOf(
            v("gWDTRf_kGHI", "FinOps Explained in 5 Minutes", "Anglepoint"),
            v("KW5Ny0I3T8E", "Savings Plans and Reserved Instances: Which Purchase Strategy?", "AWS Events"),
        ),
    )

    /** Optional long-form "full course" lectures per course. */
    val fullCourses: Map<String, VideoLecture> = mapOf(
        "m01" to full("SOTamWNgDKc", "AWS Certified Cloud Practitioner – Full Course", "freeCodeCamp.org"),
        "m05" to full("3c-iBn73dDE", "Docker Tutorial for Beginners – Full Course", "TechWorld with Nana"),
        "m10" to full("X48VuDVv0do", "Kubernetes Tutorial for Beginners – Full Course", "TechWorld with Nana"),
        "m09" to full("T-H4nJQyMig", "AWS CDK Crash Course", "freeCodeCamp.org"),
    )

    /** Full-length certification courses, by exam id. */
    val examCourses: Map<String, VideoLecture> = mapOf(
        "aws-clf" to full("roi905rA8Zw", "Pass AWS Cloud Practitioner in 100 Minutes (CLF-C02)", "Cram Exam"),
        "aws-saa" to full("c3Cn4xYfxJY", "AWS Solutions Architect Associate (SAA-C03) – Full Course", "freeCodeCamp.org"),
        "az-900" to full("NKEFWyqJ5XA", "Microsoft Azure Fundamentals (AZ-900) – Full Course", "freeCodeCamp.org"),
        "az-104" to full("10PbGbTUSAg", "Azure Administrator (AZ-104) – Full Course", "freeCodeCamp.org"),
        "gcp-cdl" to full("UGRDM86MBIQ", "Google Cloud Digital Leader – Full Course", "freeCodeCamp.org"),
        "gcp-ace" to full("OlAmyf8_4O4", "Google Cloud Associate Cloud Engineer – Full Course", "freeCodeCamp.org"),
    )

    fun forLesson(course: Course, lesson: Lesson) = byLesson[course.lessonKey(lesson.id)].orEmpty()

    fun forCourse(course: Course): List<VideoLecture> =
        course.lessons.flatMap { forLesson(course, it) } + listOfNotNull(fullCourses[course.id])

    val all: List<VideoLecture> by lazy { Catalog.courses.flatMap { forCourse(it) }.distinctBy { it.id } }
    private val everything: List<VideoLecture> by lazy { (all + examCourses.values).distinctBy { it.id } }
    fun examFor(videoId: String): String? = examCourses.entries.firstOrNull { it.value.id == videoId }?.key

    /** Where a video lives: (course, lesson or null for a full-course video). */
    fun locate(id: String): Pair<Course, Lesson?>? {
        for (c in Catalog.courses) {
            c.lessons.firstOrNull { l -> forLesson(c, l).any { it.id == id } }?.let { return c to it }
            if (fullCourses[c.id]?.id == id) return c to null
        }
        return null
    }

    fun byId(id: String) = everything.first { it.id == id }

    fun forProject(p: Project): List<VideoLecture> =
        p.courseIds.mapNotNull { cid -> Catalog.courses.firstOrNull { it.id == cid } }
            .flatMap { forCourse(it).filterNot { v -> v.fullCourse }.take(2) }
            .distinctBy { it.id }.take(4)
}
