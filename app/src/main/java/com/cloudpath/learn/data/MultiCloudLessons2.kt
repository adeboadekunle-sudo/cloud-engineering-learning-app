package com.cloudpath.learn.data

/* New multi-cloud lessons for modules 9–16. */

val lessonIacMulti = newLesson("iac-multicloud", "IaC across clouds & environment promotion", 10) {
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Native IaC", "CloudFormation / CDK / SAM", "ARM templates / Bicep", "Infrastructure Manager (managed Terraform)"),
        listOf("Terraform provider", "hashicorp/aws", "hashicorp/azurerm", "hashicorp/google"),
        listOf("Remote state", "S3 bucket", "Storage account blob container", "Cloud Storage bucket"),
        listOf("Deploy command", "aws cloudformation deploy", "az deployment group create", "gcloud infra-manager deployments apply / terraform apply"),
    ))
    h("The same storage bucket three ways (Bicep shown for Azure)")
    code("bicep", """
        param location string = resourceGroup().location
        resource sa 'Microsoft.Storage/storageAccounts@2023-05-01' = {
          name: 'stlearning${'$'}{uniqueString(resourceGroup().id)}'
          location: location
          sku: { name: 'Standard_ZRS' }
          kind: 'StorageV2'
          properties: { allowBlobPublicAccess: false, minimumTlsVersion: 'TLS1_2' }
        }
    """)
    code("bash", "az deployment group create -g rg-lab-01 --template-file main.bicep\naz deployment group what-if -g rg-lab-01 --template-file main.bicep")
    h("Environment promotion")
    bullets(
        "One codebase, many environments: dev → test → prod differ only in variables/parameter files.",
        "Build once, promote the same artifact (image digest, template version) – never rebuild for prod.",
        "Each environment has its own state/stack and its own account/subscription/project.",
        "Gate promotion: automated tests in dev, plan/what-if review and approval for prod.",
        "Version modules (git tags or a registry) so environments can pin and upgrade deliberately.",
    )
    takeaways(
        "Terraform spans all three clouds; each has a native IaC option too.",
        "Promote the same artifact through environments with separate state.",
        "Always preview: terraform plan, change sets, what-if.",
    )
}

val lessonScalingAvailability = newLesson("scaling-availability", "Availability targets & scaling", 9) {
    h("Composite availability")
    p("""When components depend on each other in series, multiply their availability. A 99.9% app tier calling a 99.95% database gives about 0.999 × 0.9995 ≈ 99.85%. Redundant copies in parallel raise availability: two independent 99% instances behind a load balancer ≈ 1 − (0.01 × 0.01) = 99.99% (if failures are truly independent).""")
    bullets(
        "Provider SLAs are financial commitments, not guarantees – and usually require a multi-zone deployment.",
        "Set your own SLOs from user needs, then design to meet them.",
    )
    h("Scaling")
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("VM autoscaling", "EC2 Auto Scaling", "VM Scale Sets autoscale", "Managed instance group autoscaler"),
        listOf("Container autoscaling", "ECS Service Auto Scaling / EKS HPA + Karpenter", "Container Apps scale rules (KEDA) / AKS HPA + cluster autoscaler", "Cloud Run instances / GKE HPA + cluster autoscaler"),
        listOf("Database read scaling", "Read replicas / Aurora replicas", "Read replicas / Hyperscale", "Read replicas / Spanner nodes"),
    ))
    bullets(
        "Scale out (more instances) for stateless tiers; scale up (bigger instance) mainly for databases.",
        "Scale on the right signal: requests or queue depth often beat CPU.",
        "Load test to find the real limits – including quotas and downstream dependencies.",
    )
    takeaways(
        "Series dependencies reduce availability; redundancy increases it.",
        "Autoscale stateless tiers horizontally on meaningful metrics.",
    )
}

