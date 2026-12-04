## Unreleased measured/learned ETA policy

Reliability fix, not a vulnerability patch. Full/empty, selected-target and foreground live estimates share one selection rule. Confident temperature-banded phone history supplies the remaining level-curve shape; the current session's observed time over the same historical level range scales that shape. Missing/incomplete history keeps the measured-session fallback. No universal80%taper or charging-rate assumption is added. Invalid/paused/stalled input cannot revive history. A target or charger change clears the old measured pace; a new session may use confident history briefly during warm-up, with no promise of the current charger's future behavior. Estimates remain approximate, capped, and may be wrong as the phone changes conditions.

No new UI controls, permission, dependency, endpoint, sampler, timer, persisted field or data store. Raw battery inputs, not retained display values, drive target evidence. This does not change charging speed, stop charging, open OEM settings or implement the separate pending charging-settings shortcut. Not physical-device/OEM/update/PlayProtect verified. Local Kotlin/JUnit subset testing uses Android constants and unavailable-history stubs; full Android CI and the real-learner integration fixture remain separate gates. No release is authorized by this change.

## Skip speech during detected media (v2.2.43)

Owner-directed behavior change, not a vulnerability patch. All existing announcer priorities, including critical/manual TTS, are skipped when public AudioManager playback observations show media active. Pending speech is discarded, not deferred. Admission, queue draining, async dispatch, final speak and greeting initialization are gated. Audio focus acquisition and central pause/resume calls were removed from the announcement runtime path; its audible fallback respects the same gate. Existing visual safety notifications remain.

No UI, permission, dependency, sampler/timer, storage, endpoint, signing/package, backup or repository-settings change. Detection is best effort: silent video, cast/remote and OEM-hidden playback may not be observable; a final-check-to-speech race remains. Observation failure skips conservatively. No real-device, OEM, installed-update/reboot or Play Protect acceptance claim. Keep Play Protect ON. Exact-head green CI and signed artifact audit remain gates.

Official API source: https://developer.android.com/reference/android/media/AudioManager

## Bluetooth runtime receiver partition (v2.2.42)

Reliability fix, not a vulnerability patch. Android documents that privileged Bluetooth senders may run outside SYSTEM_UID and require an exported runtime receiver. The existing four protected Bluetooth ACL/adapter actions now have their own exported boundary; battery/screen/power input stays private. No unprotected/custom action is exported. Registration is idempotent and both boundaries unregister on stop.

The existing permission-aware canonical observation path and Bluetooth speech prohibition remain. No new UI, sampler, timer, polling loop, permission, dependency, endpoint, stored record, migration, signing/package, backup operation or Guardian deletion. No fabricated battery percentage or universal device-support claim. Historical local70tests passed before a local work-area reset; reconstruction and final filter-size assertion have not been locally rerun. Exact-head CI and final signed artifact audit remain gates. Not independently reviewed; not device-verified. Physical Android/OEM delivery, device battery reporting, install/reboot and Play Protect acceptance remain NOT VERIFIED. Keep Play Protect ON. Charging-type and hardware cutoff remain separate work.

Sources: https://developer.android.com/develop/background-work/background-tasks/broadcasts and https://android.googlesource.com/platform/frameworks/base/+/master/core/res/AndroidManifest.xml .

## Automatic cache maintenance deferral (v2.2.41)

Reliability/maintenance change, not a vulnerability patch. Existing automatic own-cache maintenance now requires canonical LIVE per-field battery level and finite temperature observed within the existing120-second freshness window, with no future/missing timestamps. Temperature>=40C or level<15% defers before that entry point traverses files or reserves its six-hour attempt. Strictly>200MiB/persisted6h, bounded traversal and protected-file/symlink exclusions remain. Existing constructor/manual cache-stat refresh can still scan; explicit manual cleanup is unchanged. No all-scan, physical cooling or battery-saving guarantee.

No new UI, service, timer, sampler, database, dependency, permission, network endpoint, raw record, signing/package or backup change. No Guardian repository deletion. Local35tests/3suites pass after8baseline failures; exact-head required CI/final artifact audit are separate release gates. Not independently reviewed; not device-verified. Physical-device/OEM/reboot/install/update/Play Protect acceptance remain NOT VERIFIED. Keep Play Protect ON.

## Bluetooth speech removal (v2.2.40)

All Bluetooth device connect/disconnect/battery-percent speech is removed; device readings remain in-app. Old preferences and direct queue categories/priorities cannot re-enable it. Dead speech builders removed, approved Settings readings-only explanation replaces the switch. Ordinary phone/thermal speech and headset/master/mute/call/media/night policies remain. Final guarded992tests/164suites, exact-head CI and signed APK/package/certificate/assets audited for2.2.40. Not independently reviewed; not device-verified. No new permission/dependency/store/sampler or vulnerability-patch claim.

## Bluetooth observation evidence (v2.2.39)

Reliability fix, not a vulnerability patch. Reuses the same helper, both existing production callers, existing Bluetooth broadcasts and central mutex/state. Permission/read/profile gaps and ambiguous empty lists become explicit unavailable observations. Current readings clear without inventing a disconnect; poll recovery does not invent reconnect history. Positive sightings alone do not authorize connection speech. Existing identity-bound ACL evidence and exact adapter OFF bound transition events; turning states are unknown. A process-local sequence captured before service work launches rejects delayed older results under the existing mutex. No new persisted identifier, raw telemetry record, store, dependency, endpoint, permission, sampler, timer/background loop, migration or backup operation. Existing local Bluetooth history is unchanged. Audio routing/master/call/media/night policies remain unchanged.

Android sources: https://developer.android.com/reference/android/bluetooth/BluetoothManager#getConnectedDevices(int) and https://developer.android.com/reference/android/bluetooth/BluetoothProfile#getConnectedDevices() document empty lists on error. Device coverage is best effort, not a complete census. Missed ACL/profile/OEM delivery may skip a line; unseen restart changes cannot be reconstructed. No guessed percentage/capability from device names. Not independently reviewed; not device-verified. Physical Bluetooth/audio/OEM/update/reboot/Play Protect acceptance remain NOT VERIFIED. Keep Play Protect ON. Changed Devices labels/notes require owner preview approval before merge/release. Full Legacy parity remains unclaimed.

## Bluetooth event/queue isolation (v2.2.38)

Reliability fix, not a vulnerability patch. Reuses the existing central Bluetooth state/events and announcement queue. Repeated device identities are collapsed; real observed 10-percent bucket changes produce one actual-value event. Existing Bluetooth switch gates connection speech. Existing event identity is used for in-memory per-device queue replacement and dedupe; neither the identifier nor raw Legacy data is added to spoken text or new storage. Existing local Bluetooth history is unchanged. The eight-item queue priority cap remains, as do master/night/call/media rules and routing. No new UI/control/wording, permission, dependency, endpoint, sampler, persisted record, migration or backup operation; no second engine or Legacy code.

