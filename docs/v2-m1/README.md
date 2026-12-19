# BSPN V2.0 M1 plan - Weather Guardian removal and ambient-sensor unregister

Date: 1 December 2026. Status: PROPOSED, pending explicit owner approval. This document changes no code, workflow, permission, signing or release state. Merge of this document does not authorize implementation; the owner approves the scope below first, per the 19 Nov 2026 plan-before-code rule and the M0 ledger note that M1 is not auto-authorized by a documentation merge.

## Authority and prior decisions

- 13 Nov 2026 (Q25 = 1): the owner decided Weather Guardian is to be removed because it needs internet, with a scope check first. This document is that scope check.
- 13 Nov 2026: "offline" means the AI and app features run on the phone; app updates stay online. Weather is the remaining non-update network caller in app code.
- M0 ledger (docs/v2-m0/README.md, 21 Nov 2026) finding: `WeatherContextEngine.kt:initAmbientSensor` registers an anonymous ambient-sensor listener that is never retained, so there is no explicit stop/unregister path. Occurrence on supported hardware and energy cost were recorded OPEN.
- M0 ledger finding (optional network): `AutomaticUpdateNotice`, `UsagePing`, `WeatherContextEngine` and `ai/*` do not establish one authoritative power gate for every caller. Removing the weather caller narrows that gap; the update checker and opt-in usage ping are out of scope here.

## Current-state inventory (main @ abef1821)

Network and engine:
- `app/src/main/java/com/example/service/WeatherContextEngine.kt` - fetches Open-Meteo over HttpURLConnection with coordinates rounded to 2 decimals; holds the ambient-sensor registration above; maps WMO weather codes.
- `NetraCentralDataCenter.kt` - constructs the engine, `refreshLocationAndWeather(forceWeather)` fetches and merges `WeatherContextState` into central state, and propagates weather temperature into thermal contexts (`weatherAmbientTempCelsius`, `ambientTempCelsius` at several call sites).

State model:
- `NetraCentralState.kt` - `WeatherCondition` enum, `WeatherContextState` data class, `CapabilityType.WEATHER`, `weatherContext` field, `isHotWeatherAttributed`.

Consumers that must degrade gracefully without weather:
- `ThermalCauseInvestigator.kt` - already falls back to the last ambient-sensor reading when no weather temperature is passed (`weatherAmbientTempCelsius` default null).
- `ClimateBaselineEngine.kt` - `computeAdaptiveThermalContext` consumes climate/weather inputs; needs a no-weather input path.
- `GeoClimateAdaptiveCard.kt` - composable presenting the geo/climate card.
- `CentralCapabilityRegistry.kt` - registers `CapabilityType.WEATHER` as AVAILABLE ("Ambient Weather Telemetry").
- `NetraViewModel.kt` - two call sites into `refreshLocationAndWeather`.
- `BsPermissionsCard.kt` - Location permission text cites "weather and climate context"; location is also used for country/region features, so the permission itself stays.

Tests: `WeatherAlertRecoveryTest.kt`, `WeatherCodeTruthfulnessTest.kt`, `WeatherConditionRecoveryTest.kt` are weather-specific; `CanonicalStatePublicationTest.kt`, `ClimateFiniteTelemetryTest.kt`, `Part20FinalProtectionIntegrationTest.kt` reference weather state and need adjustment.

Docs/site wording to reconcile after code removal (description-matches-features rule): `README.md`, `SECURITY.md`, `CHANGELOG.md`, `docs/index.html`, `docs/IDEAL_STATE_ENGINE_ROADMAP.md`.

## Proposed change (single PR, code + docs wording together)

1. Delete `WeatherContextEngine.kt` and the three weather-specific tests.
2. Split `refreshLocationAndWeather` into a location-only refresh (keep country/region behavior); remove the engine construction and all weather fetch/merge paths from `NetraCentralDataCenter`. Thermal call sites that read weather temperature switch to the existing ambient-sensor fallback.
3. Remove `weatherContext`, `WeatherContextState`, `WeatherCondition`, `isHotWeatherAttributed` from the central state model, or keep a stub marked permanently unavailable if removal churn is disproportionate. Decision point D1 below.
4. Remove `GeoClimateAdaptiveCard` from the UI and `CapabilityType.WEATHER` from the registry.
5. Update `BsPermissionsCard` Location text to drop the weather justification, keeping the region wording.
6. Give `ClimateBaselineEngine.computeAdaptiveThermalContext` a no-weather path using device-side inputs only; behavior must stay truthful (no fabricated ambient values).
7. Update the remaining tests and the docs/site wording listed above in the same PR so descriptions never claim a removed feature.

Not in scope: version bump, release, signing, Eco catalog/latest.json, update checker, usage ping, AI classes, any other M0 finding.

## Owner decision points

- D1: full removal of the weather state model vs keeping an unavailable stub (recommendation: full removal; stub only if binary-compatible state publication requires it).
- D2: with weather gone, thermal external-heat attribution relies on the ambient sensor only. On phones without an ambient temperature sensor, attribution becomes "unknown" instead of an estimate. Confirm acceptable (recommendation: yes, truthful over estimated).
- D3: the M0 ambient-sensor unregister finding disappears with the engine. If any ambient-sensor use remains elsewhere (thermal investigation), a separate explicit register/unregister owner will be added in this PR. Confirm in scope (recommendation: yes, small).

## Verification plan

- CI: full existing check suite green on the PR head; no workflow changes.
- Unit: adjusted state/climate tests pass; new test asserts no network call originates from the removed path (no Open-Meteo reference remains in app source).
- Test APK route (Q107 = 2): after merge approval, a debug test APK is built and given to the owner before any release. Phone checks: no weather/climate card; thermal screens unchanged and truthful; no crash on refresh, boot and charging paths; region/country features still work.
- Measurement honesty: removing one network caller and one always-registered sensor is expected to reduce background work, but no battery or power number is claimed until measured under the M0 protocol. Every before/after figure stays OPEN - NOT VERIFIED until then.

## Rollback

Single revert of the PR. Weather state is in-memory published state, so no database migration is expected; confirm during implementation that nothing persisted weather fields. If anything persisted them, a no-op tolerant reader stays for one release.

## Exit criteria for M1

M1 is complete only when: the PR is merged on owner approval, CI green, the owner-tested APK is accepted on his phone, docs/site wording matches the shipped behavior, and the release follow-through (Eco website/app, Telegram/social) is separately accounted for. Release itself is a separate owner decision, not part of this plan.
