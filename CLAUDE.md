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
| First user | **The product owner, on their own route** (10–25 stops/day, self-planned) |
| Platform | **Android only** for the first version |
| Must-win feature | **Best stop order**, meaning least drive time |
| Navigation | **Google Maps app with automatic return**: Maps gives directions, our app reopens on arrival (replaces in-app directions) |
| Day changes | **One-tap reorder of remaining stops** from the current location |
| Reports | **Sent to a boss/office after each stop**, via the phone's own text/email |
| ORS API key | **Each user enters their own**; revisit before anyone else gets the app |

These were chosen to keep the MVP cheap, simple, and shippable. Do not reopen
them without explicit discussion.

---

## 3. The core loop we are proving

`plan → optimize → drive → document`

Validated only when a single user, on a single device, with zero recurring map
cost, can: create a recurring route, optimize it, drive it, and file a photo
report for every stop — without ever typing an address into, or manually switching
back from, Google Maps.

---

## 4. MVP scope (IN)

- **Route Builder**: add stops by address; each stop auto-geocodes and can carry
  user-defined custom fields (e.g. gate code, dog in yard, invoice #).
- **Route Optimization**: one tap produces the stop order with the least drive
  time from ORS's vehicle-routing solver.
- **Optimized Route View**: map + numbered stop list; tap a stop to navigate.
- **Navigation with Automatic Return**:
  1. Tapping Start opens Google Maps already navigating to the next stop only.
  2. Our app tracks location in the background (foreground service) and detects
     arrival itself: near the next stop and stopped moving.
  3. On arrival our app comes to the front with that stop's report open. This needs
     the user-granted "Display over other apps" permission. Fallback: an "Arrived"
     notification to tap, plus an "I'm here" button.
  4. "Save & go to next stop" opens Google Maps for the next stop.
- **Reorder Remaining Stops**: when a stop is added or cancelled mid-day, one tap
  keeps finished stops and re-optimizes the rest from the current location. Needs
  signal; the existing order stays usable without it.
- **Recurring Schedules**: save a route as a template with Weekly or Bi-Weekly
  recurrence; regenerate the stop list on schedule.
- **Stop Execution & Report**: open a stop to see notes, then complete a report
  with photo upload + free text, pre-filled from an editable **Report Preset**
  the user defines once.
- **Report Sending**: after each stop, open a pre-filled text/email with the
  report and photos for the worker to send. Unsent reports stay marked "not sent".
- **API Key Setup**: the user enters their own ORS key once; it stays on the device.
- **Offline tolerance**: route data and reports persist locally so the worker is
  not stranded without signal.

---

## 5. Out of scope for MVP (deferred)

- Shortest, Avoid Tolls, Avoid Highways, and per-stop time windows.
- Turn-by-turn directions built into our app.
- Traffic-aware stop ordering and automatic (traffic-triggered) re-optimization. Google Maps
  uses live traffic while driving, but our stop order does not. **Important caveat:** ORS uses
  OpenStreetMap data and has **no real-time traffic**. Traffic-aware ordering is a v2
  concern (needs Google/Mapbox traffic or a hybrid) and must NOT block MVP.
- Customer portal, payments, and the boss/worker portal.
- Automated SMS, calls, and weather-triggered cancel/reschedule.
- Multi-user accounts and cross-device sync.

---

## 6. Optimization settings (detail)

- **Fastest**: minimize total drive time. The only mode in the MVP.
- **Vehicle profile**: driving-car.
- **Deferred**: Shortest, Avoid Tolls, Avoid Highways, time windows. Verify ORS
  optimization support for each before scheduling it.

---

## 7. Data model (generic & customizable)

- **RouteTemplate**: id, name, recurrence (weekly | bi-weekly | none), list of StopTemplates.
- **StopTemplate**: id, address, geocode (lat/lng), customFields (user-defined
  key/value), defaultReportPresetId.
- **ReportPreset**: id, name, fields[] (user-authored: text | photo | checkbox | number).
- **RouteInstance**: id, templateId, date, orderedStops[], status (planned | active | done).
- **StopReport**: id, stopId, photos[], answers{} (keyed by preset field), timestamp, note,
  sendStatus (not sent | sent).
- **CustomField / PresetField**: the generic mechanism that makes the app fit any
  business model. Design for this up front — it is not an afterthought.

---

## 8. Technical foundations (MVP)

- **Maps & optimization**: OpenRouteService — geocoding + routing + `/optimization`
  VRP endpoint. Start on the public API; self-host the Docker image later for
  cost/scale. Use the `api.heigit.org` host; the old `api.openrouteservice.org` was
  reportedly shut off in November 2026.
- **Client**: Android app. Native Kotlin + Jetpack Compose is recommended but not
  confirmed; it must support background GPS and reopening over Google Maps.
- **Storage**: local-first (on-device database, e.g. SQLite) for routes, reports, photos. Add a
  lightweight backend only when sync/portals arrive.
- **Photos**: stored locally, optional backup when online.

---

## 9. Phased roadmap

- **MVP** (this repo's first build): driver app. Build order:
  0. Phone test: a tiny app with 2-3 stops that opens Google Maps and reopens itself on
     arrival. Go/no-go for the navigation approach.
  1. Enter stops, optimize, view on map, mark done, reorder remaining stops.
  2. Navigation with automatic return.
  3. Photo reports and sending.
  4. Recurring templates.
- **v2**: traffic-aware stop ordering; weather check + manual cancel/reschedule
  drafts; automated SMS via Twilio with consent/opt-out.
- **v3**: customer portal + payments (Stripe); boss portal (push routes to workers,
  view reports); automatic traffic-triggered re-optimization; automated voice calls **last**, with
  full TCPA compliance.

---

## 10. Definition of Done (MVP)

- A user can create a recurring route, optimize it, drive it, and file a photo
  report for every stop without manually switching apps, except to send the report.
- The route rebuilds correctly when stops or settings change.
- Reports survive an app restart and offline gaps.
- The UI is usable by a first-time user with no tutorial.

---

## 11. Open questions (still need answers before/while building)

1. Which Android phone does the first user have? Battery settings vary by brand.
2. Does automatic return work reliably on that phone (build step 0)?
3. Does the boss/office prefer text or email, and to which contact?

Answered: the ORS free tier covers one driver (see `reports/`); Android only; reports are sent after each stop; no time windows in the
MVP; no account, device-local storage.

---

## 12. Canonical PRD

The full PRD lives in Google Docs (editable, formatted):
https://docs.google.com/document/d/12bY4NsDW3UVye7PUMlfb8ukv0hnGI6yZn-x3ELnIrME/edit

A plain-text copy is kept in this repo at `docs/PRD.md`. The repo copy has newer
MVP decisions that have not been applied to the Google Doc yet.

---

## 13. How to work in this repo

- Research: `reports/Best way to build routing app.md`. It assumed in-app directions, so
  its Google Navigation SDK recommendation is superseded by section 2.
- Branch: start from `main`; the original `arena/6d52bc0f-routing-app` is merged.
- Keep `CLAUDE.md` in sync with any new product decisions.
- `phone-test/` is the throwaway build step 0 app; it still needs a real-phone test.
  The real app has not been started. When starting it, begin with the MVP scope in section 4 and the data model in
  section 7.
- Prefer "stupid simple" over feature-rich. When in doubt, cut scope, not clarity.
