package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.ui.graphics.Color

val cloudFundamentals = course(
    "fundamentals", "AWS Cloud Fundamentals",
    "How AWS works, how it's billed, and how to set up and use an account safely.",
    Level.Beginner, Track.Foundations, Icons.Outlined.Cloud, Color(0xFFFF9900),
    listOf("AWS service models", "Shared responsibility", "Regions & AZs", "AWS CLI"),
) {
    aws("EC2", "S3", "Lambda", "Elastic Beanstalk", "IAM Identity Center", "AWS CLI", "AWS Budgets", "AWS Organizations")
    exam("AWS Certified Cloud Practitioner")
    lesson("what-is-cloud", "What is AWS?", 6) {
        p("""Amazon Web Services (AWS) is the largest public cloud provider. It offers more than 200 services – compute, storage, databases, networking, analytics, machine learning and more – delivered on demand over the internet with pay-as-you-go pricing. Instead of buying servers, you call an API (or click in the console) and AWS provisions capacity in seconds.""")
        h("The six advantages of cloud (AWS's own framing)")
        bullets(
            "Trade fixed expense (CapEx) for variable expense (OpEx).",
            "Benefit from massive economies of scale – AWS's buying power lowers your prices.",
            "Stop guessing capacity – scale up and down with real demand.",
            "Increase speed and agility – new resources are minutes away.",
            "Stop spending money running and maintaining data centres.",
            "Go global in minutes by deploying to AWS Regions worldwide.",
        )
        h("Three ways to use AWS")
        bullets(
            "AWS Management Console – the web UI; great for learning and exploring.",
            "AWS CLI and SDKs – script and automate everything (Python boto3, JavaScript, Go, Java…).",
            "Infrastructure as Code – CloudFormation, CDK or Terraform define resources in files you version in Git.",
        )
        tip("A professional AWS engineer uses the console to explore, but builds everything real with code. You'll do the same in this path.")
        takeaways(
            "AWS = on-demand IT resources with pay-as-you-go pricing.",
            "Everything in AWS is an API call – console, CLI, SDK and IaC all use the same APIs.",
            "Elasticity and global reach are the core benefits.",
        )
    }
    lesson("service-models", "IaaS, PaaS, SaaS & serverless on AWS", 7) {
        p("""AWS services sit at different levels of abstraction. The more AWS manages, the less operational work you carry – and the less low-level control you have.""")
        table("Model", "You manage", "AWS examples",
            rows = listOf(
                listOf("IaaS", "OS, runtime, apps, data", "Amazon EC2, EBS, VPC"),
                listOf("PaaS", "Your app and data", "Elastic Beanstalk, RDS, ECS on Fargate"),
                listOf("Serverless / FaaS", "Function code only", "AWS Lambda, DynamoDB, API Gateway"),
                listOf("SaaS", "Your users and data", "Amazon WorkMail, Amazon Connect, QuickSight"),
            ))
        h("Choosing on AWS")
        bullets(
            "EC2 when you need full OS control, special agents or lift-and-shift of existing software.",
            "ECS on Fargate or Elastic Beanstalk to run apps/containers without patching servers.",
            "Lambda for event-driven or spiky workloads – pay only per request and duration.",
            "Managed databases (RDS, Aurora, DynamoDB) instead of databases you install on EC2.",
        )
        tip("A common AWS exam theme: prefer the most managed service that meets the requirements – it lowers operational overhead.")
        takeaways(
            "EC2 = IaaS; Beanstalk/Fargate/RDS = platform services; Lambda = serverless.",
            "More managed → less undifferentiated heavy lifting.",
        )
    }
    lesson("shared-responsibility", "The AWS shared responsibility model", 7) {
        p("""AWS describes security as shared: AWS is responsible for security OF the cloud; you are responsible for security IN the cloud.""")
        table("AWS (of the cloud)", "You (in the cloud)", rows = listOf(
            listOf("Physical data centres & staff", "IAM users, roles and policies"),
            listOf("Hardware, network, hypervisor", "Security groups and NACLs"),
            listOf("Managed service infrastructure", "Guest OS patching on EC2"),
            listOf("Global network backbone", "Data encryption choices & key policies"),
        ))
        h("How it shifts by service")
        bullets(
            "EC2 (IaaS): you patch the OS, configure the firewall and install agents.",
            "RDS: AWS patches the database engine and OS; you manage users, network access and backups settings.",
            "Lambda / S3 / DynamoDB: AWS runs all infrastructure; you control IAM, data and configuration.",
        )
        h("Deployment models")
        bullets(
            "Cloud-native – everything on AWS.",
            "Hybrid – AWS connected to on-premises via Site-to-Site VPN or Direct Connect; AWS Outposts brings AWS racks on-site.",
            "Multi-cloud – AWS alongside other providers.",
        )
        tip("Most AWS security incidents are customer misconfigurations: public S3 buckets, leaked access keys, overly broad IAM policies or security groups open to 0.0.0.0/0.")
        takeaways(
            "AWS secures the cloud; you secure what you put in it.",
            "The more managed the service, the smaller your share.",
            "IAM and data protection are always yours.",
        )
    }
    lesson("global-infra", "AWS Regions, Availability Zones & edge", 6) {
        bullets(
            "Region – a separate geographic area (e.g. eu-west-2 London, us-east-1 N. Virginia). Data stays in a Region unless you move it.",
            "Availability Zone (AZ) – one or more discrete data centres with independent power, cooling and networking. Regions have multiple AZs (typically three or more), linked by low-latency fibre.",
            "Local Zones & Wavelength – AWS infrastructure close to large cities or inside 5G networks for single-digit-millisecond latency.",
            "Edge locations – hundreds of points of presence used by CloudFront (CDN), Route 53 (DNS) and Global Accelerator.",
        )
        h("How to choose a Region")
        bullets(
            "Compliance & data residency requirements.",
            "Proximity to users (latency).",
            "Service availability – new services often launch in us-east-1 first.",
            "Pricing – the same instance can cost different amounts per Region.",
        )
        code("bash", """
            aws ec2 describe-regions --query 'Regions[].RegionName' --output table
            aws ec2 describe-availability-zones --region eu-west-2 \
              --query 'AvailabilityZones[].ZoneName'
        """)
        tip("Design for failure: run production in at least two AZs. Some services (S3, DynamoDB, Lambda) are multi-AZ by default; with EC2 and RDS you must choose it.")
        takeaways(
            "Region → multiple AZs → data centres.",
            "Multi-AZ is the baseline for high availability on AWS.",
            "Choose Regions by compliance, latency, services and cost.",
        )
    }
    lesson("aws-account", "Your AWS account, CLI & billing safety", 9) {
        p("""Set up your account the way professionals do before building anything. This is also what Project 3 asks you to automate.""")
        h("Secure the account")
        bullets(
            "Root user: enable MFA, delete any root access keys, and use root only for the few tasks that require it.",
            "Enable IAM Identity Center and create your own user with permission sets (AdministratorAccess for setup, ReadOnlyAccess day to day).",
            "For multiple environments use AWS Organizations: separate accounts for dev, staging and prod, governed by Service Control Policies (SCPs).",
        )
        h("Install and configure the AWS CLI (v2)")
        code("bash", """
            aws configure sso            # one-time: start URL, region, account, role
            aws sso login --profile dev  # get short-lived credentials
            aws sts get-caller-identity --profile dev
            export AWS_PROFILE=dev       # use it for the session
            aws s3 ls
        """)
        h("Never get a surprise bill")
        bullets(
            "Create an AWS Budget with email alerts (e.g. at 80% and 100% of a small monthly amount).",
            "Turn on Cost Anomaly Detection.",
            "Use the AWS Free Tier / credits where available, and tag resources so you know what to delete.",
            "Tear down lab resources (NAT gateways, load balancers, EKS clusters and RDS bill hourly).",
        )
        tip("Never create long-lived IAM user access keys for yourself. Identity Center gives the CLI short-lived credentials that expire automatically.")
        takeaways(
            "MFA on root, SSO (Identity Center) for daily access.",
            "aws configure sso + aws sso login = keyless CLI access.",
            "Budgets and anomaly detection on day one.",
        )
    }
    q("Which AWS service is an example of IaaS?", "Amazon EC2", "AWS Lambda", "Amazon WorkMail", "Amazon QuickSight", answer = 0,
        why = "EC2 provides virtual machines – you manage the OS and everything above it.")
    q("Under the shared responsibility model, who patches the guest OS on an EC2 instance?", "AWS", "The customer", "Nobody", "The hardware vendor", answer = 1,
        why = "On EC2 the guest OS is the customer's responsibility. On RDS or Lambda, AWS handles it.")
    q("What is an AWS Availability Zone?", "A CloudFront cache", "One or more isolated data centres within a Region", "A billing account", "A VPC subnet", answer = 1,
        why = "AZs are physically separate facilities in a Region with independent power and networking.")
    q("What's the recommended way to give the AWS CLI credentials for your own daily work?", "Root access keys", "A long-lived IAM user key in ~/.aws", "IAM Identity Center (aws configure sso)", "Hard-code keys in scripts", answer = 2,
        why = "Identity Center issues short-lived credentials, so nothing long-lived can leak.")
    q("Which service alerts you when spend exceeds a threshold you set?", "AWS Budgets", "Amazon Inspector", "AWS Config", "Amazon Macie", answer = 0,
        why = "AWS Budgets sends alerts on actual or forecasted cost and usage.")
    q("Which advantage of cloud lets you avoid buying servers for peak load?", "Stop guessing capacity", "Economies of scale", "Go global in minutes", "Variable expense", answer = 0,
        why = "Elastic scaling means you provision for actual demand, not a forecast peak.")
}