A test dispatcher can be injected to keep asynchronous environment lookup from racing explicit test fixtures; runtime still defaults to IO and existing clock constructor callers remain supported. Not independently reviewed; not device-verified. Existing collector unknown-vs-disconnected ambiguity and unobserved restart history remain unresolved, not claimed fixed by this batch. Device battery support depends on Android/OEM/device reporting; names do not establish capabilities. Physical Bluetooth/audible/OEM/update/reboot/Play Protect acceptance remain NOT VERIFIED. Keep Play Protect ON. Full item5 parity is not complete.

## Partial display recovery (v2.2.37)

Reliability fix, not a vulnerability patch. One bounded integer in the existing private display-restore preferences retains the last owned/restored brightness until coupled mode restoration finishes. A later different manual brightness relinquishes mode ownership instead of unexpectedly restoring adaptive mode. The witness commits before the brightness original is discarded; failed persistence keeps evidence and blocks automatic writes. Unreadable brightness leaves restoration pending. Successful display recovery clears the witness. No new raw telemetry, sensitive content, control, visible wording, permission, dependency, endpoint, sampler, database migration or backup operation. Sync ownership and separate consent remain unchanged.

This does not reconstruct previously discarded originals or distinguish edits that return to the same observed value. Clear data/uninstall loses the local recovery records; Android backup remains disabled. Not independently reviewed; not device-verified. Physical installed-update, processkill/reboot, OEM setting writes and Play Protect installation acceptance remain NOT VERIFIED. Keep Play Protect ON. No physical battery-gain, hardware-safety or complete Legacy parity claim.

## Charging-display slow/night rules (v2.2.36)

Display/reliability change, not a vulnerability patch. One shared in-memory policy reads the existing canonical speed/power state, local wall clock for 23:00-06:00, and monotonic time for a roughly one-minute SLOW interval. A second actual fresh power sample must confirm the duration; retained/unknown power, invalid future times or sample gaps over 90 seconds cannot create continuity. No hardware read, background sampler, timer/alarm, dependency, network endpoint, permission, stored record, migration or backup operation is added. The visible UI reuses its existing update loop and listens for system clock/timezone/tick broadcasts.

The policy applies to the background launch, isolated charging activity and in-app dialog, including already-open displays. It closes only this display and releases its hold; it does not force a new device lock or change charging, cutoffs, audio/night alert policy or Android security settings. Existing optional charge-stop locking is unchanged. Manual preview never holds the display on. Physical screen-off remains subject to Android's timeout/underlying apps; normal/fast charging is not reclassified. Slow state is in memory and never restored as invented observation after a process gap.

Not independently reviewed; not device-verified. Physical installed-update, process kill/reboot, lock-screen/background/OEM timing and Play Protect acceptance remain NOT VERIFIED. No hardware-safety, physical cooling, battery gain or complete Legacy parity claim. Keep Play Protect ON.

## Private restart-safe alert state (v2.2.35)

Reliability fix, not a vulnerability patch. A bounded private preference record stores the matching canonical charger-connection timestamp, target delivery attempt time, session mute/100% override, heat notification cooldowns, and four fixed low/thermal speech-condition attempt timestamps. No raw spoken text or Bluetooth identity is stored here. Clear data/uninstall removes it; Android backup remains disabled. No cloud/archive/upload operation, new permission, dependency, network endpoint, sampler, database schema or migration. The existing service, receiver and announcement engine remain the only delivery paths.

Actions stay component-explicit, package-scoped, immutable and non-exported, and are bound to their charging-session identity. Unknown/unbound or different-session actions cannot change a current alert. Corrupt/missing/unavailable storage and future delivery times fail open, with working in-memory state retained where possible; a write failure may permit a duplicate after a later restart. A delivery record is not proof that Android displayed a notification or TTS was heard. Fresh per-field measured recovery re-arms speech; retained display values do not. Unobserved changes/recovery cannot be reconstructed. Existing continuous speech, percentage-baseline and full-summary consume-before-delivery rules are unchanged.

Physical installed-update, real process kill/reboot, background/OEM, audible-output and Play Protect acceptance remain NOT VERIFIED. No physical charging cutoff, cooling or full Legacy parity claim. The notification-listener removal in v2.2.34 stays in force; do not disable Play Protect.

## Notification-listener access removed (v2.2.34)

The optional other-app notification-clearing feature is removed, including its NotificationListenerService manifest component and BIND_NOTIFICATION_LISTENER_SERVICE declaration, implementation, runtime call, consent UI, Android settings prompt and restricted-settings guide. Old local consent keys are inert and not repurposed; stale notification-clearing result text is not shown. POST_NOTIFICATIONS remains solely for this app's own alerts. No SMS or accessibility access is added. All historical notification-clearing/access instructions below describe removed versions and no longer apply to current releases.

Google documents that internet-sideloaded apps declaring sensitive notification access can receive the exact sensitive-data/fraud-risk warning reported by the owner. This change removes access rather than concealing it. No signing/package/settings change or protection bypass. Play Protect acceptance on the affected phone remains NOT VERIFIED; do not disable protection. No claim that GitHub CI proves Play Protect approval. Sources: https://developers.google.com/android/play-protect/warning-dev-guidance and https://blog.google/intl/en-in/products/launching-enhanced-fraud-protection-pilot-in-india/ .

No new permission, dependency, endpoint, sampler, schema or backup operation. Existing battery alerts/monitoring and display-saving consent remain. Includes the partial-history reliability change from the unpublished v2.2.33 candidate. Physical installed-update, reboot and OEM acceptance remain NOT VERIFIED.

## Partial charging-history evidence (v2.2.33)

Reliability and evidence-label fix, not a vulnerability patch. The existing repository stores completed observed portions starting with an actual sample, not a restored timestamp paired with newly observed readings. Stale stop state and invalid future timestamps do not create completed history. UI, exports and diagnostic context say observations can be partial; endpoint power estimates are not measured averages. Old saved rows are retained, not silently repaired. Unfinished observations and missing pre-restart samples are not recovered.

No new permission, dependency, network endpoint, sampler, persistent store, stored-data field, database schema, migration or backup operation. Existing consent and sharing controls are unchanged. No private Legacy code or APK is included. Local tests and fixture renders do not establish physical installed-update, reboot, background or OEM acceptance, which remains NOT VERIFIED.

## Session duration and charging-screen event handling (v2.2.32)

Reliability fixes, not a vulnerability patch. Screen-off and battery-state events are handled separately; only a real unplug/not-charging close may request the existing optional device lock. Target-charge tests have a notification ID separate from live overheat alerts. Live duration uses the existing private persisted central session start when valid and matching, without creating a new store, earlier measurement samples or extra warm-up credit for estimates. The existing charge-curve persistence initialization now runs through the central persistence entry point.

No new permission, dependency, network endpoint, sampler, stored-data field or database schema. Existing local session data and device-admin opt-in are unchanged. No private Legacy APK or decompiled code is included. Physical installed-update, reboot, background, lock-screen and OEM acceptance remain NOT VERIFIED; no physical battery-safety or full Legacy-parity claim.

## Unreleased opt-in gauge animations

Gauge animations are off by default and purely presentational: they read the same in-memory central state (charging, temperature, health life) as the gauges, compute rising/falling trends with small hysteresis in memory, and draw only while the app is resumed, visible, interactive and the data is fresh. Flat, missing or unknown readings animate nothing. No new permission, sampler, dependency, network endpoint, or stored data beyond the one stored switch.