val lessonPricingCompared = newLesson("pricing-compared", "Pricing models & estimates across clouds", 9) {
    table("Model", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Pay as you go", "On-Demand", "Pay-as-you-go", "On-demand"),
        listOf("Commitment discount", "Savings Plans / Reserved Instances", "Azure savings plan for compute / Reservations", "Committed use discounts (CUDs)"),
        listOf("Automatic discount", "–", "–", "Sustained use discounts (eligible VM types)"),
        listOf("Spare capacity", "Spot Instances", "Spot VMs", "Spot VMs"),
        listOf("Bring your licence", "BYOL / License Manager", "Azure Hybrid Benefit", "BYOL / sole-tenant nodes"),
        listOf("Estimator", "AWS Pricing Calculator", "Azure pricing calculator", "Google Cloud Pricing Calculator"),
        listOf("Rightsizing advice", "Compute Optimizer", "Azure Advisor", "Active Assist recommender"),
    ))
    h("Building an estimate")
    bullets(
        "List every component and its size: compute hours, storage GB-month, requests, data transfer.",
        "Model three traffic levels (low, expected, peak).",
        "Don't forget: NAT/egress data, load balancer hours, log ingestion, backups, support plans.",
        "Compare designs on total monthly cost and on operational effort.",
    )
    h("Performance trade-offs")
    bullets(
        "Caching and CDNs reduce both latency and cost.",
        "ARM processors (Graviton, Azure Cobalt/Ampere, Google Axion/Tau T2A) often give better price-performance.",
        "Serverless costs scale with use – excellent at low/spiky traffic, sometimes pricier at constant high load.",
    )
    takeaways(
        "Every cloud offers on-demand, commitment and spot pricing – names differ.",
        "Estimate with the official calculators and include data transfer.",
    )
}

val lessonDataAnalytics = newLesson("data-analytics", "Data ingestion & analytics", 10) {
    p("""A typical analytics pipeline: ingest (batch files or streaming events) → land raw data in object storage (the data lake) → transform → load into a warehouse → visualise.""")
    table("Stage", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Streaming ingest", "Kinesis Data Streams / MSK", "Event Hubs", "Pub/Sub"),
        listOf("Batch / ETL", "AWS Glue", "Data Factory", "Dataflow / Dataproc"),
        listOf("Data lake storage", "S3", "Data Lake Storage Gen2", "Cloud Storage"),
        listOf("Warehouse", "Redshift", "Microsoft Fabric / Synapse Analytics", "BigQuery"),
        listOf("Serverless SQL over files", "Athena", "Fabric / Synapse serverless SQL", "BigQuery external tables"),
        listOf("BI dashboards", "QuickSight", "Power BI", "Looker / Looker Studio"),
        listOf("Data governance", "Lake Formation / DataZone", "Microsoft Purview", "Dataplex"),
    ))
    bullets(
        "BigQuery is fully serverless: you pay for storage and data scanned (or reserved slots); no cluster to size.",
        "Partition and cluster tables so queries scan less data – it's faster and cheaper on every platform.",
        "Use open formats (Parquet, Iceberg/Delta) in the lake to avoid lock-in.",
        "Data governance: catalogue datasets, classify sensitive data, control access centrally, track lineage.",
    )
    code("sql", """
        -- BigQuery: daily orders from a partitioned table
        SELECT DATE(created_at) AS day, COUNT(*) AS orders, SUM(total) AS revenue
        FROM `learning-lab-01.shop.orders`
        WHERE created_at >= TIMESTAMP_SUB(CURRENT_TIMESTAMP(), INTERVAL 7 DAY)
        GROUP BY day ORDER BY day;
    """)
    takeaways(
        "Ingest → lake → transform → warehouse → BI, on any cloud.",
        "Partitioning and open formats control cost and lock-in.",
    )
}

