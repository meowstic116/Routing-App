# Routing App — MVP PRD

> Field-service route optimizer for recurring home visits.
> Canonical (formatted) version: https://docs.google.com/document/d/12bY4NsDW3UVye7PUMlfb8ukv0hnGI6yZn-x3ELnIrME/edit
> This file is a plain-text copy kept in the repo for safe keeping.

MVP Product Requirements Document — field-service route optimizer for recurring home visits

## 1. Product Overview
The Routing App is a field-service route optimizer for solo operators and small crews who visit homes on a repeating cadence to deliver a paid service (lawn care, cleaning, pest control, pet care, and similar). It turns a raw list of stops into the fastest, most practical daily route, and lets the worker document each visit with notes and photos. The longer-term product wraps that core in automation (weather cancel/reschedule, customer and boss portals, live-traffic re-routing), but the MVP deliberately ships only the driver's experience.

## 2. Goal of the MVP
Prove the core loop — plan, optimize, drive, document — with a dead-simple UI, at zero recurring map cost, for a single user on a single device. Validate that optimized recurring routes plus per-stop notes and photo reports are enough to retain a daily user before investing in portals or communications.

## 3. Target User
Primary: a field worker who runs the same set of stops on a weekly or bi-weekly rhythm and currently plans routes by hand (paper, memory, or a maps tab). They are non-technical and need the app to be obvious. The product is generic and customizable so it fits any home-visit business model.

## 4. MVP Feature Scope
- Route Builder: add stops by address; each stop auto-geocodes and can carry user-defined custom fields (for example gate code, dog in yard, invoice number).
- Route Optimization: one tap produces the optimized stop order from OpenRouteService's vehicle-routing solver.
- Optimization Settings: choose Fastest, Shortest, Avoid Tolls, Avoid Highways, and optionally set per-stop time windows.
- Optimized Route View: map plus a numbered stop list with tap-to-navigate; re-optimize at any time.
- Recurring Schedules: save a route as a template with Weekly or Bi-Weekly recurrence and regenerate the stop list on schedule.
- Stop Execution and Report: open a stop to see its notes, then complete a report with photo upload and free text, pre-filled from an editable Report Preset the user defines once.
- Offline tolerance: route data and reports persist locally so the worker is not stranded without signal.

## 5. Out of Scope for the MVP
- Live traffic and mid-route re-optimization (OpenRouteService uses OpenStreetMap data and has no real-time traffic).
- Customer portal, payments, and the boss or worker portal.
- Automated SMS, calls, and weather-triggered cancel or reschedule.
- Multi-user accounts and cross-device sync.

## 6. Optimization Settings (detail)
- Fastest: minimize total duration (default).
- Shortest: minimize total distance.
- Avoid Tolls and Avoid Highways: routing penalties applied to the solver.
- Time Windows: earliest and latest arrival per stop (soft or hard) passed to the vehicle-routing solver.
- Vehicle profile: driving-car by default; extensible later to bike or foot.

## 7. Data Model (generic and customizable)
- RouteTemplate: id, name, recurrence (weekly, bi-weekly, or none), list of StopTemplates.
- StopTemplate: id, address, geocode (latitude and longitude), customFields (user-defined key and value pairs), defaultReportPresetId.
- ReportPreset: id, name, fields (user-authored: text, photo, checkbox, or number).
- RouteInstance: id, templateId, date, orderedStops, status (planned, active, or done).
- StopReport: id, stopId, photos, answers (keyed by preset field), timestamp, note.
- CustomField and PresetField: the generic mechanism that makes the app fit any business model.

## 8. Technical Foundations (MVP)
- Maps and optimization: OpenRouteService for geocoding, routing, and the optimization endpoint. Start on the public API; self-host the Docker image later for cost and scale.
- Client: mobile-first. A progressive web app or React Native so it installs like an app and works offline.
- Storage: local-first (SQLite or IndexedDB) for routes, reports, and photos; add a lightweight backend only when sync or portals arrive.
- Photos: stored locally, with optional backup when online.

## 9. Phased Roadmap
- MVP (this document): driver app — optimize, report, recurring templates.
- Version 2: live traffic on the active route; weather check with manual cancel or reschedule drafts; automated SMS via Twilio with consent and opt-out handling.
- Version 3: customer portal and payments via Stripe; boss portal to push routes to workers and view reports; mid-route re-optimization; automated voice calls last, with full TCPA compliance.

## 10. Definition of Done (MVP)
- A user can create a recurring route, optimize it, drive it, and file a photo report for every stop without leaving the app.
- The route rebuilds correctly when stops or settings change.
- Reports survive an app restart and offline gaps.
- The UI is usable by a first-time user with no tutorial.

## 11. Open Questions
- Single platform first (iOS, Android, or web) or cross-platform from day one?
- Do reports need to leave the device (email or export) in the MVP, or is local storage enough?
- Hard versus soft time windows for the first optimization pass?
- Is an account or login required for the MVP, or is device-local storage sufficient?