## Unreleased timely update notices

Update checks stay metadata-only (one small GitHub releases/latest read; artifact fields are never read, nothing downloads). Cadence rises from once a day to app start plus at most every 6 hours; a failed attempt still backs off and never retries in a tight loop. The settings card no longer renders static explainer text and appears only when a newer version verifies. No new permission, dependency, endpoint or stored data.

## Unreleased voice-only alert and percentage announcements

- **Ringtone removed from the Continuous Unplug Alert.** No audio playback component remains in the continuous alert path: only the spoken line repeats until unplug. This also removes the alarm-volume media stream use (the ringtone played on USAGE_ALARM) and the risk that users disable the safety feature to stop the noise. The separate Target Charge Alarm ringtone option is unchanged.
- **Battery Percentage Announcement is opt-in, on-device voice.** The master toggle defaults to OFF. Step crossing is evaluated in memory only; nothing is recorded, synced, or sent anywhere. Announcements go through the existing engine, so the master announcements switch and Night Protection rules apply unchanged.
- **No new permission, dependency, endpoint, sampler, persistent record or schema.** Both changes reuse the existing foreground service and Text-to-Speech announcement engine.

## Unreleased EST estimate visibility

Presentation change only, not a vulnerability patch. Time estimates that already existed (single-session progression and the learned charge curve) are now displayed instead of being hidden behind a confidence gate; session-based values are labelled (est.) and missing estimates still say the app is learning. No new permission, dependency, endpoint, sampler, persistent record or schema. Estimates are computed on-device from existing readings; no guarantee or physical-device claim.

## Unreleased battery health life core ring

Presentation change only, not a vulnerability patch. The third dot ring now shows Battery Health Life: phone-reported capacity (full-charge vs design) when the phone shares it, otherwise a documented on-device estimate from the latest measured temperature and battery level. Estimated values are labelled "est."; missing readings stay Unavailable with no invented fill. No new permission, dependency, endpoint, sampler, persistent record or schema. No physical-device battery, lifespan or safety claim.

## Unreleased inverse temperature display

Presentation change only, not a vulnerability patch. Reuses measured temperature and the existing 0-100 C, 100-slot scale in reverse. No new permission, dependency, endpoint, sampler, persistent record or schema. Unknown/non-finite temperature has no invented fill; warning colours still use measured temperature. Finite animation and idle/background/screen-off/power-saving gates are unchanged. No physical-device or safety-performance claim.

## 2.2.23 metadata-only notices
Daily battery/network-constrained WorkManager checks share a persisted attempt gate with foreground checks. Notification permission and blocked channels are respected; notices are version-deduplicated. Update taps resolve at tap time, falling back to the exact Eco website page if compatible Eco cannot open. No APK handling or install permission. No new library, telemetry or server. This is not a vulnerability patch or proof of physical-device battery performance. Release requires final-head CI, independent review and native UI inspection.

# Security Policy

## Notification lines and charging-task isolation (v2.2.21)

Presentation/navigation change, not a security patch. Private non-exported charging activity has a separate package-scoped task affinity and is excluded from Recents; closing removes only its own root task, with no external app launch or guessed package. Native notification text and a small one-entry cached transparent bitmap use existing validated telemetry; no new sampler, timer, permission, dependency, endpoint, persistent record or schema. Missing/stale values have no coloured fill; Android health status is not a health percentage. System notification dismissal/permission rules remain. Physical-device/OEM navigation and power acceptance are pending.

## Crash-only service-start guard (v2.2.19)

Local engineering recovery guard, not a security patch. No new permission, endpoint, dependency or schema. Three uncaught crashes/5min pause service starts 2 min, no timer/alarm. Does not bypass application-initialization crashes or establish physical-device acceptance. Persistence may fail. Android start restrictions remain in force.

## Bounded maintenance (v2.2.18)

Local disposable-cache/log maintenance fix, not a vulnerability fix. No new permissions, endpoints, dependencies or schema. Cache cleanup excludes saved data and child links. Diagnostic retention is bounded (2,000 activity records, 30 thermal sessions, 200 events/session, bounded text). No physical-device, power, crash-loop, boot or Doze acceptance claim.

## Recorded observation comparisons (v2.2.17)

Local aggregate/read-only UI change, not a vulnerability fix. No new permission, dependency, network endpoint, sampling timer, schema or data deletion. A single IO query per history screen subscription reads existing rows; no per-insert aggregate observer. Stored rows may contain retained values and cannot establish measured capacity, lifespan or safety. Not physical-device tested.

## Triple dot rings (v2.2.16)

Presentation and finite-animation change only, not a vulnerability fix. No new permission, library, network endpoint or health estimate. Screen/power state receivers are registered only while the component is composed and removed on disposal. The charging-screen style choice adds one private local preference flag; existing style values are kept. No device-testing claim.

## Power-saving recommendations and JVM test dependency (v2.2.15)

Recommendations use a dedicated silent notification channel and immutable system-settings PendingIntents. They do not change system settings, add permissions, send network data, or alter thermal safety handling. Per-level settings and deduplication are stored privately. The earlier PR #258 added a Guava 33.7.2 JVM test-only constraint for GHSA-xxph-c9ww-hj94. It does not ship in the APK; releaseRuntimeClasspath contained no Guava. The GitHub alert is not claimed closed until GitHub reports it closed. Physical-device behavior is untested.

## Saving consent and recovery (v2.2.14)

Display/timeout and global-sync writes now require separate default-off consent. Shared per-setting records and failure recovery prevent competing savers from replacing originals. Other apps' background-process cleanup is manual-only and unavailable on Android 14+. Irreversible notification clearing has a new default-off opt-in. Adds private local consent/restore preferences, no new permission, library, network endpoint or server. This is consent/reliability hardening, not a claimed vulnerability fix. Not tested on a physical phone.

## Thermal Guardian critical warning (v2.2.13)

Adds a warn-only critical heat level at 45 C and lowers the active threshold from 40 C to 39.5 C. No new permission, library, network access or stored data. Not a vulnerability fix.

## Explicit cache-warning notification destination (v2.2.10)

The cache warning now wraps an explicit, immutable PendingIntent targeting a non-exported internal activity. The activity ignores caller-supplied extras and opens only an explicit component from an exported system-package storage-settings handler. It does not forward arbitrary intents; if no trusted handler exists, it reports that storage settings are unavailable. This addresses the implicit PendingIntent reported by CodeQL (java/android/implicit-pendingintents); alert closure still requires the scanner to confirm the merged code. No new permission, network, library or stored data.


## Screen spacing (v2.2.8)

Spacing on the Devices and Logs screens now matches the other screens. Layout only. No new permission, library or network. Not a vulnerability fix.

## Fuller crash reports (v2.2.7)

Automatic crash reports used to be cut off before the root cause when an exception was wrapped in others. The report now keeps a few frames of each wrapper and more frames of the root cause, within a larger size limit (6000 characters). It still holds only class names and code locations, never exception messages. No new permission, library or server. Not a vulnerability fix.

## Session times kept across updates (v2.2.6)

