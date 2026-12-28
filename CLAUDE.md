# CLAUDE.md — Project Context for Routing-App

This file is the canonical project memory. Read it before doing any work so you
understand what we are building, the decisions already made, and what is out of
scope. Keep it updated as decisions change.

---

## 1. What this project is

A **field-service route optimizer** for solo operators and small crews who visit
homes on a repeating cadence to deliver a paid service (lawn care, cleaning, pest
control, pet care, etc.). It turns a raw list of stops into the fastest, most
practical daily route, and lets the worker document each visit with notes and
photos.

The long-term product wraps that core in automation (weather cancel/reschedule,
customer and boss portals, live-traffic re-routing). The MVP deliberately ships
**only the driver's experience**.

Original vision (from the product owner) — full feature wishlist:
- Route optimized as much as possible, with live updates to avoid traffic/accidents.
- Keep it stupid simple; simple, easy-to-navigate UI.
- Multiple route optimization settings.
- Repeating schedule routes (weekly / bi-weekly).
- Customer portal with user-friendly data and a possible pay window.
- Portal for bosses with workers, to push routes to workers.
- Automated text/call/communication if a user can't make a stop (e.g. bad weather).
- Ahead-of-time weather checking to enable automated cancel/reschedule messages.
- Customizable customer data input per stop (reminders of the case for each stop).
- Report option after each stop: picture upload + written notes for documentation.
- Editable presets for the report to make data entry easy.

---

## 2. Decisions already made (locked)

| Decision | Choice |
| --- | --- |
| Service vertical | **Generic / customizable** for any home-visit business model |
| MVP scope | **Driver app only** — optimize + report + recurring templates |
| Maps / optimization | **OpenRouteService (ORS)** — free, self-hostable, built-in VRP solver |

These were chosen to keep the MVP cheap, simple, and shippable. Do not reopen
them without explicit discussion.

---

## 3. The core loop we are proving

`plan → optimize → drive → document`

Validated only when a single user, on a single device, with zero recurring map
cost, can: create a recurring route, optimize it, drive it, and file a photo
report for every stop — all without leaving the app.

---

## 4. MVP scope (IN)

- **Route Builder**: add stops by address; each stop auto-geocodes and can carry
  user-defined custom fields (e.g. gate code, dog in yard, invoice #).
- **Route Optimization**: one tap produces the optimized stop order from ORS's
  vehicle-routing solver.
- **Optimization Settings**: Fastest, Shortest, Avoid Tolls, Avoid Highways, and
  optional per-stop time windows.
- **Optimized Route View**: map + numbered stop list with tap-to-navigate;
  re-optimize anytime.
- **Recurring Schedules**: save a route as a template with Weekly or Bi-Weekly
  recurrence; regenerate the stop list on schedule.
- **Stop Execution & Report**: open a stop to see notes, then complete a report
  with photo upload + free text, pre-filled from an editable **Report Preset**
  the user defines once.
- **Offline tolerance**: route data and reports persist locally so the worker is
  not stranded without signal.

---

## 5. Out of scope for MVP (deferred)

- Live traffic and mid-route re-optimization. **Important caveat:** ORS uses
  OpenStreetMap data and has **no real-time traffic**. Live traffic is a v2
  concern (needs Google/Mapbox traffic or a hybrid) and must NOT block MVP.
- Customer portal, payments, and the boss/worker portal.
- Automated SMS, calls, and weather-triggered cancel/reschedule.
- Multi-user accounts and cross-device sync.

---

## 6. Optimization settings (detail)

- **Fastest**: minimize total duration (default).
- **Shortest**: minimize total distance.
- **Avoid Tolls / Avoid Highways**: routing penalties passed to the solver.
- **Time Windows**: earliest/latest arrival per stop (soft or hard) → VRP solver.
- **Vehicle profile**: driving-car by default; extensible later to bike/foot.

---

## 7. Data model (generic & customizable)

- **RouteTemplate**: id, name, recurrence (weekly | bi-weekly | none), list of StopTemplates.
- **StopTemplate**: id, address, geocode (lat/lng), customFields (user-defined
  key/value), defaultReportPresetId.
- **ReportPreset**: id, name, fields[] (user-authored: text | photo | checkbox | number).
- **RouteInstance**: id, templateId, date, orderedStops[], status (planned | active | done).
- **StopReport**: id, stopId, photos[], answers{} (keyed by preset field), timestamp, note.
- **CustomField / PresetField**: the generic mechanism that makes the app fit any
  business model. Design for this up front — it is not an afterthought.

---

## 8. Technical foundations (MVP)

- **Maps & optimization**: OpenRouteService — geocoding + routing + `/optimization`
  VRP endpoint. Start on the public API; self-host the Docker image later for
  cost/scale.
- **Client**: mobile-first. A PWA or React Native so it installs like an app and
  works offline.
- **Storage**: local-first (SQLite / IndexedDB) for routes, reports, photos. Add a
  lightweight backend only when sync/portals arrive.
- **Photos**: stored locally, optional backup when online.

---

## 9. Phased roadmap

- **MVP** (this repo's first build): driver app — optimize, report, recurring templates.
- **v2**: live traffic on active route; weather check + manual cancel/reschedule
  drafts; automated SMS via Twilio with consent/opt-out.
- **v3**: customer portal + payments (Stripe); boss portal (push routes to workers,
  view reports); mid-route re-optimization; automated voice calls **last**, with
  full TCPA compliance.

---

## 10. Definition of Done (MVP)

- A user can create a recurring route, optimize it, drive it, and file a photo
  report for every stop without leaving the app.
- The route rebuilds correctly when stops or settings change.
- Reports survive an app restart and offline gaps.
- The UI is usable by a first-time user with no tutorial.

---

## 11. Open questions (still need answers before/while building)

1. Single platform first (iOS / Android / web) or cross-platform from day one?
2. Do reports need to leave the device (email/export) in MVP, or is local enough?
3. Hard vs soft time windows for the first optimization pass?
4. Is an account/login required for MVP, or is device-local storage sufficient?

---

## 12. Canonical PRD

The full PRD lives in Google Docs (editable, formatted):
https://docs.google.com/document/d/12bY4NsDW3UVye7PUMlfb8ukv0hnGI6yZn-x3ELnIrME/edit

A plain-text copy is kept in this repo at `docs/PRD.md` for safe keeping.

---

## 13. How to work in this repo

- Branch: work happens on `arena/6d52bc0f-routing-app` (do not switch branches).
- Keep `CLAUDE.md` in sync with any new product decisions.
- No code has been written yet — this is pre-build planning. When starting
  implementation, begin with the MVP scope in section 4 and the data model in
  section 7.
- Prefer "stupid simple" over feature-rich. When in doubt, cut scope, not clarity.
