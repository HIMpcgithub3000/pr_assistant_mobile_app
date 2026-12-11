# 📱 AI-Powered Autonomous PR Assistant — Mobile App (Android Studio)

An enterprise-ready native Android client for **AI-Powered Autonomous PR Assistant**, designed to demonstrate autonomous code reviews, zero-trust AST physical validation, and speculative merge queues to industry mentors and engineering leaders.

---

## 🏛️ Architecture & Highlights

- **Multi-Tenant / Enrolled Teams Model**: Switch between enrolled teams (*Platform & DevOps Core*, *Core Infrastructure*, *Payment Services*, *Frontend Squad*) and browse monitored microservice repositories.
- **Direct Cloud Production Ingress**: Pre-configured to communicate with the live AWS EC2 node at `http://16.178.136.239:8000/`.
- **Zero-Trust AST Review Viewer**: Displays verified file paths, line numbers, security classifications, and container sandbox proofs.
- **Closed-Loop Feedback Triage**: 1-tap review actions (`👍 Validate (+0.15)` and `👎 Dismiss (-0.25)`) that feed into the Stage 3 reinforcement buffer.
- **Speculative Merge Train**: Inspect queued PRs ahead-of-time before they merge into `main`, and simulate sandbox test runs or conflict rejections directly from your phone.
- **1-Click Mentor Demo Button**: Tap *"⚡ Run Live P0 Conflict Analysis"* to dispatch real PR #2 testbed events to the AWS server.

---

## 🛠️ Tech Stack (Android Studio)

- **Language**: Kotlin 2.0+
- **UI Framework**: Jetpack Compose with Material 3 (Clean, minimalist Light Theme)
- **Networking**: Retrofit 2 + Gson Converter + OkHttp Logging Interceptor
- **Architecture**: MVVM with Kotlin Coroutines & StateFlow
- **Minimum SDK**: Android 8.0 (API 26)
- **Target SDK**: Android 15 (API 35)

---

## 🚀 How to Open in Android Studio

1. Open **Android Studio** on your computer.
2. Select **File &rarr; Open...** (or click **Open** on the Welcome Screen).
3. Navigate to and select this directory:
   ```
   /Users/himanshusharma/pr_assistant_mobile_app
   ```
4. Allow Gradle to sync dependencies automatically.
5. Select an Android Emulator (or your connected physical Android device) and click the green **Run (▶)** button.

---

## 🌐 Connected Live Endpoints

The app communicates with your AWS cloud backend:
- Health Status: `GET http://16.178.136.239:8000/health`
- Queue Headroom: `GET http://16.178.136.239:8000/api/v1/queues`
- Monitored Repos: `GET http://16.178.136.239:8000/api/v1/github/repos`
- PR Analysis Runs: `GET http://16.178.136.239:8000/api/v1/runs`
- Merge Queue: `GET / POST http://16.178.136.239:8000/api/v1/merge-queue/*`
- Feedback Buffer: `POST http://16.178.136.239:8000/api/v1/feedback`
