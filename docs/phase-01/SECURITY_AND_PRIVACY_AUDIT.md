# SECURITY_AND_PRIVACY_AUDIT.md
## Battery Sentinel Pro (Netra) — Security and Privacy Audit

**Phase:** Phase 01 — Existing Architecture Audit + Central Unit Consolidation  
**Target:** Security, offline AI execution, permissions, and data privacy verification.

---

### 1. Data Collection & Local Storage
- **Source File Path:** `app/src/main/java/com/example/data/local/NetraDatabase.kt`
- **Implementation Behaviour:** All telemetry logs, charging sessions, and historical records are stored locally in the Room database (`netra_database`) on device internal storage.
- **Privacy Guarantee:** No personal telemetry or history is transmitted automatically to external servers.

### 2. Offline AI & Network Access
- **Source File Path:** `app/src/main/java/com/example/ai/GeminiAiService.kt` & `FirebaseAiHealthService.kt`
- **Implementation Behaviour:** AI features operate via local heuristic fallbacks by default (`CLOUD_AI_ENABLED = false`). Cloud calls to Gemini API occur only when explicitly requested by the user and when API keys are configured.
- **Network Usage:** `INTERNET` permission is used exclusively for checking GitHub release versions and optional user-triggered AI requests.

### 3. Permissions & Scoping
- **Dangerous Permissions:** `POST_NOTIFICATIONS`, `BLUETOOTH_CONNECT`, `READ_PHONE_STATE`, `ACCESS_FINE_LOCATION`, `PACKAGE_USAGE_STATS`.
- **Audit Finding:** Permissions are requested transparently via user onboarding (`PermissionOnboardingHost`) with clear explanations.
