# Phase 01 - NETRA Requirements Gap Analysis

Repo: `prayagi-store-and-services/-Battery-Sentinel-Pro-Netra`, commit `7c4826e3`.
Method: source inspection against the eight verification areas required for this correction. Each area states what exists, what is missing, and the smallest correction that does not rewrite the app. Phase mapping refers to the existing ten-phase roadmap (`docs/IDEAL_STATE_ENGINE_ROADMAP.md`), which was not modified.

---

## A. Central Data Center

**Required:** one source of truth, no duplicate state managers, no competing collectors or controllers, no unnecessary polling, consistent event delivery, working state restoration.

| Item | State | Evidence |
|---|---|---|
| Single canonical state | `VERIFIED IMPLEMENTED` | `service/NetraCentralDataCenter.kt` holds `centralState: StateFlow<NetraCentralState>`; it is the only writer of battery facts |
| Single collector for battery broadcasts | `VERIFIED IMPLEMENTED` | Only `BatteryMonitorService` registers the battery receiver (`:57, 232-247`) |
| Duplicate state surfaces | `CONFIRMED DEFECT` (architectural) | `BatteryMonitorService._liveTelemetryFlow` (`:198-199, 290, 323-338`) duplicates level/temp/charging; `LivePowerTelemetry` and `LiveChargingSessionEngine` re-derive charging state independently |
| Competing controllers | `PARTIALLY IMPLEMENTED` | Thermal Guardian, Saver, ProfileApplier and ScreenOffSaver all write brightness through `SavingSettings`, coordinated only by a consent object, not a scheduler |
| Unnecessary polling | `SUSPECTED RISK` | 45 s supervisor refresh chain (`BatteryMonitorService.kt:274-300`) |
| Event delivery consistency | `PARTIALLY IMPLEMENTED` | Battery intents go through a conflated channel (`:58`), thermal and Bluetooth are separate listeners; there is no single ordered event bus |
| State restoration | `PARTIALLY IMPLEMENTED` | Boot receiver restarts the service; brightness/sync restore only if the app was the writer; network experiment restores the saved original |

**Gap A1:** two truths for battery level/temperature/charging. **Correction:** make `centralState` the only source and turn `_liveTelemetryFlow` into a derived view of it (no independent writes). Phase 1 work, no schema change.
**Gap A2:** no arbiter between brightness writers. **Correction:** a small "display owner" token in `SavingSettings` so the last writer restores in order.

## B. Battery

| Item | State | Evidence |
|---|---|---|
| Monitoring | `VERIFIED IMPLEMENTED` | Broadcast driven, field-level status |
| Charging detection | `VERIFIED IMPLEMENTED` | `EXTRA_STATUS`, `EXTRA_PLUGGED`, canonical plugged type |
| Charging speed calculation | `VERIFIED IMPLEMENTED` with caveats | `EnergyCounterSpeedPolicy` (10 s window), `ChargingSpeedEngine` (mA/uA heuristic) |
| Battery health | `ANDROID LIMITATION` | `BatteryDegradationPredictor` publishes unavailable without calibrated capacity |
| Autonomous optimisation | `PARTIALLY IMPLEMENTED` | `SaverEngine` and `ProfileApplier` change brightness/timeout/sync and ask Android to end background processes; nothing touches charging |
| Wrong or unavailable readings | `PARTIALLY IMPLEMENTED` | `FieldStatus` and plausibility guards exist; unit heuristic can still misjudge |

**Gap B1:** health percent has no real source. **Correction:** keep the honest "unavailable" and remove any UI copy that implies a measured health number (Phase 1, copy only).
**Gap B2:** calibration is a stub. **Correction:** either hide the calibration surface or label it explicitly as not implemented (`BatteryCalibrationManager.kt:17-20`).

## C. Thermal

| Item | State | Evidence |
|---|---|---|
| Sensors and thermal APIs | `VERIFIED IMPLEMENTED` | Battery temperature plus `PowerManager` thermal status (API 29+); ambient sensor only when present |
| Units and sources | `VERIFIED IMPLEMENTED` | Battery temp from `EXTRA_TEMPERATURE` (tenths of a degree), voltage mV, current uA with heuristic |
| Critical protection | `PARTIALLY IMPLEMENTED` | Zones to 45 C with warnings and dimming; no hardware protection possible |
| Charging control | `ANDROID LIMITATION` | No API; refused in code |
| Recovery and safety | `VERIFIED IMPLEMENTED` | Recovery below 37 C for 60 s, controls restored only if the app wrote them |

**Gap C1:** the controller's own doc claims it never force-stops apps while it does. **Correction:** fix the doc, and state the force-stop in user copy.
**Gap C2:** thermal status mapping (vendor levels 3/4) is a heuristic. **Correction:** document it and keep temperature as the primary signal.

## D. Network and Dual SIM

