# Trial first, then build on Google

**Try RoadWarrior and Spoke on your real route for a week or two. If neither fits, build a native Android app in Kotlin that uses Google for the map, stop order and spoken directions.** This means replacing OpenRouteService (ORS), which **changes a locked decision** in the project file, so it needs your explicit yes. Google's Navigation SDK (a ready-made kit that puts Google-style directions inside your own app) includes voice, rerouting and live traffic. At your volume it should cost **$0 a month**. The best open-source alternative, Ferrostar, is still in beta and has reported problems with U-turns at stops, which is how a service route drives. Mixing ORS with Google is not a safe middle path, because Google's terms restrict it. None of this has been tested on a phone, so the first build step is a small navigation test that can stop the project cheaply.

*How to read the sources: links marked † were seen only in search summaries, not on the page itself. Unmarked links were opened during this research. Calculations and recommendations are ours. US prices and terms are assumed, and all facts are as of 28 December 2026.*

## A $10–20 app may already do this

RoadWarrior Pro advertises stop ordering, built-in navigation, notes and photos ([RoadWarrior](https://roadwarrior.app/pro)†) for about **$10–15 a month** ([pricing](https://roadwarrior.app/pricing)†). Spoke costs $9.99 or $19.99 a month ([Spoke](https://spoke.com/route-planner/pricing)†). On cost alone, building is hard to justify for one driver.

The likely gaps are automatic weekly and bi-weekly routes, custom report forms, and one-tap reports to your office. We found only manual route reuse in both products, but we did not confirm that automation is missing. **Build only if the trial shows a gap that costs you time every day.** Either way, the trial gives you a list of needs and a drive time to beat.

## Google is the better first choice for navigation

| | Google Navigation SDK | Ferrostar |
|---|---|---|
| Maturity | Finished commercial product | [Beta](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/guide/src/intro.md), though its makers call it production-ready |
| Live traffic | [Included](https://developers.google.com/maps/documentation/navigation/ios-sdk/pricing)† | Only if you pay a route provider that has it |
| Known trouble | No offline mode, but it [saves the current route area](https://developers.google.com/maps/documentation/navigation/android-sdk/faq)† | Reports of [stalled instructions after U-turns](https://github.com/stadiamaps/ferrostar/issues/1012)† and [map freezes on overlapping routes](https://github.com/stadiamaps/ferrostar/issues/967)† |
| Works with ORS? | **Avoid** (see below) | **Yes, with custom translation code**; none was found ready-made |
| Lock-in | High | Low |

**Google with ORS.** Google bars using its services "with or near a non-Google Map" and gives linking a Google Map to "non-Google Maps Content" as an example ([Google terms](https://cloud.google.com/maps-platform/terms)). The Navigation SDK has its own ban on use with a non-Google map ([section 13.2](https://cloud.google.com/maps-platform/terms/maps-service-terms)). An ORS map beside Google navigation is therefore out. Sending Google only a stop *order* worked out by ORS is not named in the terms. We treat it as unresolved and would not build on it without Google's written answer.

**Ferrostar with ORS.** Ferrostar's [open licence](https://raw.githubusercontent.com/stadiamaps/ferrostar/main/common/Cargo.toml) allows it, and ORS allows commercial use on its free plan ([plans](https://account.heigit.org/info/plans)†). ORS results carry a share-alike licence, CC-BY-SA 4.0, and need attribution ([terms](https://openrouteservice.org/terms-of-service/)†). How that affects a sold app is unclear. ORS also has no live traffic, and its old web address was [shut off in November](https://ask.openrouteservice.org/t/url-api-openrouteservice-org-removed/8189)†, so older tutorials will fail.

**When to switch.** Choose Ferrostar instead if Google fails the road test, if you refuse to set up Google billing, or if long no-signal stretches are normal. Pair it with OpenFreeMap for the map, and with either Stadia Maps ($20 a month) or ORS for directions.

**Framework.** Use **Kotlin with Jetpack Compose**, Android's standard language and screen toolkit. Google's React Native and Flutter navigation kits are [both](https://github.com/googlemaps/react-native-navigation-sdk) [beta](https://github.com/googlemaps/flutter-navigation-sdk). A web app is ruled out because browsers give location only to [visible pages](https://github.com/w3c/geolocation/blob/main/index.html).

## Let Google order stops, then check its answer

**Stop order.** Use the Google Routes API's "optimize waypoint order" option. It accepts **25 stops between a start and an end** ([Google](https://developers.google.com/maps/documentation/routes/opt-way)†), so 25 visits plus the drive home just fits. For a mid-day reorder, send your current position and only the unfinished stops. You must choose an end point, such as home. We did not confirm how much live traffic affects the chosen order.

Do not use Google's separate Route Optimization service, which one notes file priced. Its documentation lists [OAuth or service-account sign-in](https://developers.google.com/maps/documentation/route-optimization/quick-reference)†, not a simple pasted key.

**Is that order really the best?** Unproven. In our own test on a server computer, a simple ordering method (light enough to run on a phone) came within about 0.4% of the best possible order on average for 10–22 stops. That used made-up data, not real roads. It would need a table of drive times between every pair of stops: about 676 entries for 25 stops plus home. Google's free allowance of 10,000 entries ([pricing](https://developers.google.com/maps/billing-and-pricing/pricing)†) covers about 14 such tables a month. That is enough to check Google's order on several real days, but not to run every reorder.

**Addresses.** Look up each address with Google, show the pin, and have the driver confirm it. Google lets you keep its coordinates for only **30 days** ([section 6.3](https://cloud.google.com/maps-platform/terms/maps-service-terms)). For repeating stops, save the typed address and Google's place ID, which can be [kept indefinitely](https://developers.google.com/maps/documentation/geocoding/policies)†, then look up the coordinates again when needed. Saving your phone's own GPS position on the first visit is a promising permanent fix, but it is untested.

**Your own map key.** Google's kit can accept a key while the app runs, but [only once per launch](https://developers.google.com/maps/documentation/navigation/android-sdk/android-studio-setup)†, so changing it means restarting the app. Each user would need their own Google Cloud setup, probably including billing (unverified; see the pricing section). That is manageable for you but a real hurdle for other users. Store the key encrypted and leave it out of backups.

## Reports work without a server, but need a tap

**Storage.** Keep records in Room (Android's built-in database) and compressed photos in the app's private folder. Android's automatic backup stops entirely above **25 MB** ([Android](https://developer.android.com/identity/data/autobackup)). Leave photos out of it and add an "Export backup" button.

**Sending.** Save the report first, then open a pre-filled email with the photos attached. You still press Send, and Android [returns no confirmation](https://developer.android.com/reference/android/content/Intent). The app should ask "Did it send?" and keep a "Reports to send" list for when you have no signal. Fully automatic sending needs a server or an email service. Texting several photos is less dependable.

**Repeating routes.** Create the weekly or bi-weekly route when the app opens. No server is needed.

**Installing.** Start with a USB cable from Android Studio, which is free and [exempt from Google's new developer checks](https://developer.android.com/developer-verification/guides/faq). For automatic updates, use Google Play internal testing: [$25 once](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en)†, for [up to 100 testers](https://support.google.com/googleplay/android-developer/answer/9845334?hl=en)†. Back up the app's signing key in two places. Without it you cannot update the app, and reinstalling erases its data.

## Google costs nothing at one driver

This assumes 22 workdays, 10–25 stops a day, a drive home and one navigation request per leg: **242–572 requests a month per driver**. Google gives 1,000 free, then charges $25 per 1,000 ([pricing](https://developers.google.com/maps/billing-and-pricing/pricing)†).

| Monthly map cost | 1 driver | 10 drivers, each with their own key | 10 drivers sharing one key |
|---|---|---|---|
| **Google (recommended)** | **$0** | **$0** | **About $36–118** |
| Ferrostar + ORS + OpenFreeMap | $0 | $0 | $0 if within the shared ORS limits |
| Ferrostar + [Stadia](https://stadiamaps.com/pricing/)† | $20 | $200 | About $20 |

Stop ordering and address lookups stay inside their free allowances in every Google column, at about four orderings a day.

## Google's prices, item by item

**Check these on [Google's live pricing page](https://developers.google.com/maps/billing-and-pricing/pricing)† before you commit.** They came from search summaries, because the page could not be opened. The table assumes 22 workdays, all drivers on **one shared key**, one navigation request per stop and no drive home. The drive home adds up to $5.50 a month for ten drivers and nothing for one.

| Service and price | 1 driver, 10 stops | 1 driver, 25 stops | 10 drivers, 10 stops | 10 drivers, 25 stops |
|---|---|---|---|---|
| **Navigation SDK:** 1,000 destinations free, then $25 per 1,000 | 220 → **$0** | 550 → **$0** | 2,200 → **$30** | 5,500 → **$112.50** |
| **Address lookup:** 10,000 free, then [$5 per 1,000](https://agentgid.com/apis/google-maps-platform/)† | 220 → **$0** | 550 → **$0** | 2,200 → **$0** | 5,500 → **$0** |
| **Route Optimization (optional):** 5,000 stops free, then $10 per 1,000 | 880 → **$0** | 2,200 → **$0** | 8,800 → **$38** | 22,000 → **$170** |
| **All-Google total with Route Optimization** | **$0** | **$0** | **$68** | **$282.50** |
| **Total for the plan recommended here** | **$0** | **$0** | **$30** | **$112.50** |

**Route Optimization** charges for [every stop in every solve](https://developers.google.com/maps/documentation/route-optimization/usage-and-billing)†. The table assumes four full solves a day. That is a high estimate, since later reorders contain fewer stops. The recommended plan uses the Routes API's ordering option instead, at about 88 requests a month per driver. Even ten drivers (880) stay under the lowest free allowance we found for that service, [5,000 a month](https://agentgid.com/apis/google-maps-platform/)†.

**Do not read the notes' $206 as a full total.** It is $170 for optimization plus about $36 for separate traffic-aware route requests, and it **leaves navigation out**. Navigation plus optimization is $282.50. The extra $36 is probably unnecessary, because the Navigation SDK works out its own routes. That is our inference, not something Google states.

**The billing trap.** Google charges for each destination sent. If the app re-sends every remaining stop after each visit, 25 stops become 325 charges a day. That is 7,150 a month, or **$153.75 for one driver** instead of $0. At 10 stops a day it is $5.25. Sending only the next stop avoids this.

**Setup.** The notes mention "billing setup" but do not establish whether Google requires a billing account or payment card to use the free allowance. Treat that as **unverified**, but expect to need one. Prices exclude tax. We did not price address suggestions while typing, or any separate map-display charge.

## Build the riskiest part first

| Step | Build | Go if… | Otherwise |
|---|---|---|---|
| 0 | Trial RoadWarrior and Spoke on real routes | A daily gap remains | Subscribe and stop |
| 1 | Bare app: paste a key, navigate between a few stops | Voice, rerouting and tracking survive a U-turn, cul-de-sac, wrong turn, signal loss and 10 minutes with the screen locked | Test Ferrostar the same way |
| 2 | Stop ordering, using 5–10 of your past days | It matches or beats your own order and the trial app, and stays close to the independent check | Work out the order on the phone; re-check cost |
| 3 | Addresses, stop list, saved data | 30–50 real addresses land at the right driveway after pin fixes | Improve pin correction |
| 4 | Full day: navigate, arrive, next, reorder | A full route works, and resumes after the app is force-closed | Fix before adding features |
| 5 | Photo report, email, unsent list | Reports survive a restart in airplane mode and reach the office | Simplify to one photo and a note |
| 6 | Weekly and bi-weekly routes, backup export | Dates are right and a backup restores | Fix before relying on it |
| 7 | One to two weeks beside your current method | You trust it and it saves time | Keep the subscription |

Steps 1 and 2 decide the project. We found no credible time estimate for a build like this. If AI writes the code, keep tasks small: on Google's benchmark, the best AI agents fully finished [40% of long Android tasks](https://developer.android.com/bench).

## What could still go wrong

- **Google's terms.** Your app must offer "substantial, independent value" and must not be a [substitute for Google Maps](https://cloud.google.com/maps-platform/terms). Recurring routes and reports support that case, but only Google can confirm it. We also found no clear statement on each user bringing their own key.
- **Phone battery settings.** Some brands, especially Samsung, may stop background apps. Your phone model matters and is not yet known.
- **Android 17 voice rule.** Voice can be [silently muted](https://developer.android.com/about/versions/17/changes/bg-audio) if background work is set up wrongly. Test on your own phone.
- **Prices and limits.** Google's pricing and developer pages could not be opened. Check the 25-stop limit, free allowances and billing rules on the live pages before adding a payment card.
- **Build setup.** The cloud workspace was blocked from Google's Android download site, so plan to build on a computer with Android Studio.

## Conclusion

The hardest choice here is not the framework but whose rules you accept. Google gives you the shortest route to dependable directions, in exchange for its billing, its storage limits and an all-Google map. Ferrostar gives you control, in exchange for more building and testing.

**Two decisions are yours:** whether to run the trial first, and whether to approve replacing OpenRouteService with Google. If you approve, the project file should be updated before coding starts.