val linuxCourse = course(
    "linux", "Linux on Amazon EC2",
    "Command-line and scripting skills for running Linux servers on AWS.",
    Level.Beginner, Track.Foundations, Icons.Outlined.Terminal, Color(0xFF0F9D8A),
    listOf("Amazon Linux 2023", "Permissions", "systemd", "Bash + AWS CLI"),
) {
    aws("EC2", "Amazon Linux 2023", "Systems Manager (Session Manager, Run Command)", "EC2 user data", "CloudWatch agent")
    exam("AWS Certified Cloud Practitioner · AWS operations Associate exam")
    lesson("fs-perms", "Linux filesystem & permissions on EC2", 8) {
        p("""Most EC2 instances run Linux. Amazon Linux 2023 (AL2023) is AWS's own distribution: it uses dnf for packages, systemd for services and is tuned for EC2. Ubuntu and Red Hat are also common choices.""")
        h("Key locations")
        bullets(
            "/etc – configuration (e.g. /etc/nginx/nginx.conf)",
            "/var/log – logs; on AL2023 most service logs are in the systemd journal",
            "/home/ec2-user (AL2023) or /home/ubuntu – the default user's home",
            "/var/lib/cloud – cloud-init data, including your user-data script output",
        )
        h("Permissions")
        p("""Every file has an owner, group and read (4), write (2), execute (1) bits for owner, group and others.""")
        code("bash", """
            ls -l app.sh              # -rwxr-x--- 1 ec2-user web app.sh
            chmod 750 app.sh          # owner rwx, group r-x, others none
            sudo chown ec2-user:web app.sh
            sudo dnf install -y nginx # AL2023 package manager
            chmod 400 my-key.pem      # SSH refuses keys others can read
        """)
        tip("On AWS you rarely need SSH at all – Systems Manager Session Manager gives a shell through IAM, with no open port 22 and every session logged.")
        takeaways(
            "Amazon Linux 2023 uses dnf and systemd.",
            "Permissions = owner/group/other × read/write/execute.",
            "Prefer Session Manager over SSH keys.",
        )
    }
    lesson("processes", "Services, user data & Systems Manager", 8) {
        p("""Long-running software (web servers, agents) runs as systemd services. On EC2 you configure instances automatically at first boot with user data, and operate fleets with AWS Systems Manager.""")
        code("bash", """
            #!/bin/bash
            # EC2 user data – runs once as root at first boot
            dnf install -y nginx
            systemctl enable --now nginx
            echo "<h1>Hello from $(hostname -f)</h1>" > /usr/share/nginx/html/index.html
        """)
        code("bash", """
            systemctl status nginx
            journalctl -u nginx --since "10 min ago"
            ss -tlnp                       # what is listening?
            df -h && free -m               # disk and memory
            sudo cat /var/log/cloud-init-output.log   # did user data succeed?
        """)
        h("Systems Manager essentials")
        bullets(
            "Session Manager – browser/CLI shell with IAM auth and audit logging.",
            "Run Command – run a script on 1 or 1,000 instances by tag.",
            "Patch Manager – scheduled OS patching with compliance reports.",
            "Parameter Store – configuration and secrets for your instances.",
            "Instances need the SSM agent (pre-installed on AL2023) and an instance profile with AmazonSSMManagedInstanceCore.",
        )
        takeaways(
            "systemctl manages services; journalctl reads their logs.",
            "User data bootstraps instances automatically at first boot.",
            "Systems Manager operates fleets without SSH.",
        )
    }
    lesson("bash", "Bash scripting with the AWS CLI", 9) {
        p("""Bash + AWS CLI + jq is the quickest way to automate AWS tasks: reports, clean-ups, backups and bootstrap scripts.""")
        code("bash", """
            #!/usr/bin/env bash
            set -euo pipefail

            REGION=${'$'}{AWS_REGION:-eu-west-2}

            # List running instances that are missing an "owner" tag
            aws ec2 describe-instances --region "${'$'}REGION" \
              --filters Name=instance-state-name,Values=running \
              --query 'Reservations[].Instances[].{id:InstanceId,tags:Tags}' --output json |
            jq -r '.[] | select((.tags // []) | map(.Key) | index("owner") | not) | .id' |
            while read -r id; do
              echo "Untagged: ${'$'}id"
            done
        """)
        bullets(
            "--query uses JMESPath to filter output server-side of the CLI; jq handles complex JSON.",
            "--output table|json|text – use text or json in scripts, table for humans.",
            "set -euo pipefail stops on the first error; always quote \"\$VARS\".",
            "Use --dry-run on EC2 commands to test permissions without changing anything.",
        )
        tip("Run scripts from an instance or CI job with an IAM role – the CLI picks up temporary credentials automatically. No keys in scripts.")
        takeaways(
            "AWS CLI + --query + jq automates most daily tasks.",
            "Fail fast with set -euo pipefail.",
            "Use roles, not keys, for scripts.",
        )
    }
    q("Which package manager does Amazon Linux 2023 use?", "apt", "dnf", "pacman", "zypper", answer = 1,
        why = "AL2023 is Fedora-based and uses dnf.")
    q("What runs once as root when an EC2 instance first boots?", "Launch template tags", "User data", "Instance metadata", "AMI description", answer = 1,
        why = "User data scripts are executed by cloud-init at first boot.")
    q("How can you get a shell on an instance without opening port 22?", "EC2 Image Builder", "Systems Manager Session Manager", "AWS Config", "Elastic IP", answer = 1,
        why = "Session Manager connects via the SSM agent using IAM, with no inbound ports.")
    q("Which IAM managed policy lets an instance register with Systems Manager?", "AmazonS3ReadOnlyAccess", "AmazonSSMManagedInstanceCore", "AdministratorAccess", "CloudWatchLogsFullAccess", answer = 1,
        why = "AmazonSSMManagedInstanceCore grants the core permissions the SSM agent needs.")
    q("Which AWS CLI option filters output using JMESPath?", "--filter", "--query", "--select", "--jq", answer = 1,
        why = "--query applies a JMESPath expression to the response.")
}

