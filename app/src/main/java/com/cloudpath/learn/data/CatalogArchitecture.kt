package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.ui.graphics.Color

val observabilityCourse = course(
    "observability", "Monitoring & Observability",
    "Metrics, logs, traces, alerts and SLOs on AWS, Azure and Google Cloud.",
    Level.Intermediate, Track.Architecture, Icons.Outlined.MonitorHeart, Color(0xFFE7157B),
    listOf("Metrics & logs", "Tracing", "Alerts & SLOs"),
) {
    lesson("pillars", "Metrics, logs & traces on each cloud", 11) {
        table("Signal", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Metrics & dashboards", "CloudWatch", "Azure Monitor Metrics", "Cloud Monitoring"),
            listOf("Logs & queries", "CloudWatch Logs + Logs Insights", "Log Analytics workspaces (KQL)", "Cloud Logging + Log Analytics (SQL)"),
            listOf("Traces / APM", "X-Ray, CloudWatch Application Signals", "Application Insights", "Cloud Trace"),
            listOf("VM agent for OS metrics", "CloudWatch agent", "Azure Monitor Agent", "Ops Agent"),
            listOf("Containers", "Container Insights", "Container insights + managed Prometheus", "GKE monitoring + Managed Service for Prometheus"),
            listOf("Audit", "CloudTrail", "Activity Log", "Cloud Audit Logs"),
        ))
        h("The same question in three query languages: recent server errors")
        code("text", """
            # AWS – CloudWatch Logs Insights
            fields @timestamp, path, status | filter status >= 500 | stats count(*) by path | sort count(*) desc

            # Azure – Log Analytics (KQL)
            AppRequests | where ResultCode startswith "5" | summarize count() by Name | order by count_ desc

            # Google Cloud – Logging query language
            resource.type="cloud_run_revision" AND httpRequest.status>=500
        """)
        bullets(
            "CPU and network metrics are built in for VMs everywhere; memory and disk usage need the agent.",
            "Set log retention: CloudWatch log groups default to never expire; Log Analytics and Cloud Logging have default retention you can extend – and you pay for ingestion and storage.",
            "Instrument apps with OpenTelemetry – all three accept OTLP data, so you can change backends later.",
            "Log structured JSON so every platform can query fields directly.",
        )
        h("Golden signals")
        bullets("Latency", "Traffic", "Errors", "Saturation")
        takeaways(
            "CloudWatch ≈ Azure Monitor ≈ Cloud Monitoring/Logging; X-Ray ≈ Application Insights ≈ Cloud Trace.",
            "Learn KQL – Azure Monitor, Sentinel and Defender all use it.",
        )
    }
    lesson("slos", "Alerts, SLOs & incident response", 10) {
        bullets(
            "SLI – a measurement of user experience, e.g. % of requests served under 300 ms.",
            "SLO – the target, e.g. 99.9% over 30 days.",
            "Error budget – 100% − SLO; spend it on change, slow down when it's gone.",
        )
        table("Availability", "Downtime / month", rows = listOf(
            listOf("99%", "~7.3 hours"), listOf("99.9%", "~43.8 minutes"), listOf("99.99%", "~4.4 minutes"),
        ))
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Alert rules", "CloudWatch alarms (metric, composite, anomaly)", "Azure Monitor metric & log search alerts", "Cloud Monitoring alerting policies"),
            listOf("Notify", "SNS topics", "Action groups", "Notification channels"),
            listOf("SLO tracking", "Application Signals SLOs", "Workbooks / Application Insights availability", "Built-in SLO monitoring with burn-rate alerts"),
            listOf("Log → metric", "Metric filters", "Log search alerts / custom metrics", "Log-based metrics"),
        ))
        code("bash", """
            aws cloudwatch put-metric-alarm --alarm-name api-5xx --namespace AWS/ApplicationELB \
              --metric-name HTTPCode_Target_5XX_Count --dimensions Name=LoadBalancer,Value=app/prod/abc123 \
              --statistic Sum --period 60 --evaluation-periods 5 --threshold 20 \
              --comparison-operator GreaterThanThreshold --alarm-actions <SNS_TOPIC_ARN>

            az monitor metrics alert create -n vm-cpu -g rg-lab --scopes <VM_ID> \
              --condition "avg Percentage CPU > 80" --action ag-oncall

            # Google Cloud: create the alerting policy in the console or with Terraform
            # (google_monitoring_alert_policy) and attach a notification channel
        """)
        bullets(
            "Alert on symptoms users feel (error rate, latency, SLO burn) rather than causes like CPU.",
            "Every page should be actionable and link to a runbook.",
            "Incident flow on any cloud: acknowledge → check recent changes → mitigate (roll back/fail over) → communicate → investigate → blameless review.",
        )
        takeaways(
            "SLOs make reliability measurable on every platform.",
            "Alarms → SNS / action groups / notification channels → people and automation.",
        )
    }
    q("Which services query logs on the three clouds?", "CloudWatch Logs Insights, Log Analytics (KQL), Cloud Logging", "S3, Blob, Cloud Storage", "IAM, Entra ID, Cloud IAM", "Route 53, Azure DNS, Cloud DNS", answer = 0,
        why = "Each cloud has a managed log store with a query language.")
    q("Which services follow a single request across services?", "CloudTrail, Activity Log, Audit Logs", "X-Ray, Application Insights, Cloud Trace", "Budgets on each cloud", "NAT gateways", answer = 1,
        why = "These provide distributed tracing.")
    q("VM memory usage is missing from monitoring. What do you install?", "Nothing – it's always collected", "CloudWatch agent / Azure Monitor Agent / Ops Agent", "A bigger VM", "A firewall rule", answer = 1,
        why = "OS-level metrics such as memory require each provider's monitoring agent.")
    q("An SLO of 99.9% allows roughly how much downtime per month?", "7 hours", "44 minutes", "4 minutes", "None", answer = 1,
        why = "0.1% of ~730 hours ≈ 43.8 minutes.")
    q("Which features turn log patterns into metrics or alerts?", "CloudWatch metric filters, Azure log search alerts, Google log-based metrics", "Lifecycle rules", "Peering", "Resource locks", answer = 0,
        why = "Each cloud can alert on or chart patterns found in logs.")
}

