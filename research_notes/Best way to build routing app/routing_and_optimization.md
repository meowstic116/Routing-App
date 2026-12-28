# Routing and optimization: can OpenRouteService (ORS) carry the driver app?

Compiled 28 Dec 2026. US assumed.

**How the evidence was gathered (matters for confidence).** openrouteservice.org, account.heigit.org, ask.openrouteservice.org, giscience.github.io and developers.google.com could not be opened from the research environment. Findings tagged:
- **[read]**: page opened directly (via a fetch tool that summarises).
- **[search]**: text of the linked page seen only through search-engine extracts. Re-check before relying on it legally or commercially.
- **[own test]** / **[calc]**: our own benchmark or arithmetic.

No live ORS call was made and no account was created.

## 1. Limits: free-plan quotas, per-request caps, and daily usage

### Takeaway
The free Standard plan gives 500 optimizations, 2,000 directions, 500 matrix and 3,000 geocoding requests a day. One driver uses roughly 1-10% of each. The limits only bite when many drivers share one key, with address autocomplete going first.

### Cited Findings
Standard (free) vs Collaborative (humanitarian, academic, government, non-profit; by application):

| Endpoint | Standard per day / per min | Collaborative per day / per min |
|---|---|---|
| Optimization | 500 / 40 | 2,500 / 60 |
| Directions V2 | 2,000 / 40 | 10,000 / 60 (via aggregator) |
| Matrix V2 | 500 / 40 | 2,500 / 60 (via aggregator) |
| Geocoding | 3,000 / 100 | 15,000 / 150 |

