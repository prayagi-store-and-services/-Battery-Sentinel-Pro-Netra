# Phase 01 - Security and Privacy Audit

Repo: `prayagi-store-and-services/-Battery-Sentinel-Pro-Netra`, commit `7c4826e3`.
Method: manifest review, source review of every network call site, secret handling review, exported-component review. No APK was decompiled, no malware or code scan was run, and no penetration test was performed. Nothing in this document is a certification or a "security patch" claim.

## 1. Permission inventory (manifest, `app/src/main/AndroidManifest.xml`)

| Permission | Line | Why it is declared | Risk assessment |
|---|---|---|---|
| `INTERNET` | 6 | Update metadata, feedback, stability reports | Expected for a networked app |
| `WRITE_SECURE_SETTINGS` | 8 | Declared for the opt-in GPS power feature; only grantable through a one-time ADB step | High privilege. Must never be requested silently; see finding S3 |
| `SYSTEM_ALERT_WINDOW` | 9 | Charging screen overlay | Sensitive; user granted through system page |
| `ACCESS_NETWORK_STATE` | 10 | Network generation and traffic sampling | Low |
| `RECEIVE_BOOT_COMPLETED` | 11 | 24/7 restart | Expected for a monitor |
| `VIBRATE` | 12 | Alerts | Low |
| `BLUETOOTH`, `BLUETOOTH_ADMIN` (maxSdk 30) | 13-14 | Legacy device list | Low on 31+ |
| `POST_NOTIFICATIONS` | 17 | Status and alerts | Expected |
| `BLUETOOTH_CONNECT` | 18 | Connected devices and battery | Expected on 31+ |
| `READ_PHONE_STATE` | 19 | Network class, SIM readiness | Moderate; only data network type is read |
| `READ_SYNC_SETTINGS`, `WRITE_SYNC_SETTINGS` | 20-21 | Sync pause for the saver | Moderate: pauses **global** auto-sync |
| `WRITE_SETTINGS` | 23 | Brightness and timeout changes for the saver | Moderate: device-wide display settings |
| `ACCESS_COARSE_LOCATION`, `ACCESS_FINE_LOCATION` | 24-25 | Location context, country resolution, GPS feature | High-sensitivity permission; see finding S4 |
| `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | 26-27 | The 24/7 monitor service | Expected |
| `KILL_BACKGROUND_PROCESSES` | 31 | Saver and Thermal Guardian background-app action | Moderate; affects other apps |
| `PACKAGE_USAGE_STATS` | 49-51 | Heat suspects and app drain | Special access; can reveal app usage |
| `REQUEST_INSTALL_PACKAGES` | absent | Not declared | Positive: no install path |

No `QUERY_ALL_PACKAGES` is declared; the `<queries>` block (lines 33-46) is scoped to launcher intents, the Eco package, an HTTPS VIEW intent and the Hub provider authority.

## 2. Network destinations and exactly what leaves the device

| Destination | Trigger | Payload | Evidence |
|---|---|---|---|
| `api.github.com/.../releases/latest` | Update check worker or app open | No body (GET). Response read for version only | `update/AppUpdater.kt:83-90`, `GitHubReleaseUpdater.kt` |
| `.../docs/latest.json` (fallback) | When the API fails | No body (GET) | `update/AppUpdater.kt` |
| `generativelanguage.googleapis.com` (Gemini) | AI insight calls | Battery telemetry prompt | **Gated off**: `CLOUD_AI_ENABLED = false` in `ai/GeminiAiService.kt:22` and `ai/FirebaseAiHealthService.kt:34`; both fall back to local generation |
| Firestore `netra-ai-jan` endpoint string | Present in `ai/` sources | Nothing while the cloud flag is false | Same gate |
| `formsubmit.co/ajax/prayagideepak@gmail.com` | User taps Send in feedback | `FeedbackPayload.fields()`: app name, device model, Android version, app version, user message and/or stack trace, and only those | `util/FeedbackSender.kt:8`, `util/FeedbackPayload.kt:14-30` |
| `BuildConfig.STABILITY_REPORT_URL` | Automatic flush of health reports | Report id, type, component, timestamp, version, manufacturer, model, Android version, central-state summary, capability map | `service/StabilitySentinel.kt:100,166-180`. Empty by default because the Gradle property is unset (`app/build.gradle.kts:19`) |

Static website and social links are opened in a browser, not requested by the app.

## 3. Secrets and key handling

- Build-time secrets come from `.env` through the Gradle secrets plugin (`app/build.gradle.kts:56-60`, `propertiesFileName = ".env"`). `.env` is gitignored (`.gitignore` lists `.env`, `local.properties`, `keystore.properties`, `debug.keystore`).
- `.env.example` ships only the placeholder `GEMINI_API_KEY=MY_GEMINI_API_KEY`.
- `BuildConfig.GEMINI_API_KEY` is therefore blank or placeholder unless a build injects a real key. Both AI services check for blank or `"MY_GEMINI_API_KEY"` before any network call.
- No secret is logged: a grep for log lines containing key/token/password/email returned nothing in `app/src/main/java`.

Finding S1 (`SUSPECTED RISK`, low while cloud AI stays off): if `CLOUD_AI_ENABLED` were ever flipped on, the Gemini key compiled into the APK would be extractable by anyone holding the APK. Recommended correction: keep the flag false, or proxy AI calls through a server that holds the key.

## 4. Exported components

| Component | Exported | Protection | Assessment |
|---|---|---|---|
| `MainActivity` | true | Deep link path prefix `/netra-eco/app/bspn` | Expected for a deep link |
| `NetraMainActivity` | true | `android:enabled="false"` | Dead surface; should be removed to shrink attack surface (finding S2, low) |
| `NetraDeviceAdmin` | true | `android:permission="android.permission.BIND_DEVICE_ADMIN"` | Correctly protected |
| `NetraBatteryWidgetProvider` | true | AppWidget provider | Expected |
| `BatteryMonitorService` | false | - | Correct |
| `BootCompletedReceiver`, `AlarmActionReceiver` | false | - | Correct |
| `FileProvider` | false | `grantUriPermissions` | Correct |
| Bluetooth receiver registration | runtime, `RECEIVER_EXPORTED` | Only protected system actions in the filter, documented in a code comment (`BatteryMonitorService.kt:105-109`) | Acceptable; comment shows the reasoning |

## 5. Transport and storage hardening

- `android:usesCleartextTraffic="false"` and `res/xml/network_security_config.xml` sets `cleartextTrafficPermitted="false"` with system trust anchors only. `VERIFIED IMPLEMENTED`.
- `android:allowBackup="false"` plus explicit `dataExtractionRules` and `fullBackupContent` resources. `VERIFIED IMPLEMENTED`.
- Room database is app-private; no external storage writes were found except generated PDF/CSV shared through FileProvider.
- No self-update: `AppUpdater.kt:6` states no downloader or installer remains, `GitHubReleaseUpdater.kt:2` confirms, and the manifest declares no `REQUEST_INSTALL_PACKAGES`. `VERIFIED IMPLEMENTED`.

## 6. Privacy-relevant behaviour

| Behaviour | Assessment |
|---|---|
| Battery/thermal telemetry stays on device | `VERIFIED IMPLEMENTED`: the only cloud AI paths are behind a compile-time false flag |
| User-initiated feedback goes through a third-party relay (formsubmit.co) | `VERIFIED IMPLEMENTED` with explicit disclosure text in `FeedbackPayload.disclosure()`; note that a third party processes the mail (finding S5, informational) |
| Crash reports stay on device until the user sends them | `VERIFIED IMPLEMENTED`: `StabilitySentinel.flushPendingReports` skips user-review-only crash files |
| Location permission declared | `SUSPECTED RISK` (S4): the code uses location for country context and the GPS feature, but a coarse/fine location grant on a battery monitor is a large permission for the value it returns. Recommended correction: confirm whether the GPS feature is still wanted; if not, drop the permission with the feature |
| Global device settings changed by the app (brightness, screen timeout, master sync) | `SUSPECTED RISK` (S6): a battery app that can switch off device-wide auto-sync should say so plainly in the UI at the moment of change; source shows consent gates (`SavingConsent`), UI copy not verified |
| Other apps' background processes killed | `SUSPECTED RISK` (S7): `killBackgroundProcesses` is used by `SaverEngine.kt:163` and `ThermalGuardianController.kt:232`. Documented as background-only, but users should be told which apps were closed |

## 7. Findings summary

| ID | Severity | Finding | Evidence | Recommended correction |
|---|---|---|---|---|
| S1 | Low (conditionally high) | Gemini key would be extractable if cloud AI is enabled | `ai/GeminiAiService.kt:22`, `.env` pipeline | Keep flag false; proxy if ever enabled |
| S2 | Low | Exported but disabled `NetraMainActivity` | Manifest 105-115 | Remove the component |
| S3 | Medium | `WRITE_SECURE_SETTINGS` declared; an experimental `Settings.Global` network-mode write exists | Manifest 8; `NetworkSwitchCoordinator.kt:150-193` | Keep behind explicit opt-in, keep the saved-original restore, and label it unverified in UI (code already does the last two) |
| S4 | Medium | Location permissions declared on a battery monitor | Manifest 24-25 | Re-justify or remove with the feature |
| S5 | Informational | Feedback routed via formsubmit.co to a personal Gmail | `util/FeedbackSender.kt:8` | Disclose the relay in the app copy (partially done) |
| S6 | Medium | Device-wide sync and display settings can be changed | `SavingConsent.kt:37-47`, `SaverEngine.kt:129-135` | Keep consent gating; make the scope explicit |
| S7 | Medium | Background processes of other apps are killed | `SaverEngine.kt:163`, `ThermalGuardianController.kt:232` | Log and show what was closed |

## 8. Not verified

- No malware, code-integrity or dependency-CVE scan was run in this audit (CI runs CodeQL separately; that result is not restated here).
- No APK was decompiled and no signature was inspected.
- No runtime permission behaviour, Play Protect state or Play Console policy status was checked.