val lessonAiServices = newLesson("ai-services", "Managed AI services & responsible use", 10) {
    table("Capability", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Foundation models (GenAI)", "Amazon Bedrock", "Azure OpenAI in Azure AI Foundry", "Vertex AI (Gemini and Model Garden)"),
        listOf("Build/train/deploy ML", "SageMaker AI", "Azure Machine Learning", "Vertex AI"),
        listOf("Prebuilt vision/speech/language", "Rekognition, Transcribe, Comprehend, Textract", "Azure AI services (Vision, Speech, Language, Document Intelligence)", "Vision AI, Speech-to-Text, Natural Language, Document AI"),
        listOf("Retrieval-augmented generation", "Bedrock Knowledge Bases", "Azure AI Search + Foundry", "Vertex AI Search / RAG Engine"),
        listOf("Safety filters", "Bedrock Guardrails", "Azure AI Content Safety", "Vertex AI safety settings"),
    ))
    h("A simple AI-enabled workflow")
    bullets(
        "A document is uploaded to object storage → an event triggers a function.",
        "The function extracts text (Textract / Document Intelligence / Document AI).",
        "A foundation model summarises it with a carefully written prompt.",
        "Results are stored in a database and shown in a report; low-confidence results go to a human.",
    )
    h("Responsible use")
    bullets(
        "Data protection: know where prompts and outputs are stored and whether they're used for training (enterprise services generally don't by default – verify).",
        "Accuracy: models can be confidently wrong – ground answers in your data (RAG) and keep a human in the loop for important decisions.",
        "Fairness and transparency: test for bias, tell users when they're interacting with AI.",
        "Security: guard against prompt injection; never let model output run commands unchecked; apply least privilege to AI tools.",
        "Cost: tokens add up – cache, choose smaller models where they suffice, set budgets.",
    )
    takeaways(
        "Bedrock, Azure AI Foundry and Vertex AI provide managed access to foundation models.",
        "Ground outputs in data, keep humans in the loop and protect sensitive data.",
    )
}

val lessonMigration = newLesson("migration-strategies", "Discovery, dependencies & the 7 Rs", 10) {
    h("Discovery")
    bullets(
        "Inventory servers, databases, applications, licences and owners.",
        "Map dependencies – which systems talk to which, on what ports – so you move them in sensible groups (waves).",
        "Measure utilisation to right-size targets instead of copying oversized servers.",
        "Tools: AWS Application Discovery Service / Migration Hub, Azure Migrate, Google Cloud Migration Center.",
    )
    h("The 7 Rs")
    table("Strategy", "What it means", "Example", rows = listOf(
        listOf("Retire", "Switch it off", "Unused reporting server"),
        listOf("Retain", "Keep on-prem for now", "Mainframe with a 2-year contract"),
        listOf("Rehost", "Lift and shift as-is", "VM → EC2 / Azure VM / Compute Engine"),
        listOf("Relocate", "Move a whole platform", "VMware → VMware-based cloud services"),
        listOf("Replatform", "Lift, tinker and shift", "Self-managed MySQL → managed database"),
        listOf("Repurchase", "Move to SaaS", "On-prem CRM → Salesforce"),
        listOf("Refactor", "Re-architect cloud-native", "Monolith → containers + serverless"),
    ))
    h("Migration services")
    table("", "AWS", "Azure", "Google Cloud", rows = listOf(
        listOf("Server migration", "AWS Application Migration Service", "Azure Migrate", "Migrate to Virtual Machines"),
        listOf("Database migration", "AWS DMS", "Azure Database Migration Service", "Database Migration Service"),
        listOf("Bulk data transfer", "DataSync / Snowball", "Azure Data Box / AzCopy", "Storage Transfer Service / Transfer Appliance"),
    ))
    takeaways(
        "Discover and map dependencies before moving anything.",
        "Pick an R per application; most estates use several.",
    )
}

val lessonHybrid = newLesson("hybrid-cutover", "Hybrid connectivity & cutover", 9) {
    h("Hybrid patterns")
    bullets(
        "Connectivity: VPN to start; Direct Connect / ExpressRoute / Cloud Interconnect for steady, high-bandwidth traffic.",
        "Hybrid DNS so names resolve both ways (Route 53 Resolver endpoints, Azure DNS Private Resolver, Cloud DNS forwarding).",
        "Identity: one identity provider for both worlds (often Entra ID or an IdP federated to each cloud).",
        "Hybrid management: AWS Systems Manager hybrid nodes / Outposts, Azure Arc / Azure Local, Google Distributed Cloud / GKE Enterprise.",
    )
    h("Planning the cutover")
    bullets(
        "Replicate data continuously before the switch so the final sync is small.",
        "Define go/no-go criteria and a rollback plan – and rehearse it.",
        "Choose a low-traffic window; freeze changes; lower DNS TTLs in advance.",
        "Run smoke tests and monitor closely after switching; keep the old environment until stable.",
        "Communicate: stakeholders, support teams and users know the timeline.",
    )
    takeaways(
        "Hybrid needs connectivity, DNS, identity and management that span both sides.",
        "Cutovers succeed with replication, rehearsal and a tested rollback.",
    )
}

