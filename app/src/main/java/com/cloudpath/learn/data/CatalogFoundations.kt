package com.cloudpath.learn.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Cloud
import androidx.compose.material.icons.outlined.Hub
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Terminal
import androidx.compose.ui.graphics.Color

/*
 * Source lessons reused by the 16 modules. Each lesson teaches AWS, Microsoft Azure and
 * Google Cloud side by side. Lesson ids are stable – they are progress keys.
 */

val cloudFundamentals = course(
    "fundamentals", "Cloud Fundamentals",
    "How the major clouds work, how they're billed, and how to set up accounts safely.",
    Level.Beginner, Track.Foundations, Icons.Outlined.Cloud, Color(0xFF2F6FED),
    listOf("Service models", "Shared responsibility", "Regions & zones", "Cloud CLIs"),
) {
    lesson("what-is-cloud", "What the cloud providers offer", 7) {
        p("""AWS, Microsoft Azure and Google Cloud each offer hundreds of on-demand services – compute, storage, databases, networking, analytics and AI – delivered over the internet with pay-as-you-go pricing. You call an API (or click in a web console) and capacity appears in seconds.""")
        h("Shared benefits")
        bullets(
            "Variable expense instead of up-front hardware purchases.",
            "Elasticity – scale up and down with real demand instead of guessing capacity.",
            "Speed – new environments in minutes.",
            "Global reach – deploy to regions worldwide.",
            "Economies of scale – the providers' size lowers unit prices.",
        )
        h("Where each provider stands out")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Known for", "Widest service range, mature ecosystem", "Microsoft integration (Entra ID, Windows, SQL Server, Microsoft 365)", "Data analytics, Kubernetes, AI, global network"),
            listOf("Web console", "AWS Management Console", "Azure portal", "Google Cloud console"),
            listOf("CLI", "aws", "az", "gcloud"),
            listOf("Native IaC", "CloudFormation / CDK", "Bicep / ARM", "Infrastructure Manager (Terraform)"),
        ))
        h("Three ways to work – on every cloud")
        bullets(
            "Console – the web UI; ideal for learning and exploring.",
            "CLI and SDKs – script and automate everything.",
            "Infrastructure as code – define resources in files you review and version in Git.",
        )
        code("bash", """
            aws ec2 describe-regions --output table      # AWS
            az account list-locations --output table      # Azure
            gcloud compute regions list                   # Google Cloud
        """)
        tip("Every action on every cloud is an API call. Consoles, CLIs and IaC tools all use the same APIs – which is why automation is always possible.")
        takeaways(
            "All three provide on-demand, metered IT services with the same core building blocks.",
            "Learn the console to explore, the CLI to automate and IaC to build for real.",
        )
    }
    lesson("service-models", "IaaS, PaaS, SaaS & serverless", 8) {
        p("""Cloud services sit at different levels of abstraction. The more the provider manages, the less operational work you carry – and the less low-level control you have.""")
        table("Model", "You manage", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("IaaS", "OS, runtime, app, data", "EC2", "Virtual Machines", "Compute Engine"),
            listOf("PaaS", "App and data", "Elastic Beanstalk", "App Service", "App Engine"),
            listOf("Containers (serverless)", "Container image", "ECS on Fargate", "Container Apps", "Cloud Run"),
            listOf("Functions (FaaS)", "Function code", "Lambda", "Azure Functions", "Cloud Run functions"),
            listOf("SaaS", "Users and data", "Amazon WorkMail", "Microsoft 365", "Google Workspace"),
        ))
        h("Choosing a model")
        bullets(
            "VMs when you need full OS control, special agents or lift-and-shift of existing software.",
            "PaaS or serverless containers to ship code without patching servers – a strong default for web apps on any cloud.",
            "Functions for event-driven or spiky workloads billed per request.",
            "Managed databases (RDS, Azure SQL, Cloud SQL) rather than installing databases on VMs.",
            "SaaS when the capability isn't your differentiator (email, CRM).",
        )
        tip("Certification exams on all three clouds reward the same instinct: choose the most managed service that meets the requirements.")
        takeaways(
            "Every cloud offers the full ladder from VMs to SaaS.",
            "More managed = less operational overhead, less low-level control.",
        )
    }
    lesson("shared-responsibility", "The shared responsibility model", 7) {
        p("""All three providers use the same model: the provider secures the cloud itself; you secure what you put in it and how you configure it.""")
        table("Provider secures", "You secure", rows = listOf(
            listOf("Data centres, staff, physical access", "Identities, roles and permissions"),
            listOf("Hardware, network, hypervisor", "Firewall rules and network exposure"),
            listOf("Managed service infrastructure", "Guest OS patching on VMs"),
            listOf("Global backbone", "Your data, encryption choices and keys"),
        ))
        h("How it shifts by service")
        bullets(
            "VMs (EC2, Azure VMs, Compute Engine): you patch the OS, configure the firewall and install agents.",
            "Managed databases (RDS, Azure SQL Database, Cloud SQL): the provider patches the engine and OS; you manage users, network access and backup settings.",
            "Serverless (Lambda/Functions/Cloud Run, S3/Blob/Cloud Storage): the provider runs all infrastructure; you control identity, data and configuration.",
            "SaaS: you manage users, access and data.",
        )
        h("Each provider's wording")
        bullets(
            "AWS: security OF the cloud (AWS) vs security IN the cloud (customer).",
            "Microsoft: responsibility shifts from you to Microsoft as you move from on-premises → IaaS → PaaS → SaaS; information, devices and accounts are always yours.",
            "Google: 'shared fate' – Google adds secure defaults, blueprints and guidance on top of shared responsibility.",
        )
        tip("Most cloud breaches on every platform are customer misconfigurations: public buckets, leaked keys, overly broad roles or firewalls open to the internet.")
        takeaways(
            "Provider secures the platform; you secure identities, data and configuration.",
            "The more managed the service, the smaller your share – but identity and data are always yours.",
        )
    }
    lesson("global-infra", "Regions, zones & the edge", 7) {
        p("""Every provider organises infrastructure into regions (geographic areas) that contain multiple isolated zones (one or more data centres with independent power, cooling and networking), plus an edge network close to users.""")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Geography", "Region (e.g. eu-west-2)", "Region (e.g. uksouth)", "Region (e.g. europe-west2)"),
            listOf("Isolated location", "Availability Zone (eu-west-2a)", "Availability zone (zone 1, 2, 3)", "Zone (europe-west2-a)"),
            listOf("Extras", "Local Zones, Wavelength", "Region pairs, Extended Zones", "Dual- and multi-regions for storage"),
            listOf("Edge", "CloudFront / Route 53 PoPs", "Front Door / CDN PoPs", "Google edge PoPs and private backbone"),
        ))
        h("How they differ")
        bullets(
            "Azure pairs many regions for staged platform updates and geo-redundant storage replication.",
            "Google resources are explicitly zonal, regional or global – a VPC network, for example, is global.",
            "AWS zone names are mapped per account (your eu-west-2a may not be someone else's), so use zone IDs when coordinating across accounts.",
        )
        h("Choosing a region")
        bullets("Compliance and data residency", "Latency to users", "Service availability – not every service is in every region", "Price – varies by region")
        code("bash", """
            aws ec2 describe-availability-zones --region eu-west-2 --output table
            az account list-locations --query "[?name=='uksouth']" --output table
            gcloud compute zones list --filter="region:europe-west2"
        """)
        tip("Design for failure: run production in at least two zones. Some services are zone-redundant by default (object storage, many serverless services); with VMs and many databases you must choose it.")
        takeaways(
            "Region → zones → data centres, on all three clouds.",
            "Multi-zone is the baseline for high availability everywhere.",
        )
    }
    lesson("aws-account", "Cloud accounts, CLIs & billing safety", 10) {
        p("""Before building anything, set up secure access and spending protection. The steps are the same on every cloud; only the names differ.""")
        h("1. Protect the most powerful identities")
        bullets(
            "AWS: enable MFA on the root user, delete any root access keys and use root only for the few tasks that require it.",
            "Azure: protect Global Administrator and subscription Owner accounts with MFA and Privileged Identity Management (just-in-time elevation).",
            "Google Cloud: protect super administrators and Organization Administrators with 2-Step Verification and keep their number small.",
        )
        h("2. Use single sign-on for daily work")
        bullets(
            "AWS: IAM Identity Center with permission sets.",
            "Azure: Microsoft Entra ID accounts with role assignments.",
            "Google Cloud: Cloud Identity / Google Workspace accounts (or Workforce Identity Federation) with IAM roles.",
        )
        h("3. Install and sign in to the CLIs")
        code("bash", """
            # AWS – short-lived SSO credentials
            aws configure sso
            aws sso login --profile dev && aws sts get-caller-identity --profile dev

            # Azure
            az login
            az account set --subscription "<SUBSCRIPTION_ID>" && az account show

            # Google Cloud
            gcloud auth login
            gcloud config set project <PROJECT_ID> && gcloud config list
        """)
        h("4. Never get a surprise bill")
        bullets(
            "Create a budget with alerts: AWS Budgets, Azure Cost Management budgets, Google Cloud Billing budgets.",
            "Turn on anomaly alerts: AWS Cost Anomaly Detection, Azure cost anomaly alerts, Google Cloud cost anomaly detection.",
            "Use free tiers and trial credits deliberately, tag/label everything, and delete lab resources – NAT gateways, load balancers, Kubernetes clusters and databases bill hourly.",
        )
        tip("Never create long-lived access keys for yourself. aws sso login, az login and gcloud auth login all give short-lived credentials.")
        takeaways(
            "Lock down the top-level admins first.",
            "Use SSO and the CLIs' interactive login – no stored keys.",
            "Budgets and anomaly alerts on day one, on every cloud.",
        )
    }
    q("Which list contains only IaaS virtual machine services?", "EC2, Azure Virtual Machines, Compute Engine", "Lambda, Azure Functions, Cloud Run functions", "S3, Blob Storage, Cloud Storage", "Microsoft 365, Google Workspace, WorkMail", answer = 0,
        why = "EC2, Azure VMs and Compute Engine are the IaaS VM services of the three clouds.")
    q("On a cloud virtual machine, who patches the guest operating system?", "The cloud provider", "The customer", "Nobody", "The hardware vendor", answer = 1,
        why = "On IaaS VMs the guest OS is the customer's responsibility on all three clouds.")
    q("What do AWS, Azure and Google Cloud call isolated locations within a region?", "Edge PoPs", "Availability Zones / availability zones / zones", "Projects", "Subnets", answer = 1,
        why = "Each region contains multiple isolated zones with independent power and networking.")
    q("What's the recommended way to get CLI credentials for your own daily work?", "Root or owner access keys", "Long-lived keys in a config file", "Interactive SSO login (aws sso login, az login, gcloud auth login)", "Hard-coded keys in scripts", answer = 2,
        why = "Interactive login issues short-lived credentials, so nothing long-lived can leak.")
    q("Which features alert you when spending passes a threshold?", "AWS Budgets, Azure Cost Management budgets, Cloud Billing budgets", "CloudTrail, Activity Log, Audit Logs", "IAM, Entra ID, Cloud IAM", "S3, Blob, Cloud Storage", answer = 0,
        why = "Each provider's budgets feature sends alerts on actual or forecast spend.")
    q("Which cloud benefit lets you avoid buying servers for peak load?", "Stop guessing capacity (elasticity)", "Economies of scale", "Global reach", "Shared responsibility", answer = 0,
        why = "Elastic scaling means you provision for actual demand.")
}

