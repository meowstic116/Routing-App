# Routing App — MVP PRD

> Field-service route optimizer for recurring home visits.
> Canonical (formatted) version: https://docs.google.com/document/d/12bY4NsDW3UVye7PUMlfb8ukv0hnGI6yZn-x3ELnIrME/edit
> This file is the repo copy. It has newer MVP decisions not yet applied to the Google Doc.

MVP Product Requirements Document — field-service route optimizer for recurring home visits

## 1. Product Overview
The Routing App is a field-service route optimizer for solo operators and small crews who visit homes on a repeating cadence to deliver a paid service (lawn care, cleaning, pest control, pet care, and similar). It turns a raw list of stops into the fastest, most practical daily route, and lets the worker document each visit with notes and photos. The longer-term product wraps that core in automation (weather cancel/reschedule, customer and boss portals, live-traffic re-routing), but the MVP deliberately ships only the driver's experience.

## 2. Goal of the MVP
Prove the core loop — plan, optimize, drive, document — with a dead-simple UI, at zero recurring map cost, for a single user on a single device. Validate that optimized recurring routes plus per-stop notes and photo reports are enough to retain a daily user before investing in portals or communications.

## 3. Target User
Primary: a field worker who runs the same set of stops on a weekly or bi-weekly rhythm and currently plans routes by hand (paper, memory, or a maps tab). They are non-technical and need the app to be obvious. The product is generic and customizable so it fits any home-visit business model.

The first user is the product owner, on their own self-planned route of 10 to 25 stops a day, on Android. The must-win feature is the best stop order.

## 4. MVP Feature Scope
- Route Builder: add stops by address; each stop auto-geocodes and can carry user-defined custom fields (for example gate code, dog in yard, invoice number).
- Route Optimization: one tap produces the stop order with the least drive time from OpenRouteService's vehicle-routing solver.
- Optimized Route View: map plus a numbered stop list; tap a stop to navigate.
- Navigation with Automatic Return: tapping Start opens Google Maps already navigating to the next stop. Our app tracks location in the background, detects arrival (near the stop and stopped moving), and comes to the front with that stop's report open. "Save & go to next stop" opens Google Maps for the next stop. Needs the user-granted "Display over other apps" permission; the fallbacks are an "Arrived" notification and an "I'm here" button.
- Reorder Remaining Stops: when a stop is added or cancelled mid-day, one tap keeps finished stops and re-optimizes the rest from the current location. Needs signal; the existing order stays usable without it.
- Recurring Schedules: save a route as a template with Weekly or Bi-Weekly recurrence and regenerate the stop list on schedule.
- Stop Execution and Report: open a stop to see its notes, then complete a report with photo upload and free text, pre-filled from an editable Report Preset the user defines once.
- Report Sending: after each stop, open a pre-filled text or email to the boss or office with the report and photos. Unsent reports stay marked "not sent".
- API Key Setup: the user enters their own OpenRouteService key once; it stays on the device. Revisit before wider release.
- Offline tolerance: route data and reports persist locally so the worker is not stranded without signal.

## 5. Out of Scope for the MVP
- Shortest, Avoid Tolls, Avoid Highways, and per-stop time windows.
- Turn-by-turn directions built into our app.
- Traffic-aware stop ordering and automatic traffic-triggered re-optimization; Google Maps uses live traffic while driving, but our stop order does not (OpenRouteService uses OpenStreetMap data and has no real-time traffic).
- Customer portal, payments, and the boss or worker portal.
- Automated SMS, calls, and weather-triggered cancel or reschedule.
- Multi-user accounts and cross-device sync.

## 6. Optimization Settings (detail)
- Fastest: minimize total drive time. The only mode in the MVP.
- Vehicle profile: driving-car.
- Deferred: Shortest, Avoid Tolls, Avoid Highways, and time windows. Verify OpenRouteService optimization support for each before scheduling it.

## 7. Data Model (generic and customizable)
- RouteTemplate: id, name, recurrence (weekly, bi-weekly, or none), list of StopTemplates.
- StopTemplate: id, address, geocode (latitude and longitude), customFields (user-defined key and value pairs), defaultReportPresetId.
- ReportPreset: id, name, fields (user-authored: text, photo, checkbox, or number).
- RouteInstance: id, templateId, date, orderedStops, status (planned, active, or done).
- StopReport: id, stopId, photos, answers (keyed by preset field), timestamp, note, sendStatus (not sent or sent).
- CustomField and PresetField: the generic mechanism that makes the app fit any business model.

## 8. Technical Foundations (MVP)
- Maps and optimization: OpenRouteService for geocoding, routing, and the optimization endpoint. Start on the public API; self-host the Docker image later for cost and scale.
- Client: Android app. Native Kotlin with Jetpack Compose is recommended but not confirmed; it must support background GPS and reopening over Google Maps.
- Storage: local-first (on-device database such as SQLite) for routes, reports, and photos; add a lightweight backend only when sync or portals arrive.
- Photos: stored locally, with optional backup when online.

## 9. Phased Roadmap
- MVP (this document): driver app. Build order: (0) phone test of automatic return, as a go/no-go; (1) enter stops, optimize, map, mark done, reorder; (2) navigation with automatic return; (3) photo reports and sending; (4) recurring templates.
- Version 2: traffic-aware stop ordering; weather check with manual cancel or reschedule drafts; automated SMS via Twilio with consent and opt-out handling.
- Version 3: customer portal and payments via Stripe; boss portal to push routes to workers and view reports; automatic traffic-triggered re-optimization; automated voice calls last, with full TCPA compliance.

## 10. Definition of Done (MVP)
- A user can create a recurring route, optimize it, drive it, and file a photo report for every stop without manually switching apps, except to send the report.
- The route rebuilds correctly when stops or settings change.
- Reports survive an app restart and offline gaps.
- The UI is usable by a first-time user with no tutorial.

## 11. Open Questions
- Which Android phone does the first user have? Battery settings vary by brand.
- Does automatic return work reliably on that phone (build step 0)?
- Does the boss or office prefer text or email, and to which contact?
