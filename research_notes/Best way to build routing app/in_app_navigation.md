# In-app turn-by-turn navigation on Android (as of 28 December 2026)

**How to read the sourcing.** Two evidence grades are used:
- **[direct]**: read in full from the primary file (GitHub raw source/docs, Maven Central listings) on 2026-12-28.
- **[snippet]**: the page is the official source, but the research environment blocked direct access, so the figure comes from search-engine extracts of that page. Applies to every Google, Mapbox, HERE, TomTom, Stadia, MapTiler, Protomaps, OpenFreeMap-terms, GraphHopper-pricing and HeiGIT page. Re-check prices and terms on the live page before committing.

## How do the navigation SDKs compare?

### Takeaway
Two options fit a low-cost single driver. **Ferrostar** (free, open source, actively released, ready-made Compose UI and voice) fits the existing OSM/OpenRouteService choice. **Google Navigation SDK** is the finished-product option with live traffic, and costs $0 at one driver, but requires a Google map. Mapbox is also $0 at this scale but forbids custom routers in v3. HERE Navigate and TomTom's fuller features are sales-gated.

### Cited Findings

**Summary table** (sources in the per-SDK bullets below)

| | Latest version / date | Min Android | Voice | Off-route + reroute | Live traffic | Offline | Licence / access |
|---|---|---|---|---|---|---|---|
| **Ferrostar** | 0.61.0, 8 Dec 2026 (still "beta") | API 25 | Yes, platform TTS | Yes, automatic by default, customisable | Only if the routing backend supplies it | Bring your own offline router; no bundled one | BSD-3-Clause |
| **MapLibre Navigation Android** | 5.0.1 (changelog 19 Sep 2026; Maven 19 Oct 2026) | API 23 | Logic inherited from Mapbox v0.19; not verified in detail | Same | Only if the backend supplies it | None documented | MIT |
| **Google Navigation SDK** | 8.1.0, 4 Nov 2026 | API 23 or 24 (Google pages disagree) | Yes (inherent product feature; not separately checked) | Yes, no extra charge | Yes | No offline mode; route corridor pre-cached | Proprietary; Google map mandatory |
| **Mapbox Navigation SDK v3** | 3.37.1, 15 Dec 2026 (3.38.0-rc.1 also out) | API 21 per docs (may be stale) | Yes (inherent; not separately checked) | Yes | Yes | Yes, on-device routing fallback from cached tiles | Proprietary; metered |
| **HERE SDK Navigate** | 4.29.0.0, Dec 2026 | API 24 in HERE's sample app | Yes | Yes | Yes | Yes, downloadable regions with offline search and routing | Proprietary; access on request |
| **TomTom Maps & Navigation SDK** | 2.7.x line existed by Oct 2026; exact release/date not found | API 26 | Yes (inherent; not separately checked) | Yes, continuous replanning | Yes | Only on request via sales | Proprietary; some features in "Extended" flavour on request |