val lessonAdrs = newLesson("adrs-vendor", "Requirements, trade-offs, ADRs & vendor selection", 10) {
    h("From requirements to design")
    bullets(
        "Functional requirements – what it must do.",
        "Non-functional – availability, latency, throughput, security, compliance, cost, RTO/RPO.",
        "Constraints – fixed facts: budget, deadline, skills, regulations, existing contracts.",
        "Assumptions – what you believe but haven't proven; list them so they can be checked.",
    )
    h("Architecture decision records")
    p("""An ADR is a short document capturing one significant decision. Keep them in the repo next to the code.""")
    code("markdown", """
        # ADR-004: Use Cloud Run for the orders API
        Status: Accepted · Date: 2026-12-03
        ## Context
        Spiky traffic (0–300 rps), small team, must scale to zero in dev.
        ## Options considered
        1. GKE Autopilot  2. Cloud Run  3. Compute Engine MIG
        ## Decision
        Cloud Run, min instances 1 in prod, 0 elsewhere.
        ## Consequences
        + No cluster to operate, per-request billing
        − 60-minute request limit; revisit if we add long batch jobs
    """)
    h("Vendor and service selection")
    bullets(
        "Score options against weighted criteria: capability fit, security/compliance, cost, team skills, ecosystem, support, exit cost (lock-in).",
        "Proofs of concept beat brochures – test the riskiest assumption first.",
        "Reduce lock-in where it matters: open formats, containers, Terraform, OpenTelemetry.",
        "Accept lock-in where the managed service saves more than it costs to leave.",
    )
    table("Framework", "Provider", rows = listOf(
        listOf("AWS Well-Architected Framework", "AWS"),
        listOf("Azure Well-Architected Framework", "Microsoft"),
        listOf("Google Cloud Architecture Framework (Well-Architected)", "Google"),
    ))
    takeaways(
        "Separate requirements, constraints and assumptions.",
        "Record decisions and their consequences in ADRs.",
        "Select vendors with weighted criteria and proofs of concept.",
    )
}

val lessonCapstoneGuide = newLesson("capstone-guide", "Capstone: design, deploy, demonstrate, review", 12) {
    p("""The capstone pulls every module together into one portfolio piece and a technical presentation. Use the Capstone project in the Projects tab for the build checklist.""")
    h("1. Design")
    bullets(
        "Pick a realistic app and write requirements, constraints and SLOs.",
        "Draw the architecture and map services on your chosen cloud – plus the equivalents on the other two.",
        "Write 3–5 ADRs and a cost estimate.",
    )
    h("2. Deploy")
    bullets(
        "Everything from code (IaC), deployed by a pipeline with keyless authentication.",
        "Security baseline: least privilege, encryption, secrets manager, logging, threat detection.",
        "Observability: dashboard, alerts, runbook; backups and a tested restore.",
    )
    h("3. Demonstrate")
    bullets(
        "A 10-minute technical presentation: problem → architecture → key decisions → live demo → results (cost, SLOs) → what you'd do next.",
        "Show a deploy, a failure and recovery, and the dashboard.",
        "Prepare for questions on trade-offs and alternatives.",
    )
    h("4. Review")
    bullets(
        "Run a Well-Architected style review against your design and record risks.",
        "Ask a peer to review your repo and ADRs.",
        "Write a short retrospective and publish the README, diagram and demo video.",
    )
    takeaways(
        "A strong capstone shows design reasoning, automation, security, operations and cost awareness.",
        "Presenting trade-offs clearly is as important as the build.",
    )
}