val linuxCourse = course(
    "linux", "Linux on Cloud VMs",
    "Command-line and scripting skills for running Linux servers on any cloud.",
    Level.Beginner, Track.Foundations, Icons.Outlined.Terminal, Color(0xFF0F9D8A),
    listOf("Linux filesystem", "Permissions", "systemd", "Bash + cloud CLIs"),
) {
    lesson("fs-perms", "Linux filesystem & permissions on cloud VMs", 9) {
        p("""Most cloud VMs and nearly all containers run Linux. The skills are identical on every cloud; only the images and default users differ.""")
        table("", "AWS EC2", "Azure VMs", "Google Compute Engine", rows = listOf(
            listOf("Provider-tuned distro", "Amazon Linux 2023 (dnf)", "Azure Linux (mainly container hosts)", "Container-Optimized OS (containers only)"),
            listOf("Common general images", "Ubuntu, RHEL, Debian", "Ubuntu, RHEL, Debian", "Debian, Ubuntu, RHEL, Rocky"),
            listOf("Default login user", "ec2-user / ubuntu", "The admin user you choose", "Your user via OS Login or SSH keys in metadata"),
        ))
        h("Key locations")
        bullets(
            "/etc – configuration (e.g. /etc/nginx/nginx.conf)",
            "/var/log – logs (many services log to the systemd journal instead)",
            "/home/<user> – home directories",
            "/var/lib/cloud – cloud-init data on EC2 and Azure (and many Google images) including your startup script output",
        )
        h("Permissions")
        p("""Every file has an owner, group and read (4), write (2) and execute (1) bits for owner, group and others.""")
        code("bash", """
            ls -l app.sh               # -rwxr-x--- 1 deploy web app.sh
            chmod 750 app.sh           # owner rwx, group r-x, others none
            sudo chown deploy:web app.sh
            sudo apt-get install -y nginx   # Debian/Ubuntu  (dnf on Amazon Linux/RHEL)
            chmod 400 my-key.pem       # SSH refuses private keys others can read
        """)
        h("Shell access without open SSH ports")
        bullets(
            "AWS: Systems Manager Session Manager (IAM-controlled, logged).",
            "Azure: Azure Bastion, or Microsoft Entra ID login for Linux VMs.",
            "Google Cloud: Identity-Aware Proxy (IAP) TCP forwarding with OS Login.",
        )
        code("bash", """
            aws ssm start-session --target i-0abc123def456
            az network bastion ssh -n bastion-lab -g rg-lab-01 --target-resource-id <VM_ID> --auth-type AAD
            gcloud compute ssh vm-web --zone europe-west2-a --tunnel-through-iap
        """)
        takeaways(
            "Linux skills are portable across all clouds.",
            "Permissions = owner/group/other × read/write/execute.",
            "Prefer Session Manager, Bastion or IAP over SSH exposed to the internet.",
        )
    }
    lesson("processes", "Services, startup scripts & fleet management", 9) {
        p("""Long-running software runs as systemd services. On every cloud you configure VMs automatically at first boot with a startup script, and manage fleets with the provider's operations service.""")
        code("bash", """
            #!/bin/bash
            # Works as EC2 user data, Azure custom data (cloud-init) or a Google startup script
            apt-get update && apt-get install -y nginx
            systemctl enable --now nginx
            echo "<h1>Hello from $(hostname)</h1>" > /var/www/html/index.html
        """)
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Boot script", "User data (runs at first boot)", "Custom data via cloud-init (first boot) / Custom Script Extension", "startup-script metadata (runs every boot)"),
            listOf("Pass it at creation", "aws ec2 run-instances --user-data file://init.sh", "az vm create --custom-data init.sh", "gcloud compute instances create --metadata-from-file=startup-script=init.sh"),
            listOf("Fleet operations", "Systems Manager (Run Command, Patch Manager)", "Azure Update Manager, Run Command, Automation", "VM Manager (OS Config, patch jobs)"),
            listOf("Agent", "SSM agent", "Azure VM agent (+ Azure Monitor Agent)", "Guest agent (+ Ops Agent)"),
        ))
        code("bash", """
            systemctl status nginx
            journalctl -u nginx --since "10 min ago"
            ss -tlnp                         # what is listening?
            df -h && free -m                 # disk and memory
            sudo cat /var/log/cloud-init-output.log   # did the boot script work? (cloud-init images)
        """)
        tip("Remember the behaviour difference: Google startup scripts run on every boot, so make them idempotent; EC2 user data and Azure custom data run on first boot by default.")
        takeaways(
            "systemctl manages services; journalctl reads their logs.",
            "Bootstrap VMs with user data, custom data or startup scripts.",
            "Use the provider's fleet tools to patch and run commands at scale.",
        )
    }
    lesson("bash", "Bash scripting with the aws, az & gcloud CLIs", 10) {
        p("""Bash plus a cloud CLI plus jq is the fastest way to automate cloud tasks: reports, clean-ups, backups and checks. Each CLI can output JSON and filter results.""")
        table("", "aws", "az", "gcloud", rows = listOf(
            listOf("Filter output", "--query (JMESPath)", "--query (JMESPath)", "--filter and --format"),
            listOf("Output formats", "json, text, table, yaml", "json, tsv, table, yaml", "json, text, table, yaml, csv"),
            listOf("Default scope", "AWS_PROFILE / AWS_REGION", "az account set --subscription", "gcloud config set project / region"),
        ))
        h("The same report on three clouds: running VMs")
        code("bash", """
            #!/usr/bin/env bash
            set -euo pipefail

            echo "AWS:"
            aws ec2 describe-instances --filters Name=instance-state-name,Values=running \
              --query 'Reservations[].Instances[].[InstanceId,InstanceType]' --output text

            echo "Azure:"
            az vm list -d --query "[?powerState=='VM running'].[name,hardwareProfile.vmSize]" --output tsv

            echo "Google Cloud:"
            gcloud compute instances list --filter="status=RUNNING" --format="value(name,machineType.basename())"
        """)
        bullets(
            "set -euo pipefail stops at the first error; always quote \"\$VARIABLES\".",
            "Output JSON and pipe to jq for complex processing on any CLI.",
            "Run scripts with a workload identity (IAM role, managed identity, service account) – the CLIs pick up credentials automatically.",
            "Preview destructive commands: aws --dry-run (EC2), az what-if for deployments, gcloud --quiet only after testing.",
        )
        tip("All three CLIs are pre-installed and pre-authenticated in the browser shells: AWS CloudShell, Azure Cloud Shell and Google Cloud Shell – perfect for practice.")
        takeaways(
            "aws and az filter with JMESPath (--query); gcloud uses --filter/--format.",
            "Fail fast with set -euo pipefail and use workload identities, not keys.",
        )
    }
    q("Which statement about Linux skills in the cloud is true?", "Each cloud needs a different Linux skill set", "Core Linux skills transfer across AWS, Azure and Google Cloud", "Cloud VMs don't run Linux", "Only containers use Linux", answer = 1,
        why = "The OS is the same; only images, default users and agents differ.")
    q("What runs a script automatically when a cloud VM boots?", "Instance tags", "User data / custom data / startup-script metadata", "A firewall rule", "The VM's DNS name", answer = 1,
        why = "EC2 user data, Azure custom data (cloud-init) and Google startup scripts bootstrap VMs.")
    q("How can you get a shell on a VM without exposing SSH to the internet?", "Open port 22 to 0.0.0.0/0", "Session Manager, Azure Bastion or IAP TCP forwarding", "Give the VM a public IP", "Disable the firewall", answer = 1,
        why = "Each cloud offers identity-controlled shell access without open inbound ports.")
    q("Which boot script runs on every boot by default?", "EC2 user data", "Azure custom data", "Google Cloud startup-script metadata", "None of them", answer = 2,
        why = "Google startup scripts run on each boot; EC2 user data and Azure custom data run on first boot by default.")
    q("Which CLI uses --filter and --format rather than --query to shape output?", "aws", "az", "gcloud", "kubectl", answer = 2,
        why = "aws and az use JMESPath --query; gcloud uses --filter and --format.")
}

