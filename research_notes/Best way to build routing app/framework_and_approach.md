# Framework and development approach for an Android-only field-service route app (as of 28 December 2026)

Source-quality key used below:
- **[read]** = page, README or registry record opened directly on 2026-12-28.
- **[snippet]** = seen only through a search-result summary, because this session's network blocked the vendor site. Re-check before spending money.
- Package dates and versions come from public registries (npm, pub.dev, Maven Central) queried 2026-12-28.

## 1. How do native Kotlin/Compose, React Native/Expo, Flutter and PWA/Capacitor compare?

### Takeaway
In-app navigation with voice and background GPS is the deciding requirement. It rules out a pure PWA. Native Kotlin is the only option where both main navigation routes (Google Navigation SDK, open-source Ferrostar) are available as first-party published Android libraries. React Native and Flutter can do everything else well, but their navigation layers are beta, pre-alpha or single-author wrappers.

### Comparison table (evidence is in the findings below)

| Need | Kotlin / Compose | React Native / Expo | Flutter | PWA | Capacitor |
|---|---|---|---|---|---|
| Background GPS | Platform foreground service, type `location` | `expo-location`; paid Transistorsoft option | `geolocator`; paid Transistorsoft option | **No**: spec delivers positions only to visible pages | Community plugin with notification |
| Voice | Android TTS; Ferrostar supplies an observer class | `expo-speech` | `flutter_tts` | Severely limited (Ferrostar docs) | Community TTS plugin |
| Turn-by-turn UI | Google Nav SDK, or Ferrostar (beta) | Google wrapper (beta, 0.19.2); Ferrostar RN (pre-alpha, unpublished) | Google wrapper (beta, 0.13.0); `ferrostar_flutter` 0.1.4 (one author, no UI) | Ferrostar web components (rougher beta) | No maintained navigation plugin found |
| Map | MapLibre Native, Google Maps | MapLibre RN, react-native-maps, expo-maps | maplibre_gl, google_maps_flutter, flutter_map | MapLibre GL JS | GL JS or Google Maps plugin |
| Camera | CameraX 1.7.0 | `expo-camera`, `expo-image-picker` | `camera` | Not researched | `@capacitor/camera` |
| Offline DB | Room 3.0.3 | `expo-sqlite` | `drift`, `sqflite` | Not researched | Community SQLite plugin |
| Layers to keep compatible | Kotlin + AGP + libraries | those **plus** React Native, Expo, wrappers | those **plus** Flutter, wrappers | Browser only | those **plus** web stack, plugins |