val serverlessCourse = course(
    "serverless", "Serverless & Event-Driven Design",
    "Functions, serverless APIs and messaging on AWS, Azure and Google Cloud.",
    Level.Intermediate, Track.Architecture, Icons.Outlined.Bolt, Color(0xFFCA8A04),
    listOf("Functions", "Serverless APIs", "Queues, topics & events"),
) {
    lesson("functions", "Serverless functions", 10) {
        p("""Functions run your code in response to events with no servers to manage, scale automatically and cost nothing when idle.""")
        table("", "AWS Lambda", "Azure Functions", "Cloud Run functions", rows = listOf(
            listOf("Max run time", "15 minutes", "Depends on plan (Consumption: 10 min)", "HTTP 60 min; event-driven 9 min"),
            listOf("Triggers", "API Gateway, S3, SQS, EventBridge, DynamoDB Streams…", "HTTP, Blob, Queue, Service Bus, Event Grid, Timer, Cosmos DB…", "HTTP, Pub/Sub, Cloud Storage, Eventarc events"),
            listOf("Identity", "Execution role", "Managed identity", "Service account"),
            listOf("Reduce cold starts", "SnapStart / provisioned concurrency", "Premium or Flex Consumption always-ready instances", "Minimum instances"),
        ))
        h("The same HTTP function three ways (Python)")
        code("python", """
            # AWS Lambda
            def handler(event, context):
                return {"statusCode": 200, "body": "Hello from Lambda"}

            # Azure Functions (Python v2 programming model)
            import azure.functions as func
            app = func.FunctionApp()
            @app.route(route="hello", auth_level=func.AuthLevel.ANONYMOUS)
            def hello(req: func.HttpRequest) -> func.HttpResponse:
                return func.HttpResponse("Hello from Azure Functions")

            # Cloud Run functions
            import functions_framework
            @functions_framework.http
            def hello(request):
                return "Hello from Cloud Run functions"
        """)
        code("bash", """
            aws lambda create-function --function-name hello --runtime python3.12 --handler app.handler \
              --zip-file fileb://app.zip --role arn:aws:iam::<ACCOUNT_ID>:role/lambda-basic
            func azure functionapp publish func-lab-<suffix>
            gcloud functions deploy hello --gen2 --runtime=python312 --region=europe-west2 \
              --entry-point=hello --trigger-http --allow-unauthenticated
        """)
        bullets(
            "Create SDK clients outside the handler so they're reused across invocations.",
            "Keep functions small, stateless and idempotent on every platform.",
            "ARM-based functions (Lambda arm64) are usually cheaper for the same work.",
        )
        takeaways(
            "Lambda ≈ Azure Functions ≈ Cloud Run functions.",
            "Limits, triggers and cold-start options differ – check them in design.",
        )
    }
    lesson("api-dynamo", "Serverless APIs with NoSQL", 11) {
        p("""A classic serverless backend: an HTTPS front door invokes code that reads and writes a serverless NoSQL database.""")
        table("Layer", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Front door", "API Gateway (HTTP API)", "Functions HTTP trigger (+ API Management)", "Cloud Run service (+ API Gateway)"),
            listOf("Compute", "Lambda", "Azure Functions", "Cloud Run / Cloud Run functions"),
            listOf("Database", "DynamoDB", "Cosmos DB (serverless)", "Firestore"),
            listOf("Auth (JWT)", "Cognito / any OIDC", "Microsoft Entra ID (App Service auth, APIM)", "Identity Platform / Firebase Auth"),
            listOf("IaC shortcut", "AWS SAM", "Bicep / azd", "gcloud run deploy / Terraform"),
        ))
        h("Writing an order")
        code("python", """
            # AWS – Lambda + DynamoDB (boto3)
            table = boto3.resource("dynamodb").Table(os.environ["TABLE"])
            table.put_item(Item={"pk": order["id"], "total": str(order["total"])})

            # Azure – Function + Cosmos DB (azure-cosmos SDK with managed identity)
            container = CosmosClient(URL, credential=DefaultAzureCredential()) \
                .get_database_client("shop").get_container_client("orders")
            container.upsert_item({"id": order["id"], "pk": order["id"], "total": order["total"]})

            # Google Cloud – Cloud Run + Firestore
            db = firestore.Client()
            db.collection("orders").document(order["id"]).set({"total": order["total"]})
        """)
        bullets(
            "Design keys around access patterns: DynamoDB partition/sort keys, Cosmos DB partition keys, Firestore document paths and indexes.",
            "Billing: DynamoDB on-demand per request, Cosmos DB serverless per request unit, Firestore per document read/write/delete.",
            "Use each platform's identity (execution role, managed identity, service account) – no database keys in code.",
            "Cloud Run can host the whole API as one container – often simpler than many small functions.",
        )
        takeaways(
            "API Gateway + Lambda + DynamoDB ≈ Functions + Cosmos DB ≈ Cloud Run + Firestore.",
            "Partition keys and access patterns matter on every NoSQL service.",
        )
    }
    lesson("events", "Queues, topics, events & workflows", 10) {
        table("Pattern", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Queue", "SQS (Standard / FIFO)", "Service Bus queues / Storage queues", "Pub/Sub pull subscriptions / Cloud Tasks"),
            listOf("Pub/sub fan-out", "SNS", "Service Bus topics", "Pub/Sub topics"),
            listOf("Event routing", "EventBridge", "Event Grid", "Eventarc"),
            listOf("Streaming", "Kinesis Data Streams / MSK", "Event Hubs", "Pub/Sub / Managed Service for Apache Kafka"),
            listOf("Workflows", "Step Functions", "Logic Apps / Durable Functions", "Workflows"),
            listOf("Scheduled jobs", "EventBridge Scheduler", "Timer triggers / Logic Apps", "Cloud Scheduler"),
        ))
        h("Reliability settings – same idea, different names")
        table("", "AWS SQS", "Azure Service Bus", "Google Pub/Sub", rows = listOf(
            listOf("Time to process before redelivery", "Visibility timeout", "Lock duration", "Ack deadline"),
            listOf("Failed messages", "Dead-letter queue (redrive policy)", "Built-in dead-letter sub-queue", "Dead-letter topic"),
            listOf("Ordering", "FIFO queues", "Sessions", "Ordering keys"),
        ))
        code("bash", """
            aws sqs create-queue --queue-name orders
            az servicebus queue create -g rg-lab --namespace-name sb-lab-<suffix> -n orders --max-delivery-count 5
            gcloud pubsub topics create orders && gcloud pubsub subscriptions create orders-sub --topic=orders \
              --dead-letter-topic=orders-dlq --max-delivery-attempts=5
        """)
        bullets(
            "Set the redelivery timer longer than processing time to avoid duplicate work.",
            "Delivery is usually at-least-once – make consumers idempotent.",
            "Put a queue between a spiky front end and a fragile backend – one of the simplest reliability wins on any cloud.",
        )
        takeaways(
            "SQS/SNS/EventBridge ≈ Service Bus/Event Grid ≈ Pub/Sub/Eventarc.",
            "Always configure dead-lettering and idempotent consumers.",
        )
    }
    q("Which function service has a fixed 15-minute maximum run time?", "AWS Lambda", "Azure Functions on every plan", "Cloud Run functions for HTTP", "None", answer = 0,
        why = "Lambda's limit is 15 minutes; Azure depends on plan; Cloud Run functions allow up to 60 minutes for HTTP.")
    q("Which services route events using rules or filters?", "EventBridge, Event Grid, Eventarc", "SQS, Storage queues, Cloud Tasks", "S3, Blob, Cloud Storage", "KMS, Key Vault, Cloud KMS", answer = 0,
        why = "These are the event routers of the three clouds.")
    q("SQS visibility timeout, Service Bus lock duration and Pub/Sub ack deadline all control…", "Message size", "How long a consumer has before the message is redelivered", "Encryption", "Billing", answer = 1,
        why = "If processing exceeds the timer, the message reappears and may be processed twice.")
    q("Which services orchestrate multi-step workflows with retries?", "Step Functions, Logic Apps/Durable Functions, Workflows", "SNS, Service Bus topics, Pub/Sub", "CloudFront, Front Door, Cloud CDN", "EBS, Managed Disks, Persistent Disk", answer = 0,
        why = "These are workflow orchestration services.")
    q("Which serverless NoSQL database has the smallest maximum item size?", "DynamoDB (400 KB)", "Firestore (1 MiB)", "Cosmos DB (2 MB)", "They are identical", answer = 0,
        why = "DynamoDB items are limited to 400 KB, Firestore documents to 1 MiB, Cosmos DB items to 2 MB.")
}