- Standard figures, and Collaborative optimization and geocoding — [HeiGIT plans page](https://account.heigit.org/info/plans) [search]. Collaborative directions and matrix — [apio](https://apio.sh/apis/openrouteservice) [search], which wrongly labels them "Standard".
- Independent check: live calls on the new host showed limits of 500 (matrix) and 2,000 (directions) — [GitHub PR](https://github.com/AlexanderKranz/travel-planner/pull/79) [read].
- Conflict: some aggregators quote 2,500/day optimization or 1,000/day geocoding for the free plan. The first is the Collaborative figure; the second does not match the official page — [apio](https://apio.sh/apis/openrouteservice), [apis.io](https://apis.io/rate-limits/openrouteservice/openrouteservice-rate-limits/) [search].
- The daily quota resets 24 h after the first request, not at midnight; exceeding it returns 403 — [HeiGIT plans page](https://account.heigit.org/info/plans) [search]. The per-minute limit returns 429 — [GitHub PR](https://github.com/Faresabdelghany/Waste/pull/202) [read].
- Per-request caps: optimization 50 routes and 3 vehicles; matrix 3,500 origin x destination cells, but only **25 cells (e.g. 5 x 5) with "dynamic arguments"**; directions 50 waypoints and 6,000 km — [ORS docs source](https://raw.githubusercontent.com/GIScience/openrouteservice/main/docs/hosted-api-restrictions.md) [read].
- The "50 routes" cap behaves as 50 locations: an old forum error read "Too many locations (53) in query, maximum is set to 50" — [ORS forum](https://ask.openrouteservice.org/t/has-optimization-api-limit-changed/1936) [search; about 6 years old].

### Inferences
Daily usage for one driver [calc]. Assumptions (ours, not sourced): 25 stops plus return home; typical = 3 reorders and 10 missed-turn reroutes; heavy = 10 reorders and 40 reroutes; about 10 autocomplete requests per address typed.

| Endpoint | Typical | Heavy | Quota | Share |
|---|---|---|---|---|
| Optimization | 1 + 3 = 4 | 1 + 10 = 11 | 500 | 0.8% / 2.2% |
| Directions | 26 legs + 3 + 10 = 39 | 26 + 10 + 40 = 76 | 2,000 | 2.0% / 3.8% |
| Geocoding | 25 | 25 x 10 = 250 | 3,000 | 0.8% / 8.3% |
| Matrix (if solving on the phone) | 4 | 11 | 500 | 0.8% / 2.2% |

- 25 stops + start + end = 27 locations, under 50. A full matrix is 27 x 27 = 729 cells, under 3,500.
- If all users share one key: autocomplete caps out at 3,000 / 250 = 12 heavy address-entry days; directions at 2,000 / 76 = 26 heavy drivers or 2,000 / 39 = 51 typical ones. The 40/min limit is shared too, so a morning rush could hit it earlier.
- Recurring routes should geocode once and reuse coordinates, taking daily geocoding close to zero.

### Gaps
- Whether start and end count toward the optimization limit of 50. Irrelevant at 25 stops.
- Whether quotas are enforced per key or per account.

## 2. What the optimization endpoint does

### Takeaway
It fits the core job: it minimises drive time by default, starts from any coordinate and has an optional end. It does **not** support avoiding tolls or highways, and time windows are hard only. Two of the MVP's planned settings therefore need extra work.

### Cited Findings
- Default objective is time: vehicle cost defaults are `per_hour` 3600, `per_km` 0, `fixed` 0 — [VROOM API docs](https://raw.githubusercontent.com/VROOM-Project/vroom/master/docs/API.md) [read].
- `start` and `end` are each optional as long as one is present. Without `end`, the route finishes at the last stop — [VROOM API docs](https://raw.githubusercontent.com/VROOM-Project/vroom/master/docs/API.md) [read].
- Time windows are hard: service start "must occur in one of its time windows". Jobs that cannot be served are returned in an `unassigned` list. Constraints become soft only in "plan mode", which checks a route order you supply — [VROOM API docs](https://raw.githubusercontent.com/VROOM-Project/vroom/master/docs/API.md) [read].
- Avoiding highways: ORS builds its own matrix and passes it to VROOM, so "avoid highways" is not possible in optimization; the suggested workaround is to supply your own matrix — [ORS forum](https://ask.openrouteservice.org/t/ors-python-library-for-optimization-how-to-avoid-highways/3855) [search; older thread].
- Directions does support `avoid_features` for highways and tollways — [ORS docs](https://giscience.github.io/openrouteservice/api-reference/endpoints/directions/routing-options) [search]. A bug in version 9.4.0 stopped highway avoidance working — [ORS forum](https://ask.openrouteservice.org/t/avoid-highways-motorways-has-no-effect/7826) [search].
- Custom matrices are accepted by VROOM — [VROOM API docs](https://raw.githubusercontent.com/VROOM-Project/vroom/master/docs/API.md) [read] — and documented in the ORS R client — [CRAN](https://cran.r-project.org/web/packages/openrouteservice/openrouteservice.pdf) [search].

### Inferences
- **Mid-day reorder**: send only the remaining stops, with `start` = current GPS position and `end` = home or omitted.
- **Shortest distance**: either set `per_hour: 0, per_km: >0` (documented in VROOM) or solve on a distance matrix. Test the first on the hosted service, whose VROOM version we could not confirm.
- **Avoid tolls/highways when choosing the order**: if the matrix accepts it as a dynamic argument, the 25-cell cap means ceil(27/5)^2 = 36 requests per full solve, right under the 40/min limit [calc]. Not practical. For MVP, apply avoidance to each leg's directions only and tell the user the order ignores it, or drop the setting.
- **Soft windows**: solve with hard windows; if anything is `unassigned`, show it and re-solve without that window. An on-device solver can instead add a lateness penalty.
- ORS has no live traffic (already recorded in the project's CLAUDE.md), so "fastest" means typical-speed fastest. Handing turn-by-turn to Google Maps, Apple Maps or Waze would add traffic and remove missed-turn reroutes from the ORS quota.

### Gaps
- Hosted VROOM version, and whether the hosted matrix accepts avoid-tolls today (an older forum reply says it does not support the same dynamic arguments: [thread](https://ask.openrouteservice.org/t/matrix-avoid-tolls/3851) [search]).

## 3. Terms, keys, reliability and recent changes

### Takeaway
Commercial use of the free plan is allowed and results may be stored, but results carry a CC-BY-SA 4.0 licence and we found no uptime commitment. **The API address changed in 2026: the old host was shut off around 24 November, so most existing tutorials and client libraries point at a dead address.**

### Cited Findings
**Host change**
- `api.openrouteservice.org` was deprecated on 28 Apr 2026 — [ORS announcement](https://ask.openrouteservice.org/t/deprecating-api-openrouteservice-org-in-favour-of-api-heigit-org/7912) [search] — and cut to 10% of quota on 27 Aug 2026 — [ORS announcement](https://ask.openrouteservice.org/t/reducing-the-quota-of-deprecated-api-api-openrouteservice-org/8013) [search].
- Announced shutdown dates moved several times (24 Aug, 28 Sep, then after 2 Nov). Developers report it now returns 410 Gone, dated 24 Nov 2026 — [issue](https://github.com/clementdhs/sport-map/issues/346), [PR](https://github.com/Yadirtf/PANTER/pull/146) [read].
- New addresses — [ORS announcement](https://ask.openrouteservice.org/t/deprecating-api-openrouteservice-org-in-favour-of-api-heigit-org/7912) [search]:
  - Directions and matrix: `api.heigit.org/openrouteservice/v2/...`
  - Optimization: `api.heigit.org/vroom/v0`
  - Geocoding: `api.heigit.org/pelias/v1`
- An existing key worked on the new host for matrix and directions in live calls — [PR](https://github.com/AlexanderKranz/travel-planner/pull/79) [read].

**Terms**
- Commercial use is allowed under the Standard plan — [HeiGIT plans page](https://account.heigit.org/info/plans) [search]; staff repeated this for an app with a paid tier, as reported in [this PR](https://github.com/Fadhel-docom/relocation-cost/pull/164) [read].
- Results "in any context" are licensed CC-BY-SA 4.0 — [HeiGIT terms](https://openrouteservice.org/terms-of-service/) [search]. Staff declined to interpret what that means for apps — [PR](https://github.com/Fadhel-docom/relocation-cost/pull/164) [read]. One aggregator says CC-BY 4.0 ([apio](https://apio.sh/apis/openrouteservice)); prefer the official page.
- Attribution text: "© openrouteservice by HeiGIT | Data from OpenStreetMap" — [HeiGIT terms](https://openrouteservice.org/terms-of-service/) [search].
- Storage: asked about storing matrix durations, staff said that within the terms "you may do with your results as you please" — [ORS forum](https://ask.openrouteservice.org/t/persistent-storage-and-reuse-of-matrix-api-duration-results/8010) [search]. A question about storing directions geometry was referred to HeiGIT's contact channel — [PR](https://github.com/Fadhel-docom/relocation-cost/pull/164) [read].
- Privacy: HeiGIT says it keeps full requests for 7 days and does not otherwise store submitted addresses — [transparency statement](https://account.heigit.org/info/transparency-statement) [search].
- Keys: an aggregator says keys must not be exposed client-side — [apio](https://apio.sh/apis/openrouteservice) [search]; not confirmed in official text.

**Reliability**
- The terms limit liability and may change over time — [HeiGIT terms](https://account.heigit.org/info/tos) [search]. No availability commitment is stated — [apio](https://apio.sh/apis/openrouteservice) [search].
- 2026 incidents: 502 errors on matrix and directions after July maintenance — [forum](https://ask.openrouteservice.org/t/matrix-directions-return-502-dns-lookup-failure-for-heigitsv03-heigit-org/7977); all services shown down on 20 Nov, attributed to planned maintenance — [forum](https://ask.openrouteservice.org/t/api-down-on-api-heigit-org/8179); a valid key rejected on both hosts — [forum](https://ask.openrouteservice.org/t/api-key-rejected-with-access-to-this-api-has-been-disallowed-on-both-old-and-new-hosts-dashboard-shows-healthy-key/7987) [all search].
- Browser calls were blocked by missing CORS headers on the new host, later reported fixed — [forum](https://ask.openrouteservice.org/t/cors-headers-missing-on-api-heigit-org-browser-requests-blocked-from-browser-based-client/7926) [search].

### Inferences
- A key shipped in a PWA or app bundle can be extracted, and anyone using it drains the shared quota. Options: a small proxy that holds the key, or each user pastes their own free key (workable for a personal tool, poor onboarding for a product).
- Keep the base URL in configuration, put routing behind an interface, and save each day's route locally so an outage does not strand the driver.
- Share-alike most plausibly touches the stored results rather than app code, but that is our reading, not legal advice. Get HeiGIT's written answer before selling the app.

### Gaps
- Full terms text not read: nothing found on suspension, multiple keys or key sharing.
- No published uptime history found.

## 4. Geocoding US house numbers

### Takeaway
ORS geocoding is usable but patchy at US house-number level and can silently return the street instead of the house. Check the match type, fall back to the free US Census geocoder, and let the user drag the pin.

### Cited Findings
- ORS geocoding runs on Pelias (the new path is `/pelias/v1`). Pelias labels results `exact`, `interpolated` or `fallback`, and `point` or `centroid`, with a 0-1 confidence score — [Pelias docs](https://raw.githubusercontent.com/pelias/documentation/master/result_quality.md) [read].
- Nov 2026 report from Los Angeles: ORS "has no house numbers for many streets near USC", sometimes knowing only the street. That team added a Census fallback — [PR](https://github.com/vinayaktiwariug20/AIatUSC/pull/41) [read]. One neighbourhood, not a benchmark.
- A Dec 2026 project matched 45 of 48 addresses to house number — [issue](https://github.com/nonameolsson/flyttapp/issues/260) [search]. Country not established; do not read it as a US rate.
- Census geocoder: free, no key, up to 10,000 records per batch, US only, and **no CORS** (browser apps need JSONP or a proxy) — [Census API docs](https://geocoding.geo.census.gov/geocoder/Geocoding_Services_API.html) [search].
- Census positions are estimated along street address ranges, not rooftops — [Census API docs](https://geocoding.geo.census.gov/geocoder/Geocoding_Services_API.pdf) [search].
- Error size for TIGER street interpolation (the Census data source): median 22 m vs 8 m for parcel data — [2013 study](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC3907019/). Rural is far worse: median 168 m for automated geocoding in one Iowa county — [study](https://www.ncbi.nlm.nih.gov/pmc/articles/PMC1781422/) [both search; old data].

| Provider | Price (as reported Dec 2026) | Storing results |
|---|---|---|
| ORS | Free, 3,000/day | Allowed within terms; CC-BY-SA 4.0 (section 3) |
| US Census | Free, no key | No restriction found; terms not read |
| Google | 10,000/month free, then $5 per 1,000 ([source](https://agentgid.com/apis/google-maps-platform/)) | Lat/lng max 30 days ([terms](https://cloud.google.com/maps-platform/terms/maps-service-terms)); place IDs indefinitely ([policy](https://developers.google.com/maps/documentation/geocoding/policies)); must not be used with a non-Google map ([terms](https://cloud.google.com/maps-platform/terms/maps-service-terms)) |
| Geoapify | 3,000 credits/day free, 1 per geocode ([source](https://www.geoapify.com/google-maps-api-alternative/)) | Homepage says allowed ([source](https://www.geoapify.com/)); attribution required; terms reportedly silent |
| LocationIQ | 5,000/day free, 2/s ([source](https://frontdeskreview.com/software/maps-api/locationiq/)) | **Conflicting**: 48 h on free ([source](https://chibigeo.com/blog/free-reverse-geocoding-apis/)) vs allowed ([source](https://opengeocoding.com/geocoding-api-storage)) |
| Mapbox permanent | $5 per 1,000, no free tier ([source](https://www.usagepricing.com/blueprint/mapbox)) | Allowed with permanent geocoding only |
| Geocodio (US-focused) | About $925 per million in one blog estimate ([source](https://www.mahadimran.com/blog/geocoding-api-comparison)) | Permanent storage allowed in most cases ([terms](https://www.geocod.io/terms-of-use)) |

All table entries [search].

### Inferences
- Google geocoding conflicts with this design twice over: recurring stops need permanent coordinates, and an OpenStreetMap-based map is a non-Google map.
- Suggested flow: ORS → if not `exact`, Census (US) → show the pin → user confirms or drags it once → store the confirmed point. A corrected pin fixes recurring stops for good, so geocoder accuracy matters far less than in a one-off delivery app.
- 22 m typically still lands on the right block; 168 m rural error can send a driver to the wrong driveway.
- Outside the US the Census option disappears; ORS, Geoapify, LocationIQ or a national address service would be needed. EEA customers have separate Google terms ([EEA terms](https://cloud.google.com/terms/maps-platform/eea/maps-service-terms) [search]).

### Gaps
- No published US house-number hit rate for ORS and no head-to-head with Google. Test 30-50 real customer addresses before committing.

## 5. Solving the order on the phone

### Takeaway
Yes. For 25 stops, a short local-search routine gets within a fraction of a percent of optimal in milliseconds, given a duration matrix. That makes reorders cheap, more resilient offline, and independent of the optimization endpoint.

### Cited Findings
- Literature on large random instances: nearest neighbour averages under about 25% above the Held-Karp lower bound; 2-opt with neighbour lists about 5%, 3-opt lower — [Johnson & McGeoch](https://www.csc.kth.se/utbildning/kth/kurser/DD2440/avalg14/TSP-JohMcg97.pdf) [search].
- VROOM takes a custom matrix from any source and describes itself as solving routing problems "in milliseconds" — [VROOM README](https://raw.githubusercontent.com/VROOM-Project/vroom/master/README.md) [read].

### Inferences
Our benchmark [own test, 28 Dec 2026]: random stops in a 20 x 20 km square, grid-style travel times with +/-15% one-way asymmetry, compared with the exact optimum (Held-Karp). C++ on a server core. "Multi-start" = nearest neighbour from every possible first stop, each improved with 2-opt (segment reversal) and Or-opt (moving 1-3 stops). Open route = no fixed end; round = return home.

| Stops | Route | Instances | Nearest neighbour only | One start + 2-opt/Or-opt | Multi-start avg (worst) | Multi-start time |
|---|---|---|---|---|---|---|
| 10 | open / round | 200 | +9.2% / +13.2% | +1.1% / +0.6% | +0.10% (4.3%) / +0.07% (3.2%) | 0.2 ms |
| 15 | open / round | 200 | +10.5% / +15.7% | +1.5% / +1.4% | +0.09% (2.8%) / +0.09% (2.9%) | 1 ms |
| 20 | open / round | 40 | +12.0% / +16.7% | +2.1% / +2.3% | +0.18% (1.6%) / +0.06% (1.0%) | 3 ms |
| 22 | open / round | 10 | +14.0% / +18.7% | +2.8% / +0.9% | +0.36% (3.1%) / +0.01% (0.1%) | 4 ms |
| 25 | open | 50 | not compared with optimum | n/a | n/a | 5 ms |

- JavaScript on a phone will be slower, but even 50x slower is about 0.3 s.
- Limits of the test: synthetic data, few instances at 20+, no time windows. Exact quality at 25 stops was not measured; the 20-22 results suggest under 1% on average.
- Exact solving is instant up to about 15 stops (10 ms) but took 2.3 s and large memory at 22, so it is not a phone option at 25.
- Cost per reorder: cache the morning's stop-to-stop matrix. A reorder needs only one new matrix row, current location → remaining stops (at most 25 cells plus home). With no signal, use straight-line distance scaled by a factor for that row.
- Time windows: add waiting time and a lateness penalty to the cost function. This gives the soft windows VROOM lacks.
- Manual drag-to-reorder and lock-a-stop are also simple on-device. Matrix error and traffic will outweigh a 0.1-0.4% solver gap.

### Gaps
- Not tested on real road matrices or real phones.

## 6. Alternatives and what they cost for this workload

### Takeaway
At one driver, nearly everything is free or a few dollars a month, so price is not the deciding factor. Storage rights, commercial-use terms and live traffic are. Best fallback for ORS: Geoapify for a hosted swap, or an on-device solver plus any matrix provider.

### Cited Findings
- **Google Route Optimization**, single vehicle: 5,000 shipments/month free, then $10 per 1,000 — [Google price list](https://developers.google.com/maps/billing-and-pricing/pricing); billed per shipment (stop), not per request — [Google billing](https://developers.google.com/maps/documentation/route-optimization/usage-and-billing) [search].
- **Google Compute Routes**: 10,000/month free then $5 per 1,000; with live traffic (Pro) 5,000 free then $10 per 1,000 — [paywithlocus](https://paywithlocus.com/guides/google-maps-api-pricing) and [agentgid](https://agentgid.com/apis/google-maps-platform/) [search].
- **Mapbox Optimization v1**: maximum 12 coordinates — [Mapbox docs](https://docs.mapbox.com/api/navigation/optimization-v1/). v2 has time windows but is in beta — [Mapbox docs](https://docs.mapbox.com/api/navigation/optimization/). Directions, matrix and optimization: 100,000/month free then $2 per 1,000, with matrix billed per element — [Mapbox pricing guide](https://mapricot.com/guides/mapbox-pricing/) [search].
- **GraphHopper**: free plan is 500 credits/day, non-commercial, 5 routing locations — [GraphHopper docs](https://docs.graphhopper.com/openapi/routing-api). Optimization costs vehicles x locations, minimum 10 credits — [GraphHopper FAQ](https://www.graphhopper.com/faq/what-is-one-credit/). Entry paid plan reported between €56 and €69/month; sources conflict — [kardinal](https://kardinal.ai/route-optimization-api-pricing-2026-comparison/), [freetier](https://freetier.co/directory/products/graphhopper-directions-api) [search].
- **Geoapify**: 3,000 credits/day free; paid from $59/month for 10,000/day — [apis.io](https://apis.io/plans/geoapify/geoapify-plans-pricing/). Route planner costs n x min(n, 10) credits plus a small distance term — [Geoapify docs](https://apidocs.geoapify.com/docs/route-planner/). Commercial use on the free plan is reported as allowed with attribution, though some sources call it "limited" — [freetier](https://freetier.co/directory/products/geoapify-location-platform) [search].
- **Self-hosting**: VROOM is open source and works with OSRM, openrouteservice and Valhalla — [VROOM README](https://raw.githubusercontent.com/VROOM-Project/vroom/master/README.md) [read]. ORS memory rule: map file size x profiles x 2; the US file is about 10 GB, and one builder on 16 GB RAM plus 16 GB swap needed over 7 hours — [rors guide](https://jslth.github.io/rors/articles/ors-installation.html), [madflex](https://madflex.de/selfhost-openrouteservice-api/) [search].

### Inferences
Monthly cost [calc], 22 working days, typical day from section 1 (4 solves of up to 27 locations, 39 directions, 25 geocodes):

| Option | One driver | Notes |
|---|---|---|
| ORS free plan | $0 | Uses under 5% of quota |
| On-device solver + ORS matrix | $0 | 88 matrix calls/month |
| Google | $0 | 4 x 25 x 22 = 2,200 shipments; 858 routes; 550 geocodes, all under free caps. Ten drivers: 22,000 shipments = 17,000 x $10/1,000 = **$170**, plus about $36 for traffic-aware routes (8,580 - 5,000). Storage and map terms conflict with this design |
| Mapbox | about $2.75 | Permanent geocoding only (550 x $5/1,000). v1 cannot take 25 stops, so solve on-device: 729 cells x 4 x 22 = 64,152 elements, under 100,000 |
| Geoapify free | $0 | 4 x 270 + 39 + 25 = 1,144 of 3,000 credits/day. A heavy day (11 x 270 = 2,970 before routing) exceeds it |
| GraphHopper | about €56-69 | About 155 credits/day, but the free plan is non-commercial and capped at 5 routing locations |
| Self-hosted, whole US | Server with about 20+ GB RAM (10 GB x 1 x 2) | A state or metro extract needs far less. Removes quotas, adds maintenance |

- The shipment figure is an upper bound: later reorders contain fewer stops.
- **Suggested shape**: on-device solver as the default, ORS for matrix and directions, Census as geocoding fallback, hand-off to the phone's navigation app for turn-by-turn. ORS optimization is then a cross-check or optional, and changing provider means replacing only the matrix and directions calls.
- Self-hosting is not justified at one driver. Reconsider when shared-key quotas bind (roughly 12-50 drivers, section 1).

### Gaps
- Google, Mapbox, GraphHopper and Geoapify prices were not read on the vendors' live pages.
- No sourced server price or US memory figure for Valhalla/VROOM. Mapbox's per-request matrix size limit was not checked.