The battery screen's charger connect and disconnect times, "Session Started" and on-battery start are now saved in the app's private storage (a few time stamps and two on/off flags) so an app update or restart does not reset them. Nothing is sent anywhere or backed up (backup is off for this app); uninstalling or clearing the app's data removes them. No new permission, library or server.

## On-battery start time kept across updates (v2.2.5)

The moment the charger was last removed is now saved in the app's private storage (one number, a time stamp), so an app update or restart no longer resets the "On battery for" counter. It is cleared when a charger is connected. The file stays on the phone, is not sent anywhere, is not included in Android backup (backup is off for this app), and is removed by uninstalling or clearing the app's data. No new permission, library or server.

## Verified web link (v2.2.4)

The app now declares a verified web link for its own page, https://prayagi-store-and-services.github.io/netra-eco/app/bspn. Android opens the link in the app only when the website's assetlinks.json confirms this app's package and signing certificate; otherwise the link stays in the browser. The link is only an entry point: no screen reads data from it, nothing is stored or sent, and the app does not act on the link's content. No new permission, library or server.

## Exact 24-hour foreground time and own CPU meter (v2.2.3)

The per-app foreground list now reads usage events (UsageStatsManager.queryEvents, same Usage Access permission already granted) and clips them to the last 24 hours instead of summing daily buckets. The app also reads its own process CPU time (android.os.Process) for a self-check line. Everything is computed on the phone and shown on screen; nothing is stored or sent. No new permission, no new library, no network address.

## Phone-wide cache size and storage warning (v2.2.3)

The app now reads the total cache size of all apps through Android's StorageStatsManager (queryStatsForUser). It uses the Usage Access permission the app already declares and the user already grants for the Saver and Thermal Guardian; with the permission off the size is shown as Unavailable and nothing is guessed. The size is kept in memory and in one app-private SharedPreferences file (last check time, last warning time and size); it is never sent anywhere. At 200 MB the app posts one local notification and opens Android's own storage settings on tap; it deletes nothing outside its own cache. No new permission, no new library, no network address.

## Thermal Guardian acts silently (v2.2.2)

Behaviour change: Thermal Guardian's automatic runs no longer speak through the announcement engine and no longer post the ongoing warning notification; the controls (screen dimming under the existing Modify-system-settings switch, restore, heavy-app identification) run exactly as before and are still written to the on-device log. Only a run started by the user with the Test button may speak. Pure on-device decision logic: no new permission, no new library, no network address, nothing stored or sent.

## Thermal Guardian recovery waits for the manufacturer thermal status (v2.2.1)

Safety fix: Thermal Guardian recovery (restoring screen brightness, clearing the warning notification and speaking "Phone cooled") used to depend only on the battery temperature staying at or below 37 degrees for a minute. If the phone's own thermal status (PowerManager) stayed at severe, critical or worse while the battery sensor read cool, the Guardian restored its controls anyway and then could not reapply them. Recovery now also requires that the manufacturer status is below severe, and the one-minute hold restarts whenever that status returns. Pure on-device decision logic: no new permission, no new library, no network address, nothing stored or sent.

## Thermal Guardian and Emergency Saver planner (v2.2.0)

Thermal Guardian watches the battery temperature the phone already reports and, above 38, 40 and 42 degrees, dims the screen through Settings.System (only when the user has granted the existing "Modify system settings" switch; the previous brightness and mode are remembered once and restored only if the Guardian changed them), reduces its own heavy work (usage-stats queries run only in the short identify window), lists apps recently in the foreground through Usage Access as an estimate (Android reports no per-app heat), speaks short warnings through the existing announcement engine, and posts one local ongoing notification. Controls lift only after the phone stays below 37 degrees for a sustained minute. It never force-stops other apps, never changes CPU frequency or Battery Saver, and never overrides the manufacturer's thermal safety. Session metrics (start/end temperature, charging state, actions taken, cooling rate, safe-band reached, sensor-unavailable events, test runs flagged) are stored only in an app-private SharedPreferences file and are never sent anywhere. The Emergency Saver planner computes a per-hour battery budget on the phone and opens Android Settings screens for the steps apps cannot toggle (Battery Saver, airplane mode, location, Bluetooth, hotspot, dark mode, refresh rate); only brightness and screen timeout are applied in-app, again under the same Modify-system-settings switch. No new permission (Usage Access and Modify system settings already existed for the Saver), no new library, no network address, nothing stored or sent beyond the on-device metrics file.

## Learned charge curve, one status notification, and media pausing for announcements (v2.1.25)

The charge-time and time-remaining estimates now learn the phone's own seconds-per-percent curve from real battery level changes on the phone, kept per level, separately for charging and discharging, and split into three temperature bands. The curve is stored only on the phone in an app-private SharedPreferences file (a small JSON of numbers); it is never sent anywhere and no account or identifier is attached to it. Until the curve is confident the app says it is still learning instead of showing a made-up number, and the charge-target timer now uses the same learned curve instead of stretching the linear estimate. The two ongoing foreground notifications are merged into one single-line notification (same id and channel, built from the same state). Spoken announcements now take transient audio focus so other media pauses while a voice line plays and resumes when it ends; a watchdog releases the focus even if the speech engine never calls back. No new permission, no new library, no network address.

## Continuous unplug alert follows the user's charge target (v2.1.21)

Bug fix: the continuous unplug alert (ringtone + repeating spoken line) used to start at the lowest fixed step, 80 percent, whatever target the user had picked. It now starts only when the battery reaches the user-selected target (80/85/90/95/100) and repeats at the fixed steps at or above that target, never before it. On-device decision only: no new permission, no new library, no network address, and nothing is stored or sent.

## Continuous unplug alert (v2.1.20)

At 80, 85, 90, 95 or 100 percent with a charger attached, the phone's ringtone loops and a spoken line repeats until the charger is unplugged. It plays only on the phone: no new permission (the ringtone plays through the alarm audio usage, no audio or file permission), no new library, no network address, and nothing is stored or sent. The alert state lives only in memory, so a reboot or app restart can never leave it stuck on; it runs again only while the phone really is connected at or above 80 percent. It follows the master announcements switch and has its own switch in Settings.

## Optional screen lock uses Device Admin, force-lock only (v2.1.18)

A new opt-in setting (off by default) locks the screen when charging stops while the charging screen is showing. It asks Android for the Device Admin permission with one policy, force-lock: the app can lock the screen and cannot read, change, wipe or reset anything. The app explains this before asking, and the permission can be removed in the app or in Android Settings, Security, Device admin apps (Android blocks uninstalling while it is on). The lock decision is made on the phone; nothing is stored or sent. No new library or network address.

## Charge target alert fix and test button (v2.1.17)

The charge target alert now also fires when the charger is connected but the phone reports not charging. A Test alert button posts one local notification and one spoken line on the phone. No new permission, library or network address, and nothing is sent anywhere.

## Empty boxes removed from the app usage screen (v2.1.13)

Two summary boxes on the app usage screen were always Unavailable because Android gives apps usage time, not measured battery per app. They are removed. No new permission, library or network address, and nothing is sent anywhere.

## Battery check is on-device only (v2.1.12)

