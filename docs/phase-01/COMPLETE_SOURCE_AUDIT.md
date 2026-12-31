# Phase 01 - Complete Source Audit

Repo: `prayagi-store-and-services/-Battery-Sentinel-Pro-Netra`
Audited commit: `7c4826e3` (main, 31 Dec 2026, after PR #364)
Method: read-only inspection of a fresh clone (git clone, file inventory, targeted source reading). No Gradle build, no test run and no device run were performed for this audit, so **TEST STATUS: NOT RUN** for every finding below unless it cites a committed CI artefact.

Classification legend used across all Phase 01 reports:
`VERIFIED IMPLEMENTED` | `PARTIALLY IMPLEMENTED` | `DOCUMENTATION ONLY` | `CONFIRMED DEFECT` | `SUSPECTED RISK` | `MISSING` | `ANDROID LIMITATION` | `OEM DEPENDENT` | `NOT VERIFIED`

## 1. Repository inventory (measured, not estimated)

| Item | Value | How measured |
|---|---|---|
| Kotlin source files | 404 | `find app/src -name "*.kt" \| wc -l` |
| Unit test methods (`@Test`) | 1089 | `grep -rc '@Test' app/src/test` summed |
| Instrumented test methods | 3 | `grep -rc '@Test' app/src/androidTest` summed |
| Gradle modules | 1 (`:app`) | `settings.gradle.kts` |
| compileSdk / minSdk / targetSdk | 36.1 / 24 / 36 | `app/build.gradle.kts:15,32,33` |
| versionCode / versionName source | `gradle.properties` (`netraVersionCode`, `netraVersionName`) | `app/build.gradle.kts:16-17,34-35` |
| applicationId | `com.aistudio.batterysentinel.ntra` | `app/build.gradle.kts:29` |

Package map (files at package root, `find ... -maxdepth 1`):

| Package | Files | Purpose |
|---|---|---|
| `com.example.service` | 75 | All engines: data centre, monitor service, thermal, charging, saver, network, announcements, telemetry |
| `com.example.ui.components` | 52 | Compose components (cards, graphs, live monitor sections) |
| `com.example.util` | 16 | Bluetooth, permissions, OEM autostart, CSV/PDF, feedback, media |
| `com.example.ui.screens` | 13 | Screens (Status, Battery, Charging, Settings, Logs, ...) |
| `com.example.model` | 11 | Central state, telemetry, events, profiles |
| `com.example.update` | 10 | Metadata-only update check, Eco routing |
| `com.example.ai` | 10 | Gemini/Firebase AI gated services, calibration, degradation, night throttle, profiles |
| `com.example.data.local` | 7 | Room: `battery_telemetry`, `charging_sessions`, `activity_logs` |
| `com.example` (root) | 6 | Application, activities, Brand |
| `com.example.data.repository` | 4 | Settings repository |
| `com.example.receiver` | 3 | Boot, alarm actions, device admin |
| others | 8 | geo, widget, viewmodel, permissions, stats, community, festival, theme |

Dependencies (`app/build.gradle.kts`): Compose BOM, Firebase BOM with `firebase.ai` and `firebase.appcheck.recaptcha`/`debug`, `androidx.work`, Room (runtime + ktx), OkHttp, Retrofit + Moshi converter, Vico charts, coroutines. Firebase Auth/Firestore/Camera/DataStore are commented out. Gradle resolution strategy pins patched Netty, Bouncy Castle, httpclient, commons-lang3 and Guava for Dependabot alerts.

## 2. Entry points and Android components

| Component | Type | Evidence | Note |
|---|---|---|---|
| `NetraApplication` | Application | `app/src/main/java/com/example/NetraApplication.kt` | Holds `centralDataCenter`, `settingsRepository`, `announcementEngine` |
| `MainActivity` | Activity (exported, deep link `/netra-eco/app/bspn`) | Manifest lines 86-102 | Primary UI |
| `NetraMainActivity` | Activity (exported, `android:enabled="false"`) | Manifest lines 105-115 | Disabled duplicate launcher; dead surface |
| `ChargingScreenActivity` | Activity (not exported, `showWhenLocked`) | Manifest lines 117-127 | Charging overlay |
| `BatteryMonitorService` | Foreground service, `specialUse` | Manifest 128-138; `BatteryMonitorService.kt:153` | Single 24/7 monitor |
| `BootCompletedReceiver` | Receiver (not exported) | Manifest 155-165 | BOOT_COMPLETED, MY_PACKAGE_REPLACED, POWER_CONNECTED/DISCONNECTED |
| `AlarmActionReceiver` | Receiver (not exported) | Manifest 141 | Notification action handling |
| `NetraDeviceAdmin` | Receiver (exported, `BIND_DEVICE_ADMIN`) | Manifest 144-152 | Optional force-lock policy, off by default |
| `NetraBatteryWidgetProvider` | AppWidget receiver (exported) | Manifest 167-176 | Single widget |
| `FileProvider` | Provider (not exported) | Manifest 178-186 | PDF/CSV sharing |

## 3. Data layer

Room database `NetraDatabase` (version 1, `data/local/NetraDatabase.kt:14`) with three entities: `BatteryRecord` (`battery_telemetry`), `ChargingSession` (`charging_sessions`), `ActivityLog` (`activity_logs`) and matching DAOs. Settings live in `SentinelSettings` through `SettingsRepository`. Thermal Guardian events go to `ThermalGuardianLog` (own state flow plus file log). Bluetooth history is kept in `SharedPreferences` (`NetraCentralDataCenter.saveBluetoothHistory`/`loadBluetoothHistory`, lines 1263-1308).

## 4. Network surface (every outbound destination found in source)

| Destination | Caller | Data sent |
|---|---|---|
| `api.github.com/repos/.../releases/latest` | `update/AppUpdater.kt:83`, `update/GitHubReleaseUpdater.kt` | None (GET, metadata only; no artifact download or install) |
| `prayagi-store-and-services.github.io/.../latest.json` | `update/AppUpdater.kt` fallback | None (GET) |
| `generativelanguage.googleapis.com/...:generateContent` | `ai/GeminiAiService.kt`, `ai/FirebaseAiHealthService.kt` | Battery telemetry prompt, **gated off** by `CLOUD_AI_ENABLED = false` in both files |
| `firestore.googleapis.com/.../projects/netra-ai-jan/...` | grep hit in `ai/` | Present as an endpoint string; cloud path gated off with the same flag |
| `formsubmit.co/ajax/prayagideepak@gmail.com` | `util/FeedbackSender.kt:8` | User-initiated feedback/crash payload only (`FeedbackPayload.fields()`) |
| `BuildConfig.STABILITY_REPORT_URL` | `service/StabilitySentinel.kt:100` | Health/incident telemetry, only when the build injects a URL; empty by default (`app/build.gradle.kts:19,38`) |

Static links (website, social, privacy) are `Intent.ACTION_VIEW` targets, not requests.

## 5. Highest-signal findings

| # | Area | Classification | Evidence | User impact |
|---|---|---|---|---|
| 1 | Central Data Center exists as the single canonical state | `VERIFIED IMPLEMENTED` | `service/NetraCentralDataCenter.kt` (1404 lines, `centralState`), sole writer of `centralState` for battery facts | One battery truth for UI and engines |
| 2 | A second live telemetry surface runs in parallel | `PARTIALLY IMPLEMENTED` | `BatteryMonitorService._liveTelemetryFlow` (lines 198-199, 290, 323-338) alongside `centralState` | Two copies of level/temp/charging can diverge; UI reads both |
| 3 | Thermal Guardian stages implemented with real thresholds | `VERIFIED IMPLEMENTED` | `service/ThermalGuardianPolicy.kt:48-65` (35/38/39.5/42/45 C, gaps 60/30/15/8/5 s), `ThermalGuardianController.kt` | Working staged behaviour with logs |
| 4 | Thermal Guardian class doc contradicts its own code | `CONFIRMED DEFECT` (documentation) | KDoc line 36 says it never force-stops apps; `applyMonitorControls()` line 232 calls `killBackgroundProcesses` | Misleading engineering doc |
| 5 | Charging speed engine rejects implausible energy-counter rates | `VERIFIED IMPLEMENTED` | `service/EnergyCounterSpeedPolicy.kt` (10 s window, `STABLE_MILLIS`), `ChargingSpeedEngine.kt:21-42` | Honest "Unavailable" instead of a fake Slow |
| 6 | Battery calibration feature is a stub | `DOCUMENTATION ONLY` | `ai/BatteryCalibrationManager.kt:17-20` all methods `= Unit` | Any UI implying calibration would be false |
| 7 | Night charging control is a documented no-op | `ANDROID LIMITATION` | `ai/NightChargingThrottler.kt:16-25` returns the "unavailable" status | Honest: app cannot set charger power |
| 8 | Cloud AI disabled in code, local fallback used | `VERIFIED IMPLEMENTED` (privacy) | `ai/GeminiAiService.kt:22`, `ai/FirebaseAiHealthService.kt:34` both `CLOUD_AI_ENABLED = false` | Battery data not sent to Gemini in this build |
| 9 | Dual SIM switching not implemented as a control | `ANDROID LIMITATION` | `service/NetworkSwitchCoordinator.kt` (suggestion notification; `runExperiment` writes `Settings.Global preferred_network_mode` only with ADB-granted `WRITE_SECURE_SETTINGS`, marked unverified, saved/restored) | No real SIM1/SIM2 switching |
| 10 | Earbud battery read by reflection on a hidden method | `OEM DEPENDENT` | `util/BluetoothHelper.kt:132` `device.javaClass.getMethod("getBatteryLevel")` | Availability varies by device and Android version |
| 11 | Self-update installer removed | `VERIFIED IMPLEMENTED` | `update/AppUpdater.kt:6`, `update/GitHubReleaseUpdater.kt:2`, no `REQUEST_INSTALL_PACKAGES` in manifest | No silent install path |
| 12 | Manifest comment still describes a GitHub APK install flow | `CONFIRMED DEFECT` (documentation) | `AndroidManifest.xml:29-30` vs `AppUpdater.kt:6` | Stale comment |
| 13 | README release line is three releases behind | `CONFIRMED DEFECT` (documentation) | `README.md:5` says v2.2.44 (checked 16 Nov); actual latest tag is v2.2.50 | Owner and users read the wrong version |
| 14 | One hourly worker plus one periodic update worker | `VERIFIED IMPLEMENTED` | `service/StabilityHealthScheduler.kt:13-17` (1 h), `update/AutomaticUpdateNotice.kt:68-74` | Bounded background work |
| 15 | No wakelocks, no scheduled alarms | `VERIFIED IMPLEMENTED` | only `TtsAudioFocusController.acquire()` (audio focus); `AlarmManager` appears only as a capability probe in `CentralCapabilityRegistry.kt:235` | No alarm/wakelock drain |

## 6. Not verified in this audit

- Any build, unit test, instrumentation test or lint run (NOT RUN).
- Physical install, OEM background behaviour, real heat, real drain, earbud battery on any specific headset.
- Play Protect / Play Console status.
- Any performance number (CPU, RAM, battery percent per hour). No such number is claimed in this report.

## 7. Documentation inconsistencies found

1. `README.md:5` states current release v2.2.44 (checked 16 Nov 2026); repository history and `docs/latest.json` carry v2.2.50 (versionCode 130).
2. `README.md:7,39` scope text is written for v2.2.22 and says so.
3. `WHATS_NEW.md` top section is 2.2.44 while `CHANGELOG.md` Unreleased describes the 2.2.50 thermal stage.
4. `AndroidManifest.xml:29-30` comment describes a GitHub APK install flow that no longer exists.
5. `ThermalGuardianController.kt:36` claims no force-stop; line 232 does `killBackgroundProcesses`.

Recommended correction for 1 and 3 is a documentation-only PR that states the current release and points at `CHANGELOG.md`; production docs were not changed in this audit.
