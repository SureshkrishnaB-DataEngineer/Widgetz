# API_DOCUMENTATION.md

> **Status:** Phase 1 **Open-Meteo** weather client implemented in `:core:network` (no API key required for non-commercial use; `DEC-003`). Server-side proxy template (`backend/gemini-proxy/worker.js`) covers `/v1/ai/theme-from-text`, `/v1/reports`, and `/v1/billing/verify` (501 stub), awaiting optional live deployment & secrets.
> Never commit API keys, secrets, tokens, or private URLs in this file.

---

## 1. Phase 1 External Integrations

### 1.1 Weather API (`FR-104`) — **Open-Meteo (`DEC-003`) — `COMPLETED` (P1)**
- **Endpoints:** `https://geocoding-api.open-meteo.com/v1/search` and `https://api.open-meteo.com/v1/forecast`
- **Purpose:** Fetch current conditions, hourly forecast, and weekly forecast for the Weather widget.
- **Inputs:** Approximate coordinates (`lat`, `lon` from `ACCESS_COARSE_LOCATION`) **OR** user-typed city name, plus units (`C`/`F`).
- **Expected Normalized Output (internal DTO):**
  - `locationName: String`
  - `currentTemp: Double`, `conditionCode: String`, `conditionLabel: String`, `updatedAtEpochMs: Long`
  - `hourly: List<HourlyForecast>` (time, temp, conditionCode)
  - `daily: List<DailyForecast>` (date, minTemp, maxTemp, conditionCode)
- **Caching:** Cached locally in Room `weather_cache`; refresh interval target 15–60 min via `WorkManager` + manual tap refresh.
- **Error Handling:** Serve cached forecast with stale timestamp on network failure or offline state; never crash widget.
- **Security Note:** If a provider requiring an API key is selected, proxy requests through a server-side endpoint rather than embedding the key in the APK.

*(No other external HTTP APIs are required for Phase 1 core features.)*

---

## 2. Phase 2 Backend Endpoints (Server-Side Proxy)

Template runtime: **Cloudflare Workers** (`backend/gemini-proxy/worker.js`). Live deployment is optional; the app runs cleanly offline without it.

| Method | Path | Auth | Purpose | Status |
|---|---|---|---|---|
| `POST` | `/v1/ai/theme-from-text` | Optional / App Check | Generate colour palette, suggested wallpaper & widget styles from user text prompt via Gemini (`FR-601`). | `PARTIALLY COMPLETED` *(worker template + safety filter ready; not deployed)* |
| `POST` | `/v1/ai/theme-from-photo` | Optional / App Check | Analyse resized/sanitized user photo to generate matching theme config via Gemini (`FR-601`). | `NOT STARTED` *(on-device extractor active)* |
| `GET` | `/v1/share/{shareId}` | Public | Resolve a shared setup link (`FR-702`). | `NOT STARTED` *(offline JSON export/import active)* |
| `DELETE` | `/v1/account` | Required (ID token) | Delete user account, Firestore backups, and Storage assets (paired with `docs/account-deletion.html`, `FR-702`). | `NOT STARTED` *(no cloud accounts yet)* |

## 3. Phase 3 Backend Endpoints

| Method | Path | Auth | Purpose | Status |
|---|---|---|---|---|
| `POST` | `/v1/ai/wallpaper` | Required + Quota | Generate AI wallpaper with safety filtering & quota check (`FR-602`). | `NOT STARTED` *(procedural offline generator active)* |
| `POST` | `/v1/ai/icon-style` | Required + Quota | Generate AI icon style pack (`FR-602`). | `NOT STARTED` |
| `POST` | `/v1/billing/verify` | Required | Verify Google Play Billing purchase token server-side (`FR-704`). | `PARTIALLY COMPLETED` *(501 stub in `worker.js`)* |
| `POST` | `/v1/reports` | Optional / Required | Submit moderation report for AI output or community setup (`FR-602`, `FR-703`). | `PARTIALLY COMPLETED` *(202 stub in `worker.js`)* |

## 4. Standard Error Response Contract (Proposed)

```json
{
  "error": {
    "code": "RATE_LIMITED",
    "message": "Daily generation limit reached.",
    "retryAfterSeconds": 3600
  }
}
```

## 5. API Change Log

| Date | Change |
|---|---|
| 2026-12-23 | Initial planned API catalogue created from `widgets.pdf` v1.0. |