val networkingCourse = course(
    "networking", "Cloud Networking",
    "Design secure virtual networks with load balancing and DNS on any cloud.",
    Level.Intermediate, Track.Infrastructure, Icons.Outlined.Hub, Color(0xFF8C4FFF),
    listOf("CIDR design", "VPC / VNet", "Load balancing", "DNS"),
) {
    lesson("cidr", "IP addressing, CIDR & subnet sizing", 9) {
        p("""Every resource in a cloud network gets an IP address. CIDR notation describes a block of addresses: the number after the slash is how many leading bits are fixed. Smaller suffix = bigger block.""")
        table("CIDR", "Addresses", "Typical use", rows = listOf(
            listOf("/16", "65,536", "Whole network"),
            listOf("/20", "4,096", "Large subnet (Kubernetes)"),
            listOf("/24", "256", "Standard subnet"),
            listOf("/28", "16", "Small subnet"),
        ))
        h("Platform rules")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Network address space", "VPC: /16 to /28", "VNet: one or more address spaces", "VPC has no range; each subnet has its own"),
            listOf("Subnet scope", "One Availability Zone", "Whole region", "Whole region"),
            listOf("Reserved per subnet", "5 addresses", "5 addresses", "4 addresses"),
            listOf("Resize a subnet", "No – recreate it", "Only when it has no resources", "Yes – expand the primary range"),
        ))
        p("""Use private RFC 1918 ranges inside cloud networks: 10.0.0.0/8, 172.16.0.0/12 and 192.168.0.0/16.""")
        tip("Plan address space centrally (AWS VPC IPAM, Azure Virtual Network Manager IPAM, or a simple spreadsheet) and never overlap ranges you may connect later – overlapping networks can't be peered.")
        takeaways(
            "Smaller suffix = larger network.",
            "AWS subnets are zonal; Azure and Google subnets are regional.",
            "AWS and Azure reserve 5 IPs per subnet; Google reserves 4.",
        )
    }
    lesson("vpc", "Virtual networks, routing & gateways", 11) {
        p("""A virtual network is your isolated private network in the cloud: AWS VPC, Azure Virtual Network (VNet) and Google Cloud VPC. You divide it into subnets and control traffic with routes and firewall rules.""")
        table("Component", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Network", "VPC (regional)", "VNet (regional)", "VPC (global)"),
            listOf("Internet access", "Internet Gateway + route 0.0.0.0/0", "Default system routes to the internet", "Default internet gateway route"),
            listOf("Outbound-only for private", "NAT Gateway (per AZ)", "Azure NAT Gateway", "Cloud NAT (on a Cloud Router)"),
            listOf("Custom routes", "Route tables per subnet", "Route tables (UDRs) per subnet", "Routes on the VPC (by tag/priority)"),
            listOf("Private access to cloud services", "Gateway & interface endpoints", "Private endpoints / service endpoints", "Private Google Access / Private Service Connect"),
            listOf("Flow logs", "VPC Flow Logs", "VNet flow logs", "VPC Flow Logs"),
        ))
        h("A three-tier network on each cloud")
        code("bash", """
            # AWS – VPC plus one subnet per tier per AZ
            aws ec2 create-vpc --cidr-block 10.0.0.0/16
            aws ec2 create-subnet --vpc-id <VPC_ID> --cidr-block 10.0.10.0/24 --availability-zone eu-west-2a

            # Azure – VNet with regional subnets
            az network vnet create -g rg-lab -n vnet-prod --address-prefix 10.0.0.0/16 \
              --subnet-name app --subnet-prefixes 10.0.10.0/24

            # Google Cloud – global VPC, regional subnets
            gcloud compute networks create vpc-prod --subnet-mode=custom
            gcloud compute networks subnets create app --network=vpc-prod \
              --region=europe-west2 --range=10.0.10.0/24
        """)
        h("Behaviour that differs")
        bullets(
            "AWS: a subnet is 'public' only if its route table points 0.0.0.0/0 at an Internet Gateway; otherwise private.",
            "Azure: VMs historically got default outbound internet access; Microsoft is retiring this for new networks in favour of explicit NAT Gateway or load-balancer outbound rules – plan explicit outbound.",
            "Google Cloud: VMs without external IPs need Cloud NAT for outbound internet and Private Google Access to reach Google APIs.",
        )
        tip("Keep application and data tiers private on every cloud; expose only load balancers. Turn on flow logs – they're the first place to look when traffic is mysteriously dropped.")
        takeaways(
            "VPC ≈ VNet ≈ VPC, but Google's is global.",
            "Outbound-only access: NAT Gateway, Azure NAT Gateway, Cloud NAT.",
            "Private endpoints keep traffic to cloud services off the internet.",
        )
    }
    lesson("lb-dns", "Load balancing & DNS", 10) {
        table("Need", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("HTTP(S) / layer 7, regional", "Application Load Balancer", "Application Gateway", "Regional Application Load Balancer"),
            listOf("HTTP(S) global", "CloudFront + ALBs / Global Accelerator", "Front Door", "Global external Application Load Balancer"),
            listOf("TCP/UDP / layer 4", "Network Load Balancer", "Azure Load Balancer", "Network Load Balancer (passthrough or proxy)"),
            listOf("Free managed TLS certificates", "AWS Certificate Manager", "App Service / Front Door managed certificates", "Google-managed certificates (Certificate Manager)"),
            listOf("Web application firewall", "AWS WAF", "Azure WAF", "Cloud Armor"),
        ))
        bullets(
            "Health checks remove unhealthy targets automatically on every platform.",
            "Google's global load balancer gives one anycast IP for all regions; on Azure the global L7 service is Front Door; on AWS you combine regional ALBs with Route 53 or Global Accelerator.",
        )
        h("DNS")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Managed DNS", "Route 53", "Azure DNS", "Cloud DNS"),
            listOf("Traffic routing policies", "Route 53: weighted, latency, failover, geolocation", "Traffic Manager: priority, weighted, performance, geographic", "Cloud DNS routing policies: weighted round robin, geolocation, failover"),
            listOf("Private DNS", "Route 53 private hosted zones", "Azure Private DNS zones", "Cloud DNS private zones"),
        ))
        code("bash", """
            aws route53 list-hosted-zones
            az network dns zone list --output table
            gcloud dns managed-zones list
        """)
        tip("Lower DNS TTLs before a migration so changes take effect quickly; raise them again afterwards.")
        takeaways(
            "L7 for web apps, L4 for TCP/UDP – each cloud has both.",
            "Google's global LB and Azure Front Door work across regions natively.",
            "DNS-based routing: Route 53 policies, Azure Traffic Manager, Cloud DNS routing policies.",
        )
    }
    q("How many IP addresses are in a /24?", "16", "256", "1,024", "65,536", answer = 1,
        why = "32 − 24 = 8 host bits; 2^8 = 256.")
    q("How many addresses does Google Cloud reserve in each subnet, compared with AWS and Azure?", "4 (AWS and Azure reserve 5)", "5 (AWS and Azure reserve 4)", "None anywhere", "10 everywhere", answer = 0,
        why = "Google reserves 4 per subnet; AWS and Azure reserve 5.")
    q("Private VMs need outbound internet for updates without being reachable. Which services provide this?", "Internet gateways on private subnets", "NAT Gateway, Azure NAT Gateway, Cloud NAT", "VPC peering", "Public IPs on every VM", answer = 1,
        why = "Each cloud's NAT service gives outbound-only access.")
    q("Which lets private workloads reach cloud storage without going over the internet?", "Gateway/interface endpoints, private endpoints, Private Google Access", "Public buckets", "Elastic IPs", "Larger VMs", answer = 0,
        why = "Each cloud provides private connectivity to its managed services.")
    q("Which services can route HTTP requests by URL path?", "Network Load Balancer / Azure Load Balancer", "ALB / Application Gateway / Google Application Load Balancer", "NAT gateways", "DNS A records", answer = 1,
        why = "Layer-7 load balancers understand HTTP paths and hosts.")
    q("Which services can send 10% of traffic to a new endpoint using DNS?", "Route 53 weighted / Traffic Manager weighted / Cloud DNS weighted round robin", "Simple A records", "NAT gateways", "Security groups", answer = 0,
        why = "Weighted DNS routing splits traffic by percentage on all three clouds.")
}