| Item | State | Evidence |
|---|---|---|
| Monitoring | `VERIFIED IMPLEMENTED` | Generation, SIM ready, service state, call state, traffic sampling |
| SIM1/SIM2 capability reporting | `MISSING` | Only `getDefaultDataSubscriptionId()` is used to name a setting; no per-SIM enumeration |
| Signal quality | `MISSING` | No `getSignalStrength`/`getCellSignalStrengths` call anywhere |
| Transitions | `PARTIALLY IMPLEMENTED` | Screen-off suggestion and radio-time accounting |
| Real switching controls | `ANDROID LIMITATION` | Experimental `Settings.Global` write behind ADB-granted `WRITE_SECURE_SETTINGS`, marked unverified |

**Gap D1:** the app has no per-SIM view. **Correction:** either add read-only per-SIM reporting where the API allows it, or state plainly that dual-SIM switching is not supported.
**Gap D2:** signal quality is absent. **Correction:** treat as Phase 6 scope, not Phase 1.

## E. Bluetooth

| Item | State | Evidence |
|---|---|---|
| Connected devices | `VERIFIED IMPLEMENTED` | A2DP/HEADSET proxies plus GATT state |
| Earbud left/right/case battery | `OEM DEPENDENT` | Reflection on hidden `getBatteryLevel()` (`BluetoothHelper.kt:132`) |
| Android API limits | `VERIFIED IMPLEMENTED` as documentation | Comment at `BluetoothHelper.kt:21` states the value comes from the platform when available |

**Gap E1:** per-bud and case values are rarely exposed. **Correction:** keep "when the platform reports it" wording; never show a placeholder as a real number.

## F. Offline AI and privacy

| Item | State | Evidence |
|---|---|---|
| Real local AI execution | `PARTIALLY IMPLEMENTED` | Answers are rule-based local fallbacks (`generateLocalFallback`, `generateLocalLongevityFallback`); no on-device model runs |
| Network-accessing components | `VERIFIED IMPLEMENTED` as an inventory | GitHub metadata, docs JSON, feedback relay, optional stability endpoint, Gemini endpoints behind a false flag |
| External APIs / cloud | `VERIFIED IMPLEMENTED` (disabled) | `CLOUD_AI_ENABLED = false` in both AI services |
| Personal data transmission | `PARTIALLY IMPLEMENTED` | Feedback and stability payloads are explicit and user-gated; no battery telemetry leaves the device |
| Unnecessary permissions | `SUSPECTED RISK` | Location permissions declared; `WRITE_SECURE_SETTINGS` declared |
| Sensitive logging | `VERIFIED IMPLEMENTED` | No log line contains keys, tokens, passwords or email addresses |

**Gap F1:** the product says "AI" while shipping local rules. **Correction:** say "on-phone analysis" in UI copy unless a cloud path is enabled with consent.

## G. Power and performance

See `POWER_AND_RESOURCE_AUDIT.md`. Gaps: no measurement of own drain (G1, `NOT VERIFIED`), 45 s supervisor cost (G2, `SUSPECTED RISK`), kill-background side effects (G3, `SUSPECTED RISK`).

## H. Android and OEM

See `ANDROID_OEM_CAPABILITY_MATRIX.md`. Gaps: no tested device list (H1, `NOT VERIFIED`), earbud battery and background survival are OEM dependent (H2), the experimental network write needs ADB (H3).

---

## Documentation inconsistencies (investigated, not changed)

| # | Inconsistency | Evidence | Recommended correction |
|---|---|---|---|
| D1 | README states v2.2.44 as current (checked 16 Nov 2026) | `README.md:5` | Update to the current release line and date, or point at `CHANGELOG.md` instead of a pinned version |
| D2 | WHATS_NEW top entry is 2.2.44 while CHANGELOG Unreleased describes 2.2.50 | `WHATS_NEW.md` vs `CHANGELOG.md` | Regenerate WHATS_NEW from the released CHANGELOG section |
| D3 | Manifest comment describes a GitHub APK install flow that no longer exists | `AndroidManifest.xml:29-30` vs `update/AppUpdater.kt:6` | Delete the stale comment |
| D4 | Thermal Guardian KDoc says it never force-stops apps; the code does | `ThermalGuardianController.kt:36` vs `:232` | Correct the KDoc |
| D5 | README scope section is written for v2.2.22 | `README.md:7,39` | Re-verify the scope list against current code or date-stamp it |

Production docs and release configuration were not modified by this audit; these are recommendations for an owner-approved documentation PR.

## Priority order for correction (no code changed here)

1. Fix the two documentation defects that mislead engineers and users (D3, D4).
2. Correct the release line in README and WHATS_NEW (D1, D2).
3. Collapse the duplicate telemetry truth (A1) with tests around `centralState`.
4. Add a display-owner arbiter (A2).
5. Hide or label the calibration stub (B2).
6. Measure own drain before defending the 45 s supervisor (G1, G2).
