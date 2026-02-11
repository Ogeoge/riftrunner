# RiftRunner

RiftRunner is a minimal **Android-only** run log built with **Kotlin + Jetpack Compose**. It is **offline-first**: the single source of truth is a local **Room (SQLite)** database.

There is **no HTTP backend**. However, the codebase still models an API-like service and must expose the contract path **`GET /health`** (implemented as a fake/local service). Any modeled service failure must use the canonical `ErrorResponse` shape defined in `CONTRACT.md`.

## Features (3 screens)

- **Home (Dashboard)**
  - Weekly total distance (km) for the **current locale week**
  - Weekly average pace (min/km) computed from totals (sum duration / sum distance)
- **Log Run (Form)**
  - Create a run with: `distanceKm`, `durationSeconds`, `dateTime (Instant)`, `location`
  - Validates inputs and persists to Room
- **History (List)**
  - Lists all runs sorted **newest-first** (dateTime descending)

## Contract

The contract is defined in **[`CONTRACT.md`](./CONTRACT.md)** and is the source of truth for:
- Data models (`Run`, `RunEntity`, `WeeklyStats`, `ErrorResponse`)
- Room schema (table `runs` and index)
- Validation rules
- Calculation invariants (pace, weekly aggregation)
- Modeled endpoint path: `GET /health`

## Architecture

- **UI:** Jetpack Compose + Navigation Compose (bottom navigation with 3 tabs)
- **State:** MVVM (a `ViewModel` exposes UI state via `StateFlow`)
- **Data:** Room database + DAO returning `Flow<List<...>>`
- **Repository:** wraps DAO, maps between `RunEntity` and domain `Run`, and provides Flows used by UI

Key invariants:
- UI reads come from Room-backed `Flow`s (no in-memory list as primary state)
- History ordering is newest-first
- Pace is `durationSeconds / distanceKm`
- Weekly stats use device locale week start; inclusion is from weekStart (inclusive) to weekStart+7 days (exclusive) by **local date**

## Development

See **[`android/README.md`](./android/README.md)** for:
- How to build and run
- Unit tests and instrumentation (Compose UI) tests
- Formatting/lint commands and CI notes

## Notes

- No authentication (session strategy: none).
- Runs store `dateTime` in UTC as an `Instant` in the domain, and as `date_time_epoch_millis` in SQLite (must round-trip to millisecond precision).