val networkingCourse = course(
    "networking", "Amazon VPC Networking",
    "Design secure, well-structured networks with Amazon VPC, ELB and Route 53.",
    Level.Intermediate, Track.Infrastructure, Icons.Outlined.Hub, Color(0xFF8C4FFF),
    listOf("VPC & CIDR design", "Routing & gateways", "ELB", "Route 53"),
) {
    aws("Amazon VPC", "Internet Gateway", "NAT Gateway", "VPC endpoints", "Transit Gateway", "Elastic Load Balancing", "Route 53", "CloudFront")
    exam("AWS Certified Solutions Architect – Associate")
    lesson("cidr", "VPC CIDRs & subnet sizing", 9) {
        p("""A VPC needs an IPv4 CIDR block between /16 (65,536 addresses) and /28 (16 addresses). You carve it into subnets, and each subnet lives in exactly one Availability Zone.""")
        table("CIDR", "Addresses", "Usable in AWS", "Typical use",
            rows = listOf(
                listOf("/16", "65,536", "–", "Whole VPC"),
                listOf("/20", "4,096", "4,091", "Large subnet (EKS)"),
                listOf("/24", "256", "251", "Standard subnet"),
                listOf("/28", "16", "11", "Smallest subnet"),
            ))
        p("""AWS reserves 5 addresses in every subnet: the network address, the VPC router (.1), DNS (.2), one reserved for future use (.3) and the broadcast address. Use private RFC 1918 ranges (10.0.0.0/8, 172.16.0.0/12, 192.168.0.0/16).""")
        tip("Plan for growth and connectivity: never overlap CIDRs with other VPCs or on-premises networks you may connect later – overlapping VPCs cannot be peered. Amazon VPC IPAM can allocate ranges centrally.")
        takeaways(
            "VPC size: /16 to /28; subnets map to one AZ.",
            "AWS reserves 5 IPs per subnet.",
            "Avoid overlapping CIDRs across VPCs and on-prem.",
        )
    }
    lesson("vpc", "VPC components: gateways, routes & endpoints", 10) {
        bullets(
            "Internet Gateway (IGW) – attaches to the VPC; a subnet is public when its route table sends 0.0.0.0/0 to the IGW.",
            "NAT Gateway – lives in a public subnet; lets private subnets reach the internet outbound only. Deploy one per AZ for resilience (it is billed hourly + per GB).",
            "Route tables – associated with subnets; the most specific route wins.",
            "VPC endpoints – private access to AWS services without the internet: Gateway endpoints (S3, DynamoDB – free) and Interface endpoints/PrivateLink (most other services).",
            "VPC peering – connect two VPCs (non-transitive). Transit Gateway – hub that connects many VPCs and on-prem networks.",
            "Site-to-Site VPN / Direct Connect – hybrid connectivity to on-premises.",
        )
        h("Classic three-tier VPC")
        code("text", """
            VPC 10.0.0.0/16                  eu-west-2a          eu-west-2b
            public  (ALB, NAT GW)            10.0.0.0/24         10.0.1.0/24    0.0.0.0/0 → IGW
            app     (EC2 / ECS / EKS)        10.0.10.0/24        10.0.11.0/24   0.0.0.0/0 → NAT GW
            data    (RDS, ElastiCache)       10.0.20.0/24        10.0.21.0/24   local only
            + S3 gateway endpoint on app/data route tables
        """)
        code("bash", """
            aws ec2 create-vpc --cidr-block 10.0.0.0/16 \
              --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=prod}]'
            aws ec2 create-subnet --vpc-id vpc-0abc --cidr-block 10.0.10.0/24 \
              --availability-zone eu-west-2a
        """)
        tip("Turn on VPC Flow Logs (to CloudWatch Logs or S3) – they are the first place to look when traffic is mysteriously dropped.")
        takeaways(
            "Public = route to IGW; private = route to NAT; isolated = no internet route.",
            "Use gateway endpoints for S3/DynamoDB to save NAT costs.",
            "Transit Gateway scales VPC-to-VPC connectivity.",
        )
    }
    lesson("lb-dns", "Elastic Load Balancing & Route 53", 9) {
        table("Load balancer", "Layer", "Use it for", rows = listOf(
            listOf("Application LB (ALB)", "7 – HTTP/HTTPS", "Web apps, path/host routing, containers, Lambda targets"),
            listOf("Network LB (NLB)", "4 – TCP/UDP/TLS", "Extreme performance, static IPs, non-HTTP"),
            listOf("Gateway LB (GWLB)", "3", "Inserting firewall/inspection appliances"),
        ))
        bullets(
            "Target groups hold EC2 instances, IPs (ECS/EKS pods) or Lambda functions; health checks remove unhealthy targets.",
            "Terminate TLS on the ALB with a free certificate from AWS Certificate Manager (ACM).",
            "Attach AWS WAF to an ALB or CloudFront to block common web attacks.",
        )
        h("Amazon Route 53")
        p("""Route 53 is AWS's DNS service and domain registrar. Alias records point your domain (even the zone apex) at AWS resources like ALBs and CloudFront for free.""")
        table("Routing policy", "What it does", rows = listOf(
            listOf("Simple", "One record, one answer"),
            listOf("Weighted", "Split traffic by percentage (e.g. 90/10 canary)"),
            listOf("Latency", "Send users to the lowest-latency Region"),
            listOf("Failover", "Primary/secondary using health checks"),
            listOf("Geolocation / Geoproximity", "Route by user location"),
        ))
        tip("Lower the record TTL before a migration so changes take effect quickly; raise it again afterwards.")
        takeaways(
            "ALB for HTTP(S), NLB for TCP/UDP and static IPs.",
            "ACM provides free TLS certificates for ALB and CloudFront.",
            "Route 53 routing policies enable canaries and failover.",
        )
    }
    q("What is the largest IPv4 CIDR block you can assign to a VPC?", "/8", "/16", "/24", "/28", answer = 1,
        why = "VPC CIDR blocks range from /16 to /28.")
    q("How many IP addresses does AWS reserve in each subnet?", "2", "3", "5", "10", answer = 2,
        why = "AWS reserves the first four and the last address in every subnet.")
    q("Private instances need outbound internet access for updates. What do you use?", "Internet Gateway on the private route table", "NAT Gateway in a public subnet", "VPC peering", "Gateway Load Balancer", answer = 1,
        why = "A NAT gateway in a public subnet provides outbound-only internet access.")
    q("Which lets private subnets reach S3 without NAT or internet?", "Gateway VPC endpoint", "Elastic IP", "Transit Gateway", "Direct Connect", answer = 0,
        why = "Gateway endpoints for S3 and DynamoDB route privately and are free.")
    q("Which load balancer supports path-based routing?", "Network Load Balancer", "Application Load Balancer", "Gateway Load Balancer", "Classic Load Balancer", answer = 1,
        why = "The ALB operates at layer 7 and routes by path, host and headers.")
    q("Which Route 53 policy sends 10% of traffic to a new version?", "Simple", "Weighted", "Geolocation", "Multivalue", answer = 1,
        why = "Weighted routing splits traffic by assigned weights.")
}

