# Phase 01 - Existing Architecture Map

Repo: `prayagi-store-and-services/-Battery-Sentinel-Pro-Netra`, commit `7c4826e3`.
Method: read-only source inspection. No build or runtime trace was captured, so every runtime statement below is a **source-level** statement, not an observed device trace.

## 1. Runtime shape (single process, single foreground service)

```
Android platform
  ├─ ACTION_BATTERY_CHANGED / POWER_CONNECTED / POWER_DISCONNECTED / SCREEN_ON / SCREEN_OFF  (sticky + broadcasts)
  ├─ PowerManager.OnThermalStatusChangedListener (API 29+)
  ├─ Bluetooth ACL / adapter broadcasts
  └─ BOOT_COMPLETED, MY_PACKAGE_REPLACED
        │
        ▼
BatteryMonitorService (foreground, specialUse)          service/BatteryMonitorService.kt:42
  ├─ batteryReceiver  -> Channel<Intent> CONFLATED      :57, :300-330
  ├─ bluetoothReceiver -> checkBluetoothUpdates()       :107-117, :133
  ├─ LifecycleTracker (screen on/off, power-save)       service/LifecycleAwarePolling.kt:18
  ├─ supervisor coroutine loop                          :274-300
  │     interval 45 s, or 900 s while ideal state active
  │     -> startCollectorsAndPolling(), expireTelemetryFreshness(),
  │        NetworkSwitchCoordinator.sampleRadioTime(), refreshSystemMetrics(),
  │        TelemetrySentinel.checkStaleStatus()
  └─ processBatteryChangedIntent()                      :302-500
        -> NetraCentralDataCenter.processRawInput(...)  (level, scale, status, plugged,
                                                        temp, voltage, current uA, energy counter)
        -> notifications, thermal velocity, ETA, alert decisions
        │
        ▼
NetraCentralDataCenter (singleton, the central data centre)   service/NetraCentralDataCenter.kt:27
  ├─ centralState: StateFlow<NetraCentralState>   (109 val fields, model/NetraCentralState.kt)
  ├─ publishTelemetryState()                      :1006
  ├─ refreshSystemMetrics(), refreshCapabilities(), refreshAudioRouting(), refreshLocationContext()
  └─ Bluetooth history (SharedPreferences)        :1263-1308

Engines fed by the data centre (all in com.example.service unless noted)
  ├─ ThermalGuardianController + ThermalGuardianPolicy (stages, logs, brightness, heat suspects)
  ├─ ChargerThermalGuard (5 min trend advice)
  ├─ ThermalCauseInvestigator (ambient sensor listener)
  ├─ ChargingSpeedEngine + EnergyCounterSpeedPolicy + LiveChargingSessionEngine
  ├─ SaverEngine / ActivePowerSaver / ScreenOffSaver / SavingSettings / SavingConsent
  ├─ NetworkOptimizationEngine + NetworkSwitchCoordinator (suggestion only)
  ├─ AnnouncementEngine (TTS queue), PercentAnnouncementController, ContinuousChargeAlertController
  ├─ TelemetrySentinel (health report), StabilitySentinel + StabilityHealthWorker
  ├─ GpsPowerController (ADB-granted), LocationCountryResolver, GeoGuard
  └─ ai/* : GeminiAiService, FirebaseAiHealthService (both cloud-gated off),
           BatteryDegradationPredictor, NightChargingThrottler, OptimalChargingWindowAdvisor,
           ProfileApplier, BatteryCalibrationManager (stub)

Presentation
  ├─ NetraViewModel (viewmodel/NetraViewModel.kt) -> screens/components (Compose)
  ├─ NetraBatteryWidgetProvider (appwidget)
  └─ ChargingScreenActivity (overlay, showWhenLocked)
```

## 2. Component responsibilities

| Layer | Component | Responsibility | Evidence |
|---|---|---|---|
| Ingestion | `BatteryMonitorService` | Only component that registers battery/screen/Bluetooth receivers and the thermal listener | `BatteryMonitorService.kt:57-117, 171-273` |
| Canonical state | `NetraCentralDataCenter` | Merges raw inputs into `NetraCentralState`, field-level `FieldStatus` (LIVE/STALE/UNAVAILABLE), publishes to UI | `NetraCentralDataCenter.kt:1006+`, `model/NetraCentralState.kt` |
| Supervision | supervisor loop + `TelemetrySentinel` | Restarts collectors, expires stale fields, health states HEALTHY/DEGRADED/STALE/UNAVAILABLE/FAILED/RECOVERING | `BatteryMonitorService.kt:274-300`, `TelemetrySentinel.kt:15-24` |
| Policy | `ThermalGuardianPolicy` | Pure zone/phase machine with cooldowns, no hardware access | `ThermalGuardianPolicy.kt:20-103` |
| Actuation | `ThermalGuardianController`, `SaverEngine`, `ProfileApplier` | Brightness (`Settings.System`), sync pause (`ContentResolver.setMasterSyncAutomatically`), `killBackgroundProcesses` | `ThermalGuardianController.kt:225-240`, `SavingConsent.kt:37-47`, `SaverEngine.kt:141-163` |
| Notify/announce | `AnnouncementEngine`, notification channels | TTS queue with priorities, alert channels | `BatteryMonitorService.kt:755-822`, `AnnouncementEngine.kt` |
| Storage | Room (`NetraDatabase` v1) | `battery_telemetry`, `charging_sessions`, `activity_logs` | `data/local/*` |
| Update | `AppUpdater`, `UpdateCheckWorker`, `AutomaticUpdateNotice` | Metadata only, Eco page routing | `update/AppUpdater.kt:6,83`, `update/AutomaticUpdateNotice.kt:68` |
| Safety limits | `NightChargingThrottler`, `BatteryCalibrationManager`, `BatteryDegradationPredictor` | Explicitly unavailable behaviour | `ai/NightChargingThrottler.kt`, `ai/BatteryCalibrationManager.kt`, `ai/BatteryDegradationPredictor.kt:52` |