### Cited Findings
**Background GPS**
- Android's `location` foreground-service type is documented for "long-running use cases that require location access, such as navigation". It needs `FOREGROUND_SERVICE_LOCATION` plus coarse or fine location permission. It cannot be *started* from the background without `ACCESS_BACKGROUND_LOCATION` — [Android: foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types) [read]
- Without such a service, a backgrounded app gets location "only a few times each hour" on Android 8+ — [Android: background location](https://developer.android.com/develop/sensors-and-location/location/background) [read]
- Ferrostar states it does *not* need "background" location permission; its bundled foreground service starts and stops with navigation — [Ferrostar Android guide](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/android-getting-started.md), [foreground service guide](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/android-foreground-service.md) [read]
- Expo supports background location, with config flags for the Android foreground service. Background location stops if the user terminates the app, and a terminated Android app is not restarted automatically — [Expo Location docs source](https://github.com/expo/expo/blob/main/docs/pages/versions/unversioned/sdk/location.mdx) [read]
- Transistorsoft's background-geolocation SDK (React Native, Expo, Flutter, Capacitor) is free in debug builds but needs a paid licence for release builds — [README](https://github.com/transistorsoft/react-native-background-geolocation) [read]
- **PWA:** the W3C specification says position updates are "exclusively for fully-active visible documents" — [W3C Geolocation source](https://github.com/w3c/geolocation/blob/main/index.html) [read]
- Ferrostar's authors say TTS and background functionality are "severely limited in PWAs due to inherent limitations of the platform" — [Ferrostar intro](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/intro.md) [read]
- Capacitor's community plugin delivers locations while backgrounded, provided a notification is shown — [README](https://github.com/capacitor-community/background-geolocation) [read]

**Current releases (all actively maintained)**
- React Native 0.89.1 (2026-12-15) — [npm](https://www.npmjs.com/package/react-native); Expo SDK 58, 58.1.5 (2026-12-22) — [npm](https://www.npmjs.com/package/expo)
- `expo-location` 58.0.24 (2026-12-02) — [npm](https://www.npmjs.com/package/expo-location); `expo-camera` 58.0.15 (2026-12-12) — [npm](https://www.npmjs.com/package/expo-camera); `expo-sqlite` 58.0.20 (2026-12-22) — [npm](https://www.npmjs.com/package/expo-sqlite); `expo-speech` 58.0.4 (2026-11-11) — [npm](https://www.npmjs.com/package/expo-speech)
- Flutter stable 3.50.4 (2026-12-21) — [Flutter release feed](https://storage.googleapis.com/flutter_infra_release/releases/releases_linux.json)
- `geolocator` 14.2.0 (2026-12-07) — [pub.dev](https://pub.dev/packages/geolocator); `camera` 0.12.2 (2026-10-27) — [pub.dev](https://pub.dev/packages/camera); `drift` 2.36.0 (2026-12-09) — [pub.dev](https://pub.dev/packages/drift); `flutter_tts` 4.2.5 (2026-01-05, the oldest of the set) — [pub.dev](https://pub.dev/packages/flutter_tts)
- Capacitor 9.2.1 (2026-12-22) — [npm](https://www.npmjs.com/package/@capacitor/core); community background-geolocation 2.0.1 (2026-12-20) — [npm](https://www.npmjs.com/package/@capacitor-community/background-geolocation); community SQLite 9.0.0 (2026-12-14) — [npm](https://www.npmjs.com/package/@capacitor-community/sqlite)

**Maintenance burden: concrete examples of version friction**
- React Native: Google's navigation wrapper needs RN 0.87+ and Kotlin Gradle Plugin 2.3.0+, but RN 0.87 bundles Kotlin 2.2.0, so the developer must override it by hand. It is tested on RN 0.87.0, while current RN is 0.89.1 — [README](https://github.com/googlemaps/react-native-navigation-sdk) [read]
- Flutter: Google's wrapper needs AGP 9.0.1+, but Flutter 3.44–3.46 supports AGP 9 only with built-in Kotlin disabled through extra Gradle flags — [README](https://github.com/googlemaps/flutter-navigation-sdk) [read]
- Expo + Mapbox: the community wrapper lists Expo 53 and 54 as compatible. In the maintainer's Expo 58 test with `@rnmapbox/maps` 10.3.x, the app built but crashed at launch — [README](https://github.com/badatgil/expo-mapbox-navigation) [read]

### Inferences
- Cross-platform frameworks mainly pay off when iOS is wanted. This app is Android-only, so the wrapper layer is a cost with little return.
- Native is not maintenance-free: Ferrostar and MapLibre Compose both warn of breaking API changes.
- Expo is the strongest runner-up. It has the easiest cloud builds and good modules for everything except navigation.
- Capacitor could work technically, but navigation would run in a WebView with location passed through a plugin. No source was found showing this done well.

### Gaps
- No measured head-to-head of battery use, GPS reliability or crash rate across these frameworks was found.
- Phone-maker battery killers (for example on Samsung or Xiaomi devices) were not researched. They affect every framework and need a test on the owner's own phone.

## 2. Which map and navigation bindings are maintained, and which are abandoned or immature?

### Takeaway
Map display is a solved problem in every framework. Turn-by-turn is not. Google's native SDK is the mature option, Ferrostar on Android is production-usable but labelled beta, and every cross-platform navigation binding is beta or weaker.

### Cited Findings
**Navigation**

| Binding | Latest (date) | Status |
|---|---|---|
| Google Navigation SDK for Android | 8.1.0 is the version both Google wrappers use | Native; billed per destination |
| [Ferrostar Android](https://central.sonatype.com/namespace/com.stadiamaps.ferrostar) | 0.61.0 (2026-12-08) | Beta; authors call it "ready for use in production" |
| Ferrostar React Native | Not on npm (three documented package names return "Not found") | Pre-alpha |
| [ferrostar_flutter](https://pub.dev/packages/ferrostar_flutter) | 0.1.4 (2026-11-13), 5 releases | Third-party, headless: no UI, map or voice; never reroutes itself |
| [@googlemaps/react-native-navigation-sdk](https://www.npmjs.com/package/@googlemaps/react-native-navigation-sdk) | 0.19.2 (2026-12-10) | Official, Beta until 1.0 |
| [google_navigation_flutter](https://pub.dev/packages/google_navigation_flutter) | 0.13.0 (2026-11-13) | Official, Beta until 1.0 |
| [@badatgil/expo-mapbox-navigation](https://www.npmjs.com/package/@badatgil/expo-mapbox-navigation) | 1.7.0 (2026-11-20) | Community; replaces deprecated `@youssefhenna` package |
| [@pawan-pk/react-native-mapbox-navigation](https://www.npmjs.com/package/@pawan-pk/react-native-mapbox-navigation) | 0.5.2 (2024-10-08) | Stale, over 2 years |
| [@homee/react-native-mapbox-navigation](https://www.npmjs.com/package/@homee/react-native-mapbox-navigation) | 1.1.0 (2021-07-21) | Abandoned in practice |
| [flutter_mapbox_navigation](https://pub.dev/packages/flutter_mapbox_navigation) | 0.2.2 (2023-10-07) | Stale, over 3 years |

- Ferrostar's own support table: Android has core bindings, composable UI, voice and published packages. React Native has core bindings only; UI and voice are in progress and packages are unpublished. The authors make no API stability guarantee yet — [Ferrostar intro](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/intro.md) [read]
- **Trap for AI-written code:** Ferrostar renamed its Android artifacts. The old `composeui` and `maplibreui` stopped at 0.48.1 (2026-03-10). The current names are `ui-compose` and `ui-maplibre` — [Maven Central listing](https://repo1.maven.org/maven2/com/stadiamaps/ferrostar/), [Android guide](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/android-getting-started.md) [read]
- **Conflict with the current OpenRouteService plan:** Ferrostar's supported routing vendors are Stadia Maps (Valhalla) and GraphHopper; OpenRouteService is not listed — [Ferrostar vendors](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/vendors.md) [read]. Its bundled parser reads OSRM-format responses; other formats need custom adapter code — [route providers](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/route-providers.md) [read]
- Google Navigation SDK billing: charged per destination, first 1,000 destinations a month free, then $25 per 1,000 in the first tier. Guidance, traffic updates and reroutes cost nothing extra — [pricing list](https://developers.google.com/maps/billing-and-pricing/pricing), [Navigation SDK billing](https://developers.google.com/maps/documentation/navigation/android-sdk/pricing) [snippet]
- Google requires each user to accept a Navigation SDK terms dialog — [Navigation SDK FAQ](https://developers.google.com/maps/documentation/navigation/android-sdk/faq) [snippet]

**Maps**
- MapLibre Native Android 13.8.1 (2026-12-22) — [Maven Central](https://repo1.maven.org/maven2/org/maplibre/gl/android-sdk/)
- MapLibre Compose 0.22.0 (2026-12-17); Android rated Beta, minor releases may break — [README](https://github.com/maplibre/maplibre-compose) [read]
- `@maplibre/maplibre-react-native` 11.5.2 (2026-12-01) — [npm](https://www.npmjs.com/package/@maplibre/maplibre-react-native); `react-native-maps` 1.29.11 (2026-09-27) — [npm](https://www.npmjs.com/package/react-native-maps); `expo-maps` 58.0.11 (2026-10-28), Google Maps on Android — [npm](https://www.npmjs.com/package/expo-maps)
- `maplibre_gl` 0.28.2 (2026-12-27) — [pub.dev](https://pub.dev/packages/maplibre_gl); `google_maps_flutter` 2.20.1 (2026-12-03) — [pub.dev](https://pub.dev/packages/google_maps_flutter); `flutter_map` 8.4.0 (2026-12-01) — [pub.dev](https://pub.dev/packages/flutter_map)

### Inferences
- **Google free-tier arithmetic:** 25 stops × 22 workdays = 550 destinations a month if each is requested once, inside the 1,000 free. Requesting each stop's leg twice reaches 1,100 and exceeds it. Two drivers at 25 stops also reach 1,100. Overage at $25 per 1,000 is small: 100 extra is about $2.50.
- If Ferrostar is chosen, the simplest pairing is a Valhalla or GraphHopper routing service for navigation. OpenRouteService could still do stop ordering, since ordering and navigation are separate calls.

### Gaps
- Whether Google's terms allow its Navigation SDK to be combined with another company's optimizer or map was not verified. Check before committing.
- Whether OpenRouteService output can be adapted to Ferrostar, and how much work that takes, was not tested.
- Mapbox's native Navigation SDK for Android was not assessed.

## 3. What does current evidence say about AI-assisted development with each?

### Takeaway
Native Android has the best-documented agent toolchain and the only official benchmark, and Google ships a plugin for Claude Code. No source fairly compares AI success across Kotlin, React Native and Flutter. The benchmark also shows agents stop short of finished work, so real-phone testing stays essential.

### Cited Findings
**Tooling for native Android**
- Android CLI became stable at 1.0 on 2026-05-19 and is built for any agent, including Claude Code. It includes "Journeys": plain-language user flows the agent runs in the app — [Google, 19 May 2026](https://developer.android.com/blog/posts/android-cli-now-stable-1-accelerate-developing-for-android-using-any-agent) [read]
- As of 2026-12-15 there is an official Claude Code plugin, 40+ Android skills, Compose previews rendered to PNG with no emulator or IDE, taps by on-screen text, and access to remote physical devices. Google's *internal* tests claim UI tasks up to 77% faster — [Google, 15 Dec 2026](https://developer.android.com/blog/posts/android-cli-skills-compose-previews-crashlytics-profiling) [read]

**Benchmarks**
- Android Bench 2.0 (30 long tasks): the best agents fully solve 40.0% (Claude Fable 5.2 and Claude Sonnet 5.5, both in Claude Code), with 80–88% average completion. The confidence ranges are wide (24–56%) — [Android Bench](https://developer.android.com/bench) [read]
- Version 1.0, with small fixes (median 32 lines), was saturated at about a 90% pass rate — [methodology](https://developer.android.com/bench/methodology/2) [read]
- Same methodology page: models "excel at building new features", and fresh Compose code scores above legacy code. Runs stall near 80% complete, missing things a senior reviewer would catch, such as state lost on rotation. Navigation 2 → 3 migration had a 0% pass rate because models have little exposure to the new APIs [read]
- The benchmark uses virtual devices and mock servers, so it does not test real sensors or flaky networks — [methodology](https://developer.android.com/bench/methodology/2) [read]
- MobileDev-Bench (2026) has 384 tasks across Android native, React Native and Flutter, but its per-framework results could not be read — [arXiv 2603.24946](https://arxiv.org/html/2603.24946) [snippet]

**React Native / Expo**
- Expo's hosted service builds an installable app in the cloud, manages signing, and shares builds by URL; it also offers Expo Skills for AI agents — [Expo Build docs source](https://github.com/expo/expo/blob/main/docs/pages/build/introduction.mdx) [read]
- Free tier: 15 Android builds a month at low priority; Starter is $19/month — [Expo pricing](https://expo.dev/pricing) [snippet]
- Navigation libraries with native code do not run in Expo Go; a development build is needed — [Ferrostar RN guide](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/react-native-getting-started.md) [read]

**Observed in this cloud session (2026-12-28)**
- Requests to `dl.google.com`, which hosts Google's Android Maven repository, were refused by the network policy (HTTP 403).

### Inferences
- An Android build of any framework needs Google's Maven repository. This cloud environment probably cannot build the app until `dl.google.com` is allowed. A local computer with Android Studio avoids the problem and is needed anyway for USB phone testing.
- Keep each AI task small and testable: ~90% on small changes against 40% on long ones supports many small steps.
- The published evidence favours native, but the native benchmark and tooling come from Google, which has an interest in the result.

### Gaps
- Flutter-specific AI tooling and hosted builds were not researched, so no claim is made about them.
- No independent study was found of non-expert owners building this kind of app with AI.

## 4. What toolchain and architecture does Google currently recommend?

### Takeaway
Kotlin, Jetpack Compose, a single activity, ViewModels, repositories, Room and WorkManager, targeting API level 36 or higher. WorkManager suits backups and scheduled jobs. Live navigation belongs in a foreground service.

### Cited Findings
**Versions**

| Tool | Stable version | Date / note | Source |
|---|---|---|---|
| Android Studio | Rabbit 3, 2026.2.3 Patch 1 | Release date not shown | [Studio releases](https://developer.android.com/studio/releases) |
| Android Gradle Plugin | 9.5 line (9.5.3 listed) | Needs Gradle 9.6.0+, JDK 17; supports up to API 37 | [AGP notes](https://developer.android.com/build/releases/gradle-plugin) |
| Kotlin | 2.5.0 | 2026-12-02 | [Maven Central](https://repo1.maven.org/maven2/org/jetbrains/kotlin/kotlin-stdlib/) |
| Compose UI / Material 3 | 1.13.1 / 1.5.0 | Page updated 2026-12-18 | [AndroidX versions](https://developer.android.com/jetpack/androidx/versions) |
| Room | 3.0.3 (`androidx.room3`); older line 2.8.5 | Page updated 2026-12-18 | [AndroidX versions](https://developer.android.com/jetpack/androidx/versions) |
| WorkManager | 2.12.0 | Same page | [AndroidX versions](https://developer.android.com/jetpack/androidx/versions) |
| CameraX | 1.7.0 | Same page | [AndroidX versions](https://developer.android.com/jetpack/androidx/versions) |
| Navigation 3 (screens, not driving) | 1.2.2 | Same page | [AndroidX versions](https://developer.android.com/jetpack/androidx/versions) |

**Architecture**
- "Strongly recommended": Compose for new apps, a single activity with Navigation 3, a data layer exposed through repositories, coroutines/flows, screen-level ViewModels, dependency injection. A separate domain layer is suggested only for big apps — [Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations) [read]
- Hilt is recommended for complex apps, including those with several ViewModel screens or WorkManager; manual injection is acceptable in simple apps — [same page](https://developer.android.com/topic/architecture/recommendations) [read]
- WorkManager is for work that must survive app exit and reboot, one-time or periodic. AlarmManager is for precise alarms only — [WorkManager guide](https://developer.android.com/develop/background-work/background-tasks/persistent) [read]

**Installing and distributing**
- Since 2026-08-31, new Play apps and updates must target API 36 (Android 16) or higher — [target SDK rules](https://developer.android.com/google/play/requirements/target-sdk) [read]
- Developer verification began 2026-09-30 for participating stores in Brazil, Indonesia, Singapore and Thailand, and expands globally in 2027 — [developer verification](https://developer.android.com/developer-verification) [read]
- Installing by USB (ADB) stays exempt. A free limited-distribution account covers up to 50 devices with no ID; full distribution outside Play costs $25 — [verification FAQ](https://developer.android.com/developer-verification/guides/faq) [read]

### Inferences
- The owner can run the app on their own phone by USB indefinitely, and share it with a small crew at no cost, without publishing on Play.
- Models may default to older `androidx.room` and Navigation 2 patterns. Pin exact versions in the project instructions, or deliberately use Room 2.8.5, which got an update on 2026-09-09.
- Recurring routes do not need exact background scheduling: they can be generated from the template when the app opens, with WorkManager as an optional extra.

### Gaps
- No official statement was found on how long Room 2.x will be supported.
- Compatibility of Ferrostar 0.61.0 with Kotlin 2.5.0 and AGP 9.5 was not tested.

## 5. What build order and testing approach is recommended, including GPS simulation?

### Takeaway
Google recommends many small automated tests, fewer large ones, and tests from the start. GPS driving can be simulated at three levels before a real drive. No authoritative source prescribes a feature order for this kind of app, so the order below is an inference.

### Cited Findings
- Add tests "as soon as possible", starting with small ones; use the lowest test level that gives the right feedback — [Android testing strategies](https://developer.android.com/training/testing/fundamentals/strategies) [read]
- Minimum set: unit tests for ViewModels and repositories, plus UI navigation tests; prefer fakes to mocks — [architecture recommendations](https://developer.android.com/topic/architecture/recommendations) [read]
- Google offers a `testing-setup` skill that an AI agent can install to create the strategy — [testing strategies](https://developer.android.com/training/testing/fundamentals/strategies) [read]
- **Emulator:** build a multi-stop route or load a GPX/KML file, then play it back at adjustable speed — [emulator extended controls](https://developer.android.com/studio/run/emulator-extended-controls) [read]
- **Ferrostar:** `SimulatedLocationProvider` replays a whole route, with speed set by `warpFactor` — [location providers](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/location-providers.md) [read]. It can also record a real session as JSON for replay; logs contain personal location data — [session recording](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/session-recording.md) [read]
- **Google Navigation SDK:** `simulateLocationsAlongExistingRoute` drives the calculated route — [Simulator reference](https://developers.google.com/maps/documentation/navigation/android-sdk/reference/com/google/android/libraries/navigation/Simulator) [snippet]

### Inferences
Suggested order, riskiest part first:
1. **Navigation spike:** a throwaway app that navigates between two fixed points, speaks, and keeps going with the screen locked, on the owner's phone. If this fails, change the navigation choice before building anything else.
2. **Stops and storage:** address entry, geocoding, numbered map, Room database.
3. **Optimize:** one tap calls the web API; test the ordering logic with saved API responses.
4. **Join them:** navigate stop by stop with arrive/next.
5. **Reports:** photo, notes, preset; confirm they survive a restart in airplane mode.
6. **Recurrence:** weekly and bi-weekly generation; unit-test date edge cases.
7. **Field trial:** run beside the owner's current method for one or two weeks before relying on it.

Checks that simulation cannot replace: locked screen for a full route, lost signal, a missed turn, an incoming call, Bluetooth audio, battery and heat, denied permissions.

### Gaps
- No credible published build order or time estimate for a solo, AI-assisted navigation MVP was found.

## 6. Do existing products already cover this for one driver, and at what price?

### Takeaway
Mostly yes. RoadWarrior Pro, at roughly $10–15 a month, advertises optimization, built-in navigation, per-stop notes, photo capture and reloadable saved routes. The gaps that could justify building are automatic weekly/bi-weekly generation and fully custom report presets. All product facts here are **[snippet]** quality, because vendor sites were blocked.

### Cited Findings

| Product | Price | Free tier | In-app navigation | Photo proof | Repeats |
|---|---|---|---|---|---|
| RoadWarrior Pro | $15/month, or $10/month billed as $120/year; other official pages say $14.99 and $99.99/year | 8 stops per route | Yes | Yes, photo or signature | Saved favourite routes, reloaded by hand |
| Spoke Route Planner (formerly Circuit) | Lite $9.99, Standard $19.99/month | 10 stops per route | Yes, "built-in Google navigation" | Confirmed only in Spoke Dispatch (team product) | Duplicate route by hand |
| OptimoRoute | Lite $35.10, Pro $44.10 per user/month (Capterra) | Not found | Not confirmed | Pro and up | Recurring orders in beta, Pro and up, on request |
| Routora | $14.49/month billed yearly ($173.99); its homepage says $20/month | 7-day trial | No, hands off to Google Maps, Waze or Apple Maps | Not found | Saved routes |

- RoadWarrior: prices and 8/120-stop limits — [pricing](https://roadwarrior.app/pricing), [Basic vs Pro](https://support.roadwarrior.app/account-mgmt/basic-vs-pro); photos, notes, favourites, built-in and offline turn-by-turn — [Pro page](https://roadwarrior.app/pro), [homepage](https://roadwarrior.app/) [snippet]. The search tool showed these pages as 237–649 days old
- Spoke: [pricing](https://spoke.com/route-planner/pricing); route duplication — [help](https://help.spoke.com/en/articles/7213916-how-to-create-a-route); Dispatch proof of delivery — [Dispatch](https://spoke.com/dispatch/manage-delivery) [snippet]
- OptimoRoute: [Capterra 2026](https://www.capterra.com/p/161579/OptimoRoute/pricing/); [recurring orders, beta](https://help.optimoroute.com/hc/en-us/articles/36301619325588-Create-recurring-orders-beta); [proof of delivery](https://help.optimoroute.com/hc/en-us/articles/26777658795156-Set-up-proof-of-delivery) [snippet]. The official pricing page showed a different figure ($49 per driver example)
- Routora: [pricing](https://www.routora.com/pricing) [snippet]
- Adjacent lawn-care software: Yardbook has a free ad-supported plan with routing one review calls "basic"; paid tiers were reported at $34.99 and $49.99/month — [Agiled review](https://agiled.app/blog/best-all-in-one-software-for-lawn-care), [comparison](https://fieldservicesoftware.io/comparisons/yardbook-vs-jobber/) [snippet, third-party]

### Inferences
- On cost alone, building is hard to justify for one driver: a subscription is about $120–240 a year.
- Building makes sense if the owner values custom fields and presets, automatic recurrence, owning the data, or a later multi-worker product.
- A cheap test before building: run the RoadWarrior and Spoke 7-day trials on real routes and list what is missing. That list becomes the specification.

### Gaps
- Whether RoadWarrior or Spoke can schedule weekly/bi-weekly routes automatically was not confirmed; only manual reuse was found.
- Current US prices should be checked on the live pages.

## 7. Facts that support choosing one approach

### Takeaway
The evidence best supports **native Kotlin + Jetpack Compose**, developed locally with Android Studio and an AI agent using Android CLI, starting with a navigation spike. Confidence is high that a PWA is unsuitable, moderate-to-high on native over React Native/Flutter, and low on which navigation SDK is better.

### Cited Findings
- Navigation is mature or production-usable only on native: Ferrostar lists Android UI, voice and packages as done and React Native as unfinished — [Ferrostar intro](https://github.com/stadiamaps/ferrostar/blob/main/guide/src/intro.md)
- Google's React Native and Flutter navigation packages are both labelled Beta — [RN](https://github.com/googlemaps/react-native-navigation-sdk), [Flutter](https://github.com/googlemaps/flutter-navigation-sdk)
- Google recommends Compose for new apps — [architecture recommendations](https://developer.android.com/topic/architecture/recommendations) — and ships an official Claude Code plugin — [Dec 2026 update](https://developer.android.com/blog/posts/android-cli-skills-compose-previews-crashlytics-profiling)

### Inferences
- **Navigation choice for the spike:** Google's SDK means less code, includes traffic, and is probably free at one driver's volume, but brings billing setup and Google's terms. Ferrostar is open source and vendor-neutral, but is beta and needs a compatible routing service and map tiles.
- **What would change the recommendation:** a firm need for iOS (then Expo or Flutter with Google's beta wrapper), or a trial showing an existing app already does the job (then do not build).
- **Architecture to start with:** one app module; Compose screens, ViewModels, repositories, Room; a foreground service for navigation; WorkManager only for optional backup. Put the optimizer and router behind interfaces so vendors can be swapped.

### Gaps
- Nothing here was tested by building an app; compatibility between the listed versions is unproven.