The Status screen card said it was backed by Gemini AI, but release builds carry no key and the tips were always calculated on the phone. The cloud path is now switched off in code (a constant), so battery readings, battery history and typed questions can never be sent to Google AI (the Status "Battery check" and the "Battery History Insights" card), even if a key or Firebase setup is added to a build. The card is renamed "Battery check" with honest wording, and a few unproven claims in the tips (for example 3x faster wear, doubling cycle life) were replaced with cautious wording. No new permission, library or network address.

## Weather lookup sends an approximate location (v2.1.11; weather card removed 1 Dec 2026)

The weather card asks Open-Meteo for the current weather. It now sends the phone position rounded to 2 decimals (about 1 km) instead of the exact last-known position. Nothing else is sent. No new permission, library or network address.

Update, 1 Dec 2026: the weather card and its Open-Meteo lookup have been removed from the app. No weather network request is made any more, and no location is sent for weather.

## Usage count is opt-in (v2.1.10)

The anonymous daily usage counter (adds 1 to a public counter, no ID, no location, no app data) used to be on by default. It is now OFF by default: nothing is sent until the user turns it on in Settings. People who never touched the switch are therefore no longer counted. This follows the privacy-first and DPDP consent rule. No new permission, library or network address.

## Battery Health card (2.1.9)
- New card that shows the cycle count, design capacity and full-charge capacity only when the phone shares them (Android 14 cycle count, readable battery files, or an estimate from the charge counter, labelled). It is read on the phone, hidden when the phone shares nothing, and nothing is stored or sent. No new permission, library or network call.

## Charging screen stops holding the display (2.1.8)
- The charging screen can keep the display awake only while the phone is really charging. It reads the live plug and charging state from Android (no saved flag). When charging stops for any reason it releases the hold and closes, and the phone's own screen timeout applies. A new Preview shows the same screen and never holds the display. No new permission, library, network call or stored data. Android does not let an app force the display off, so the screen goes off by the phone's normal timeout.

## Region guard (2.1.4)
- The app refuses to open when the phone's SIM or network country is on a built-in block list (PK, BD, AF, CN, KP). The check runs only on the phone, uses no permission, no network call and no IP lookup, and nothing is stored or sent. With no signal, or an Indian SIM, it never blocks. It is a deterrent, not foolproof: removing the SIM or changing the language region bypasses it.

## Report delivery fix (2.0.11)

Crash and feedback reports from the app now send the website address as the origin header, so the report service accepts them. Reports that could not be delivered before (they stay saved on the phone and retry at the next start) will now go through. Report contents, the stored file and the opt-in text are unchanged. No new permission, library or server.

## Installer file cleanup (2.0.7)

When the app comes back to the front it also deletes installer files older than one hour from its private cache folder. Nothing outside the app's own folder is touched. No new permission, library or network call.

## Update download progress (2.0.6)

The update window now stays open during the download and shows progress. Display only: the download, size check, checksum and signature checks are unchanged. No new permission, library or network call.

## Charging screen brightness and switch (2.0.5)

Two new on-phone settings (screen brightness level and an on/off switch) saved in the app's private preferences. Only the app window brightness changes, no system setting. No new permission, library or network call.

## Brightness restore (2.0.4)

Only the app window brightness override changed (no system setting, no new permission). It now lifts on touch and when the protection ends.

## Update saved in the background (2.1.14)
- The existing 6-hourly update check now also saves the verified installer, so installing is one tap. It saves on Wi-Fi at any size, or on mobile data only when not roaming and the file is 100 MB or smaller. It never saves offline, with Data Saver on, or below 20% battery unless charging, and only once per version.
- The saved file passes the same size, SHA-256, package, version and signing-certificate checks before it is ever offered. It stays in the app's private cache and is deleted after the update installs. Android still asks you to confirm the install.
- Nothing is sent from your phone; only the public release file is fetched. No new permission or library.

## Update alert tap installs (2.0.3)

The existing update notification now opens the app with a flag that runs the existing verified download and install flow (same SHA-256 and signature checks). No new permission, library or server. The check runs every 6 hours instead of 24.

## Estimate time countdown (2.0.2)

Only the estimate calculation and its label changed. It reads the existing charge target setting. No new permission, network call, library or stored data.

## Shorter announcements and spoken charge target (2.0.1)

Only spoken text and one local alert changed. No new permission, network call, library or stored data. The charge target alert now also speaks through the existing text to speech engine.

## Charging screen design options (2.0.0)
- New choices for the charging screen look: clock, gauge, details style, shown items, colour, gauge brightness and idle brightness. They are saved only in this app's private settings on the phone. Nothing is sent anywhere.
- All values shown are the same real readings as before. A reading Android does not give still shows "Unavailable".
- No new permission, library or network call.

## Charging screen update (1.2.15)
- The charging screen now shows the whole battery percentage that Android reports, colours it by level, and dims the screen to 10% after 15 seconds without a touch. A touch, closing the screen or unplugging the charger restores normal brightness. Only the screen window brightness is changed, and only while this screen is open.
- The charging screen switches are on by default. Opening it over other apps still needs the Android permission Display over other apps, which only the user can grant. Anyone who turned a switch off before keeps it off.
- No new permission, library or network call.

## Plain update failure messages (1.2.15)
- If the update check or download fails, the app shows one plain sentence instead of raw system text. The app's own messages (checksum, invalid APK) are unchanged.
- No new permission, library or network call.

## Festival list cleanup (1.2.14)
- Five non-Indian festival entries are removed from the built-in festival list (Lunar New Year, Passover, Friendship Day, two Hanukkah days; 2026 and 2027). It is a fixed list inside the app; nothing is fetched. No permission, library or network change.

## Charging screen over the lock screen (1.2.13)
- The charging screen can now show over the lock screen (Android activity flag showWhenLocked). It turns the screen on only when the charger is plugged in. It does not unlock the phone and reads nothing from it.
- It opens when the charger is connected, and again each time the screen turns off while charging. The screen-off event is an Android broadcast received only while the existing battery service runs. Opening it from the background still needs the existing Display over other apps permission and the existing off-by-default switch. No new permission, library or network call.
- It closes on a double tap or when the charger is unplugged. Values come from the same source as the Live Power card; missing values show Unavailable. The label "Fast charging" appears only at 15 W or more of measured battery-side power.

