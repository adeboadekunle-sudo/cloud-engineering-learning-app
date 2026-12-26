# CloudPath – Multi-Cloud Engineering (Android)

A native Android app (Kotlin + Jetpack Compose, Material 3) for learning cloud engineering on **AWS, Microsoft Azure and Google Cloud**.

## Curriculum – 16 modules
| # | Module | Hands-on lab |
|---|---|---|
| 1 | Cloud foundations | Cloud terminology guide & architecture comparison |
| 2 | Accounts and governance | Controlled learning environment with spending alerts |
| 3 | Identity and access | Access policies & troubleshooting a denied request |
| 4 | Networking | A segmented network on each platform |
| 5 | Compute | Three ways to host an application |
| 6 | Storage and databases | Files and data with suitable access controls |
| 7 | Application architecture | A small event-driven application |
| 8 | Security | Review and improve an intentionally weak deployment |
| 9 | Infrastructure as code | Deploy the same architecture from code |
| 10 | DevOps and operations | Deployment pipeline & operational dashboard |
| 11 | Reliability and recovery | Produce and test a recovery plan |
| 12 | Cost and performance | Compare three designs against a budget |
| 13 | Data and AI services | A reporting or AI-enabled workflow |
| 14 | Migration and hybrid cloud | Migration plan for a fictional organisation |
| 15 | Architecture decisions | Write an architecture decision record |
| 16 | Capstone | Portfolio project & technical presentation |

Every module has detailed topics, lessons, a quiz and a lab with step-by-step commands for **aws, az and gcloud**.
Every lesson teaches **AWS, Azure and Google Cloud equally** – the shared concept, how each provider implements it, side-by-side tables and commands for all three.
Every lesson ends with a **platform comparison**: a service mapping across the three clouds plus how they differ in behaviour and design.

## Content
- 58 lessons · 16 labs · 16 module quizzes · 125 video lectures plus 6 full-length exam courses (YouTube, verified), balanced across the three providers
- **Comparison sheets:** 92 capabilities mapped across AWS, Azure and Google Cloud with behaviour notes
- **Exam prep:** AWS CLF-C02 & SAA-C03, Azure AZ-900 & AZ-104, Google Cloud Digital Leader & Associate Cloud Engineer –
  domains, study plans, key facts, 99 original practice questions (timed exams with domain scoring), flashcards and free full-length courses
- CLI cheat sheet (aws / az / gcloud), 100-term glossary, 20 portfolio projects, 17-skill framework and career playbook

## Install
Copy `CloudPath-v2.1.0.apk` to your phone and open it (allow "Install unknown apps"). Android 8.0+. Installs over earlier versions and keeps lesson progress.

## Build
```
./gradlew assembleRelease          # needs Android SDK (sdk.dir in local.properties)
./gradlew testDebugUnitTest        # catalogue integrity tests + Robolectric screenshots in ./screenshots
```

Create `local.properties` with `sdk.dir=/path/to/android-sdk`. To produce a signed release, put your keystore at
`release.jks` in the project root and set `CP_STORE_PASS` (and optionally `CP_KEY_PASS`, `CP_KEY_ALIAS`) in your
environment. Without them the release build is unsigned. Keystores, passwords and build output are never committed.
Practice questions are original, not real exam questions. Exam outlines change – check the official exam guides.