val securityCourse = course(
    "security", "AWS IAM & Security",
    "Lock down AWS accounts: IAM, encryption, network security and threat detection.",
    Level.Intermediate, Track.Infrastructure, Icons.Outlined.Shield, Color(0xFFDD344C),
    listOf("IAM policies & roles", "KMS & Secrets Manager", "Security groups", "GuardDuty & CloudTrail"),
) {
    aws("IAM", "IAM Identity Center", "AWS Organizations (SCPs)", "KMS", "Secrets Manager", "ACM", "CloudTrail", "GuardDuty", "Security Hub", "AWS Config", "AWS WAF", "Shield")
    exam("Solutions Architect – Associate · Security – Specialty")
    lesson("iam", "IAM: users, roles & policies", 10) {
        p("""AWS Identity and Access Management (IAM) controls who (a principal) can do what (actions) on which resources, under which conditions. Every AWS API call is authorised by IAM.""")
        bullets(
            "Humans – sign in through IAM Identity Center (SSO) with permission sets; avoid long-lived IAM users.",
            "Workloads – use IAM roles: EC2 instance profiles, Lambda execution roles, ECS task roles, EKS Pod Identity. Roles issue temporary credentials via STS.",
            "Policies – JSON documents attached to identities (identity-based) or resources (resource-based, e.g. S3 bucket policies).",
            "Organizations SCPs – guardrails that cap what any identity in an account can do.",
        )
        code("json", """
            {
              "Version": "2012-10-17",
              "Statement": [{
                "Effect": "Allow",
                "Action": ["s3:GetObject", "s3:PutObject"],
                "Resource": "arn:aws:s3:::acme-reports/*",
                "Condition": { "Bool": { "aws:SecureTransport": "true" } }
              }]
            }
        """)
        h("Policy evaluation")
        bullets(
            "Everything is denied by default (implicit deny).",
            "An explicit Allow grants access…",
            "…but an explicit Deny anywhere (identity policy, resource policy, SCP, permission boundary) always wins.",
        )
        tip("Use IAM Access Analyzer to find resources shared outside your account and to generate least-privilege policies from CloudTrail activity.")
        takeaways(
            "Humans → Identity Center; workloads → roles.",
            "Explicit deny > allow > implicit deny.",
            "Least privilege: specific actions, specific resources, conditions.",
        )
    }
    lesson("encryption", "KMS, Secrets Manager & certificates", 8) {
        bullets(
            "AWS KMS – create and control encryption keys. Most services integrate with KMS for encryption at rest (S3, EBS, RDS, DynamoDB…).",
            "AWS managed keys are created for you; customer managed keys give you control of key policy, rotation and auditing.",
            "Envelope encryption – KMS protects a data key, the data key encrypts your data, so large data never leaves the service.",
            "S3 encrypts all new objects by default (SSE-S3); choose SSE-KMS when you need key-level access control and audit.",
            "AWS Certificate Manager (ACM) – free public TLS certificates for ALB, CloudFront and API Gateway, renewed automatically.",
        )
        h("Secrets")
        p("""Store database passwords and API keys in AWS Secrets Manager (with built-in rotation for RDS/Aurora) or Systems Manager Parameter Store SecureString. Applications fetch them at runtime using their IAM role.""")
        code("bash", """
            aws secretsmanager create-secret --name prod/app/db \
              --secret-string '{"username":"app","password":"CHANGE_ME"}'
            aws secretsmanager get-secret-value --secret-id prod/app/db \
              --query SecretString --output text
        """)
        takeaways(
            "KMS for keys, Secrets Manager for credentials, ACM for TLS certs.",
            "Encrypt at rest with KMS and in transit with TLS.",
            "Never store secrets in code, AMIs or container images.",
        )
    }
    lesson("netsec", "Network security & threat detection", 9) {
        table("Control", "Applies to", "Stateful?", "Rules", rows = listOf(
            listOf("Security group", "ENI / instance", "Yes", "Allow only"),
            listOf("Network ACL", "Subnet", "No", "Allow + deny, numbered order"),
            listOf("AWS WAF", "ALB, CloudFront, API GW", "–", "HTTP rules, rate limits"),
            listOf("Shield", "Edge / ELB", "–", "DDoS protection (Standard is free)"),
        ))
        bullets(
            "Reference security groups by ID (app-sg allows 8080 from alb-sg) instead of IP ranges.",
            "Never allow SSH/RDP from 0.0.0.0/0 – use Session Manager.",
        )
        h("Detect and audit")
        bullets(
            "CloudTrail – records every API call; create an organisation-wide trail to S3.",
            "GuardDuty – threat detection from CloudTrail, VPC Flow Logs and DNS logs.",
            "AWS Config – records resource configuration and checks compliance rules.",
            "Security Hub – aggregates findings and scores you against best-practice standards.",
            "Amazon Inspector – vulnerability scanning for EC2, ECR images and Lambda.",
        )
        tip("Zero trust on AWS: strong identity (Identity Center + MFA), least-privilege roles, private networking (endpoints), and verification of every request with logging.")
        takeaways(
            "Security groups: stateful, allow-only. NACLs: stateless, allow + deny.",
            "CloudTrail + GuardDuty + Config + Security Hub = detect & audit.",
        )
    }
    q("What is the best way for a Lambda function to access DynamoDB?", "Embed access keys in code", "An execution role with a scoped policy", "Root credentials", "A public table", answer = 1,
        why = "Lambda assumes its execution role and receives temporary credentials.")
    q("An identity policy allows s3:* but an SCP denies s3:DeleteBucket. Can the user delete a bucket?", "Yes", "No", "Only in us-east-1", "Only with MFA", answer = 1,
        why = "An explicit deny – including from an SCP – always overrides an allow.")
    q("Which service records every AWS API call for auditing?", "CloudWatch", "CloudTrail", "GuardDuty", "Inspector", answer = 1,
        why = "CloudTrail logs API activity across your account.")
    q("Security groups are…", "Stateless and subnet-level", "Stateful and attached to network interfaces", "Deny-only", "Only for IPv6", answer = 1,
        why = "Security groups are stateful and apply at the ENI/instance level.")
    q("Where should an application's database password be stored?", "In the AMI", "In AWS Secrets Manager", "In a public S3 object", "In the Git repository", answer = 1,
        why = "Secrets Manager encrypts, audits and can rotate credentials.")
    q("Which service provides free, auto-renewing TLS certificates for an ALB?", "KMS", "ACM", "IAM", "Shield", answer = 1,
        why = "AWS Certificate Manager issues and renews public certificates for integrated services.")
}

