package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.Bolt
import androidx.compose.material.icons.outlined.MonitorHeart
import androidx.compose.ui.graphics.Color

val observabilityCourse = course(
    "observability", "Monitoring with Amazon CloudWatch",
    "Metrics, logs, traces, alarms and SLOs for AWS workloads.",
    Level.Intermediate, Track.Architecture, Icons.Outlined.MonitorHeart, Color(0xFFE7157B),
    listOf("CloudWatch metrics & alarms", "Logs Insights", "X-Ray / OpenTelemetry", "SLOs"),
) {
    aws("CloudWatch Metrics", "CloudWatch Alarms", "CloudWatch Logs & Logs Insights", "CloudWatch dashboards", "AWS X-Ray", "AWS Distro for OpenTelemetry", "CloudWatch Application Signals", "SNS")
    exam("AWS operations Associate exam · DevOps Engineer – Professional")
    lesson("pillars", "CloudWatch metrics, logs & traces", 10) {
        table("Signal", "AWS service", "Use it for", rows = listOf(
            listOf("Metrics", "CloudWatch Metrics", "CPU, latency, errors, custom business metrics; most services publish automatically"),
            listOf("Logs", "CloudWatch Logs", "App and service logs; query with Logs Insights; metric filters turn log patterns into metrics"),
            listOf("Traces", "AWS X-Ray (via OpenTelemetry/ADOT)", "Follow a request across Lambda, ECS, API Gateway and downstream calls"),
            listOf("Audit", "CloudTrail", "Who changed what, when"),
        ))
        code("sql", """
            -- CloudWatch Logs Insights: top 5xx paths in the last hour
            fields @timestamp, path, status, latency_ms
            | filter status >= 500
            | stats count(*) as errors, avg(latency_ms) as avg_ms by path
            | sort errors desc
            | limit 10
        """)
        bullets(
            "EC2 memory and disk metrics need the CloudWatch agent; CPU and network are built in.",
            "Container Insights collects ECS and EKS metrics and logs.",
            "Set log retention on every log group – the default is never expire.",
            "Log structured JSON so Logs Insights can query fields directly.",
        )
        h("Golden signals")
        bullets("Latency", "Traffic", "Errors", "Saturation")
        takeaways(
            "CloudWatch = metrics + logs + alarms + dashboards; X-Ray = traces.",
            "Logs Insights queries logs; set retention to control cost.",
        )
    }
    lesson("slos", "Alarms, SLOs & incident response", 9) {
        bullets(
            "SLI – a measurement, e.g. % of requests served under 300 ms.",
            "SLO – the target, e.g. 99.9% over 30 days. CloudWatch Application Signals can track SLOs for services.",
            "Error budget – 100% − SLO; spend it on releases, slow down when it runs out.",
        )
        table("Availability", "Downtime / month", rows = listOf(
            listOf("99%", "~7.3 hours"),
            listOf("99.9%", "~43.8 minutes"),
            listOf("99.99%", "~4.4 minutes"),
        ))
        code("bash", """
            aws cloudwatch put-metric-alarm --alarm-name orders-5xx \
              --namespace AWS/ApplicationELB --metric-name HTTPCode_Target_5XX_Count \
              --dimensions Name=LoadBalancer,Value=app/prod/abc123 \
              --statistic Sum --period 60 --evaluation-periods 5 --threshold 20 \
              --comparison-operator GreaterThanThreshold \
              --alarm-actions arn:aws:sns:eu-west-2:123456789012:oncall
        """)
        bullets(
            "Alarm on symptoms users feel (5xx rate, latency) more than causes (CPU).",
            "Composite alarms reduce noise by combining conditions.",
            "Route alarms through SNS to email, chat or a paging tool; link a runbook.",
            "Use anomaly detection alarms for metrics with daily patterns.",
        )
        takeaways(
            "SLOs make reliability measurable; alarms enforce them.",
            "Every page should be actionable and have a runbook.",
        )
    }
    q("Which service collects and queries application logs on AWS?", "CloudTrail", "CloudWatch Logs", "AWS Config", "Amazon Athena only", answer = 1,
        why = "CloudWatch Logs stores logs and Logs Insights queries them.")
    q("Which signal follows a single request across services?", "Metric", "Log", "Trace (X-Ray)", "Alarm", answer = 2,
        why = "Distributed traces show the path and timing of a request.")
    q("EC2 memory utilisation isn't in CloudWatch by default. What do you install?", "SSM agent only", "CloudWatch agent", "X-Ray daemon only", "Inspector", answer = 1,
        why = "The CloudWatch agent publishes OS-level metrics such as memory and disk.")
    q("An SLO of 99.9% allows roughly how much downtime per month?", "7 hours", "44 minutes", "4 minutes", "None", answer = 1,
        why = "0.1% of ~730 hours ≈ 43.8 minutes.")
    q("What turns a log pattern (e.g. 'ERROR') into a metric you can alarm on?", "Metric filter", "Log retention", "Subscription to S3", "Dashboard widget", answer = 0,
        why = "Metric filters extract metrics from log events.")
}

