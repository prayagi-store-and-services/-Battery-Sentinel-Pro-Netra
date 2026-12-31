# EXISTING_ARCHITECTURE_MAP.md
## Battery Sentinel Pro (Netra) — Existing Architecture Map

**Phase:** Phase 01 — Existing Architecture Audit + Central Unit Consolidation  
**Target:** Architecture mapping, data flow analysis, and Central Data Center verification.

---

### 1. Architectural Style & Components
- **Pattern:** MVVM (Model-View-ViewModel) + Central Data Center pattern.
- **UI Framework:** Jetpack Compose, Navigation Compose, Material Design 3.
- **State Management:** `StateFlow` and `SharedFlow` exposed via ViewModels and collected in Compose using `collectAsStateWithLifecycle()`.

### 2. Central Data Center & Single Source of Truth Audit
- **Source File Path:** `app/src/main/java/com/example/service/NetraCentralDataCenter.kt`
- **Class / Function:** `NetraCentralDataCenter`
- **Implementation Behaviour:** Coordinates central device telemetry, persistence states, and capability registries.
- **Audit Findings & Risks:**
  - *Finding 1:* `NetraCentralDataCenter` acts as the primary central unit, but certain services (`BatteryMonitorService`, `ThermalGuardianController`) maintain their own internal state flows (`liveTelemetryFlow`, `ThermalGuardianLog`).
  - *Confirmed Defect / Risk:* Potential state divergence between standalone collectors and Central Data Center state if not fully synchronized.
  - *Recommended Correction:* Route all telemetry and sensor event streams through `NetraCentralDataCenter` as mandated by Phase 1 of `docs/IDEAL_STATE_ENGINE_ROADMAP.md`.
- **State Restoration:** Handled via `SavingSettings.startNewProcessSessions()` and SharedPreferences/Room persistence stores upon process recreation.