**Ferrostar**
- 0.61.0 published 2026-12-08. Twelve releases (0.50 to 0.61) appeared between 27 May and 8 December 2026, so the pace is high — [Maven Central listing](https://repo1.maven.org/maven2/com/stadiamaps/ferrostar/core/) [direct]
- Maintainers call it "ready for use in production iOS and Android apps (and it's already being used in several!)" but still label it **beta**, with no API stability guarantee before 1.0. Breaking changes are meant to be compiler-visible — [Ferrostar intro](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/intro.md) [direct]
- On Android it supplies core bindings, composable UI, native-TTS voice guidance and published packages. It sends no telemetry to any vendor. It is explicitly **not** a routing engine, basemap or search service — [same](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/intro.md) [direct]
- API 25+; desugaring needed below API 26 — [platform targets](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/platform-support-targets.md) [direct]
- BSD-3-Clause — [Cargo.toml](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/common/Cargo.toml) [direct]
- Default behaviour is to recalculate whenever the driver is off route. Detection and recalculation can each be overridden — [navigation behaviour guide](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/configuring-the-navigation-controller.md) [direct]
- Includes an Android foreground service (needed to keep navigating with the screen off or app backgrounded), and Android 16 Live Updates. It does not require background-location permission. The app must call stop itself; arrival does not end the service — [foreground service guide](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/android-foreground-service.md), [Android guide](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/android-getting-started.md) [direct]
- React Native support is **pre-alpha** and unpublished; web/PWA has "severely limited" TTS and background operation — [intro](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/intro.md) [direct]

**MapLibre Navigation Android**
- Fork of Mapbox Navigation SDK v0.19, MIT, no telemetry. README says the UI was completely removed from the SDK ("only contain the logic for navigation and not the visuals"), yet also lists a separate Android UI artifact, `navigation-ui-android` — [README](https://raw.githubusercontent.com/maplibre/maplibre-navigation-android/main/README.md) [direct]
- 5.0.0 on 26 Aug 2026 ended a pre-release series begun in January 2025; 5.0.1 followed — [CHANGELOG](https://raw.githubusercontent.com/maplibre/maplibre-navigation-android/main/CHANGELOG.md) [direct]; Maven shows 5.0.1 uploaded 2026-10-19, a month after the changelog date — [Maven Central](https://repo1.maven.org/maven2/org/maplibre/navigation/navigation-core/) [direct]
- minSdk 23 — [CHANGELOG](https://raw.githubusercontent.com/maplibre/maplibre-navigation-android/main/CHANGELOG.md) [direct]

**Google Navigation SDK for Android**
- 8.1.0 (4 Nov 2026) added automatic prefetching of map data along the route, so it can still reroute and draw the corridor after losing connection — [release notes](https://developers.google.com/maps/documentation/navigation/android-sdk/release-notes) [snippet]
- FAQ: no offline mode, though journey information is pre-cached — [FAQ](https://developers.google.com/maps/documentation/navigation/android-sdk/faq) [snippet]
- Min SDK conflict: overview page says API 23 — [overview](https://developers.google.com/maps/documentation/navigation/android-sdk/setup-overview); setup page says 24 — [setup](https://developers.google.com/maps/documentation/navigation/android-sdk/android-studio-setup) [snippet]
- Maximum 25 waypoints per request, including the final destination — [multi-destination guide](https://developers.google.com/maps/documentation/navigation/android-sdk/multi-destination) [snippet]
- Terms 13.2: Google Maps Content from the Navigation SDK must not be used "in conjunction with a non-Google map" — [Service Specific Terms](https://cloud.google.com/maps-platform/terms/maps-service-terms) [snippet]. EEA customers have different terms that remove this restriction — [EEA FAQ](https://developers.google.com/maps/comms/eea/faq) [snippet]
- Embedded-vehicle use is barred, with projection such as Android Auto excepted — [policies](https://developers.google.com/maps/documentation/navigation/android-sdk/policies) [snippet]. Each user must accept a Navigation SDK terms dialog — [Android guide](https://developers.google.com/maps/documentation/navigation/android-sdk/customize-route) [snippet]
- Planned routes are passed as Google Routes API **route tokens**; the driven route can still differ from the plan — [customise route](https://developers.google.com/maps/documentation/navigation/android-sdk/customize-route) [snippet]

**Mapbox Navigation SDK**
- 3.37.0 on 10 Dec, 3.37.1 on 15 Dec, 3.38.0-rc.1 on 14 Dec 2026 — [CHANGELOG](https://raw.githubusercontent.com/mapbox/mapbox-navigation-android/main/CHANGELOG.md) [direct]
- v3 **no longer allows a custom router**; "Navigation SDK v3 will now define the way routes are built" — [v3 migration guide](https://docs.mapbox.com/android/navigation/guides/migration-from-v2/) [snippet]
- Falls back to on-device route generation when offline if routing tiles were cached — [migration guide](https://docs.mapbox.com/android/navigation/guides/migration-from-v2/), [offline guide](https://docs.mapbox.com/android/navigation/guides/advanced/offline/) [snippet]
- Android SDK 21+ — [install guide](https://docs.mapbox.com/android/navigation/guides/install/) [snippet]

**HERE SDK**
- 4.29.0.0 is current in the examples repo, which states "HERE SDK (Navigate) is only available upon request" — [HERE examples README](https://raw.githubusercontent.com/heremaps/here-sdk-examples/master/README.md) [direct]; [December 2026 release notes](https://www.here.com/developer/blog/december-2026-platform-release-notes) [snippet]
- Turn-by-turn and offline map regions are exclusive to the Navigate licence, not Explore — [licences explained](https://docs.here.com/here-sdk/docs/android-introduction-editions) [snippet]
- Navigate is not included in the public Base Plan and needs a HERE account executive — [HERE get started](https://docs.here.com/here-sdk/docs/android-get-started) [snippet]
- Navigate sample app sets minSdk 24 — [sample build.gradle](https://raw.githubusercontent.com/heremaps/here-sdk-examples/master/examples/latest/navigate/android/Java/Navigation/app/build.gradle) [direct]

**TomTom**
- Map-style notes of 19 and 26 Oct 2026 list compatibility with Navigation SDK 2.7.x — [Map Maker notes](https://docs.tomtom.com/map-maker/documentation/release-notes/standard-map-display) [snippet]. 2.2.0 is the newest release with a date found (1 April 2026 if the format is day-first) — [2.2 notes](https://docs.tomtom.com/navigation/android/releases/versions/2.2) [snippet]
- Min SDK 26; arm64-v8a and x86_64 only — [project setup](https://docs.tomtom.com/navigation/android/getting-started/project-setup) [snippet]
- Offline only on request through sales — [offline quickstart](https://developer.tomtom.com/navigation/android/guides/offline/quickstart) [snippet]
- Can rebuild a route from a supplied polyline, but only in the on-request Extended flavour — [custom routes](https://docs.tomtom.com/navigation/android/guides/routing/custom-routes) [snippet]

**Other options checked**
- GraphHopper's own Android navigation SDK is deprecated and points to MapLibre Navigation — [README](https://raw.githubusercontent.com/graphhopper/graphhopper-navigation-android/master/README.md) [direct]. No other serious drop-in Android SDK was found.

### Inferences
- For a **native Kotlin** app, Ferrostar beats MapLibre Navigation: more frequent releases, bundled Compose UI, documented foreground service. MapLibre Navigation has the more permissive minSdk and a stable 5.x label.
- Ferrostar strongly favours native Kotlin/Compose. A PWA cannot do reliable in-app navigation, and React Native would mean bridging pre-alpha code. This bears directly on the project's open "PWA or React Native" question.
- The Google route is "all Google" on the navigation screen: an ORS-computed stop *order* can be passed as waypoints, but the ORS polyline cannot be followed exactly.

### Gaps
- Google, Mapbox, HERE and TomTom voice guidance was not separately verified in documentation; it is treated as a core feature of each product.
- Exact latest TomTom version and release date.
- Whether Mapbox's terms prohibit a non-Mapbox basemap with the Navigation SDK. The v3 SDK depends on Mapbox Maps SDK v11, but no term was found.

## What would each cost for one driver, and for 10 drivers?

### Takeaway
At one driver, Google and Mapbox both cost **$0**, as does Ferrostar with free backends. At 10 drivers Google is about **$30-$118/month**, and Mapbox about **$96-$360 metered** or possibly **$0** on its unlimited-trips plan. Ferrostar plus Stadia Maps is a flat **$20/month** at either size if business use rules out the free tiers.

### Cited Findings

**Volume used.** 10-25 stops x 22 days = **220-550 destinations/month per driver**; 2,200-5,500 for 10 drivers. Adding a drive home each day: 242-572, and 2,420-5,720.

| Option | Free allowance | 1 driver/month | 10 drivers/month |
|---|---|---|---|
| Google Navigation SDK | 1,000 destinations | $0 | (2,200-1,000) x $0.025 = **$30** to (5,500-1,000) x $0.025 = **$112.50**; with drive home $35.50-$118 |
| Mapbox metered trips | 1,000 trips + 100 MAU | $0 | 1,200 x $0.08 = **$96** to 4,500 x $0.08 = **$360**; MAU fee $0 |
| Mapbox unlimited trips | 10 MAU | $0 | $0 at exactly 10 MAU; sales contact from 11 |
| HERE Navigate | None public | Quote only | Quote only |
| TomTom | Not established | Not established | Not established |
| Ferrostar + ORS + OpenFreeMap | See ORS quota below | $0 | $0 if within quota |
| Ferrostar + Stadia Starter | n/a (commercial use needs paid) | **$20** | **$20** (see calculation) |
| Ferrostar + GraphHopper Basic | Free plan is non-commercial | **EUR 69** + tiles | **EUR 69** + tiles |

- Google "Navigation Request": 1,000 free per month, then $25.00 per 1,000 up to 100,000, then $20.00, $15.00, $8.00, $2.00 — [pricing list](https://developers.google.com/maps/billing-and-pricing/pricing) [snippet]
- Google bills **per destination, not per request**, triggered by `setDestinations` — [SKU details](https://developers.google.com/maps/billing-and-pricing/sku-details/routes) [snippet]. No further charge for guidance, traffic updates or deviations — [iOS pricing page](https://developers.google.com/maps/documentation/navigation/ios-sdk/pricing) [snippet]. Requests returning NO_ROUTE_FOUND or ROUTE_CANCELED are billed — [Android pricing page](https://developers.google.com/maps/documentation/navigation/android-sdk/pricing) [snippet]
- Mapbox metered v3: 1,000 trips free, then $0.08 to 50,000; MAU free to 100, then $0.30 — [Mapbox pricing](https://www.mapbox.com/pricing) [snippet]. Unlimited trips: free to 10 MAU, sales from 11 — [same](https://www.mapbox.com/pricing) [snippet]
- A Mapbox active-guidance trip ends when the destination changes, so stop-by-stop navigation counts roughly one trip per stop; free-drive sessions also count — [Android pricing guide](https://docs.mapbox.com/android/navigation/guides/pricing/) [snippet]
- Mapbox signup docs give a conflicting "20 MAU per month" for Navigation SDK v3, apparently a no-payment-method trial limit — [signup guide](https://docs.mapbox.com/accounts/guides/signup/) [snippet]. Test devices count as MAUs — [FAQ](https://docs.mapbox.com/accounts/faq/why-am-i-being-charged-for-maus-that-seem-higher-than-my-actual-user-base/) [snippet]
- Stadia Maps: Free = 200,000 credits, **non-commercial only**. Starter = $20/month, 1,000,000 credits, commercial use allowed, extra credits $0.03 per 1,000 (opt-in; otherwise HTTP 429). Vector tile = 1 credit, standard route = 20 credits. Traffic-aware routing (60 credits) needs Standard at $80/month — [Stadia pricing](https://stadiamaps.com/pricing/) [snippet]
- GraphHopper: Basic EUR 69/month, 5,000 credits/day, 1 credit per 2-10-location route. Free = 500 credits/day, non-commercial only — [GraphHopper pricing](https://www.graphhopper.com/pricing/) [snippet]
- OpenRouteService directions: 2,000/day, 40/minute on the free Standard plan — [ORS plans](https://openrouteservice.org/plans/) [snippet]; staff confirm commercial use is allowed on Standard — [forum](https://ask.openrouteservice.org/t/standard-plan-commercial-use-attribution-caching-and-licensing-questions/8137) [snippet]
- TomTom lists free monthly request allowances per API and "custom pricing" for SDKs — [TomTom pricing](https://docs.tomtom.com/pricing) [snippet]

### Inferences
- **Google billing trap.** If the app re-sends all remaining stops after every stop, 25 stops become 25+24+...+1 = 325 destinations/day, or 7,150/month: (7,150-1,000) x $0.025 = **$153.75 for one driver**. At 10 stops it is 1,210/month, or $5.25. Send one destination at a time, or set the full list once a day and avoid resetting it.
- **Stadia calculation (assumed 3 reroutes per leg).** 572 legs x 4 requests x 20 credits = 45,760 routing credits per driver; 457,600 for 10 drivers. That leaves about 540,000 credits for tiles across 10 drivers, or about 2,460 tiles per driver-day. Tile use was not measured.
- **ORS calculation (same assumption).** 26 legs x 4 = 104 directions requests/day for one driver and 1,040 for 10, inside 2,000/day. Every driver sharing one API key shares that quota.
- Prices exclude taxes, geocoding and stop-order optimisation.

### Gaps
- HERE Navigate and TomTom Navigation SDK prices are not public or could not be found. Old "5,000 free SDK users" HERE figures date from 2018 and should not be used.
- Current Mapbox unlimited-trips price above 10 users.
- Current ORS `/optimization` daily quota: a "500/day" figure exists only in a COVID-era post — [HeiGIT](https://heigit.org/quota-for-openrouteservice-multi-vehicle-optimization-increased-to-support-logistics-during-corona-crisis/) [snippet].

## Can Ferrostar or MapLibre Navigation consume OpenRouteService directions directly?

### Takeaway
**No. A custom adapter is needed.** Both expect OSRM/Mapbox-style JSON and ORS returns its own format. The adapter is feasible, because ORS supplies instruction text, manoeuvre points, bearings and geometry, but voice prompts, banners and intersections must be synthesised. Valhalla (via Stadia Maps) or GraphHopper work with Ferrostar out of the box.

### Cited Findings
- **Urgent for this project: `api.openrouteservice.org` was removed on 24 November 2026.** Services continue on `api.heigit.org` with the same keys — [removal notice](https://ask.openrouteservice.org/t/url-api-openrouteservice-org-removed/8189), [deprecation notice](https://ask.openrouteservice.org/t/deprecating-api-openrouteservice-org-in-favour-of-api-heigit-org/7912) [snippet]. Older tutorials and client libraries pointing at the old host will fail.
- ORS output formats are JSON, GeoJSON and GPX only; no OSRM option — [ORS return types](https://raw.githubusercontent.com/GIScience/openrouteservice/main/docs/api-reference/endpoints/directions/requests-and-return-types.md) [direct]
- An ORS step contains distance, duration, numeric type, instruction text, street name, roundabout exit number and `way_points` (start/end index into the route geometry) — [JSONStep.java](https://raw.githubusercontent.com/GIScience/openrouteservice/main/ors-api/src/main/java/org/heigit/ors/api/responses/routing/json/JSONStep.java) [direct]. An optional `maneuver` object adds location, bearing before and bearing after — [JSONStepManeuver.java](https://raw.githubusercontent.com/GIScience/openrouteservice/main/ors-api/src/main/java/org/heigit/ors/api/responses/routing/json/JSONStepManeuver.java) [direct]. It is switched on by a request parameter — [RouteRequest.java](https://raw.githubusercontent.com/GIScience/openrouteservice/main/ors-api/src/main/java/org/heigit/ors/api/requests/routing/RouteRequest.java) [direct]
- ORS has 14 step types (0 left ... 13 keep right) that must be mapped to OSRM type/modifier pairs — [instruction types](https://raw.githubusercontent.com/GIScience/openrouteservice/main/docs/api-reference/endpoints/directions/instruction-types.md) [direct]
- Ferrostar's OSRM parser **requires** per-step geometry, manoeuvre location and bearings, and an `intersections` list. Banner and voice instructions are optional. Its fallback for missing instruction text is a literal placeholder, "TODO: OSRM instruction synthesis", so the adapter must supply text — [osrm/models.rs](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/common/ferrostar/src/routing_adapters/osrm/models.rs) [direct]
- Ferrostar has two hooks usable from Kotlin without forking: a custom `RouteResponseParser`, or `CustomRouteProvider` with `createRouteFromOsrmRoute`; a `Route` can also be built directly — [route providers](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/route-providers.md) [direct]
- Ferrostar bundles request generators for **Valhalla and GraphHopper**, both using the OSRM parser — [routing_adapters/mod.rs](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/common/ferrostar/src/routing_adapters/mod.rs) [direct]
- Valhalla's `format=osrm` with `banner_instructions` and `voice_instructions` emits the fields navigation SDKs need — [Valhalla changelog](https://www.github.com/valhalla/valhalla/blob/40ce71b759b1ea7aafff230a7622a8f085c6ef52/CHANGELOG.md) [snippet]
- GraphHopper's open-source navigation module produces JSON for Mapbox-derived SDKs — [navigation README](https://raw.githubusercontent.com/graphhopper/graphhopper/master/navigation/README.md) [direct]
- MapLibre Navigation is built on the Mapbox Directions API format, with a preconfigured Valhalla sample and a GraphHopper sample — [README](https://raw.githubusercontent.com/maplibre/maplibre-navigation-android/main/README.md), [CHANGELOG](https://raw.githubusercontent.com/maplibre/maplibre-navigation-android/main/CHANGELOG.md) [direct]

**Hosted suppliers**

| Service | Engine/format | Commercial entry price | Traffic |
|---|---|---|---|
| Stadia Maps | Valhalla, OSRM format | $20/month | From $80/month plan |
| GraphHopper | GraphHopper, OSRM-like format | EUR 69/month | Add-on |
| Mapbox Directions | OSRM-extended | Not priced here | Yes |
| FOSSGIS Valhalla demo server | Valhalla | Free, fair use only | Not verified |

- Stadia and GraphHopper are the two routing vendors Ferrostar lists; both offer traffic at extra cost — [vendors](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/vendors.md) [direct]; prices from the previous section.
- The FOSSGIS demo server follows a fair-usage policy with rate limits — [Valhalla README mirror](https://github.com/Trietes/valhalla) [snippet]

**ORS licence risk**
- HeiGIT's terms state that results from openrouteservice are licensed **CC-BY-SA 4.0** with required attribution. Caching questions on the forum had no answer in the results found — [forum thread](https://ask.openrouteservice.org/t/standard-plan-commercial-use-attribution-caching-and-licensing-questions/8137), [HeiGIT terms](https://account.heigit.org/info/tos) [snippet]

### Inferences
- Simplest architecture that respects the locked ORS choice: use ORS/VROOM for **stop order**, then request each leg from a Valhalla or GraphHopper backend for **navigation**. This avoids the adapter but adds a second provider.
- ORS-only is workable for an MVP: map the 14 types, slice step geometry with `way_points`, request manoeuvres, fill a minimal `intersections` entry, and generate two or three spoken prompts per step from ORS instruction text.
- Keep the ORS stop order and the leg router's avoid settings (tolls, highways) consistent, or the driven route may contradict the plan.
- ORS provides no lane guidance in the step schema, so an ORS-only build would lack it.

### Gaps
- No published ORS-to-Ferrostar adapter was found.
- Whether ORS polyline precision matches the parser setting should be checked when coding.
- Whether CC-BY-SA affects a private route shown only to the driver is a legal question without a clear published answer.

## Which map tile providers work with MapLibre, on what terms, and is offline download allowed?

### Takeaway
**OpenFreeMap** is the best free fit: commercial use allowed, no key or request cap, and bounded offline downloads explicitly permitted. **Stadia Starter ($20)** is the paid option and also covers routing. **Self-hosted or bundled Protomaps PMTiles** gives the strongest offline control.

### Cited Findings

| Provider | Free limit | Commercial use on free tier | Offline download |
|---|---|---|---|
| OpenFreeMap | No limit on views or requests | Yes | Yes: max 3,000 tiles and 50 MB per download, max 4 parallel requests (or MapLibre default), user-started, unique User-Agent |
| Protomaps hosted API | Soft 1M tiles/month | No; become a GitHub Sponsor | Use your own PMTiles file |
| Protomaps self-hosted PMTiles | Hosting cost only | Yes (ODbL data, attribution) | Yes, file on device |
| Stadia Maps | 200,000 credits/month | No; $20/month plan | Up to 100 MB cached per device |
| MapTiler | 5,000 sessions + 100,000 requests/month | No (testing, personal, non-commercial); Flex $30/month | Not established |
| OSM Foundation tiles | Best effort | Restricted | **Prohibited** |

- OpenFreeMap public instance: no limits on views or requests, no registration or keys, funded by donations; weekly planet downloads in MBTiles and PMTiles — [README](https://raw.githubusercontent.com/hyperknot/openfreemap/main/README.md) [direct]
- OpenFreeMap offline limits, "as-is" with no warranties, scraping otherwise prohibited — [terms](https://openfreemap.org/tos/) [snippet]; commercial use allowed — [OpenFreeMap FAQ](https://openfreemap.org) [snippet]
- Protomaps API: free for non-commercial use, commercial via sponsorship — [API page](https://protomaps.com/api) [snippet]; soft limit of 1,000,000 — [about](https://protomaps.com/about) [snippet]
- MapLibre Android has supported PMTiles since 11.7.0, including `pmtiles://file://` from device storage. **PMTiles sources do not support MapLibre's offline-pack download or caching**, so the app must download the file itself — [MapLibre PMTiles doc](https://raw.githubusercontent.com/maplibre/maplibre-native/main/platform/android/docs/data/PMTiles.md) [direct]
- Stadia: bulk download barred except small offline caches in a mobile app, max 100 MB per device; server-side caching barred; terms effective 9 Nov 2026 — [Stadia terms](https://stadiamaps.com/terms-of-service/) [snippet]
- MapTiler free plan is suspended for the rest of the month at the limit; Flex is $30/month — [MapTiler pricing](https://www.maptiler.com/cloud/pricing/) [snippet, some extracts old]
- OSMF tile servers prohibit offline prefetch features — [OSMF tile policy](https://operations.osmfoundation.org/policies/tiles/) [snippet]
- MapLibre Android SDK current version is 13.8.1, 22 Dec 2026 — [Maven Central](https://repo1.maven.org/maven2/org/maplibre/gl/android-sdk/) [direct]

### Inferences
- Offline **tiles** do not give offline **rerouting**. Saving the day's leg routes locally lets guidance continue without signal, but going off route needs a connection or an on-device router.
- OpenFreeMap has no guarantee, so make the style URL configurable to allow a quick switch to Stadia.

### Gaps
- MapTiler's mobile offline terms.
- OpenFreeMap's exact SLA wording (only "as-is, no warranties" was seen).

## How much effort is it, and which problems do developers report?

### Takeaway
No credible published time estimate was found. The evidence points to recurring trouble with overlapping or doubled-back routes, reroute state, positioning and Android background rules. Service routes with cul-de-sacs, U-turns and same-street returns will hit the first of these often.

### Cited Findings
- **Ferrostar #967 (Android):** the location puck and camera freeze for several seconds where a route overlaps itself, while voice and banner continue. Reporter's workaround: limit map geometry to a window around the vehicle — [issue 967](https://github.com/stadiamaps/ferrostar/issues/967) [snippet]
- **Ferrostar #1012 (open, about 35 days old):** step advance stalls when a route doubles back, such as a U-turn at a stop, leaving a stale instruction. Reporter is adding an app-side timeout — [issue 1012](https://github.com/stadiamaps/ferrostar/issues/1012) [snippet]
- **Ferrostar #969:** the instruction banner goes blank on deviation, before the new route arrives — [issue 969](https://github.com/stadiamaps/ferrostar/issues/969) [snippet]
- A fork reports that a pending reroute can speak an old manoeuvre after navigation has stopped (TypeScript layer, not Android) — [fork PR](https://github.com/tenxengineer/ferrostar/pull/1) [snippet]
- Ferrostar's Android map UI moved from the Rallista wrapper to official MapLibre Compose, changing integration APIs; that customisation page is "very much WIP" — [Compose guide](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/jetpack-compose-customization.md) [direct]
- The plain Android location provider is described as "significantly worse" than Google's fused provider, which needs Play Services — [Android guide](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/android-getting-started.md) [direct]
- MapLibre Navigation 5.0.x fixed crashes from growing notification size and empty intersections — [CHANGELOG](https://raw.githubusercontent.com/maplibre/maplibre-navigation-android/main/CHANGELOG.md) [direct]
- Mapbox's 3.38 release candidate still fixes camera and Android Auto memory leaks, so commercial SDKs are not defect-free — [CHANGELOG](https://raw.githubusercontent.com/mapbox/mapbox-navigation-android/main/CHANGELOG.md) [direct]

### Inferences
- Effort ranking, lowest to highest (judgement, not measured): Google Navigation SDK or Mapbox; Ferrostar with Stadia/GraphHopper; Ferrostar with a custom ORS adapter; MapLibre Navigation with a custom UI.
- **Navigate one leg at a time**, ending at each stop, instead of loading a 25-stop route. This avoids much route overlap, matches the drive-then-report flow, and limits re-billing on Google.
- Before committing, do a real drive test covering a U-turn at a stop, a cul-de-sac, two stops on one street, signal loss, a wrong turn, and the screen locked for 10 minutes. Ferrostar's `SimulatedLocationProvider` covers desk testing only.
- Suggested choice: prototype **Ferrostar + OpenFreeMap**, with leg routes from Stadia (fast) or an ORS adapter (no extra vendor). Put navigation behind an interface so **Google Navigation SDK** can replace it if live traffic or reliability proves decisive.

### Gaps
- No independent case study giving hours or months for a Ferrostar or MapLibre Navigation build.
- Issue details came from search extracts; current open/closed status of #967 and #969 was not confirmed.
