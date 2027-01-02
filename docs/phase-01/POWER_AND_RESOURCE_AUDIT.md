# Phase 01 - Power and Resource Audit

Repo: `prayagi-store-and-services/-Battery-Sentinel-Pro-Netra`, commit `7c4826e3`.
Method: source inspection of every loop, timer, worker, sensor listener, wakelock, notification and database write path.

**No power measurement was taken.** No `dumpsys batterystats`, no per-hour drain figure, no CPU or RAM profile, no screen-off soak test was run for this audit. Every number below is a code constant, not a measurement. Any drain claim would be fabrication.

## 1. Repeating work, measured from source

| Work | Period | Where | While screen off? | Assessment |
|---|---|---|---|---|
| Supervisor maintenance loop | 45 s; 900 s when ideal state active | `BatteryMonitorService.kt:277-278` | Yes (foreground service) | Main recurring cost. Each tick calls `refreshSystemMetrics`, `expireTelemetryFreshness`, radio sample and `checkStaleStatus` |
| Battery facts | Platform broadcast only | `BatteryMonitorService.kt:57, 245-265` | Yes, event driven | Cheap, no polling |
| Thermal Guardian policy clock | 60 s cool / 30 s monitor / 15 s light / 8 s active / 5 s severe | `ThermalGuardianPolicy.kt:61-65` | Yes | 5 s cadence only during a heat episode |
| Charger trend advice | 10 s sample, 5 min window | `ChargerThermalGuard.kt:16-18` | Yes while charging | Bounded deque, cheap |
| Screen-off confirmation debounce | 5 s one-shot | `LifecycleAwarePolling.kt:40` | Yes | Negligible |
| Charging screen sampler | ~1 s | `LiveChargingSessionEngine.kt:125` | Only while the charging screen is visible and charging | Highest cadence in the app, but screen-visible only |
| Stability health worker | 1 h periodic, unique work | `StabilityHealthScheduler.kt:13-17` | WorkManager decides | Bounded |
| Eco metadata notice worker | Periodic, `KEEP` | `update/AutomaticUpdateNotice.kt:68-74` | WorkManager decides | Network only when due |

## 2. Things that are absent (positive findings)

| Check | Result | Evidence |
|---|---|---|
| Partial wakelocks | None | Only `TtsAudioFocusController.acquire()` (audio focus, not a wakelock) |
| `AlarmManager` scheduled alarms | None scheduled | `AlarmManager` appears once, as a capability probe in `CentralCapabilityRegistry.kt:235`; no `setExact`/`setAlarmClock` anywhere |
| Continuous sensor listeners | Only two, both conditional | `ThermalCauseInvestigator.kt:35` (ambient sensor, registered only during investigation) and `GpsPowerController.kt:127` (only with the GPS feature) |
| Wake-up receivers | Only boot/package-replaced/power events | Manifest 155-165 |
| Background location tracking | None found | No `FusedLocationProvider` (dependency commented out), no continuous location request |

## 3. Foreground service

- Type `specialUse` with an explicit `PROPERTY_SPECIAL_USE_FGS_SUBTYPE` description (manifest 128-138). This is the Play-policy-sensitive part of the design: an always-on monitor must keep that justification accurate.
- Started with `startForeground(NOTIFICATION_ID, ...)` at `BatteryMonitorService.kt:153` and restarted via `startForegroundService` at line 839.
- The notification is rebuilt on every publish path (`updateForegroundNotification`), which is the normal cost of a live status notification.

## 4. Resource-heavy behaviours that need measurement (not measured here)

| Behaviour | Why it can cost power | Evidence | Status |
|---|---|---|---|
| 45 s supervisor doing capability, audio-routing, location and metric refresh | ~1,900 wake-ups a day, each with several system-service calls | `BatteryMonitorService.kt:274-300` -> `NetraCentralDataCenter.refreshSystemMetrics/refreshCapabilities/refreshAudioRouting/refreshLocationContext` | `SUSPECTED RISK`: measure before defending the interval |
| `killBackgroundProcesses` on heat suspects | Other apps restart afterwards, which can cost more power than it saves | `ThermalGuardianController.kt:225-240`, `SaverEngine.kt:141-163` | `SUSPECTED RISK`: effect unmeasured |
| Global auto-sync pause | Stops sync device-wide; on restore, sync bursts can spike | `SavingConsent.kt:46-47` | `SUSPECTED RISK` |
| TTS announcements | Audio focus plus speech synthesis | `AnnouncementEngine.kt` | Bounded by cooldowns (`ThermalGuardianPolicy.kt:59-60`) |
| Room writes per battery sample | One record per battery broadcast | `data/local/BatteryDao.kt` | `NOT VERIFIED`: retention and write frequency not measured |

## 5. Screen-off behaviour (source-level)

- On confirmed screen off (5 s debounce) the service calls `NetworkSwitchCoordinator.onScreenOff`, `ScreenOffSaver.onScreenOff` and `updateScreenState` (`BatteryMonitorService.kt:203-215`).
- When ideal state is active the supervisor interval relaxes from 45 s to 900 s (`:277`), which is the app's main self-throttle.
- Thermal Guardian keeps its policy clock but reads no hardware itself; it consumes the telemetry flow (`ThermalGuardianController.kt:88-104`).

## 6. Does NETRA drain its own battery?

Unknown. This audit found no measurement and the repository contains no committed drain test result. What can be said from source:

- There is no wakelock and no scheduled alarm, so the app cannot hold the CPU awake on its own.
- The recurring cost is the 45 s supervisor plus the foreground notification, with a 900 s fallback when ideal state is active.
- The two behaviours most likely to cost more than they save are the 45 s supervisor refresh chain and `killBackgroundProcesses`.

Recommended measurement method for Phase 2 (not run here): a 6 to 8 hour screen-off soak with the app enabled versus disabled, same build, same device, `dumpsys batterystats --charged` before and after, and `dumpsys power` for wakeup counts.

## 7. Findings

| ID | Classification | Finding | Correction |
|---|---|---|---|
| P1 | `SUSPECTED RISK` | 45 s supervisor performs several system-service refreshes per tick, all day | Measure; if the cost is visible, move capability/audio/location refresh to a slower cadence than the freshness check |
| P2 | `SUSPECTED RISK` | Killing background processes may increase total drain through restarts | Measure app restart cost; consider advisory-only mode |
| P3 | `VERIFIED IMPLEMENTED` | No wakelocks, no alarms, no continuous sensors | None |
| P4 | `NOT VERIFIED` | Own-battery drain, CPU and RAM overhead | Phase 2 soak test |
| P5 | `PARTIALLY IMPLEMENTED` | Idle relaxation exists but only when ideal state is active | Confirm the activation rule is reachable in normal use |
