# FEATURE_IMPLEMENTATION_MATRIX.md
## Battery Sentinel Pro (Netra) — Feature Implementation Matrix

**Phase:** Phase 01 — Existing Architecture Audit + Central Unit Consolidation  
**Target:** Rigorous evaluation of all app features with evidence, risk classification, and corrections.

---

| Feature Name | Exact Source File Path | Class / Function | Current Status | Technical Weakness | User Impact | Recommended Correction | Verification Method |
|---|---|---|---|---|---|---|---|
| Live Battery Gauge | `app/src/main/java/com/example/ui/screens/HomeScreen.kt` | `HomeScreen` | VERIFIED IMPLEMENTED | Relies on Android broadcast intent frequency. | Minimal delay in gauge updates. | Maintain reactive flow collection. | UI inspection & unit tests |
| Charging Speed Engine | `app/src/main/java/com/example/service/ChargingSpeedEngine.kt` | `ChargingSpeedEngine` | VERIFIED IMPLEMENTED | Current readings depend on hardware support. | Some devices report 0mA current. | Provide fallback estimation. | Unit tests |
| Thermal 35°C Mitigation | `app/src/main/java/com/example/service/ThermalGuardianPolicy.kt` | `ThermalGuardianPolicy.onSample` | VERIFIED IMPLEMENTED | OEM background process restrictions limit process killing. | Background apps may persist on MIUI/HyperOS. | Document OEM limitations clearly. | Unit tests (`ThermalGuardianPolicyTest.kt`) |
| AI Longevity Insights | `app/src/main/java/com/example/ai/FirebaseAiHealthService.kt` | `FirebaseAiHealthService` | VERIFIED IMPLEMENTED | Cloud AI requires API key; fallback is local heuristic. | Offline users get heuristic tips instead of cloud LLM. | Ensure local fallback remains robust. | Code inspection |
| Room DB History | `app/src/main/java/com/example/data/local/NetraDatabase.kt` | `NetraDatabase` | VERIFIED IMPLEMENTED | Local SQLite persistence only (no cloud sync). | Data remains device-local (privacy benefit). | None. | DB tests |
| Dual-SIM Monitoring | `app/src/main/java/com/example/service/NetworkOptimizationEngine.kt` | `NetworkOptimizationEngine` | PARTIALLY IMPLEMENTED | Standard Android TelephonyManager limits per-SIM power metrics. | Dual-SIM telemetry is basic. | Document limitations. | Code inspection |