## Restricted-settings help (1.2.4)
The Saver card shows a drawn step guide only when Android may block Notification access (app not installed from a store or by this app's updater). It is an illustration, labelled as such. It changes no setting, requests no permission, makes no network call and runs no background work; the "Open app info" button only opens Android's own App info screen.

## Supported Versions

Battery Sentinel Pro Netra is under active development. Only the latest published release receives security fixes; an unreleased candidate is not a published support commitment.

| Version | Supported |
| ------- | --------- |
| Latest published GitHub release | :white_check_mark: |
| Older releases | :x: |
| Development builds and CI test APKs | Best effort |

## Reporting a Vulnerability

If you discover a security vulnerability in Battery Sentinel Pro Nethra, please report it privately.

Please do **not** create a public GitHub issue for an undisclosed security vulnerability.

### Preferred Reporting Method

Use GitHub's private vulnerability reporting feature for this repository when available.

If private vulnerability reporting is not available, contact the repository maintainer privately through the GitHub repository/account rather than publicly disclosing the vulnerability.

### Include the Following Information

Please provide:

- A clear description of the vulnerability
- The affected version, release, or commit
- Steps required to reproduce the issue
- Expected behavior
- Actual behavior
- Potential security impact
- Relevant logs, screenshots, or proof-of-concept information when appropriate

Do not include passwords, API keys, authentication tokens, personal information, or other sensitive information in a vulnerability report.

## What Happens After a Report

Security reports will be reviewed and investigated.

When a report is received, the maintainer may:

1. Verify and reproduce the reported issue.
2. Determine the affected components and versions.
3. Assess the security impact.
4. Develop and test an appropriate fix.
5. Release a security update when necessary.
6. Publish appropriate security information after the issue has been addressed.

The exact response time may vary depending on the severity and complexity of the vulnerability.

## Responsible Disclosure

Please allow reasonable time for investigation and remediation before publicly disclosing a security vulnerability.

Public disclosure before a fix is available may increase risk to users.

## Security Scope

Security reports may include vulnerabilities involving:

- Android application security
- Permission handling
- Unauthorized access
- Sensitive data exposure
- Insecure local data storage
- Update and release mechanisms
- Network communication
- Dependency vulnerabilities
- Privilege escalation
- Code execution
- Authentication or authorization
- Other security vulnerabilities directly affecting Battery Sentinel Pro Nethra

## Out of Scope

The following should normally be reported through regular GitHub Issues instead:

- UI bugs
- Feature requests
- General usability problems
- Performance problems without a security impact
- Incorrect battery readings without a security impact
- General Android compatibility issues

If a normal bug also creates a security vulnerability, report it privately as a security issue.

## What the App Does With Your Data and Permissions

This section describes what the current code does. It is updated with the app.

### Live battery telemetry (charging and discharging)
- Voltage, current, temperature, percentage, power and time estimates are read on the device from Android battery APIs (the battery status broadcast and `BatteryManager`). They are not sent anywhere for display.
- The 1-second refresh loop runs only while the Live Power screen is visible.
- Power is calculated battery-side power (voltage x current). It is not wall-adapter wattage.
- Estimates (time to full, time until empty) come only from observed percentage progress. They show `Calculating...` or `Unavailable` when data is missing or inconsistent.

### Network Saving (screen off) suggestion
- The app can suggest switching down from 5G to 4G, or 4G to 3G, after the screen has been off. It uses these permissions:
  - `READ_PHONE_STATE`: to read the current network type. Requested at runtime.
  - Usage Access (`PACKAGE_USAGE_STATS`): to read recent mobile data use. Granted by you in Android Settings. If recent data use is 2 MB or more, no suggestion is made.
- By default the app only shows a notification. A normal app cannot change the preferred network type.
- **Experimental ADB switch:** `WRITE_SECURE_SETTINGS` is declared in the manifest but is not granted by Android to normal apps. Only you can grant it, from a computer, with `adb shell pm grant com.aistudio.batterysentinel.ntra android.permission.WRITE_SECURE_SETTINGS`. Without that grant the switch does nothing. This path is experimental and has not been verified on real devices. Do not grant it unless you understand it, and you can revoke it with `adb shell pm revoke` using the same package and permission.

### Other permissions
The manifest also declares `WRITE_SETTINGS` (Modify system settings), used only by the optional "Charging + screen off savings" to lower brightness while charging with the screen off; Android shows it as a switch that only you can turn on, and the app never grants it. It also declares internet and network state, notifications, boot completed, foreground service, battery-optimization request, approximate and precise location (country and region detection), Bluetooth, vibration, and `REQUEST_INSTALL_PACKAGES` (for the in-app update flow; Android still asks you to approve every install). Report any permission you think is not needed.

### Solar monitoring (planned, not enabled)
No solar provider is enabled in the app today. Before any provider ships, these rules apply (see `docs/SOLAR_MONITORING_INTEGRATION_PLAN.md`):
- Provider credentials or tokens are stored on the device only, encrypted with Android Keystore-backed storage.
- They must be excluded from Android backup and device transfer. The current backup rule files are still the default templates, so this must be done before solar credentials are stored.
- They are never written to logs, crash reports, analytics, source control or app resources. Provider app secrets are never embedded in the APK.
- Official OAuth or token flows are preferred over collecting passwords. No scraping of private dashboards. Read-only in the first release.
- A provider is listed as supported only after a real, authorized account test returns real data.

### Anonymous usage count (active users)
- Once per UTC day (and once per month) the app adds 1 to a public counter in Firestore (`netra_active/battery-sentinel_<yyyyMMdd>` and `_<yyyyMM>`), so the Netra Eco website can show approximate active users.
- The request contains only the counter document name and "increment by 1". No device ID, install ID, account, location, battery data or app data is sent, and the app keeps no ID for this.
- A local flag stops repeats on the same day. A failed send is retried at the next open. It is on by default and can be turned off in Settings ("Share anonymous usage count").
- Firestore rules allow only creating a counter with value 1 or raising it by exactly 1; the counters are public to read. Anyone could in theory add extra +1s, so the figure is approximate, not exact people. Reinstalling or clearing data can count one person twice.

### Update check
- The app checks GitHub (the public release API, with a backup file on the project website) for a newer version. It sends no user data. Settings has a "Check for updates" button that shows the real status or error.

### Crash reports (user-reviewed only)

- When the app crashes, it saves a short report on the device. It is never sent automatically: not at startup, not in the background, not by any worker. The saved report is sent only when the user opens the feedback card, reviews the exact text, and presses Send. Delete removes it without sending.
- The report contains only: phone model, Android version, app version, and the crash stack trace (exception class names and code locations; exception messages are dropped on purpose). It contains no name, email, location, files, device IDs or battery history.
- It goes through the same form pipeline as the website forms (FormSubmit) to the developer's email, and only on that explicit Send. The optional "Send feedback" form also sends only when the user presses Send.
- Version 1.2.5: Feedback has a manual "Send crash report" button that shows the exact text first. A send counts as sent only when the forwarding service answers success=true; before, any HTTP 200 reply was enough and the saved report was deleted. The last crash is kept on the device so it can be sent again.
- Version 1.2.5: Power Preferences use `WRITE_SETTINGS` (user allows it on an Android screen) for brightness, and `WRITE_SECURE_SETTINGS` only if the owner granted it with a computer command; no new permission is declared.
- Version 1.2.9: new Permissions list in Settings. It only reads the status of permissions already declared and opens Android settings pages; no new permission, no network call, no background work.
- Version 1.2.10: wording fix only on the Monitoring screen (Cleanup scope: cache files only). No new permission, no network call.
- Historical note: versions before this change auto-sent the saved report at the next app start. That behavior is removed.

### Honest data: no fake values
The app must not invent telemetry. A reading the phone or provider does not give is shown as `Unavailable`, never as a fake zero, a sample value or a guess. Readings differ between phones, and the app does not claim every reading works on every device.

### AI features
Some features call an AI service (Gemini) over the network. Do not enter secrets in AI prompts. Report any case where private data is sent that you did not expect.

## Saver (new in 1.1.15)
- Off by default. When on, and the battery temperature or level reaches the limits the user set, it can lower brightness to 10% and the screen timeout, ask Android to close background apps and clear notifications. It puts brightness and timeout back when the battery is normal again.
- Permissions: `KILL_BACKGROUND_PROCESSES` (normal permission; only ends background processes, it cannot Force stop and cannot touch foreground-service apps), "Modify system settings" (already used by the charging saver), and "Notification access" (granted by the user in Android settings; the listener only calls "clear all" and never reads or stores notification content). A `<queries>` entry for launchable apps lets the app see which apps could be closed; the list stays on the device.
- Never closed: Netra apps, the default phone, SMS, launcher and keyboard apps, common messaging apps and the clock. System apps are skipped. At most one run per 30 minutes.
- No network use, no data leaves the device, no new library.

## Charging temperature advice and charger hint (new in 1.1.17)

- While the phone is charging, the app watches the battery temperature trend and speaks early advice before the existing 40 and 45 degree warnings: close background apps and take off the case when the temperature is rising from 35 degrees, and unplug the charger when it is rising toward the danger zone at 38 degrees. If charging stays slow (under 5 W) for 5 minutes while the phone heats up, it says the charger or cable MAY be faulty.
- Honest limits: an Android app cannot cool the phone or change the charger. This only gives warnings and steps. The charger hint is a hint, not proof. If the temperature or power is not reported by the phone, nothing is said and nothing is guessed.
- Uses the existing announcement switch "thermal warning" (on by default). Permissions: none added. No new library.

## Saver notification access help (changed in 1.2.1)
- On Android 13 and newer a phone can block "Allow notification access" for an app installed from a file (APK); the switch is then grey. The Saver card shows steps for this (App info, three dots, "Allow restricted settings", then notification access) and an "Open app info" button. Android gives apps no way to unlock the block or to tell for sure that it is on, so the steps show whenever notification access is off on Android 13+ and the app was not installed from Google Play or by this app's own updater (which installs through Android's session installer, not blocked per published descriptions). Permissions: none added. No new library. Notification content is never read.