val serverlessCourse = course(
    "serverless", "Serverless on AWS",
    "Build with Lambda, API Gateway, DynamoDB, SQS, SNS, EventBridge and Step Functions.",
    Level.Intermediate, Track.Architecture, Icons.Outlined.Bolt, Color(0xFFFF9900),
    listOf("AWS Lambda", "API Gateway + DynamoDB", "SQS, SNS & EventBridge", "Step Functions"),
) {
    aws("AWS Lambda", "Amazon API Gateway", "Amazon DynamoDB", "Amazon SQS", "Amazon SNS", "Amazon EventBridge", "AWS Step Functions", "AWS SAM")
    exam("Developer – Associate · Solutions Architect – Associate")
    lesson("functions", "AWS Lambda", 9) {
        p("""Lambda runs your code in response to events with no servers to manage. You pay per request and per millisecond of compute; it scales automatically and costs nothing when idle.""")
        code("python", """
            import json, os, boto3

            table = boto3.resource("dynamodb").Table(os.environ["TABLE"])   # created once per execution environment

            def handler(event, context):
                order = json.loads(event["body"])
                table.put_item(Item={"pk": order["id"], "total": str(order["total"])})
                return {"statusCode": 201, "body": json.dumps({"id": order["id"]})}
        """)
        bullets(
            "Limits: up to 15 minutes per invocation, 128 MB–10 GB memory (CPU scales with memory).",
            "Triggers: API Gateway, ALB, S3, SQS, SNS, EventBridge, DynamoDB Streams, schedules and more.",
            "Execution role – the function's IAM permissions.",
            "Cold starts – initialise SDK clients outside the handler; use SnapStart or provisioned concurrency where latency matters.",
            "Graviton (arm64) functions are usually cheaper for the same work.",
        )
        takeaways(
            "Lambda = event-driven compute, pay per use, scales to zero.",
            "Keep functions small, stateless and idempotent.",
        )
    }
    lesson("api-dynamo", "APIs with API Gateway & DynamoDB", 10) {
        p("""A classic serverless backend: API Gateway receives HTTPS requests, invokes Lambda, and Lambda reads and writes DynamoDB. Define it all with AWS SAM.""")
        code("yaml", """
            Transform: AWS::Serverless-2016-10-31
            Resources:
              OrdersTable:
                Type: AWS::DynamoDB::Table
                Properties:
                  BillingMode: PAY_PER_REQUEST
                  AttributeDefinitions: [{ AttributeName: pk, AttributeType: S }]
                  KeySchema: [{ AttributeName: pk, KeyType: HASH }]
              CreateOrder:
                Type: AWS::Serverless::Function
                Properties:
                  Runtime: python3.12
                  Architectures: [arm64]
                  Handler: app.handler
                  Environment: { Variables: { TABLE: !Ref OrdersTable } }
                  Policies: [DynamoDBCrudPolicy: { TableName: !Ref OrdersTable }]
                  Events:
                    Api: { Type: HttpApi, Properties: { Path: /orders, Method: post } }
        """)
        code("bash", "sam build && sam deploy --guided\ncurl -X POST https://<api-id>.execute-api.eu-west-2.amazonaws.com/orders -d '{\"id\":\"o-1\",\"total\":42}'")
        bullets(
            "HTTP APIs are cheaper and simpler; REST APIs add usage plans, request validation and more features.",
            "Authorise with JWTs (Amazon Cognito or any OIDC provider) or IAM.",
            "DynamoDB: design keys around access patterns; items are limited to 400 KB.",
        )
        takeaways(
            "API Gateway + Lambda + DynamoDB = fully serverless API.",
            "SAM makes serverless IaC concise.",
        )
    }
    lesson("events", "Event-driven: SQS, SNS, EventBridge & Step Functions", 9) {
        table("Service", "Pattern", "Notes", rows = listOf(
            listOf("Amazon SQS", "Queue (point-to-point)", "Buffers work; Standard = at-least-once, FIFO = ordered"),
            listOf("Amazon SNS", "Pub/sub fan-out", "Push to SQS, Lambda, email, HTTPS"),
            listOf("Amazon EventBridge", "Event bus with rules", "Route AWS, SaaS and custom events; Scheduler for cron jobs"),
            listOf("AWS Step Functions", "Orchestration", "Workflows with retries, branching and error handling"),
            listOf("Kinesis Data Streams", "Ordered stream", "Real-time, replayable event streams"),
        ))
        bullets(
            "Visibility timeout should exceed the function timeout to avoid duplicate processing.",
            "Configure a dead-letter queue (or Lambda on-failure destination) for poison messages.",
            "Because delivery is at-least-once, make consumers idempotent.",
            "Use SNS → multiple SQS queues to fan out one event to several consumers.",
        )
        tip("Put an SQS queue between a spiky front end and a fragile backend – one of the simplest reliability wins on AWS.")
        takeaways(
            "SQS decouples and buffers; SNS fans out; EventBridge routes; Step Functions orchestrates.",
            "Always configure DLQs and idempotent consumers.",
        )
    }
    q("What is the maximum duration of a single Lambda invocation?", "1 minute", "5 minutes", "15 minutes", "1 hour", answer = 2,
        why = "Lambda functions can run for up to 15 minutes.")
    q("Which service routes events using rules on an event bus?", "Amazon SQS", "Amazon EventBridge", "Amazon Kinesis Firehose", "AWS Batch", answer = 1,
        why = "EventBridge matches events against rules and sends them to targets.")
    q("What should the SQS visibility timeout be relative to the consumer Lambda timeout?", "Shorter", "Equal or longer", "Exactly 30 seconds", "It doesn't matter", answer = 1,
        why = "Otherwise messages reappear while still being processed and get handled twice.")
    q("Which service orchestrates multi-step workflows with retries and branching?", "AWS Step Functions", "Amazon SNS", "Amazon SQS FIFO", "CloudFormation", answer = 0,
        why = "Step Functions coordinates workflows as state machines.")
    q("What is the maximum size of a DynamoDB item?", "64 KB", "400 KB", "4 MB", "1 GB", answer = 1,
        why = "DynamoDB items are limited to 400 KB.")
}