val securityCourse = course(
    "security", "Cloud Identity & Security",
    "Identity, encryption, network security and threat detection on AWS, Azure and Google Cloud.",
    Level.Intermediate, Track.Infrastructure, Icons.Outlined.Shield, Color(0xFFDD344C),
    listOf("IAM models", "Keys & secrets", "Firewalls", "Detection & audit"),
) {
    lesson("iam", "Identity & access: three models", 12) {
        p("""Every cloud answers the same question – who (principal) can do what (action/permission) on which resource – but each models it differently.""")
        h("AWS IAM")
        bullets(
            "Principals: IAM Identity Center users, IAM roles (assumed for temporary credentials), and rarely IAM users.",
            "JSON policies attached to identities or resources (e.g. S3 bucket policies).",
            "Evaluation: implicit deny → explicit allow → explicit deny anywhere wins (including Organizations SCPs).",
        )
        code("json", """
            { "Version": "2012-10-17",
              "Statement": [{ "Effect": "Allow", "Action": "s3:GetObject",
                              "Resource": "arn:aws:s3:::reports/*" }] }
        """)
        h("Microsoft Azure")
        bullets(
            "Microsoft Entra ID authenticates users, groups, service principals and managed identities.",
            "Azure RBAC authorises: a role assignment = principal + role definition (e.g. Reader, Contributor, Storage Blob Data Reader) + scope (management group, subscription, resource group or resource).",
            "Assignments inherit downwards and are additive; deny assignments are rare and system-managed.",
        )
        code("bash", """
            az role assignment create --assignee <PRINCIPAL_ID> \
              --role "Storage Blob Data Reader" --scope <STORAGE_ACCOUNT_ID>
        """)
        h("Google Cloud IAM")
        bullets(
            "Principals: Google accounts, groups, service accounts and federated identities.",
            "Roles bundle permissions: basic (Owner/Editor/Viewer – avoid), predefined (roles/storage.objectViewer) and custom.",
            "Allow policies bind principals to roles on a resource and inherit down organization → folder → project → resource; optional IAM deny policies override allows.",
        )
        code("bash", """
            gcloud storage buckets add-iam-policy-binding gs://reports \
              --member=serviceAccount:app@PROJECT_ID.iam.gserviceaccount.com --role=roles/storage.objectViewer
        """)
        h("Workload identities – never keys")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("VM", "Instance profile (IAM role)", "Managed identity", "Attached service account"),
            listOf("Containers", "ECS task role / EKS Pod Identity", "Container Apps managed identity / AKS Workload ID", "Cloud Run service account / GKE Workload Identity"),
            listOf("Guardrails", "Service Control Policies", "Azure Policy", "Organization Policy"),
        ))
        tip("Least privilege is the same everywhere: specific actions or roles, on specific resources, granted to groups or workload identities – and reviewed regularly (IAM Access Analyzer, Entra access reviews, Google IAM Recommender).")
        takeaways(
            "AWS: JSON policies with explicit-deny-wins evaluation.",
            "Azure: Entra ID authenticates; RBAC role assignments at a scope authorise.",
            "Google: roles bound to principals on resources, inherited down the hierarchy.",
        )
    }
    lesson("encryption", "Encryption, keys, secrets & certificates", 9) {
        p("""All three clouds encrypt data at rest by default with provider-managed keys. You add control with your own keys, keep secrets in a vault, and use TLS everywhere.""")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Key management", "AWS KMS (+ CloudHSM)", "Key Vault keys / Managed HSM", "Cloud KMS (+ Cloud HSM, EKM)"),
            listOf("Secrets", "Secrets Manager / Parameter Store", "Key Vault secrets", "Secret Manager"),
            listOf("Certificates", "AWS Certificate Manager", "Key Vault certificates", "Certificate Manager"),
            listOf("Customer-managed keys on storage", "SSE-KMS on S3", "Customer-managed keys on storage accounts", "CMEK on Cloud Storage"),
        ))
        bullets(
            "Envelope encryption everywhere: a key-encryption key in the KMS protects data keys that encrypt your data.",
            "Customer-managed keys add control of rotation, access policy and audit – and the ability to revoke access by disabling the key.",
            "Key Vault keeps keys, secrets and certificates together; AWS and Google split them across services.",
            "Enable deletion protection: KMS key deletion waiting periods, Key Vault soft delete and purge protection, Cloud KMS scheduled destruction.",
        )
        h("Store and read a secret")
        code("bash", """
            aws secretsmanager create-secret --name prod/db --secret-string '<value>'
            aws secretsmanager get-secret-value --secret-id prod/db --query SecretString --output text

            az keyvault secret set --vault-name kv-prod -n db-password --value '<value>'
            az keyvault secret show --vault-name kv-prod -n db-password --query value -o tsv

            printf '<value>' | gcloud secrets create db-password --data-file=-
            gcloud secrets versions access latest --secret=db-password
        """)
        tip("Applications should read secrets at runtime using their workload identity – never bake them into code, images or environment files in Git.")
        takeaways(
            "KMS for keys, a secrets manager for credentials, managed certificates for TLS – on every cloud.",
            "Data is encrypted at rest by default; customer-managed keys add control.",
        )
    }
    lesson("netsec", "Network security, threat detection & audit", 10) {
        h("Firewalls")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Instance/NIC firewall", "Security groups (stateful, allow-only)", "NSGs (stateful, allow + deny, priority)", "VPC firewall rules / policies (stateful, allow + deny, priority)"),
            listOf("Subnet filtering", "Network ACLs (stateless)", "NSG on the subnet", "Rules target instances by tag or service account"),
            listOf("Default stance", "No inbound; all outbound", "Allow within VNet; deny other inbound", "Deny all ingress; allow all egress"),
            listOf("Managed firewall", "AWS Network Firewall", "Azure Firewall", "Cloud NGFW"),
            listOf("WAF / DDoS", "AWS WAF / Shield", "Azure WAF / DDoS Protection", "Cloud Armor"),
        ))
        code("bash", """
            aws ec2 authorize-security-group-ingress --group-id <SG_ID> --protocol tcp --port 443 --cidr 0.0.0.0/0
            az network nsg rule create -g rg-lab --nsg-name nsg-web -n allow-https --priority 100 \
              --destination-port-ranges 443 --access Allow --protocol Tcp
            gcloud compute firewall-rules create allow-https --network=vpc-prod --allow=tcp:443 --target-tags=web
        """)
        h("Detect and audit")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Audit log", "CloudTrail", "Activity Log", "Cloud Audit Logs"),
            listOf("Threat detection", "GuardDuty", "Microsoft Defender for Cloud", "Security Command Center"),
            listOf("Posture / compliance", "Security Hub, AWS Config", "Defender for Cloud secure score, Azure Policy", "Security Command Center, Cloud Asset Inventory"),
            listOf("SIEM", "Security Lake + partner SIEM", "Microsoft Sentinel", "Google Security Operations"),
        ))
        bullets(
            "Reference identities, not IPs: security group references (AWS), application security groups (Azure), service-account targets (Google).",
            "Never allow SSH/RDP from the internet – use Session Manager, Bastion or IAP.",
            "Centralise logs in a separate, locked-down account/subscription/project.",
        )
        tip("Zero trust looks the same on every cloud: strong identity with MFA, least-privilege roles, private networking and every request verified and logged.")
        takeaways(
            "Every cloud has stateful instance firewalls; only AWS adds stateless subnet ACLs.",
            "Audit logs + threat detection + posture management on all three.",
        )
    }
    q("What's the best way for a workload to access a database or storage on any cloud?", "Embed access keys in code", "A workload identity: IAM role, managed identity or service account", "Shared admin password", "Make the resource public", answer = 1,
        why = "Workload identities provide short-lived credentials automatically.")
    q("A role grants an action but an organisation-level deny/guardrail blocks it. What happens?", "The action is allowed", "The action is denied", "It depends on the region", "It's allowed only with MFA", answer = 1,
        why = "Explicit denies and guardrails (SCPs, deny policies, Azure Policy deny effects) override allows.")
    q("Which services record who made which API call?", "CloudTrail, Activity Log, Cloud Audit Logs", "CloudFront, Front Door, Cloud CDN", "S3, Blob, Cloud Storage", "Route 53, Azure DNS, Cloud DNS", answer = 0,
        why = "These are the audit logs of the three clouds.")
    q("Which statement about instance firewalls is true?", "Security groups, NSGs and Google firewall rules are all stateful", "All are stateless", "Only Google's are stateful", "None support TCP", answer = 0,
        why = "Instance-level firewalls on all three track connections; AWS NACLs are the stateless exception.")
    q("Where should an application's database password live?", "In the container image", "In Secrets Manager, Key Vault or Secret Manager", "In the Git repository", "In a public bucket", answer = 1,
        why = "Secrets managers encrypt, audit and can rotate credentials.")
    q("Which provide free managed TLS certificates for load balancers?", "AWS Certificate Manager, Azure managed certificates, Google-managed certificates", "KMS only", "IAM", "Firewalls", answer = 0,
        why = "Each provider can issue and renew public certificates for its front-end services.")
}