## Announcements and charger advice (changed in 1.1.19)
- All spoken announcements go through one queue. The same words are not spoken twice within 20 seconds. Nothing is replayed on Bluetooth any more. Nothing is uploaded; the text is spoken by the phone's own text-to-speech.
- The charger advice speaks only when charging is slow and the battery temperature is rising. It is quiet when the temperature is normal, when the charger has shown it is fast, at 95% or more, and when level or power is not reported. The fixed 40 and 45 degree warnings are separate and unchanged.
- When this happens on a USB port, the advice says a file transfer or low power port may be the cause. That is a guess from the plug type: Android does not tell an app whether files are being copied. The app does not read file names, storage or the USB data. No new permission.

## Journey mode (new in 1.1.18)

- A manual switch in the Saver card for long trips. It never starts by itself and ends by itself after 12 hours.
- While it is on and the phone is not charging, the existing Saver actions (brightness and screen timeout, closing background processes, clearing notifications; each still has its own switch) run at the next battery reading instead of waiting for the level limit. They are put back when you plug in, turn Journey mode off or it ends.
- Honest limits: it adds no background service, no new permission and no new library; it uses only the battery readings the app already takes. Android does not let an app restrict other apps' data or battery. The only thing possible is to end background processes, and apps may restart, so the saving can be small. Closed apps and cleared notifications cannot be brought back.

## Installer file cleanup
- After an in-app update installs, the app restarts and deletes every downloaded installer file from its cache folder (`cache/updates/`) on start. A new download also replaces older files. If the user cancels the install, the file is removed the next time the app starts.

## Releases and Signing
- Release APKs are built by the repository's guarded release workflow from a reviewed commit on `main` and published on the GitHub Releases page.
- The workflow signs the APK with the project release key and checks that the signing certificate matches the earlier one before publishing. The key is stored as a repository secret and is never committed.
- Install APKs only from this repository's Releases page. CI test APKs are debug builds, signed with a throwaway key, and are not releases.
- Compare the SHA-256 digest shown on the release page with the file you downloaded.

## Dependencies
- Dependabot alerts and updates are enabled. Security alerts are reviewed and fixed through pull requests that must pass the build and tests. Alerts are not dismissed without a reason.
- Build-tool transitive dependencies with open alerts (Netty, Bouncy Castle, Apache HttpClient, Commons Lang, Guava, reached through Android Gradle Plugin test tooling) are forced to patched versions in `app/build.gradle.kts` and the root buildscript constraints. These are build-time only and are not shipped in the APK. Whether GitHub clears the matching alerts is checked after each change; alerts are never dismissed without the owner.
- Some alerts come from build-tool dependencies (Android Gradle Plugin and Gradle plugins), not code shipped in the APK. They are still tracked and fixed.

## Security Principles

Battery Sentinel Pro Nethra follows these principles:

- Use Android public APIs wherever possible.
- Request only permissions required by implemented functionality.
- Do not fabricate permission states or security status.
- Do not expose sensitive information unnecessarily.
- Do not claim security capabilities that the application does not actually implement.
- Show `Unavailable` when a value cannot be read. Never show invented values.
- Keep security-sensitive functionality subject to testing and verification.

## Development Status

Battery Sentinel Pro Nethra is in active development. v1.0.0 is the first published release. Features marked experimental or planned above have not been verified on real devices or are not implemented yet, and should not be assumed to provide production-level guarantees.

## Truth rule for controls (v1.2.2)
A switch or button must change something real on the phone. Three Settings switches (Ultra Battery Saver, Power-saving, Brightness) only stored a flag; they are now locked off and show "Unavailable" with the reason. The Export Summary button that exported nothing is removed. The Saver remembers whether it started because of heat or low battery and restores brightness and screen timeout when that reason is gone. Every shown value needs a real evidence source or shows "Unavailable".

## Standard header (v1.2.3)
The header is the Netra standard: 56 dp, only the app name, the installed version and the device date/time. Everything else scrolls; the bottom bar stays fixed. The header lightning button and the Ultra Battery Saver banner are removed because they only stored a flag. Every shown value needs a real evidence source, otherwise "Unavailable".

## Charging screen and backup (version 1.2.6)

- New optional Charging screen (Battery tab). It shows only real battery readings from Android, on a black screen, and keeps the display on while it is open. It stores one local on/off flag (auto-open when the charger is plugged in, off by default). While the app is on screen it listens for Android's power-connected event, which is event-driven and does not poll. Nothing is sent anywhere.
- Opening it from the background came in 1.2.7 (see below).
- Android app backup is now off (allowBackup=false). Before, the app's saved data could be copied to Google backup with sample rules that limited nothing.
- No new permission, network call or library.

## Charging screen from the background (version 1.2.7)