val computeStorageCourse = course(
    "compute-storage", "EC2, S3 & AWS Databases",
    "Choose and run the right AWS compute, storage and database services.",
    Level.Beginner, Track.Infrastructure, Icons.Outlined.Storage, Color(0xFF7AA116),
    listOf("EC2 & Auto Scaling", "S3, EBS & EFS", "RDS, Aurora & DynamoDB"),
) {
    aws("EC2", "EC2 Auto Scaling", "AMIs", "S3", "EBS", "EFS", "RDS", "Aurora", "DynamoDB", "ElastiCache", "AWS Backup")
    exam("Cloud Practitioner · Solutions Architect – Associate")
    lesson("vms", "Amazon EC2 & Auto Scaling", 9) {
        p("""Amazon EC2 provides virtual servers. You pick an AMI (image), an instance type, storage, a subnet, a security group and an IAM role (instance profile).""")
        table("Family", "Optimised for", "Examples", rows = listOf(
            listOf("General purpose", "Balanced", "t3/t4g, m7i, m7g"),
            listOf("Compute optimised", "CPU", "c7i, c7g"),
            listOf("Memory optimised", "RAM", "r7i, r7g, x2"),
            listOf("Accelerated", "GPU / ML", "g5, p5, inf2"),
            listOf("Storage optimised", "Local NVMe I/O", "i4i, d3"),
        ))
        p("""The 'g' suffix means AWS Graviton (ARM) processors, which usually offer better price-performance.""")
        h("Pricing options")
        table("Option", "Best for", "Saving vs On-Demand", rows = listOf(
            listOf("On-Demand", "Short-term, unpredictable", "–"),
            listOf("Savings Plans", "Steady usage, 1–3 yr commitment", "Large"),
            listOf("Reserved Instances", "Specific instance commitments", "Large"),
            listOf("Spot", "Fault-tolerant, flexible jobs", "Up to ~90%, can be interrupted"),
            listOf("Dedicated Hosts", "Licensing / compliance", "–"),
        ))
        h("Auto Scaling groups")
        p("""An Auto Scaling group (ASG) launches instances from a launch template across multiple AZs, keeps the desired count healthy, and scales with policies such as target tracking (e.g. keep average CPU at 50%).""")
        code("bash", """
            aws autoscaling create-auto-scaling-group --auto-scaling-group-name web \
              --launch-template LaunchTemplateName=web,Version='${'$'}Latest' \
              --min-size 2 --max-size 6 --desired-capacity 2 \
              --vpc-zone-identifier "subnet-aaa,subnet-bbb" \
              --target-group-arns arn:aws:elasticloadbalancing:...:targetgroup/web/123
        """)
        takeaways(
            "Right-size with the correct family; consider Graviton.",
            "Savings Plans for baseline, Spot for flexible work, On-Demand for the rest.",
            "ASGs give elasticity and self-healing across AZs.",
        )
    }
    lesson("storage", "S3, EBS & EFS", 8) {
        table("Service", "Type", "Use it for", rows = listOf(
            listOf("Amazon S3", "Object", "Static sites, backups, data lakes, logs – virtually unlimited"),
            listOf("Amazon EBS", "Block", "EC2 boot and data volumes (gp3, io2), in one AZ"),
            listOf("Amazon EFS", "File (NFS)", "Shared Linux file system across instances and AZs"),
            listOf("FSx", "File", "Windows (SMB), Lustre (HPC), NetApp ONTAP, OpenZFS"),
        ))
        h("S3 storage classes")
        table("Class", "When", rows = listOf(
            listOf("S3 Standard", "Frequently accessed data"),
            listOf("S3 Intelligent-Tiering", "Unknown or changing access – moves objects automatically"),
            listOf("S3 Standard-IA / One Zone-IA", "Infrequent access, millisecond retrieval"),
            listOf("Glacier Instant / Flexible / Deep Archive", "Archives, from milliseconds to hours to retrieve"),
        ))
        bullets(
            "S3 is designed for 11 nines (99.999999999%) of durability.",
            "Block Public Access is on by default for new buckets – keep it that way.",
            "Use versioning plus lifecycle rules to tier and expire objects automatically.",
            "Snapshot EBS volumes (or use AWS Backup) for point-in-time recovery.",
        )
        code("bash", """
            aws s3 mb s3://acme-logs-2026 --region eu-west-2
            aws s3 cp ./build s3://acme-logs-2026/site/ --recursive
            aws s3api put-bucket-versioning --bucket acme-logs-2026 \
              --versioning-configuration Status=Enabled
        """)
        takeaways(
            "S3 = objects, EBS = disks for one instance, EFS = shared files.",
            "Pick S3 classes by access pattern; automate with lifecycle rules.",
        )
    }
    lesson("databases", "RDS, Aurora, DynamoDB & ElastiCache", 8) {
        table("Service", "Type", "Strengths", rows = listOf(
            listOf("Amazon RDS", "Relational", "Managed PostgreSQL, MySQL, MariaDB, Oracle, SQL Server"),
            listOf("Amazon Aurora", "Relational", "MySQL/PostgreSQL-compatible, storage replicated 6 ways across 3 AZs, fast failover"),
            listOf("Amazon DynamoDB", "Key-value / document", "Serverless, single-digit-ms at any scale, global tables"),
            listOf("Amazon ElastiCache", "In-memory", "Redis/Valkey or Memcached caching and sessions"),
            listOf("Amazon Redshift", "Warehouse", "Analytics over large datasets"),
        ))
        h("High availability & scaling")
        bullets(
            "RDS Multi-AZ – synchronous standby in another AZ with automatic failover.",
            "Read replicas – asynchronous copies to scale reads (also cross-Region).",
            "Automated backups + point-in-time restore; manual snapshots for long-term copies.",
            "DynamoDB: design partition keys for even access; on-demand capacity for unpredictable traffic.",
        )
        tip("Default to the most managed option: Aurora or RDS rather than databases on EC2, and DynamoDB for serverless apps with known access patterns.")
        takeaways(
            "Multi-AZ = availability; read replicas = read scaling.",
            "Aurora for high-performance relational; DynamoDB for massive-scale key-value.",
        )
    }
    q("Which EC2 option can be interrupted by AWS but saves up to ~90%?", "On-Demand", "Savings Plans", "Spot Instances", "Dedicated Hosts", answer = 2,
        why = "Spot uses spare capacity and can be reclaimed with a two-minute warning.")
    q("Which storage is best for a shared file system mounted by many Linux instances across AZs?", "EBS", "EFS", "Instance store", "S3 Glacier", answer = 1,
        why = "EFS is a managed NFS file system accessible from multiple AZs.")
    q("You don't know how often objects will be accessed. Which S3 class fits?", "S3 Standard", "S3 Intelligent-Tiering", "Glacier Deep Archive", "One Zone-IA", answer = 1,
        why = "Intelligent-Tiering automatically moves objects between access tiers.")
    q("What does RDS Multi-AZ provide?", "Read scaling", "A synchronous standby with automatic failover", "Cross-Region analytics", "Lower cost", answer = 1,
        why = "Multi-AZ is for availability; read replicas are for read scaling.")
    q("Which database is serverless and offers single-digit-millisecond performance at any scale?", "Amazon RDS for MySQL", "Amazon DynamoDB", "Amazon Redshift", "Amazon Neptune", answer = 1,
        why = "DynamoDB is a fully managed, serverless key-value and document database.")
}
