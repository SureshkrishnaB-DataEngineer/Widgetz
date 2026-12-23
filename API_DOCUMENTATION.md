# API_DOCUMENTATION.md

> **Status:** Phase 1 **Open-Meteo** weather client implemented in `:core:network` (no API key required for non-commercial use; `DEC-003`). Backend proxy endpoints for Phase 2/3 remain planned (`NOT STARTED`).
> Never commit API keys, secrets, tokens, or private URLs in this file.

---

## 1. Phase 1 External Integrations

### 1.1 Weather API (`FR-104`) — **Open-Meteo (`DEC-003`) — `NEEDS TESTING` on device**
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

## 2. Phase 2 Planned Backend Endpoints (Server-Side Proxy)

Hosted backend technology is TBD (`DEC-006`; candidate: Firebase Cloud Functions). All endpoints below must enforce authentication (where applicable), rate limiting, request validation, and server-side secret storage.

| Method | Path (Proposed) | Auth | Purpose | Status |
|---|---|---|---|---|
| `POST` | `/v1/ai/theme-from-text` | Optional / App Check | Generate colour palette, suggested wallpaper & widget styles from user text prompt via Gemini (`FR-601`). | `NOT STARTED` |
| `POST` | `/v1/ai/theme-from-photo` | Optional / App Check | Analyse resized/sanitized user photo to generate matching theme config via Gemini (`FR-601`). | `NOT STARTED` |
| `GET` | `/v1/share/{shareId}` | Public | Resolve a shared setup link (`FR-702`). | `NOT STARTED` |
| `DELETE` | `/v1/account` | Required (ID token) | Delete user account, Firestore backups, and Storage assets (paired with web deletion page, `FR-702`). | `NOT STARTED` |

## 3. Phase 3 Planned Backend Endpoints

| Method | Path (Proposed) | Auth | Purpose | Status |
|---|---|---|---|---|
| `POST` | `/v1/ai/wallpaper` | Required + Quota | Generate AI wallpaper with safety filtering & quota check (`FR-602`). | `NOT STARTED` |
| `POST` | `/v1/ai/icon-style` | Required + Quota | Generate AI icon style pack (`FR-602`). | `NOT STARTED` |
| `POST` | `/v1/billing/verify` | Required | Verify Google Play Billing purchase token server-side (`FR-704`). | `NOT STARTED` |
| `POST` | `/v1/reports` | Optional / Required | Submit moderation report for AI output or community setup (`FR-602`, `FR-703`). | `NOT STARTED` |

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