val architectureCourse = course(
    "architecture", "Cloud Architecture & Cost",
    "Well-architected design, disaster recovery and cost management across clouds.",
    Level.Advanced, Track.Architecture, Icons.Outlined.Architecture, Color(0xFF232F3E),
    listOf("Architecture frameworks", "HA & DR", "Cost management"),
) {
    lesson("pillars", "Well-architected frameworks", 9) {
        p("""Each provider publishes a framework architects use to review designs. They overlap heavily.""")
        table("", "AWS Well-Architected", "Azure Well-Architected", "Google Cloud Architecture Framework", rows = listOf(
            listOf("Pillars", "Operational excellence, Security, Reliability, Performance efficiency, Cost optimisation, Sustainability", "Reliability, Security, Cost optimisation, Operational excellence, Performance efficiency", "Operational excellence; Security, privacy and compliance; Reliability; Cost optimisation; Performance optimisation (plus system design guidance)"),
            listOf("Review tool", "AWS Well-Architected Tool (console)", "Azure Well-Architected Review assessment + Azure Advisor", "Framework checklists + Active Assist recommendations"),
            listOf("Reference designs", "AWS Architecture Center", "Azure Architecture Center", "Google Cloud Architecture Center"),
        ))
        bullets(
            "Use the shared core in every design review: security, reliability, cost, operations and performance.",
            "Trade-offs between pillars are normal – record them in architecture decision records (Module 15).",
        )
        takeaways(
            "The three frameworks share the same core pillars; AWS adds sustainability explicitly.",
            "Run a review on every significant design, whatever the cloud.",
        )
    }
    lesson("ha-dr", "High availability & disaster recovery", 11) {
        bullets(
            "RTO – how long you can be down. RPO – how much data you can lose.",
            "High availability survives a zone failure; disaster recovery survives a region failure or major data loss.",
        )
        table("Strategy", "RTO / RPO", "Cost", rows = listOf(
            listOf("Backup & restore", "Hours", "\$"),
            listOf("Pilot light", "Tens of minutes", "\$\$"),
            listOf("Warm standby", "Minutes", "\$\$\$"),
            listOf("Active/active multi-region", "Near zero", "\$\$\$\$"),
        ))
        table("Building block", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Backups", "AWS Backup", "Azure Backup", "Backup and DR Service"),
            listOf("VM replication to another region", "Elastic Disaster Recovery", "Azure Site Recovery", "Backup and DR / regional MIGs + images"),
            listOf("Cross-region database", "Aurora Global Database, RDS cross-region replicas", "SQL failover groups, geo-replication", "Cloud SQL cross-region replicas, Spanner multi-region"),
            listOf("Cross-region storage", "S3 Cross-Region Replication", "GRS / GZRS storage accounts", "Dual- and multi-region buckets"),
            listOf("Traffic failover", "Route 53 failover records", "Front Door / Traffic Manager priority routing", "Global external Application Load Balancer"),
        ))
        bullets(
            "Google's global load balancer and Azure Front Door can fail traffic over between regions without DNS changes.",
            "Test failovers with game days (AWS Fault Injection Service, Azure Chaos Studio, or scripted drills on Google Cloud).",
            "Check quotas and service availability in the recovery region before you need them.",
        )
        takeaways(
            "Choose the cheapest DR strategy that meets RTO/RPO.",
            "Every cloud has backup, replication and failover services – the patterns are identical.",
        )
    }
    lesson("finops", "Cost management & FinOps", 9) {
        table("Need", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Analyse spend", "Cost Explorer", "Cost Management + Billing (cost analysis)", "Cloud Billing reports"),
            listOf("Budgets & alerts", "AWS Budgets", "Cost Management budgets", "Cloud Billing budgets"),
            listOf("Anomaly alerts", "Cost Anomaly Detection", "Cost anomaly alerts", "Cost anomaly detection"),
            listOf("Rightsizing", "Compute Optimizer, Trusted Advisor", "Azure Advisor", "Recommender (Active Assist)"),
            listOf("Detailed export", "Data Exports (CUR) → Athena", "Cost exports → storage / Power BI", "Billing export → BigQuery"),
            listOf("Allocation", "Cost allocation tags", "Tags (and Azure Policy to enforce)", "Labels"),
        ))
        bullets(
            "Visibility first: tag/label everything (owner, environment, cost-centre) and review spend weekly.",
            "Commit for steady baselines (Savings Plans/RIs, Azure savings plan/Reservations, CUDs); use Spot for flexible work.",
            "Schedule non-production resources off out of hours on every cloud.",
            "Watch hidden costs: data egress, NAT processing, cross-zone traffic, log ingestion, idle load balancers and unattached disks.",
            "The FinOps Foundation framework (inform → optimise → operate) applies to all three.",
        )
        tip("Set a budget alert on day one of every account, subscription and billing account.")
        takeaways(
            "Each cloud has equivalent cost analysis, budget, anomaly and rightsizing tools.",
            "Visibility, then rightsize, commit and schedule.",
        )
    }
    q("What does RPO measure?", "Maximum acceptable downtime", "Maximum acceptable data loss", "Cost of recovery", "Number of regions", answer = 1,
        why = "Recovery Point Objective is how much data (time) you can afford to lose.")
    q("Which DR strategy keeps a scaled-down but working copy running in another region?", "Backup & restore", "Pilot light", "Warm standby", "Single-zone", answer = 2,
        why = "Warm standby runs a smaller full stack that can scale up on failover.")
    q("Which is Azure's built-in rightsizing and best-practice recommendations service?", "Compute Optimizer", "Azure Advisor", "Recommender", "Trusted Advisor", answer = 1,
        why = "Azure Advisor; AWS uses Compute Optimizer/Trusted Advisor and Google uses Recommender.")
    q("Which can fail traffic over between regions on each cloud?", "Route 53 failover / Front Door or Traffic Manager / Google global load balancer", "NAT gateways", "Security groups", "Object versioning", answer = 0,
        why = "DNS failover or global load balancers redirect users to the healthy region.")
    q("Which is NOT a pillar in the cloud providers' architecture frameworks?", "Reliability", "Security", "Marketing", "Cost optimisation", answer = 2,
        why = "All frameworks cover security, reliability, cost, operations and performance.")
}
