# ANDROID_OEM_CAPABILITY_MATRIX.md
## Battery Sentinel Pro (Netra) — Android & OEM Capability Matrix

**Phase:** Phase 01 — Existing Architecture Audit + Central Unit Consolidation  
**Target:** Evaluation of standard Android APIs, version constraints, privileged access, and OEM behaviors.

---

| Capability | Stock Android (API 24-36) | Samsung (One UI) | Xiaomi (MIUI / HyperOS) | Realme / Oppo (ColorOS) |
|---|---|---|---|---|
| Battery Temperature Sensor | Supported | Supported | Supported | Supported |
| Screen Brightness Control (`WRITE_SETTINGS`) | Supported | Supported | Supported | Supported |
| Auto-Sync Control | Supported | Supported | Supported | Supported |
| Background Process Killing | Supported | OEM Restricted | Aggressive OEM Killer | Aggressive OEM Killer |
| GPS / Location Power Controls | Requires ADB / Root | Requires ADB / Root | Requires ADB / Root | Requires ADB / Root |
| Foreground Service Reliability | Supported | Battery Saver Restrictions | Strict Background Limits | Strict Background Limits |

*Note:* OEM-specific background restriction rules (e.g. autostart permissions) require user whitelist configuration.