val architectureCourse = course(
    "architecture", "AWS Architecture & Cost Optimisation",
    "Design reliable, secure, cost-efficient systems with the AWS Well-Architected Framework.",
    Level.Advanced, Track.Architecture, Icons.Outlined.Architecture, Color(0xFF232F3E),
    listOf("Well-Architected", "HA & disaster recovery", "AWS cost tools"),
) {
    aws("AWS Well-Architected Tool", "Route 53", "Aurora Global Database", "S3 Cross-Region Replication", "AWS Backup", "AWS Elastic Disaster Recovery", "Cost Explorer", "AWS Budgets", "Compute Optimizer", "Savings Plans", "Trusted Advisor")
    exam("Solutions Architect – Associate & Professional")
    lesson("pillars", "The AWS Well-Architected Framework", 8) {
        p("""AWS's Well-Architected Framework is the checklist architects use to review designs. The free Well-Architected Tool in the console walks you through the questions and records risks.""")
        bullets(
            "Operational excellence – IaC, small reversible changes, observability, runbooks.",
            "Security – strong identity, traceability, defence in depth, data protection.",
            "Reliability – multi-AZ, automatic recovery, tested backups, quotas management.",
            "Performance efficiency – right resource types, serverless where possible, experiment often.",
            "Cost optimisation – pay only for what you need, measure and attribute spend.",
            "Sustainability – maximise utilisation, use managed services and Graviton.",
        )
        takeaways(
            "Six pillars – use them in every design review.",
            "Trade-offs between pillars are normal; document them in ADRs.",
        )
    }
    lesson("ha-dr", "High availability & disaster recovery on AWS", 10) {
        bullets(
            "RTO – how long you can be down. RPO – how much data you can lose.",
            "High availability = surviving an AZ failure: multi-AZ ALB, ASG/ECS across AZs, RDS Multi-AZ/Aurora.",
            "Disaster recovery = surviving a Region event or major data loss.",
        )
        table("AWS DR strategy", "RTO / RPO", "AWS building blocks", rows = listOf(
            listOf("Backup & restore", "Hours", "AWS Backup, S3 CRR, AMIs, IaC"),
            listOf("Pilot light", "Tens of minutes", "Replicated data + minimal core in 2nd Region"),
            listOf("Warm standby", "Minutes", "Scaled-down full stack running; Aurora Global Database"),
            listOf("Multi-site active/active", "Near zero", "Route 53 latency/failover, DynamoDB global tables"),
        ))
        bullets(
            "Route 53 health checks + failover records switch traffic between Regions.",
            "Test failovers with game days (and AWS Fault Injection Service) – an untested plan is a hope.",
            "Check service quotas in the DR Region before you need them.",
        )
        takeaways(
            "Multi-AZ for HA; multi-Region strategies for DR.",
            "Pick the cheapest strategy that meets RTO/RPO.",
        )
    }
    lesson("finops", "AWS cost optimisation & FinOps", 8) {
        table("Tool", "What it does", rows = listOf(
            listOf("Cost Explorer", "Visualise and group spend by service, account, tag"),
            listOf("AWS Budgets", "Alerts and actions on cost/usage thresholds"),
            listOf("Cost Anomaly Detection", "ML alerts for unusual spend"),
            listOf("Compute Optimizer", "Right-sizing for EC2, EBS, Lambda, ECS"),
            listOf("Trusted Advisor", "Idle resources and best-practice checks"),
            listOf("Cost & Usage Report / Data Exports", "Line-item data for Athena/QuickSight"),
        ))
        bullets(
            "Tag everything (owner, env, cost-centre) and activate cost allocation tags.",
            "Savings Plans for steady compute; Spot for flexible workloads; Graviton for better price-performance.",
            "Schedule dev/test to stop out of hours (EventBridge Scheduler + Lambda or Instance Scheduler).",
            "S3 lifecycle rules/Intelligent-Tiering; delete unattached EBS volumes, old snapshots, idle load balancers.",
            "Watch NAT Gateway data processing and cross-AZ/Region data transfer – common hidden costs. Use VPC gateway endpoints.",
        )
        tip("Set a budget alert on day one of every account, and review Cost Explorer weekly.")
        takeaways(
            "Visibility first (tags, Cost Explorer), then right-size, commit, schedule.",
            "Data transfer and idle resources are the usual surprises.",
        )
    }
    q("What does RPO measure?", "Maximum acceptable downtime", "Maximum acceptable data loss", "Cost of recovery", "Number of Regions", answer = 1,
        why = "Recovery Point Objective is how much data (time) you can afford to lose.")
    q("Which DR strategy keeps a scaled-down but fully functional copy running in another Region?", "Backup & restore", "Pilot light", "Warm standby", "Single-AZ", answer = 2,
        why = "Warm standby runs a smaller full stack that can scale up on failover.")
    q("Which tool recommends right-sizing for EC2 and Lambda?", "AWS Budgets", "Compute Optimizer", "CloudTrail", "AWS Artifact", answer = 1,
        why = "Compute Optimizer analyses utilisation and recommends optimal configurations.")
    q("Which Route 53 feature switches traffic to a secondary Region when the primary is unhealthy?", "Weighted routing", "Failover routing with health checks", "Geolocation routing", "Alias records only", answer = 1,
        why = "Failover records use health checks to direct traffic to the secondary.")
    q("Which is NOT a Well-Architected pillar?", "Reliability", "Sustainability", "Marketing", "Cost optimisation", answer = 2,
        why = "The pillars are operational excellence, security, reliability, performance efficiency, cost optimisation and sustainability.")
}