val computeStorageCourse = course(
    "compute-storage", "Compute, Storage & Databases",
    "Choose and run VMs, storage and databases on AWS, Azure and Google Cloud.",
    Level.Beginner, Track.Infrastructure, Icons.Outlined.Storage, Color(0xFF7AA116),
    listOf("VMs & autoscaling", "Object, block & file", "Relational & NoSQL"),
) {
    lesson("vms", "Virtual machines & autoscaling", 11) {
        p("""Every cloud offers VMs in families tuned for different workloads, priced several ways, and grouped for autoscaling.""")
        table("", "AWS EC2", "Azure Virtual Machines", "Google Compute Engine", rows = listOf(
            listOf("General purpose", "t, m families (e.g. m7i, m7g)", "B, D series (e.g. D4s v5)", "E2, N2, N4, C4"),
            listOf("Compute-optimised", "c family", "F series", "C2/C3/C4, H3"),
            listOf("Memory-optimised", "r, x families", "E, M series", "M series"),
            listOf("ARM processors", "Graviton (g suffix)", "Cobalt / Ampere (p in name)", "Axion (C4A), Tau T2A"),
            listOf("Custom sizes", "No", "No", "Yes – custom machine types"),
        ))
        h("Pricing")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Pay as you go", "On-Demand", "Pay-as-you-go", "On-demand"),
            listOf("Commitment", "Savings Plans / Reserved Instances", "Savings plan for compute / Reservations", "Committed use discounts"),
            listOf("Automatic discount", "–", "–", "Sustained use discounts (eligible types)"),
            listOf("Spare capacity", "Spot (≈2-min notice)", "Spot VMs (≈30-s notice)", "Spot VMs (≈30-s notice)"),
        ))
        h("Autoscaling groups")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Service", "Auto Scaling group + launch template", "Virtual Machine Scale Set", "Managed instance group + instance template"),
            listOf("Spread across zones", "Choose subnets in several AZs", "Zone-redundant scale set", "Regional managed instance group"),
        ))
        code("bash", """
            aws autoscaling create-auto-scaling-group --auto-scaling-group-name web \
              --launch-template LaunchTemplateName=web --min-size 2 --max-size 6 \
              --vpc-zone-identifier "subnet-a,subnet-b"

            az vmss create -g rg-lab -n vmss-web --image Ubuntu2204 --instance-count 2 \
              --zones 1 2 3 --admin-username azureuser --generate-ssh-keys

            gcloud compute instance-groups managed create mig-web --region=europe-west2 \
              --template=web-template --size=2
            gcloud compute instance-groups managed set-autoscaling mig-web --region=europe-west2 \
              --min-num-replicas=2 --max-num-replicas=6 --target-cpu-utilization=0.5
        """)
        takeaways(
            "Families and pricing models match across clouds; Google adds custom sizes and sustained use discounts.",
            "ASG ≈ Scale Set ≈ managed instance group – spread them across zones.",
        )
    }
    lesson("storage", "Object, block & file storage", 10) {
        table("Type", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Object", "S3", "Blob Storage (in a storage account)", "Cloud Storage"),
            listOf("Block (VM disks)", "EBS (zonal)", "Managed Disks (LRS or ZRS)", "Persistent Disk / Hyperdisk (zonal or regional)"),
            listOf("File (NFS/SMB)", "EFS / FSx", "Azure Files / NetApp Files", "Filestore / NetApp Volumes"),
        ))
        h("Object storage tiers")
        table("Access", "AWS S3", "Azure Blob", "Google Cloud Storage", rows = listOf(
            listOf("Frequent", "Standard", "Hot", "Standard"),
            listOf("Infrequent", "Standard-IA / One Zone-IA", "Cool", "Nearline (30-day min)"),
            listOf("Rare", "Glacier Instant Retrieval", "Cold", "Coldline (90-day min)"),
            listOf("Archive", "Glacier Flexible / Deep Archive", "Archive (offline – rehydrate first)", "Archive (365-day min, readable in ms)"),
            listOf("Automatic tiering", "Intelligent-Tiering", "Lifecycle rules (incl. last-access)", "Autoclass"),
        ))
        h("Redundancy")
        bullets(
            "S3 Standard stores data across multiple AZs by default; Cross-Region Replication copies to another region.",
            "Azure: choose per storage account – LRS (one data centre), ZRS (zones), GRS/GZRS (second region).",
            "Google: choose per bucket – regional, dual-region or multi-region.",
        )
        code("bash", """
            aws s3 mb s3://acme-files-<suffix> --region eu-west-2
            aws s3 cp report.pdf s3://acme-files-<suffix>/

            az storage account create -n stacme<suffix> -g rg-lab -l uksouth --sku Standard_ZRS
            az storage container create --account-name stacme<suffix> -n files --auth-mode login
            az storage blob upload --account-name stacme<suffix> -c files -f report.pdf -n report.pdf --auth-mode login

            gcloud storage buckets create gs://acme-files-<suffix> --location=europe-west2
            gcloud storage cp report.pdf gs://acme-files-<suffix>/
        """)
        tip("Keep storage private by default: S3 Block Public Access (on by default for new buckets), Azure 'allow blob public access = false', Google public access prevention.")
        takeaways(
            "Object, block and file storage exist on all three clouds.",
            "Tier by access pattern; Azure Archive needs rehydration, Google Archive doesn't.",
            "Redundancy is chosen per account (Azure) or per bucket (Google); S3 is multi-AZ by default.",
        )
    }
    lesson("databases", "Relational & NoSQL databases", 10) {
        table("Need", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Managed PostgreSQL/MySQL", "Amazon RDS", "Azure Database for PostgreSQL / MySQL (Flexible Server)", "Cloud SQL"),
            listOf("Managed SQL Server", "RDS for SQL Server", "Azure SQL Database / Managed Instance", "Cloud SQL for SQL Server"),
            listOf("Cloud-native relational", "Aurora", "Azure SQL Hyperscale", "AlloyDB, Spanner (global)"),
            listOf("Serverless NoSQL", "DynamoDB", "Cosmos DB", "Firestore"),
            listOf("Wide-column", "Keyspaces", "Cosmos DB for Apache Cassandra", "Bigtable"),
            listOf("In-memory cache", "ElastiCache", "Azure Cache for Redis / Azure Managed Redis", "Memorystore"),
            listOf("Warehouse", "Redshift", "Microsoft Fabric / Synapse", "BigQuery"),
        ))
        h("High availability & scaling")
        table("", "AWS", "Azure", "Google Cloud", rows = listOf(
            listOf("Standby in another zone", "RDS Multi-AZ", "Zone-redundant HA", "Cloud SQL high availability (regional)"),
            listOf("Read scaling", "Read replicas", "Read replicas / geo-replicas", "Read replicas"),
            listOf("Global writes", "DynamoDB global tables, Aurora Global Database (DR)", "Cosmos DB multi-region writes", "Spanner multi-region"),
        ))
        bullets(
            "Cosmos DB offers five consistency levels and several APIs (NoSQL, MongoDB, Cassandra, Gremlin, Table).",
            "Spanner gives horizontally scalable relational storage with strong consistency – unique among the three.",
            "Item size limits differ: DynamoDB 400 KB, Firestore 1 MiB, Cosmos DB 2 MB.",
        )
        code("bash", """
            aws dynamodb create-table --table-name notes --attribute-definitions AttributeName=pk,AttributeType=S \
              --key-schema AttributeName=pk,KeyType=HASH --billing-mode PAY_PER_REQUEST
            az cosmosdb create -n cosmos-notes-<suffix> -g rg-lab --capabilities EnableServerless
            gcloud firestore databases create --location=europe-west2
        """)
        tip("Default to the most managed option on any cloud, and design NoSQL keys around your access patterns before you write code.")
        takeaways(
            "Every cloud offers managed relational, NoSQL, cache and warehouse services.",
            "Zone standby = availability; read replicas = read scaling.",
            "Spanner and Cosmos DB stand out for global scale and consistency options.",
        )
    }
    q("Which pricing option is cheapest but can be interrupted at short notice?", "On-demand / pay-as-you-go", "Commitment discounts", "Spot Instances / Spot VMs", "Dedicated hosts", answer = 2,
        why = "Spot capacity is heavily discounted and can be reclaimed (≈2 min notice on AWS, ≈30 s on Azure and Google).")
    q("Which services provide a shared file system mounted by many VMs?", "EBS, Managed Disks, Persistent Disk", "EFS, Azure Files, Filestore", "S3 Glacier, Archive tier, Archive class", "DynamoDB, Cosmos DB, Firestore", answer = 1,
        why = "These are managed NFS/SMB file services.")
    q("Which features move objects to cheaper tiers automatically based on access?", "S3 Intelligent-Tiering, Azure lifecycle rules, Cloud Storage Autoclass", "Versioning on all clouds", "Object Lock", "CDNs", answer = 0,
        why = "Each provides automatic or rule-based tiering by access pattern.")
    q("Which gives a relational database a synchronous standby in another zone?", "Read replicas", "RDS Multi-AZ / Azure zone-redundant HA / Cloud SQL HA", "Larger instance sizes", "Snapshots", answer = 1,
        why = "Zone-redundant HA provides automatic failover; replicas are for reads.")
    q("Which are the serverless NoSQL databases of the three clouds?", "RDS, Azure SQL, Cloud SQL", "DynamoDB, Cosmos DB, Firestore", "Redshift, Synapse, BigQuery", "EFS, Azure Files, Filestore", answer = 1,
        why = "DynamoDB, Cosmos DB (serverless) and Firestore are fully managed NoSQL services.")
}
