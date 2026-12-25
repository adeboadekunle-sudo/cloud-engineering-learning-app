package com.cloudpath.learn.data

private fun cmd(aws: String? = null, azure: String? = null, gcp: String? = null): Map<Platform, String> = buildMap {
    aws?.let { put(Platform.AWS, it.trimIndent()) }
    azure?.let { put(Platform.Azure, it.trimIndent()) }
    gcp?.let { put(Platform.GCP, it.trimIndent()) }
}
private fun step(title: String, detail: String, commands: Map<Platform, String> = emptyMap()) = LabStep(title, detail, commands)
private val standardCleanup = mapOf(
    Platform.AWS to "Delete the resources you created (or close the sandbox account) and check Cost Explorer the next day.",
    Platform.Azure to "az group delete -n rg-lab-01 --yes --no-wait",
    Platform.GCP to "gcloud projects delete PROJECT_ID",
)

object Labs {
    val all: List<Lab> = listOf(
        Lab("m01", "Cloud terminology guide & architecture comparison",
            "Build your own terminology guide and map a three-tier web application onto AWS, Azure and Google Cloud.", 60, listOf(
                step("Start your terminology guide", "Open Comparison sheets in this app. Create a table with 25 terms: capability, AWS, Azure, Google Cloud and one-line meaning. Include region, zone, account/subscription/project, VM, object storage, virtual network, IAM and serverless."),
                step("Explore regions and zones from the CLI", "List the locations available to you and pick a primary region near you on each platform.", cmd(
                    aws = "aws ec2 describe-availability-zones --region eu-west-2 --output table",
                    azure = "az account list-locations --output table",
                    gcp = "gcloud compute zones list --filter=\"region:europe-west2\"")),
                step("Sketch the reference architecture", "Draw a three-tier web app: CDN → load balancer → app servers in two zones → managed database → object storage for files."),
                step("Map it to each cloud", "For every box in your diagram, write the service on AWS, Azure and Google Cloud. Note one behaviour difference per component (e.g. global vs regional load balancer)."),
                step("Mark the shared responsibility", "For each component, write what the provider secures and what you secure."),
            ), listOf("Terminology guide (25+ terms)", "Architecture diagram", "Three-column mapping table with differences"), emptyMap()),

        Lab("m02", "A controlled learning environment with spending alerts",
            "Create an isolated sandbox on each cloud with secure sign-in, tags/labels, a location guardrail and a budget alert.", 75, listOf(
                step("Sign in securely", "Use single sign-on or your user account – never root keys.", cmd(
                    aws = "aws configure sso\naws sso login --profile lab\naws sts get-caller-identity --profile lab",
                    azure = "az login\naz account show --output table",
                    gcp = "gcloud auth login\ngcloud config list")),
                step("Create the sandbox container", "One account / resource group / project just for labs.", cmd(
                    aws = "# In AWS Organizations (management account):\naws organizations create-account --email you+lab@example.com --account-name learning-dev",
                    azure = "az group create -n rg-lab-01 -l uksouth",
                    gcp = "gcloud projects create learning-lab-01-<suffix>\ngcloud config set project learning-lab-01-<suffix>\ngcloud billing projects link learning-lab-01-<suffix> --billing-account=<BILLING_ACCOUNT_ID>")),
                step("Apply tags / labels", "Add owner and environment metadata so cost reports can group it.", cmd(
                    aws = "aws s3api create-bucket --bucket lab-tags-<suffix> --create-bucket-configuration LocationConstraint=eu-west-2\naws s3api put-bucket-tagging --bucket lab-tags-<suffix> \\\n  --tagging 'TagSet=[{Key=env,Value=lab},{Key=owner,Value=me}]'",
                    azure = "az group update -n rg-lab-01 --tags env=lab owner=me",
                    gcp = "gcloud projects update learning-lab-01-<suffix> --update-labels=env=lab,owner=me")),
                step("Add a location guardrail", "Only allow resources in your chosen region.", cmd(
                    aws = "aws organizations create-policy --type SERVICE_CONTROL_POLICY \\\n  --name deny-other-regions --description \"Lab region guardrail\" --content file://deny-regions.json",
                    azure = "az policy assignment create --name allowed-locations \\\n  --scope /subscriptions/<SUB_ID>/resourceGroups/rg-lab-01 \\\n  --policy e56962a6-4747-49cd-b67b-bf8b01975c4c \\\n  --params '{\"listOfAllowedLocations\":{\"value\":[\"uksouth\"]}}'",
                    gcp = "# policy.yaml sets constraints/gcp.resourceLocations to in:europe-west2-locations\ngcloud org-policies set-policy policy.yaml")),
                step("Create a budget alert", "A small monthly budget with email alerts at 50% and 90%.", cmd(
                    aws = "aws budgets create-budget --account-id <ACCOUNT_ID> \\\n  --budget file://budget.json --notifications-with-subscribers file://notifications.json",
                    azure = "az consumption budget create --budget-name lab-budget --amount 10 \\\n  --category cost --time-grain monthly --resource-group rg-lab-01 \\\n  --start-date 2026-12-01 --end-date 2027-12-01\n# add email alerts in Cost Management > Budgets",
                    gcp = "gcloud billing budgets create --billing-account=<BILLING_ACCOUNT_ID> \\\n  --display-name=lab-budget --budget-amount=10USD \\\n  --threshold-rule=percent=0.5 --threshold-rule=percent=0.9")),
            ), listOf("Sandbox on each platform", "Tags/labels applied", "Region guardrail in place", "Budget alerts configured and test email received"), standardCleanup),

        Lab("m03", "Access policies & troubleshooting a denied request",
            "Grant least-privilege read access to storage for a workload identity, provoke a denied write, then diagnose and fix it.", 75, listOf(
                step("Create a workload identity", "An identity your app will use – no passwords or keys.", cmd(
                    aws = "aws iam create-role --role-name app-reader \\\n  --assume-role-policy-document file://trust-ec2.json",
                    azure = "az identity create -g rg-lab-01 -n app-reader",
                    gcp = "gcloud iam service-accounts create app-reader --display-name=\"Report reader\"")),
                step("Grant read-only access to one bucket/container", "Scope the permission to a single storage resource.", cmd(
                    aws = "aws iam put-role-policy --role-name app-reader \\\n  --policy-name read-reports --policy-document file://read-reports.json",
                    azure = "az role assignment create --assignee <IDENTITY_PRINCIPAL_ID> \\\n  --role \"Storage Blob Data Reader\" --scope <STORAGE_ACCOUNT_RESOURCE_ID>",
                    gcp = "gcloud storage buckets add-iam-policy-binding gs://lab-files-<suffix> \\\n  --member=serviceAccount:app-reader@PROJECT_ID.iam.gserviceaccount.com \\\n  --role=roles/storage.objectViewer")),
                step("Trigger a denied request", "Try to write with the read-only identity and capture the exact error message."),
                step("Diagnose", "Use each platform's tooling to see why access was denied.", cmd(
                    aws = "aws iam simulate-principal-policy \\\n  --policy-source-arn arn:aws:iam::<ACCOUNT_ID>:role/app-reader \\\n  --action-names s3:PutObject --resource-arns arn:aws:s3:::lab-files-<suffix>/*",
                    azure = "az role assignment list --assignee <IDENTITY_PRINCIPAL_ID> --all --output table",
                    gcp = "gcloud policy-troubleshoot iam //storage.googleapis.com/projects/_/buckets/lab-files-<suffix> \\\n  --principal-email=app-reader@PROJECT_ID.iam.gserviceaccount.com \\\n  --permission=storage.objects.create")),
                step("Fix with least privilege", "Grant write access only where it's needed (e.g. an uploads/ prefix or a separate container) and retest. Record the before/after permissions."),
            ), listOf("Workload identity on each platform", "Screenshot or log of the denied request", "Diagnosis notes and the least-privilege fix"), standardCleanup),

        Lab("m04", "A segmented network on each platform",
            "Build web, app and data tiers with firewall rules that only allow tier-to-tier traffic, plus outbound NAT.", 90, listOf(
                step("Plan the address space", "Use 10.10.0.0/16 with web 10.10.1.0/24, app 10.10.2.0/24 and data 10.10.3.0/24. On AWS add one subnet per AZ for each tier."),
                step("Create the network", "", cmd(
                    aws = "aws ec2 create-vpc --cidr-block 10.10.0.0/16 \\\n  --tag-specifications 'ResourceType=vpc,Tags=[{Key=Name,Value=vpc-lab}]'",
                    azure = "az network vnet create -g rg-lab-01 -n vnet-lab --address-prefix 10.10.0.0/16 \\\n  --subnet-name web --subnet-prefixes 10.10.1.0/24",
                    gcp = "gcloud compute networks create vpc-lab --subnet-mode=custom")),
                step("Create the subnets", "", cmd(
                    aws = "aws ec2 create-subnet --vpc-id <VPC_ID> --cidr-block 10.10.2.0/24 --availability-zone eu-west-2a\n# repeat for each tier and AZ",
                    azure = "az network vnet subnet create -g rg-lab-01 --vnet-name vnet-lab -n app --address-prefixes 10.10.2.0/24\naz network vnet subnet create -g rg-lab-01 --vnet-name vnet-lab -n data --address-prefixes 10.10.3.0/24",
                    gcp = "gcloud compute networks subnets create app --network=vpc-lab --region=europe-west2 --range=10.10.2.0/24\ngcloud compute networks subnets create data --network=vpc-lab --region=europe-west2 --range=10.10.3.0/24")),
                step("Allow only web → app on 8080", "", cmd(
                    aws = "aws ec2 create-security-group --group-name app-sg --description \"app tier\" --vpc-id <VPC_ID>\naws ec2 authorize-security-group-ingress --group-id <APP_SG_ID> \\\n  --protocol tcp --port 8080 --source-group <WEB_SG_ID>",
                    azure = "az network nsg create -g rg-lab-01 -n nsg-app\naz network nsg rule create -g rg-lab-01 --nsg-name nsg-app -n allow-web \\\n  --priority 100 --source-address-prefixes 10.10.1.0/24 \\\n  --destination-port-ranges 8080 --access Allow --protocol Tcp\naz network vnet subnet update -g rg-lab-01 --vnet-name vnet-lab -n app --network-security-group nsg-app",
                    gcp = "gcloud compute firewall-rules create allow-web-to-app --network=vpc-lab \\\n  --allow=tcp:8080 --source-tags=web --target-tags=app")),
                step("Outbound internet via NAT", "Private tiers get outbound-only access.", cmd(
                    aws = "aws ec2 create-nat-gateway --subnet-id <PUBLIC_SUBNET_ID> --allocation-id <EIP_ALLOCATION_ID>\n# then route 0.0.0.0/0 from the app route table to the NAT gateway",
                    azure = "az network public-ip create -g rg-lab-01 -n pip-nat --sku Standard\naz network nat gateway create -g rg-lab-01 -n nat-lab --public-ip-addresses pip-nat\naz network vnet subnet update -g rg-lab-01 --vnet-name vnet-lab -n app --nat-gateway nat-lab",
                    gcp = "gcloud compute routers create rtr-lab --network=vpc-lab --region=europe-west2\ngcloud compute routers nats create nat-lab --router=rtr-lab --region=europe-west2 \\\n  --auto-allocate-nat-external-ips --nat-all-subnet-ip-ranges")),
                step("Document the differences", "Write down: subnet scope (AZ vs region), firewall model (SG vs NSG vs firewall rules), NAT behaviour and reserved IPs on each platform."),
            ), listOf("Network diagram with CIDRs", "Working tier isolation on each platform", "Comparison notes"), standardCleanup),

        Lab("m05", "Three ways to host an application",
            "Deploy the same web app on a VM, a serverless container platform and a function on each cloud, then compare.", 120, listOf(
                step("Host on a virtual machine", "Use a startup script to install a web server.", cmd(
                    aws = "aws ec2 run-instances \\\n  --image-id resolve:ssm:/aws/service/ami-amazon-linux-latest/al2023-ami-kernel-default-x86_64 \\\n  --instance-type t3.micro --user-data file://userdata.sh --subnet-id <SUBNET_ID>",
                    azure = "az vm create -g rg-lab-01 -n vm-web --image Ubuntu2204 --size Standard_B1s \\\n  --custom-data cloud-init.yaml --admin-username azureuser --generate-ssh-keys",
                    gcp = "gcloud compute instances create vm-web --zone=europe-west2-a --machine-type=e2-small \\\n  --metadata-from-file=startup-script=startup.sh")),
                step("Host on serverless containers", "Deploy a sample container image.", cmd(
                    aws = "aws ecs create-service --cluster lab --service-name web --task-definition web \\\n  --desired-count 1 --launch-type FARGATE \\\n  --network-configuration \"awsvpcConfiguration={subnets=[<SUBNET_ID>],assignPublicIp=ENABLED}\"",
                    azure = "az containerapp up -n web -g rg-lab-01 \\\n  --image mcr.microsoft.com/k8se/quickstart:latest --ingress external --target-port 80",
                    gcp = "gcloud run deploy web --image=us-docker.pkg.dev/cloudrun/container/hello \\\n  --region=europe-west2 --allow-unauthenticated")),
                step("Host as a function", "Deploy an HTTP 'hello' function.", cmd(
                    aws = "aws lambda create-function --function-name hello --runtime python3.12 \\\n  --handler app.handler --zip-file fileb://app.zip \\\n  --role arn:aws:iam::<ACCOUNT_ID>:role/lambda-basic\naws lambda create-function-url-config --function-name hello --auth-type NONE",
                    azure = "az functionapp create -g rg-lab-01 -n func-lab-<suffix> --storage-account stlab<suffix> \\\n  --consumption-plan-location uksouth --runtime python --functions-version 4 --os-type Linux\nfunc azure functionapp publish func-lab-<suffix>",
                    gcp = "gcloud functions deploy hello --gen2 --runtime=python312 --region=europe-west2 \\\n  --source=. --entry-point=hello --trigger-http --allow-unauthenticated")),
                step("Measure and compare", "For each option record: time to deploy, first-request latency (cold start), cost at idle, steps to update, and what you had to manage. Fill a 3×3 comparison table."),
            ), listOf("Nine working endpoints (3 models × 3 clouds) or as many as your budget allows", "Comparison table and recommendation"), standardCleanup),

        Lab("m06", "Store files and data with suitable access controls",
            "Create private object storage with versioning and a NoSQL table, grant an app identity scoped access and prove anonymous access fails.", 75, listOf(
                step("Create private object storage", "Block public access from the start.", cmd(
                    aws = "aws s3api create-bucket --bucket lab-files-<suffix> \\\n  --create-bucket-configuration LocationConstraint=eu-west-2\n# Block Public Access is on by default for new buckets",
                    azure = "az storage account create -n stlab<suffix> -g rg-lab-01 -l uksouth --sku Standard_ZRS \\\n  --allow-blob-public-access false --min-tls-version TLS1_2\naz storage container create --account-name stlab<suffix> -n files --auth-mode login",
                    gcp = "gcloud storage buckets create gs://lab-files-<suffix> --location=europe-west2 \\\n  --uniform-bucket-level-access --public-access-prevention")),
                step("Turn on versioning", "", cmd(
                    aws = "aws s3api put-bucket-versioning --bucket lab-files-<suffix> --versioning-configuration Status=Enabled",
                    azure = "az storage account blob-service-properties update --account-name stlab<suffix> -g rg-lab-01 --enable-versioning true",
                    gcp = "gcloud storage buckets update gs://lab-files-<suffix> --versioning")),
                step("Create a NoSQL table for app data", "", cmd(
                    aws = "aws dynamodb create-table --table-name notes \\\n  --attribute-definitions AttributeName=pk,AttributeType=S \\\n  --key-schema AttributeName=pk,KeyType=HASH --billing-mode PAY_PER_REQUEST",
                    azure = "az cosmosdb create -n cosmos-lab-<suffix> -g rg-lab-01 --capabilities EnableServerless\naz cosmosdb sql database create -a cosmos-lab-<suffix> -g rg-lab-01 -n app\naz cosmosdb sql container create -a cosmos-lab-<suffix> -g rg-lab-01 -d app -n notes -p /pk",
                    gcp = "gcloud firestore databases create --location=europe-west2")),
                step("Grant the app identity scoped access", "Reuse the identity from Module 3: read/write to its container/prefix and table only."),
                step("Prove it's private", "Try to fetch an object anonymously with curl – you should get 403/404. Then read it with the app identity."),
            ), listOf("Private, versioned storage on each platform", "NoSQL table", "Evidence that anonymous access fails"), standardCleanup),

        Lab("m07", "A small event-driven application",
            "Orders are published as messages, processed by a function, and failures go to a dead-letter destination.", 120, listOf(
                step("Create the queue/topic", "", cmd(
                    aws = "aws sqs create-queue --queue-name orders-dlq\naws sqs create-queue --queue-name orders",
                    azure = "az servicebus namespace create -g rg-lab-01 -n sb-lab-<suffix> --sku Basic\naz servicebus queue create -g rg-lab-01 --namespace-name sb-lab-<suffix> -n orders --max-delivery-count 5",
                    gcp = "gcloud pubsub topics create orders\ngcloud pubsub topics create orders-dlq\ngcloud pubsub subscriptions create orders-sub --topic=orders \\\n  --dead-letter-topic=orders-dlq --max-delivery-attempts=5")),
                step("Configure dead-lettering", "Messages that fail repeatedly must be kept for inspection.", cmd(
                    aws = "aws sqs set-queue-attributes --queue-url <ORDERS_QUEUE_URL> --attributes file://redrive.json\n# redrive.json: RedrivePolicy with deadLetterTargetArn and maxReceiveCount 5",
                    azure = "# Service Bus queues have a built-in dead-letter sub-queue (orders/\$DeadLetterQueue)",
                    gcp = "# configured on orders-sub in the previous step")),
                step("Deploy the consumer function", "The function processes each order idempotently (skip IDs already stored).", cmd(
                    aws = "aws lambda create-event-source-mapping --function-name process-order \\\n  --event-source-arn arn:aws:sqs:eu-west-2:<ACCOUNT_ID>:orders --batch-size 10",
                    azure = "# Create a Python function with a Service Bus queue trigger (func new), then:\nfunc azure functionapp publish func-lab-<suffix>",
                    gcp = "gcloud functions deploy process-order --gen2 --runtime=python312 --region=europe-west2 \\\n  --source=. --entry-point=process --trigger-topic=orders")),
                step("Publish test events", "Send valid orders and one malformed message.", cmd(
                    aws = "aws sqs send-message --queue-url <ORDERS_QUEUE_URL> --message-body '{\"id\":\"o-1\",\"total\":42}'",
                    azure = "# Use Service Bus Explorer in the portal or a short SDK script to send messages",
                    gcp = "gcloud pubsub topics publish orders --message='{\"id\":\"o-1\",\"total\":42}'")),
                step("Observe", "Check function logs, confirm the malformed message lands in the dead-letter destination, and send a duplicate to prove idempotency."),
            ), listOf("Working pipeline on at least one cloud", "Dead-letter evidence", "Architecture diagram mapped to all three clouds"), standardCleanup),

        Lab("m08", "Review and improve an intentionally weak deployment",
            "Start from a deliberately insecure setup – public storage, SSH open to the world, admin permissions, secrets in environment variables, no threat detection – and fix it.", 120, listOf(
                step("Deploy the weak baseline", "Create a VM with SSH open to 0.0.0.0/0, a public bucket, an app identity with admin rights and a password in an environment variable. Only in your sandbox!"),
                step("Find the issues with posture tools", "", cmd(
                    aws = "aws securityhub get-findings --max-items 20 \\\n  --filters '{\"SeverityLabel\":[{\"Value\":\"HIGH\",\"Comparison\":\"EQUALS\"}]}'",
                    azure = "az security assessment list --output table",
                    gcp = "gcloud scc findings list projects/PROJECT_ID --location=global --filter='state=\"ACTIVE\"'")),
                step("Close public SSH", "", cmd(
                    aws = "aws ec2 revoke-security-group-ingress --group-id <WEB_SG_ID> --protocol tcp --port 22 --cidr 0.0.0.0/0",
                    azure = "az network nsg rule delete -g rg-lab-01 --nsg-name nsg-web -n allow-ssh-any",
                    gcp = "gcloud compute firewall-rules delete allow-ssh-any")),
                step("Make storage private", "", cmd(
                    aws = "aws s3api put-public-access-block --bucket <BUCKET> --public-access-block-configuration \\\n  BlockPublicAcls=true,IgnorePublicAcls=true,BlockPublicPolicy=true,RestrictPublicBuckets=true",
                    azure = "az storage account update -n <ACCOUNT> -g rg-lab-01 --allow-blob-public-access false",
                    gcp = "gcloud storage buckets update gs://<BUCKET> --public-access-prevention")),
                step("Move secrets into a vault", "", cmd(
                    aws = "aws secretsmanager create-secret --name lab/db-password --secret-string '<value>'",
                    azure = "az keyvault create -n kv-lab-<suffix> -g rg-lab-01\naz keyvault secret set --vault-name kv-lab-<suffix> -n db-password --value '<value>'",
                    gcp = "printf '<value>' | gcloud secrets create db-password --data-file=-")),
                step("Turn on threat detection and least privilege", "Enable detection, then replace the admin role with only the permissions the app needs.", cmd(
                    aws = "aws guardduty create-detector --enable",
                    azure = "az security pricing create -n VirtualMachines --tier Standard",
                    gcp = "gcloud services enable securitycenter.googleapis.com")),
            ), listOf("Before/after findings report", "List of changes with justification", "Updated architecture"), standardCleanup),

        Lab("m09", "Deploy the same architecture from code",
            "Use Terraform to deploy a private storage bucket and network to dev and prod, with remote state – on each cloud.", 120, listOf(
                step("Structure the repository", "modules/storage, envs/dev, envs/prod. Each environment has its own backend key and a .tfvars file."),
                step("Configure the provider", "", cmd(
                    aws = "provider \"aws\" {\n  region = \"eu-west-2\"\n  default_tags { tags = { env = var.env, managed_by = \"terraform\" } }\n}",
                    azure = "provider \"azurerm\" {\n  features {}\n  subscription_id = var.subscription_id\n}",
                    gcp = "provider \"google\" {\n  project = var.project_id\n  region  = \"europe-west2\"\n}")),
                step("Define the bucket in a reusable module", "", cmd(
                    aws = "resource \"aws_s3_bucket\" \"files\" { bucket = \"lab-files-\${var.env}-\${var.suffix}\" }\nresource \"aws_s3_bucket_versioning\" \"files\" {\n  bucket = aws_s3_bucket.files.id\n  versioning_configuration { status = \"Enabled\" }\n}",
                    azure = "resource \"azurerm_storage_account\" \"files\" {\n  name                            = \"stlab\${var.env}\${var.suffix}\"\n  resource_group_name             = var.resource_group\n  location                        = \"uksouth\"\n  account_tier                    = \"Standard\"\n  account_replication_type        = \"ZRS\"\n  allow_nested_items_to_be_public = false\n}",
                    gcp = "resource \"google_storage_bucket\" \"files\" {\n  name                        = \"lab-files-\${var.env}-\${var.suffix}\"\n  location                    = \"EUROPE-WEST2\"\n  uniform_bucket_level_access = true\n  public_access_prevention    = \"enforced\"\n  versioning { enabled = true }\n}")),
                step("Use a remote state backend", "", cmd(
                    aws = "terraform {\n  backend \"s3\" {\n    bucket = \"lab-tf-state-<suffix>\"\n    key    = \"dev/terraform.tfstate\"\n    region = \"eu-west-2\"\n    use_lockfile = true\n  }\n}",
                    azure = "terraform {\n  backend \"azurerm\" {\n    resource_group_name  = \"rg-tfstate\"\n    storage_account_name = \"sttfstate<suffix>\"\n    container_name       = \"tfstate\"\n    key                  = \"dev.terraform.tfstate\"\n  }\n}",
                    gcp = "terraform {\n  backend \"gcs\" {\n    bucket = \"lab-tf-state-<suffix>\"\n    prefix = \"dev\"\n  }\n}")),
                step("Plan, apply and promote", "Run in envs/dev, review, then apply the same module in envs/prod with prod variables.", cmd(
                    aws = "terraform init && terraform plan -out tfplan && terraform apply tfplan",
                    azure = "terraform init && terraform plan -out tfplan && terraform apply tfplan",
                    gcp = "terraform init && terraform plan -out tfplan && terraform apply tfplan")),
                step("Prove reproducibility", "terraform destroy dev and apply again – the result must be identical."),
            ), listOf("Repository with modules and environments", "Plans for dev and prod", "Evidence of destroy/recreate"),
            mapOf(Platform.AWS to "terraform destroy (each environment), then delete the state bucket", Platform.Azure to "terraform destroy, then az group delete -n rg-tfstate --yes", Platform.GCP to "terraform destroy, then delete the state bucket")),

        Lab("m10", "A deployment pipeline and operational dashboard",
            "GitHub Actions builds and deploys a container with keyless authentication; a dashboard and alert watch it; you practise a rollback.", 150, listOf(
                step("Authenticate the pipeline without keys", "Set up OIDC federation from GitHub to the cloud.", cmd(
                    aws = "- uses: aws-actions/configure-aws-credentials@v4\n  with:\n    role-to-assume: arn:aws:iam::<ACCOUNT_ID>:role/github-deploy\n    aws-region: eu-west-2",
                    azure = "- uses: azure/login@v2\n  with:\n    client-id: \${{ secrets.AZURE_CLIENT_ID }}\n    tenant-id: \${{ secrets.AZURE_TENANT_ID }}\n    subscription-id: \${{ secrets.AZURE_SUBSCRIPTION_ID }}",
                    gcp = "- uses: google-github-actions/auth@v2\n  with:\n    workload_identity_provider: projects/<NUMBER>/locations/global/workloadIdentityPools/github/providers/github\n    service_account: deployer@PROJECT_ID.iam.gserviceaccount.com")),
                step("Build, scan and push the image", "Tag with the commit SHA; fail on critical vulnerabilities."),
                step("Deploy", "", cmd(
                    aws = "aws ecs update-service --cluster lab --service web --task-definition web --force-new-deployment",
                    azure = "az containerapp update -n web -g rg-lab-01 --image <REGISTRY>/web:<SHA>",
                    gcp = "gcloud run deploy web --image=europe-west2-docker.pkg.dev/PROJECT_ID/apps/web:<SHA> --region=europe-west2")),
                step("Create an alert", "Alert on errors or high CPU and route it to email.", cmd(
                    aws = "aws cloudwatch put-metric-alarm --alarm-name web-cpu --namespace AWS/ECS \\\n  --metric-name CPUUtilization --dimensions Name=ClusterName,Value=lab Name=ServiceName,Value=web \\\n  --statistic Average --period 60 --evaluation-periods 5 --threshold 80 \\\n  --comparison-operator GreaterThanThreshold --alarm-actions <SNS_TOPIC_ARN>",
                    azure = "az monitor action-group create -g rg-lab-01 -n ag-oncall --action email me you@example.com\naz monitor metrics alert create -n vm-cpu -g rg-lab-01 --scopes <VM_RESOURCE_ID> \\\n  --condition \"avg Percentage CPU > 80\" --action ag-oncall",
                    gcp = "# Terraform: google_monitoring_alert_policy with a condition on\n# run.googleapis.com/request_count filtered to 5xx responses")),
                step("Build a dashboard", "Show request rate, error rate, latency and saturation.", cmd(
                    aws = "aws cloudwatch put-dashboard --dashboard-name web --dashboard-body file://dashboard.json",
                    azure = "# Azure Monitor > Workbooks or Dashboards; pin metrics from Container Apps / Application Insights",
                    gcp = "gcloud monitoring dashboards create --config-from-file=dashboard.json")),
                step("Practise a rollback", "Deploy a broken version, watch the alert, then roll back.", cmd(
                    aws = "aws ecs update-service --cluster lab --service web --task-definition web:<PREVIOUS_REVISION>",
                    azure = "az containerapp ingress traffic set -n web -g rg-lab-01 --revision-weight <PREVIOUS_REVISION>=100",
                    gcp = "gcloud run services update-traffic web --to-revisions=<PREVIOUS_REVISION>=100 --region=europe-west2")),
            ), listOf("Pipeline YAML in your repo", "Dashboard screenshot", "Alert fired and resolved", "Rollback notes with timings"), standardCleanup),

        Lab("m11", "Produce and test a recovery plan",
            "Set RTO/RPO targets, configure backups, restore them, simulate a zone failure and write the runbook.", 120, listOf(
                step("Set targets", "For each component (web, app, database, files) write the RTO and RPO the business needs and the strategy you'll use."),
                step("Configure backups", "", cmd(
                    aws = "aws backup create-backup-vault --backup-vault-name lab-vault\naws backup create-backup-plan --backup-plan file://plan.json",
                    azure = "az backup vault create -g rg-lab-01 -n rsv-lab -l uksouth\naz backup protection enable-for-vm -g rg-lab-01 --vault-name rsv-lab --vm vm-web --policy-name DefaultPolicy",
                    gcp = "gcloud compute resource-policies create snapshot-schedule daily-lab --region=europe-west2 \\\n  --start-time=02:00 --daily-schedule --max-retention-days=7\ngcloud compute disks add-resource-policies vm-web --resource-policies=daily-lab --zone=europe-west2-a")),
                step("Restore and time it", "Restore a disk from a snapshot into a new resource and record how long it took.", cmd(
                    aws = "aws ec2 create-volume --snapshot-id <SNAPSHOT_ID> --availability-zone eu-west-2b",
                    azure = "az disk create -g rg-lab-01 -n restored-disk --source <SNAPSHOT_RESOURCE_ID>",
                    gcp = "gcloud compute disks create restored-disk --source-snapshot=<SNAPSHOT_NAME> --zone=europe-west2-b")),
                step("Simulate a zone failure", "Stop the instances in one zone (or scale the group to exclude it) and verify the service stays up via the other zone."),
                step("Write the runbook", "Detection, decision, recovery steps, verification, communication and fail-back. Include the measured times."),
            ), listOf("Recovery plan with RTO/RPO table", "Restore evidence and timings", "Runbook"), standardCleanup),

        Lab("m12", "Compare three designs against a budget",
            "Estimate three architectures for the same app against a £150/month budget using each provider's calculator.", 90, listOf(
                step("Define the workload", "1,000 daily users, 50 GB of files, 20 GB database, ~2 million API requests/month, UK users."),
                step("Design A – VMs", "Two small VMs behind a load balancer, managed relational database, object storage. Estimate on each calculator."),
                step("Design B – serverless containers", "Cloud Run / Container Apps / Fargate, managed relational database, object storage."),
                step("Design C – functions + NoSQL", "Lambda / Azure Functions / Cloud Run functions with DynamoDB / Cosmos DB serverless / Firestore."),
                step("Add hidden costs", "Data egress, NAT, load balancer hours, logging volume, backups, support plan."),
                step("Decide and record", "Rank by cost, effort and risk. Write a short ADR recommending one design per cloud – or one cloud overall."),
            ), listOf("Nine cost estimates (or three on your chosen cloud)", "Comparison table", "ADR with recommendation"), emptyMap()),

        Lab("m13", "A simple reporting or AI-enabled workflow",
            "Load sales data, report on it with SQL, then add an AI-generated summary – with a responsible-use checklist.", 120, listOf(
                step("Load sample data", "Use a CSV of sales (date, region, product, amount).", cmd(
                    aws = "aws s3 cp sales.csv s3://lab-data-<suffix>/sales/\n# create an Athena table over s3://lab-data-<suffix>/sales/ (or use a Glue crawler)",
                    azure = "# Upload sales.csv to a Fabric lakehouse (or Data Lake Storage) and load it into a table",
                    gcp = "bq mk --dataset lab\nbq load --autodetect --source_format=CSV lab.sales ./sales.csv")),
                step("Report with SQL", "Total sales by region for the last 30 days.", cmd(
                    aws = "aws athena start-query-execution \\\n  --query-string \"SELECT region, sum(amount) AS total FROM sales GROUP BY region\" \\\n  --result-configuration OutputLocation=s3://lab-results-<suffix>/",
                    azure = "-- in the Fabric SQL analytics endpoint\nSELECT region, SUM(amount) AS total FROM sales GROUP BY region;",
                    gcp = "bq query --use_legacy_sql=false \\\n  'SELECT region, SUM(amount) AS total FROM lab.sales GROUP BY region'")),
                step("Add an AI summary", "Send the aggregated (not raw) results to a foundation model and ask for a three-bullet summary for managers.", cmd(
                    aws = "aws bedrock-runtime converse --model-id <MODEL_ID> \\\n  --messages '[{\"role\":\"user\",\"content\":[{\"text\":\"Summarise these sales totals for managers: ...\"}]}]'",
                    azure = "# Deploy a model in Azure AI Foundry, then call its endpoint with the Azure OpenAI SDK",
                    gcp = "# Use Vertex AI Studio or the Google Gen AI SDK with a Gemini model")),
                step("Responsible-use review", "Check: no personal data sent, output reviewed by a human, model and data region recorded, costs estimated, limitations stated in the report."),
                step("Governance", "Classify the dataset (e.g. internal), restrict access to the analytics group and document data lineage."),
            ), listOf("Report query and results", "AI summary with prompt", "Responsible-use checklist"), standardCleanup),

        Lab("m14", "A migration plan for a fictional organisation",
            "Northwind Clinics runs 40 servers in one data centre whose lease ends in 12 months. Plan their move.", 120, listOf(
                step("Discovery inventory", "List the workloads: 2 web servers, 1 appointment app (Java), SQL Server database, file server, AD domain controllers, reporting server, backup server, 3 legacy apps."),
                step("Map dependencies", "Draw which systems talk to which; group them into migration waves that move together."),
                step("Choose an R for each workload", "Retire, retain, rehost, relocate, replatform, repurchase or refactor – with a one-line reason each."),
                step("Design the target", "Choose a cloud (justify it) and show the landing zone, networking, identity and hybrid connectivity. Map the key services on the other two clouds."),
                step("Plan waves and cutover", "Timeline, replication, rehearsal, go/no-go criteria, rollback plan and communications."),
            ), listOf("Inventory with 7R decisions", "Dependency diagram and waves", "Target architecture", "Cutover runbook"), emptyMap()),

        Lab("m15", "Write an architecture decision record",
            "Make and document a real decision with options across AWS, Azure and Google Cloud.", 60, listOf(
                step("Pick a decision", "Example: 'Which platform should host our new customer portal?' or 'Containers vs functions for the orders API'."),
                step("Gather requirements and constraints", "Functional, non-functional (availability, latency, compliance, cost), constraints and assumptions."),
                step("List options", "At least three, spanning providers or service types. Use the comparison sheets."),
                step("Score with weighted criteria", "Capability fit, security, cost, team skills, operational effort, lock-in."),
                step("Write the ADR", "Title, status, context, options, decision, consequences (positive and negative)."),
                step("Peer review", "Ask someone to challenge it; record changes."),
            ), listOf("ADR in Markdown", "Scoring matrix"), emptyMap()),

        Lab("m16", "Portfolio project & technical presentation",
            "Build, demonstrate and present an end-to-end solution. Use the Capstone project in the Projects tab as your build checklist.", 900, listOf(
                step("Design document", "Requirements, SLOs, architecture diagram, ADRs, cost estimate and a mapping to the other two clouds."),
                step("Build from code", "IaC, CI/CD with keyless auth, security baseline, observability and backups."),
                step("Prepare the demo", "Deploy a change, show the dashboard, trigger a failure and recover."),
                step("Technical presentation", "10 minutes: problem → architecture → key decisions → live demo → results → next steps. Rehearse twice."),
                step("Review and publish", "Run a Well-Architected style review, write a retrospective, publish the repo, README, diagram and demo video. Tear down resources."),
            ), listOf("Public repository", "Slides", "Demo video", "Review & retrospective"), standardCleanup),
    )

    fun forModule(id: String) = all.firstOrNull { it.moduleId == id }
}