## 3. State holders (duplication analysis)

The prompt for this phase asks specifically for duplicate state managers. Measured result:

| State holder | File | Content | Duplicate? |
|---|---|---|---|
| `centralState: StateFlow<NetraCentralState>` | `NetraCentralDataCenter.kt` | All battery, thermal, charging, network, Bluetooth, capability facts | Canonical |
| `BatteryMonitorService._liveTelemetryFlow` | `BatteryMonitorService.kt:198,290,323-338` | level, isCharging, temperature, voltage, current, ETA | **Parallel copy** used as a fallback source and consumed by Thermal Guardian |
| `LivePowerTelemetry` | `service/LivePowerTelemetry.kt:42` | derived UI power view (min/max/average current, ETA) | Derived, but recomputes classification independently |
| `LiveChargingSessionEngine` | `service/LiveChargingSessionEngine.kt:125+` | ~1 s sampler while the charging screen is visible | Second sampling clock for the same hardware |
| `TelemetrySentinel.healthReport` | `TelemetrySentinel.kt` | health state of the pipeline | Not duplicate data, duplicate view of freshness |

Consequence: three independent derivations of charging/level/ETA exist (`centralState`, `_liveTelemetryFlow` + `LivePowerTelemetry`, `LiveChargingSessionEngine`). They are reconciled by hand-written fallback chains (`canonical.x ?: _liveTelemetryFlow.value.x`) rather than one source. This is the main consolidation target for Phase 1 and it is `PARTIALLY IMPLEMENTED` today.

## 4. Polling and event model

| Trigger | Interval | Evidence |
|---|---|---|
| Battery facts | Platform broadcast (event driven), conflated channel | `BatteryMonitorService.kt:57-58, 245-265` |
| Supervisor maintenance | 45 s, 900 s when ideal state active | `BatteryMonitorService.kt:277-278` |
| Thermal Guardian policy clock | 60 s cool, 30 s monitor, 15 s light, 8 s active, 5 s severe | `ThermalGuardianPolicy.kt:61-65` |
| Screen-off confirmation | 5 s debounce | `LifecycleAwarePolling.kt:40` |
| Charger trend advice | 10 s sample, 5 min window, 90 s minimum span | `ChargerThermalGuard.kt:16-18` |
| Charging screen sampler | ~1 s while visible and charging | `LiveChargingSessionEngine.kt:125` |
| Stability health worker | 1 h periodic | `StabilityHealthScheduler.kt:13` |
| Eco metadata notice worker | periodic, `ExistingPeriodicWorkPolicy.KEEP` | `AutomaticUpdateNotice.kt:68-74` |
| Thermal listener | Event driven (API 29+) | `BatteryMonitorService.kt:171-190`, `ThermalGuardianController.kt:96-104` |

## 5. Lifecycle and restoration

- `BootCompletedReceiver` restarts the service on BOOT_COMPLETED, MY_PACKAGE_REPLACED and power events (manifest 155-165).
- `CrashRecoveryGate` and `StabilitySentinel` persist a crash-recovery record; `CrashRecoveryGate.kt` holds its own state flow.
- Screen-off while charging re-opens the charging screen only if the user enabled it and overlay permission exists (`BatteryMonitorService.kt:85-97`).
- Thermal Guardian restores brightness only if it was the writer (`ThermalGuardianController.restoreBrightnessIfOurs`), and the experimental network write always stores the original mode before writing (`NetworkSwitchCoordinator.kt:166-190`).

## 6. Structural weaknesses (source-level)

1. `BatteryMonitorService` is 848 lines and mixes ingestion, notifications, alert policy, ETA and screen control. It is the single largest change-risk file.
2. `NetraCentralState` has 109 `val` fields in one data class (`model/NetraCentralState.kt`, 330 lines). Every publish copies the whole object (`publishTelemetryState`).
3. `NetraCentralDataCenter` is 1404 lines and both owns state and performs IO (SharedPreferences history, location, capabilities, audio routing).
4. The parallel `_liveTelemetryFlow` creates a second truth for level, temperature and charging (see section 3).
5. `NetraMainActivity` is an exported, disabled launcher activity: dead surface that still appears in the manifest.
6. Thermal Guardian's own documentation contradicts its force-stop behaviour (see `COMPLETE_SOURCE_AUDIT.md` finding 4).

No architecture was changed by this audit.