- New permission: SYSTEM_ALERT_WINDOW ("Display over other apps"). Android requires it to let an app open a screen from the background; only the user can grant it, in Android settings. Without it the switch stays off. It is used for this one screen and nothing else, and no overlay is drawn on top of other apps: the app opens its own full screen.
- The charger-connected event is received by the battery service the app already runs; no new service, polling or wake lock. The only new stored value is the on/off flag for this switch (local, off by default).
- Not possible and not attempted: opening over the lock screen (Android 14 limits full-screen notifications to calling and alarm apps: https://source.android.com/docs/core/permissions/fsi-limits ).
- Android's rules for starting screens from the background: https://developer.android.com/guide/components/activities/secure-bal
- No network call or library added.

## One home screen widget (version 1.2.8)

- The 13 old widgets were empty (they drew nothing), so they and the Widgets catalogue screen are removed. One widget remains: "Netra Sentinel". It shows battery level, charging state, power source and speed, temperature, voltage, current, power, health, a time estimate and the time of the last reading, all from the phone's own battery readings. A value Android does not report shows "Unavailable".
- No new permission, network call, library, timer or alarm. The widget is redrawn only when the battery service (already running) records a reading. If the last reading is older than 15 minutes it says so.
- The widget receiver is exported because Android's launcher must be able to send it update events; it only handles Android's widget update action and has no other entry point. Tapping the widget opens the app.

## Truthful monitoring line in Settings (version 1.2.11)

- Settings no longer says the monitor is an "Ultra-Low Power 24/7 Event-Driven Architecture". The code reacts to Android battery events and also re-checks on a timer (45 seconds, or 15 minutes in the ideal charge state) while the monitor runs, so the old line could not be proven. Text change only: no new permission, network call, library, timer or alarm.

## Battery Saver display restore (version 1.2.12)
- Before the saver lowers brightness and screen timeout, the app saves the old values in its private storage. They are put back when the phone cools down, charging starts or the level recovers.
- If "Modify system settings" is not allowed at restore time, the saved values are kept and the Saver card says Unavailable with the reason. They are restored once the permission is allowed. Nothing is restored in secret and no restore is claimed that did not happen.
- If you changed brightness or screen timeout yourself while the saver was on, your value is kept.
- Closing background apps asks Android to end only background processes of non-system apps (KILL_BACKGROUND_PROCESSES, a normal permission). Android decides what actually stops; apps with a foreground service or that restart themselves can come back. The card reports RAM before and after instead of a promise. Cleared notifications and closed apps cannot be brought back.
- No new permission or library.


## Live battery current view (2.1.19)

The existing foreground-only Live Power view now emphasizes real Android-reported mA, with minimum, maximum and sample average from the current uninterrupted observation run. Missing, zero and unsupported/sentinel readings never enter statistics and the current readout/stats are hidden when unavailable. Statistics reset on mode change, missing current, non-increasing time or sampling gaps over five seconds. Current uses Android's documented microamp unit without magnitude-based unit guessing, retaining fractional mA. OEM reporting may still be wrong. No charger-output/capacity inference, new permissions, background sampler, third-party app code or extra network transfer. Existing unrelated canonical engine/alarm normalization is unchanged. This is an existing-feature improvement, not a security vulnerability claim. Phone calibration/testing remains required.


Visible version row now ends with " | Netra Ecosystem" per owner instruction. No permissions, identifiers, signing or data changes from this attribution. Header rendering is reviewed before release.

2026-10-22 night-window full-charge alert (2.2.9): the charge-target and continuous charge alerts were allowed to bypass the silent (Night Protection) window, so they spoke, repeated, looped the ringtone and vibrated at night. They are now fully silent inside the window (one silent notification only). This is a behaviour fix with no permission, data or signing change; it is not a security vulnerability fix.

## Metadata-only Eco updates
BSPN removes installer permission and PackageInstaller/session receiver/download entry points. Legacy work is inert and updater cache is removed. Version notices read bounded latest.json metadata only and route to exact BSPN Eco page, installed compatible Eco code59+ or a generic HTTPS browser excluding BSPN/Eco. No Play eligibility or warning guarantee.

### Guava alert 55 host-tool follow-up

PR #258 patched the JVM unit-test path but did not cover independent KSP, UTP and lint tool configurations. The follow-up scopes constraints to those host tools and verifies all resolvable app graphs in CI. Android debug/release and instrumentation runtime contain no Guava. This does not claim a shipped APK vulnerability or live alert closure. See docs/GUAVA-DEPENDENCY-EVIDENCE.md.


### 2.2.22 observation-only summary
Completed full-charge observations use a private preference file. Active windows are not persisted; unknown readings, long gaps and clock discontinuities discard continuity. One-time announcement claims commit before enqueue. No new permissions, network calls, third-party dependencies or privileged battery controls. This is not a security patch. Automated checks do not replace physical-device acceptance.
## 1 November 2026
Battery 2.2.24 adds opt-in movement-triggered location power saving (GPS power saving switch). The app newly DECLARES android.permission.WRITE_SECURE_SETTINGS, which is never granted at install time: it can only be granted by the user through a one-time ADB command, the documented mechanism automation apps use. With the grant, the app writes only the secure location_mode key (off, or restoring the user's previous mode); it writes no other secure setting. Movement detection uses the accelerometer only and needs no location permission; no location or sensor data leaves the phone. The feature is off by default, shows its grant state honestly, and restores the user's previous location mode when disabled. Unit tests cover the timing policy (grace period, still-refresh pulse, movement reset). Physical-device verification of the ADB grant flow is pending.



## 2.2.30 measured ETA repair
Existing-feature correctness repair, not a security vulnerability claim. Charge/discharge history v2 is private on-device and intentionally ignores old potentially misleading timing samples. Only actual whole-level intervals in the same mode/temperature band teach it; initial partial intervals, jumps and invalid timing do not. Repeated polls preserve the interval start. Session estimates retain transitions instead of the last20 polls, require2minutes/2points, stop on stale progress and reset on mode/charger/target/invalid data. UI calls them estimates. No new dependency, permission, endpoint, sampler or cloud data. Current microamp display units are unchanged. Automated synthetic-input/Compose tests cannot establish accuracy on the owner's physical phone.


### 2.2.44 media-skip setting scope
The independent media-skip switch defaults ON on install and upgrade. OFF permits overlapping announcements but does not restore pause/resume or audio-focus behavior. This UI/behavior correction is not a vulnerability or OS patch. Detection and physical-device limits remain documented; no thermal, permission or backend change is included.


## 2.2.45 observed-energy charging scope

Application behavior/wording correction from PR326, not a security vulnerability
or Android OS patch. Existing central refresh inputs feed the existing charging
owner. ENERGY_COUNTER deltas estimate net stored-energy rate, not charger-output
watts; unavailable evidence stays unavailable. Electrical readings and ETA remain
independent. Short type speech retains saved settings and media/call/night rules;
Bluetooth device announcements remain forbidden. No new permission, sampler,
network endpoint, dependency, secret, signing key or repository-settings change.

The guarded exact-head release pipeline remains unchanged. Automated regression
and fixture renders cannot prove physical ENERGY_COUNTER support, measurement
accuracy, background delivery, TTS routing, installed upgrade/reboot or drain.
These device checks are NOT RUN. No hardware charging cutoff, cooling, measured
saving or device-stability guarantee. Keep Play Protect ON. PR323/324/325 and
future Guardian ports are excluded from this release.
