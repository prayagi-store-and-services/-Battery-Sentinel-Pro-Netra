# Phase 01 - Android and OEM Capability Matrix

Repo: `prayagi-store-and-services/-Battery-Sentinel-Pro-Netra`, commit `7c4826e3`.
Method: manifest and source inspection against Android platform capability. No device testing was performed, so no phone model is listed as tested.

## 1. Platform baseline

| Item | Value | Evidence |
|---|---|---|
| minSdk | 24 (Android 7.0) | `app/build.gradle.kts:32` |
| targetSdk / compileSdk | 36 / 36.1 | `app/build.gradle.kts:15,33` |
| Foreground service type | `specialUse` | Manifest 128-138 |

## 2. Capability table

| Capability | Standard public API? | Extra grant needed | OEM dependent? | Evidence | Claim allowed |
|---|---|---|---|---|---|
| Battery level, temperature, voltage, plugged, health code | Yes (`ACTION_BATTERY_CHANGED`) | No | No | `BatteryMonitorService.kt:302-345` | Yes |
| Instant current `BATTERY_PROPERTY_CURRENT_NOW` | Yes, but unit and sign vary by vendor | No | **Yes** | `ChargingSpeedEngine.normalizeToMilliAmps` (`ChargingSpeedEngine.kt:21-42`) | Only with the mA/uA heuristic stated |
| Energy counter `BATTERY_PROPERTY_ENERGY_COUNTER` | Yes, not on all devices | No | **Yes** | `EnergyCounterSpeedPolicy.observe` | Only as "net stored-energy rate" |
| Battery capacity health percent | No reliable public API | - | **Yes** | `ai/BatteryDegradationPredictor.kt:52-61` returns unavailable | No claim; code refuses |
| Charging speed as charger output power | No | - | - | `EnergyCounterSpeedPolicy` doc comment | Only "net energy rate" |
| Stop charging / charge limit | **No API exists** | - | - | `ai/NightChargingThrottler.kt:16-25` | Never claim |
| Thermal status (`getCurrentThermalStatus`, listener) | Yes, API 29+ | No | Vendor-defined levels | `BatteryMonitorService.kt:171-190` | Yes, with vendor caveat |
| Thermal zone temperatures | No public API | - | **Yes** | Not used anywhere (grep found no `THERMAL_ZONE` reads) | No claim |
| Ambient temperature sensor | Yes if hardware exists | No | **Yes**, most phones lack it | `ThermalCauseInvestigator.kt:23-47` | Only when a sensor is present |
| Screen brightness / timeout change | Yes with `WRITE_SETTINGS` | User toggle | No | `SavingConsent.kt:37-45` | Yes |
| Master auto-sync toggle | Yes with `WRITE_SYNC_SETTINGS` | No runtime dialog | No | `SavingConsent.kt:46-47` | Yes, device-wide effect must be stated |
| Kill other apps' background processes | `killBackgroundProcesses` with `KILL_BACKGROUND_PROCESSES` | No | **Yes** (OEM may ignore) | `SaverEngine.kt:163`, `ThermalGuardianController.kt:232` | Only "asks Android to end background processes" |
| Usage stats (heat suspects, drain) | Yes with special access | Settings toggle | No | `PermissionHelper.isUsageAccessGranted`, `HeatSuspects.kt:46-69` | Yes, with access caveat |
| Data network type (5G/4G) | Yes with `READ_PHONE_STATE` | Runtime permission | No | `NetworkSwitchCoordinator.currentRadioClass` | Yes; NSA 5G reports as LTE (documented in code) |
| Change preferred network type | **No public API** | `WRITE_SECURE_SETTINGS` via ADB for the experimental write | **Yes** | `NetworkSwitchCoordinator.kt:150-193` | Never as a feature; only as an unverified experiment |
| Per-SIM (SIM1/SIM2) switching control | **No public API** | - | - | Only `SubscriptionManager.getDefaultDataSubscriptionId()` is used to build a setting name (`NetworkSwitchCoordinator.kt:150-152`) | No dual-SIM switching claim |
| Radio time / mobile bytes | Yes with Usage Access, API 29+ | Settings toggle | No | `NetworkSwitchCoordinator.recentMobileBytes` | Yes |
| Bluetooth connected devices | Yes | `BLUETOOTH_CONNECT` on 31+ | No | `BluetoothHelper.kt:91-200` | Yes |
| Earbud left/right/case battery | **No public API** | - | **Yes** | `BluetoothHelper.kt:132` reflection on `getBatteryLevel()` | Only "when the platform reports it" |
| AppWidget | Yes | No | No | `widget/NetraBatteryWidgetProvider.kt` | Yes |
| Device admin force-lock | Yes | User activation | No | `receiver/NetraDeviceAdmin.kt` | Yes, optional |
| GPS power toggling via secure settings | ADB-only | `WRITE_SECURE_SETTINGS` | **Yes** | `GpsPowerController.kt:58-142` | Only with ADB setup guide |
| Survive OEM background kill | Not controllable by the app | - | **Yes** | `util/OemAutostartHelper.kt:20-40` (realme, oppo, oneplus, xiaomi, redmi, poco, vivo, iqoo, huawei) plus Settings copy at `ui/screens/SettingsScreen.kt:535-553` | Only guidance, never a guarantee |

## 3. OEM reality, stated plainly

- The app detects OEM families that need a separate auto-start switch and opens the vendor settings page when it can resolve an intent (`OemAutostartHelper.resolveIntent`). That is guidance, not control.
- 24/7 monitoring on realme UI, ColorOS, MIUI/HyperOS, FuntouchOS and EMUI is **OEM DEPENDENT**. No universal compatibility is claimed anywhere in this audit.
- **No phone model is listed as tested.** No realme, Xiaomi or Samsung device run was performed for this report.

## 4. Android-version limits that matter

| Version gate | Effect in this app | Evidence |
|---|---|---|
| API 29 (Q) | Thermal status listener only exists from 29; below that the app publishes UNSUPPORTED | `BatteryMonitorService.kt:176-179`, `ThermalStatusAvailability` model |
| API 29 (Q) | Mobile-bytes sampling requires Q | `NetworkSwitchCoordinator.recentMobileBytes` |
| API 31 (S) | `BLUETOOTH_CONNECT` runtime permission required | `PermissionHelper.isBluetoothGranted` |
| API 33 (T) | `POST_NOTIFICATIONS` runtime permission; `RECEIVER_NOT_EXPORTED` used | `BatteryMonitorService.kt:236-240` |
| API 34+ | Foreground service type declaration enforced | Manifest 128-138 |

## 5. Findings

| ID | Classification | Finding | Correction |
|---|---|---|---|
| C1 | `ANDROID LIMITATION` | Charging cannot be stopped or limited by any app | Keep the current honest copy; never promise a cutoff |
| C2 | `ANDROID LIMITATION` | Preferred network type cannot be set by a normal app | Keep the suggestion flow; treat the secure-setting write as an experiment only |
| C3 | `OEM DEPENDENT` | Earbud battery via hidden `getBatteryLevel()` | Say "when the platform reports it"; no per-bud promise |
| C4 | `OEM DEPENDENT` | Background survival on aggressive OEM skins | Keep the auto-start guidance card; never claim 24/7 as guaranteed |
| C5 | `SUSPECTED RISK` | Current unit heuristic can misclassify unusual devices | Keep the plausibility rejection; collect device evidence before widening |
