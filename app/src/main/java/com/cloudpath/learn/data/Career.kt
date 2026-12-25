package com.cloudpath.learn.data

data class CareerRole(val title: String, val summary: String, val dayToDay: List<String>, val skillIds: List<String>)
data class CertTrack(val provider: String, val steps: List<Pair<String, String>>)
data class GuideSection(val title: String, val intro: String, val points: List<String>)

object Career {
    val roles = listOf(
        CareerRole("Cloud Engineer", "Builds and operates cloud infrastructure for applications.",
            listOf("Provision networks, compute and databases with Terraform", "Automate operations and patching", "Troubleshoot connectivity, performance and access issues"),
            listOf("linux", "networking", "security", "compute-data", "iac", "troubleshooting")),
        CareerRole("DevOps Engineer", "Speeds up and de-risks software delivery.",
            listOf("Build and maintain CI/CD pipelines", "Containerise services and manage deployments", "Improve developer experience and release frequency"),
            listOf("cicd", "containers", "git", "iac", "programming", "collaboration")),
        CareerRole("Site Reliability Engineer (SRE)", "Keeps production reliable using software engineering.",
            listOf("Define SLOs and alerting", "Lead incident response and post-mortems", "Automate toil and improve resilience"),
            listOf("observability", "troubleshooting", "programming", "kubernetes", "architecture", "linux")),
        CareerRole("Platform Engineer", "Builds internal platforms that other teams self-serve.",
            listOf("Run Kubernetes and shared services", "Create golden paths, templates and modules", "Treat the platform as a product"),
            listOf("kubernetes", "iac", "cicd", "programming", "collaboration", "security")),
        CareerRole("Cloud Security Engineer", "Protects cloud environments and data.",
            listOf("Design IAM and guardrails", "Run detection and response", "Embed security checks into pipelines"),
            listOf("security", "networking", "iac", "cicd", "observability", "communication")),
        CareerRole("Solutions Architect", "Designs systems that meet business requirements.",
            listOf("Gather requirements and design architectures", "Run Well-Architected reviews", "Explain trade-offs and costs to stakeholders"),
            listOf("architecture", "networking", "security", "finops", "serverless", "communication")),
    )

    val certTracks = listOf(
        CertTrack("AWS", listOf(
            "Cloud Practitioner" to "Foundational – cloud concepts, services and billing",
            "Solutions Architect – Associate" to "The most popular cloud cert; core design skills",
            "Developer / SysOps-style Associate" to "Deepen build or operations skills",
            "Solutions Architect – Professional or DevOps Engineer – Professional" to "Senior-level design or delivery")),
        CertTrack("Microsoft Azure", listOf(
            "AZ-900 Azure Fundamentals" to "Foundational concepts",
            "AZ-104 Azure Administrator" to "Core operations skills",
            "AZ-305 Solutions Architect Expert / AZ-400 DevOps Engineer Expert" to "Senior design or DevOps")),
        CertTrack("Google Cloud", listOf(
            "Cloud Digital Leader" to "Foundational concepts",
            "Associate Cloud Engineer" to "Hands-on deployment and operations",
            "Professional Cloud Architect / DevOps Engineer" to "Senior design or SRE practice")),
        CertTrack("Cloud-native & tooling", listOf(
            "HashiCorp Terraform Associate" to "Infrastructure as Code",
            "KCNA (Kubernetes and Cloud Native Associate)" to "Kubernetes foundations",
            "CKA / CKAD" to "Hands-on Kubernetes admin or developer (performance-based exams)",
            "CKS" to "Kubernetes security")),
    )

    val guides = listOf(
        GuideSection("A 6-month plan to job-ready",
            "Consistency beats intensity. Around 8–10 hours a week is enough.",
            listOf(
                "Month 1 – Foundations track + a foundational cert (AWS Cloud Practitioner or AZ-900). Projects 1–3.",
                "Month 2 – Networking, security, compute. Projects 4–7. Start a public GitHub with READMEs.",
                "Month 3 – Containers and Terraform. Projects 5 and 8. Book an associate-level exam.",
                "Month 4 – CI/CD, serverless, Kubernetes. Projects 9–12. Pass the associate exam.",
                "Month 5 – Observability, security and cost. Projects 15, 17, 18. Write 2 blog posts.",
                "Month 6 – Capstone project, polish portfolio, apply to 5–10 roles a week and practise interviews.",
            )),
        GuideSection("Build a portfolio that gets interviews",
            "Hiring managers want evidence you can build, not just certificates.",
            listOf(
                "Pick 3–5 of your best projects; quality beats quantity. Always include the Capstone.",
                "Each repo: README with problem, architecture diagram, how to deploy, decisions & trade-offs, what you'd do next.",
                "Show it running: screenshots, a short Loom/YouTube demo, and the monthly cost.",
                "Include tests, CI badges, IaC and security scanning – it signals professional habits.",
                "Write about one hard problem per project (blog or LinkedIn). It doubles as interview material.",
                "Tear resources down after recording a demo to avoid bills.",
            )),
        GuideSection("Write a cloud-engineer CV",
            "Recruiters skim in seconds; make impact obvious.",
            listOf(
                "Lead with a 2-line summary: target role + strongest skills + cloud provider.",
                "Skills section grouped by area (Cloud, IaC, Containers, CI/CD, Languages, Observability) – only list what you can discuss.",
                "Use the formula: Action verb + what you built + tools + measurable result. Each skill page has an example bullet.",
                "Put projects above education if you're switching careers; link each to GitHub.",
                "Mirror keywords from the job advert honestly – many companies screen with ATS software.",
                "Keep it to 1–2 pages, plain layout, PDF.",
            )),
        GuideSection("Ace the interviews",
            "Most processes include a screen, a technical/hands-on round, a system design round and a behavioural round.",
            listOf(
                "Technical: expect Linux, networking ('what happens when you type a URL'), IAM, containers, Terraform and troubleshooting scenarios. Each skill page lists real questions.",
                "Hands-on: you may debug a broken environment or write Terraform/a script live – think out loud and narrate your method.",
                "System design: clarify requirements → sketch the architecture → walk through availability, security, scaling and cost → state trade-offs.",
                "Behavioural: prepare 6 STAR stories (Situation, Task, Action, Result): an incident, a disagreement, a failure, a win, learning something fast, helping a teammate.",
                "Ask good questions: on-call setup, how deploys work, biggest reliability challenge, what success looks like in 90 days.",
                "Practise aloud. Record yourself answering three questions per day.",
            )),
        GuideSection("Apply skills where you already work",
            "Often the fastest route into cloud is from your current job.",
            listOf(
                "Volunteer for cloud-adjacent tasks: automating a manual process, writing a runbook, fixing a pipeline.",
                "Propose a small, low-risk improvement (cost tags, budget alerts, a backup check) and measure the result.",
                "Shadow the platform or DevOps team for an on-call shift or an incident review.",
                "Share what you learn in a short internal demo – visibility leads to opportunities.",
                "Ask your manager for a development goal tied to a cloud certification or project.",
            )),
    )
}
