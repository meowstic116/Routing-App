# Android platform rules and distribution for a single-driver field-service app (as of 28 December 2026)

**How to read the sourcing.** Pages on developer.android.com were read directly. Pages on support.google.com, dontkillmyapp.com, developer.samsung.com and samsung.com could not be opened from the research environment; claims from them come from search-engine summaries of those pages and are marked **[search summary]**. Re-check those before relying on exact wording.

## 1. What do current Android versions require for GPS and voice guidance with the screen off or another app open?

### Takeaway
Start one visible, user-initiated foreground service (type `location`) when the driver taps "Start route", while the app is on screen. That covers GPS with "While using the app" permission and also satisfies Android 17's new background-audio rule for voice prompts. `ACCESS_BACKGROUND_LOCATION` is not needed for this design. Phone-maker battery managers, especially Samsung's, remain the main reliability risk.

### Cited Findings

**Version context**
- Android 17 is API level 37. It launched in June 2026 and has since had QPR1 and QPR2 updates — [Android 17 announcement, June 2026, search summary](https://android-developers.googleblog.com/2026/06/Android-17.html); [QPR2 post, search summary](https://developer.android.com/blog/posts/android-17-qpr-2-is-live-in-aosp)
- The first Android 18 beta was released on 4 December 2026 — [Android Developers blog listing](https://developer.android.com/blog/posts/android-developer-verification-2027)

**Location**
- Since Android 14 (API 34), each foreground service needs a declared type plus the matching permission. For location: `foregroundServiceType="location"`, `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_LOCATION`, and a granted `ACCESS_COARSE_LOCATION` or `ACCESS_FINE_LOCATION`. The documented purpose is "navigation and location sharing" — [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)
- Android counts location use by a running foreground service as *foreground* access. The app keeps access when the user presses Home or turns the display off. Turn-by-turn directions are Google's own example of foreground location — [Location permissions](https://developer.android.com/develop/sensors-and-location/location/permissions)
- Background location applies to other cases, such as constant sharing with other people or the Geofencing API — [Location permissions](https://developer.android.com/develop/sensors-and-location/location/permissions)
- The service must be started while the app has a visible activity. Creating a location service from the background on Android 14+ throws `SecurityException`. Exceptions include starting it from a notification or widget tap — [Background-start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- `checkSelfPermission` does not catch this problem: it returns GRANTED even while the app is in the background — [Background-start restrictions](https://developer.android.com/develop/background-work/services/fgs/restrictions-bg-start)
- Request fine and coarse location together. The user can still choose "Approximate" — [Runtime location permission](https://developer.android.com/develop/sensors-and-location/location/permissions/runtime). Approximate is accurate only to about 3 km² (1.2 square miles) — [Location permissions](https://developer.android.com/develop/sensors-and-location/location/permissions)
- Requesting foreground and background location in one prompt is ignored for apps targeting Android 11+ — [Runtime location permission](https://developer.android.com/develop/sensors-and-location/location/permissions/runtime)

**Voice guidance (new in Android 17)**
- On Android 17, *all* apps need a visible activity or a running foreground service (not `shortService`) to play audio, take audio focus or change volume. This applies whatever the target SDK — [Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)
- Apps targeting API 37 also need that service to have "while-in-use" capability, which it gets if started while the app is visible or by a user action — [Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)
- Failure is silent: playback is muted with no exception. Audio focus returns `AUDIOFOCUS_REQUEST_FAILED` — [Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)
- Google recommends a `mediaPlayback` service (or media3's `MediaSessionService`) for apps that play audio in the background — [Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)
- Test with `adb shell cmd audio set-enable-hardening throw`, which makes failures loud — [Background audio hardening](https://developer.android.com/about/versions/17/changes/bg-audio)
- Apps targeting Android 11+ that use text-to-speech must add a `<queries>` entry to the manifest — [Target SDK guide](https://developer.android.com/google/play/requirements/target-sdk)

**Notifications and user stop**
- A foreground service must supply a notification, but `POST_NOTIFICATIONS` is not required to start it — [Notification permission](https://developer.android.com/develop/ui/views/notifications/notification-permission)
- On Android 13+, the user can press Stop in the notification drawer's Task Manager. The entire app is removed from memory with no callback. On next launch the app can check `ApplicationExitInfo` for `REASON_USER_REQUESTED` — [User-initiated stopping](https://developer.android.com/develop/background-work/services/fgs/handle-user-stopping)

**Battery optimization**
- Doze begins when a phone is unplugged, *stationary* and screen-off for a time. It suspends network and ignores wake locks. Moving the phone ends it — [Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)
- While a foreground service runs, Google's table lists "No restrictions" on network. While Doze is active, it lists network as restricted — [Power management details](https://developer.android.com/topic/performance/power/power-details)
- Any app can open the battery optimization settings screen (`ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS`). The direct exemption prompt (`ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`) is limited on Play to apps whose core function is adversely affected — [Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)
- Navigation is not in Google's table of acceptable exemption examples — [Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)

**Manufacturer restrictions: sources conflict on Samsung**
- Samsung says that since One UI 6.0, foreground services of apps targeting Android 14 are guaranteed to work if they follow Android's policy. It also says "sleeping" apps have jobs, alarms and foreground services restricted, and that long-unused apps (currently 16 days) go into deep sleep — [Samsung app management, search summary](https://developer.samsung.com/mobile/app-management.html)
- dontkillmyapp says Samsung may kill even foreground services with battery restrictions disabled, and lists no known developer-side fix. Its Samsung notes refer to Android 11 and a 2021 update, so they may be out of date — [dontkillmyapp Samsung, search summary](https://dontkillmyapp.com/samsung)
- Common user-side fix: set the app's battery mode to Unrestricted and add it under Settings > Battery > Background usage limits > Never sleeping apps. Menu names vary by version — [third-party 2026 guide, search summary](https://www.eklanth.com/guides/android-background-app-killer-oem-fixes)

### Inferences
- A `location` service started from the "Start route" tap should satisfy both the GPS and Android 17 audio rules, because the audio rule asks for *a* non-short foreground service with while-in-use capability. Google's text still steers audio apps to `mediaPlayback`. Declaring `location` alone is simpler; confirm it with the `throw` test above on an Android 17 phone.
- Handing navigation to Google Maps or Waze removes most of this burden: that app then owns GPS and voice, and this app needs only a one-off location or none.
- Save route progress after every action, because the user or phone can kill the app without warning. On relaunch, offer "Resume route".
- Doze is a small risk while driving because the phone is moving, often charging, or has its screen on. A long stop with the phone left in the vehicle is the more likely trigger.
- Provide a first-run check: precise location granted, notifications on, battery Unrestricted, and (on Samsung) Never sleeping.

### Gaps
- No controlled 2026 test of Samsung One UI on Android 16/17 was found. The owner's phone model is unknown, and it determines which steps apply.
- No Google page was found that explicitly addresses text-to-speech navigation prompts from a `location`-only service on Android 17.

## 2. What is recommended for local data and photos, and how should they survive updates, uninstall or a lost phone?

### Takeaway
Use Room for records and private app storage for report photos, with only file paths in the database. App updates keep the data if migrations are written properly. Uninstall deletes it, and Android's automatic backup stops completely above 25 MB, so photos need a separate, deliberate export or backup.

### Cited Findings

**Updates**
- Google stresses preserving on-device data when an update changes the schema. Room offers automatic and manual migrations; automatic ones need `exportSchema` on, and the exported schema files should be kept in version control — [Room migrations](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- A missing migration path crashes with `IllegalStateException`. `fallbackToDestructiveMigration()` instead **permanently deletes all data** in the tables — [Room migrations](https://developer.android.com/training/data-storage/room/migrating-db-versions)
- Current docs use the new `androidx.room3` artifacts (example version 3.0.3) — [Room migrations](https://developer.android.com/training/data-storage/room/migrating-db-versions)

**Storage location and uninstall**
- Internal app storage is private to the app, encrypted on Android 10+, and needs no permission — [App-specific storage](https://developer.android.com/training/data-storage/app-specific)
- App-specific files, internal and external, are removed on uninstall. Google says photos users expect to keep should go in shared storage (the media collection) — [App-specific storage](https://developer.android.com/training/data-storage/app-specific)
- Cache files can be deleted by the system when space is low — [App-specific storage](https://developer.android.com/training/data-storage/app-specific)

**Automatic backup (lost phone)**
- Auto Backup is on by default and uploads to the user's Google Drive, limited to **25 MB per app**. It covers preferences, internal files, databases and app-specific external files. It does not count against Drive quota — [Auto Backup](https://developer.android.com/identity/data/autobackup)
- Above 25 MB, the system **does not back up to the cloud at all** until the total falls back under the limit — [Auto Backup](https://developer.android.com/identity/data/autobackup)
- It runs only if backup is enabled, 24 hours have passed, the device is idle, and it is on Wi-Fi (unless the user allows mobile data). A device might never back up. Only the latest backup is kept — [Auto Backup](https://developer.android.com/identity/data/autobackup)
- Data is restored whenever the app is installed: from Play, during device setup, or with `adb install`. Without the setup wizard, a device can restore only its own backups — [Auto Backup](https://developer.android.com/identity/data/autobackup)
- Backups are end-to-end encrypted on Android 9+ using the screen lock — [Auto Backup](https://developer.android.com/identity/data/autobackup)
- For apps targeting Android 12+, `dataExtractionRules` sets separate rules for cloud backup and phone-to-phone transfer. Google notes this suits files too large for the cloud but fine to transfer directly. `fullBackupContent` is still needed for Android 11 and lower — [Auto Backup](https://developer.android.com/identity/data/autobackup)

**Photo handling**
- Decode photos at reduced size: read dimensions first, then use `inSampleSize`, to avoid out-of-memory crashes — [Loading large bitmaps](https://developer.android.com/topic/performance/graphics/load-bitmap)
- When another app such as the camera is opened for a result, low memory makes it "almost certain" that the calling app's process may be destroyed. Extra state must be saved and restored separately — [Activity results](https://developer.android.com/training/basics/intents/result)

### Inferences
- Suggested layout: Room database and compressed photos in `filesDir`; share copies in `filesDir` or a cleaned-up cache folder.
- Exclude the photos folder from *cloud* backup so routes, customers and notes stay under 25 MB and keep backing up. Allow photos in device-to-device transfer.
- Suggested starting point (engineering judgment, not a Google figure): keep a working copy at about 1600-2000 px on the long edge, JPEG quality about 80, and make a smaller copy only for texting.
- Save the pending photo's path and stop ID to the database *before* opening the camera.
- Add a user-triggered "Export backup" (one zip with data and photos, saved to Drive or a computer) before relying on the app for business records. This is the only path here that covers uninstall, signing-key change and loss of the phone with photos intact.
- What survives:

| Event | Records | Photos in private storage |
|---|---|---|
| App update, same signing key | Yes, with migrations | Yes |
| Uninstall and reinstall | Only if a recent backup exists | No, if excluded from cloud backup |
| Lost phone | Only if a recent backup exists | No, unless exported or sent |

### Gaps
- No official recommended pixel size or JPEG quality for photo reports was found.
- Whether restore runs when an APK is installed by tapping it was not confirmed. The docs say "whenever the app is installed" but name only Play, device setup and adb. Test it.

## 3. How can the app open a pre-filled text or email with several photos? Can it tell what was sent? What about no signal?

### Takeaway
Email is the dependable route: `ACTION_SEND_MULTIPLE` with recipient, subject, body and FileProvider links to the photos. Texting several photos with a pre-filled recipient and message has no documented guarantee and must be tested on the owner's phone. The app cannot know whether the message was sent, so it should ask the user and keep its own status.

### Cited Findings

**Email**
- Google documents `ACTION_SENDTO` for email with no attachment, `ACTION_SEND` for one and `ACTION_SEND_MULTIPLE` for several. Extras cover To, CC, BCC, subject, body and a list of attachment URIs — [Common intents](https://developer.android.com/guide/components/intents-common)
- `ACTION_SENDTO` with `mailto:` restricts the choice to email apps, but it is the documented form for *no* attachments — [Common intents](https://developer.android.com/guide/components/intents-common)
- Gmail expects recipients as a `String[]` — [Send simple data](https://developer.android.com/training/sharing/send)
- The email, CC, BCC and subject extras are optional and "may be interpreted by some recipients" — [Intent reference](https://developer.android.com/reference/android/content/Intent)
- Gmail allows up to 25 MB of attachments in total. Above that it adds a Google Drive link instead — [Gmail Help, search summary](https://support.google.com/mail/answer/6584?hl=en&co=GENIE.Platform%3DAndroid)

**Sharing the files**
- Share private photos as `content://` links through `FileProvider`, declared with `exported="false"` and `grantUriPermissions="true"`. Shareable folders must be listed in XML and cannot be added in code — [FileProvider setup](https://developer.android.com/training/secure-file-sharing/setup-sharing)
- **Android 18 change:** the system will stop automatically granting link access for `ACTION_SEND`, `ACTION_SEND_MULTIPLE` and `ACTION_IMAGE_CAPTURE`. Grant it explicitly now; `StrictMode.detectImplicitUriPermissionGrant()` finds omissions — [Android 17 behavior changes, all apps](https://developer.android.com/about/versions/17/behavior-changes-all)
- Putting all the URIs in `ClipData` and setting `FLAG_GRANT_READ_URI_PERMISSION` applies the grant to every photo — [FileProvider reference](https://developer.android.com/reference/androidx/core/content/FileProvider)

**Texting photos**
- Developer reports, not official docs, say newer Google Messages versions ignore the `sms_body` pre-fill, with copy-to-clipboard as the workaround — [B4X forum, search summary](https://www.b4x.com/android/forum/threads/send-sms-using-google-messages-stopped-working-urgent.163561/)
- Samsung Messages was discontinued in the US in July 2026 for phones on Android 12+, and Samsung directs users to Google Messages — [Samsung support, search summary](https://www.samsung.com/us/support/troubleshoot/TSG10010566/)
- MMS limits vary by carrier and sources disagree:
  - AT&T: up to 1 MB; larger attachments are compressed — [AT&T, search summary](https://www.att.com/support/article-modal/wireless/KM1041906/)
  - Verizon: about 1.2 MB for images. T-Mobile: 1 MB sending, 3 MB receiving — [Twilio, search summary](https://www.twilio.com/en-us/blog/how-to-increase-mms-size-limit-android)
  - Between carriers: typically 300-600 KB — [Verizon, search summary](https://www.verizon.com/support/knowledge-base-14641)
  - 600 KB is called the safe maximum across carriers — [Telnyx, search summary](https://support.telnyx.com/en/articles/4450150-mms-faqs)

**Knowing whether it was sent**
- `ACTION_SEND` and `ACTION_SENDTO` are both documented as "Output: nothing", so no result comes back — [Intent reference](https://developer.android.com/reference/android/content/Intent)
- With the system share sheet, the app can receive a callback naming the app the user *picked* — [Send simple data](https://developer.android.com/training/sharing/send)
- Silent sending through `SmsManager` does have a "sent" callback — [SmsManager](https://developer.android.com/reference/android/telephony/SmsManager). It needs SMS permission, which Play restricts (see section 5).

**No signal**
- WorkManager jobs do not run during Doze — [Doze and App Standby](https://developer.android.com/training/monitoring-device-state/doze-standby)
- Gmail community posts describe emails with photos stuck in the outbox, with battery limits and weak connections suspected. These are user reports — [Gmail Community, search summary](https://support.google.com/mail/thread/481956022/attachments-won-t-send-on-phone-stays-in-queue?hl=en)

### Inferences
- The share-sheet callback proves which app was chosen, not that anything was sent.
- Suggested flow: save the report first; open the email or text; on return ask "Did you send it?" with Sent / Not yet; keep a "Reports to send" list with a reminder at the end of the route.
- With no signal, do not open the messaging app. Mark the report "Ready to send" and prompt when a connection returns. The user must still tap Send, so a fully automatic queue needs a server or email API.
- For texting, one compressed collage or 1-3 photos under about 600 KB total is the safest MMS plan. RCS chats can carry more, but the app cannot tell which will be used.
- A single PDF report attached to an email keeps notes and photos together. Many texting apps may not accept a PDF.
- The Android 18 change is worth handling in the first version: without explicit grants, attachments could stop opening after a phone update.

### Gaps
- No official Google Messages documentation was found for pre-filling recipient, body and multiple images together.
- Google's current RCS file-size limit and offline retry behavior were not confirmed.
- Google's Common Intents page as read in December 2026 has no text-messaging section, so the old `smsto:` / `sms_body` pattern has no current official page in these notes.

## 4. How can a one-person app be installed, and what are the fees, tester rules and developer verification dates?

### Takeaway
For the owner alone, installing from Android Studio over USB is free and exempt from verification. For wireless updates or a few workers, Play internal testing ($25 once, up to 100 testers, no 12-tester requirement) is the smoothest long-term option. Plain sideloading still works today, but verification expands worldwide from January 2027, so register the app or use a free limited distribution account.

### Cited Findings

**Developer verification: status and dates**

| Date | What happens | Source |
|---|---|---|
| August 2026 | Limited distribution accounts launched | [2027 expansion post](https://developer.android.com/blog/posts/android-developer-verification-2027) |
| 30 September 2026 | Enforcement went live for participating stores in Brazil, Indonesia, Singapore, Thailand | [2027 expansion post](https://developer.android.com/blog/posts/android-developer-verification-2027) |
| January 2027 | Global rollout begins with seven distributors: Google Play, Galaxy Store, Honor, Oppo, Xiaomi, Transsion, Vivo | [2027 expansion post](https://developer.android.com/blog/posts/android-developer-verification-2027) |
| "Over several months" after | Gradual expansion to all countries and **all installation sources** | [2027 expansion post](https://developer.android.com/blog/posts/android-developer-verification-2027) |

- The September 2026 phase does not apply to directly sideloaded apps — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq)
- Google's own pages conflict here: the limited distribution page says unregistered package names "will no longer be installable" in the four countries after 30 September, which is broader than the FAQ — [Limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution)
- It covers certified devices on Android 8 or higher, delivered through Google Play services (FAQ entry updated 10 November 2026) — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq). Some third-party articles say Android 7+.
- **ADB installs are exempt**, with no waiting period — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq)
- Unregistered apps can be installed *or updated* only with the advanced flow enabled or over ADB — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq)
- Advanced flow, once per phone: turn on developer mode, confirm no one is coaching you, restart, wait one day, then confirm with biometrics or PIN. It can be enabled for 7 days or indefinitely, and developer mode can be turned off afterwards — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq)

**Account types**

| | Limited distribution | Full distribution (Android Developer Console) | Play Console |
|---|---|---|---|
| Fee | Free | $25 | $25 one time |
| Government ID | No | Yes, plus proof of address | May be required |
| Reach | Up to 50 authorized devices | Unlimited, outside Play | Play, plus registering off-Play apps |
| Source | [Limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution) | [Full distribution](https://developer.android.com/developer-verification/guides/full-distribution); [FAQ](https://developer.android.com/developer-verification/guides/faq) | [Play Console help, search summary](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en); [Verification guide](https://developer.android.com/developer-verification/guides) |

- The limit rose from 20 to 50 devices, announced 19 November 2026; many articles still say 20 — [2027 expansion post](https://developer.android.com/blog/posts/android-developer-verification-2027)
- Limited accounts need a Google Account with 2-Step Verification, a Google payments profile (legal name and address) and a contact email. Each device is authorized by QR code or link with user consent — [Limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution)
- The page says limited accounts are "available for everyone", but describes the hobbyist case as "My apps have no commercial intent" — [Limited distribution](https://developer.android.com/developer-verification/guides/limited-distribution)
- A limited account can be upgraded to full, but not the reverse — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq)
- If the signing key is lost, the package cannot be registered — [Verification FAQ](https://developer.android.com/developer-verification/guides/faq)

**Play testing tracks**
- Internal testing allows up to 100 testers per app — [Play Console help, search summary](https://support.google.com/googleplay/android-developer/answer/9845334?hl=en). Builds reach testers within seconds — [Play internal testing, search summary](https://play.google.com/console/about/internal-testing/)
- Internal tests may not be subject to the usual policy or security reviews — [Play Console help, search summary](https://support.google.com/googleplay/android-developer/answer/9845334?hl=en)
- Personal accounts created after 13 November 2023 need a closed test with at least 12 testers opted in continuously for 14 days before *production* access. The number was 20 until December 2024 — [Testing requirements, search summary](https://support.google.com/googleplay/android-developer/answer/14151465?hl=en)
- New personal accounts must also verify access to a real Android device using the Play Console mobile app — [Play Console help, search summary](https://support.google.com/googleplay/android-developer/answer/6112435?hl=en)

**Google AI Studio "personal library" apps (new, beta)**
- Apps made in Google AI Studio can be installed privately through Play by their creator, with rollout starting October 2026. Only the creator can install them; family sharing is "coming soon". SMS permission is blocked — [Google Play Help, search summary](https://support.google.com/googleplay/answer/18936837?hl=en); [Play Console Help, search summary](https://support.google.com/googleplay/android-developer/answer/18765789)

### Inferences
- Recommended path:
  1. **Now:** Android Studio over USB. Free, no account.
  2. **Once used daily:** Play internal testing, for automatic updates, or a limited distribution account for free APK sharing.
  3. **Workers later:** the same internal testing track, up to 100 people. Production, and therefore the 12-tester rule, is needed only for a public listing.
- Create one release signing key at the start, back it up in two places, and use it for every install. Android refuses an update signed with a different key, and the uninstall needed to switch would erase the data.
- Debug builds from another computer normally use a different key, so avoid storing real business data under a debug build.
- Because this app supports a paid service, the "no commercial intent" wording makes limited distribution uncertain. A $25 account avoids the question.

### Gaps
- No United States date for sideload enforcement has been published; only "over several months" after January 2027.
- Whether an owner's internal business tool counts as "commercial intent" is not stated.
- Whether already-installed unregistered apps keep running was not stated outright. The FAQ addresses only installs and updates.
- Google's exact current internal-testing review and expiry rules could not be opened.

## 5. What Play policies apply to location, SMS and target SDK?

### Takeaway
These policies bind only if the app goes through Google Play. Avoid SMS permissions and background location entirely, target API 36 now, and plan for a precise-location declaration enforced from 27 January 2027 and API 37 by August 2027.

### Cited Findings

**Target SDK**
- Since 31 August 2026, new apps and updates must target Android 16 (API 36). Extensions ran to 1 November 2026 — [Target SDK requirement](https://developer.android.com/google/play/requirements/target-sdk)
- Existing apps must target API 35+ to stay available to new users on newer Android versions — [Target SDK requirement](https://developer.android.com/google/play/requirements/target-sdk)
- Permanently private apps restricted to one organization are exempt — [Target SDK requirement](https://developer.android.com/google/play/requirements/target-sdk)
- API 37 becomes mandatory for new apps and updates in August 2027 — [Android Developers blog, search summary](https://developer.android.com/blog/posts/prepare-your-app-for-the-resizability-and-orientation-changes-in-android-17)

**Precise location (new)**
- From **27 January 2027**, Play begins enforcement against apps that use `ACCESS_FINE_LOCATION` without a Play Console declaration — [Google Play community post, search summary](https://support.google.com/googleplay/android-developer/thread/479832550/mandatory-steps-for-location-permission-policy-compliance-by-january-27-2027?hl=en)
- Apps targeting Android 17+ must use the system location button for one-time precise location. Persistent features such as turn-by-turn navigation may keep standard fine location if justified — [Minimum scope help page, search summary](https://support.google.com/googleplay/android-developer/answer/17033915?hl=en)
- Google describes the late-January date as anticipated and still open to adjustment, and offers 60-day self-extensions — [Minimum scope help page, search summary](https://support.google.com/googleplay/android-developer/answer/17033915?hl=en)

**Foreground-service location**
- Allowed only when it continues a user-initiated action and stops once that action ends. Use equivalent to background location falls under the background rules — [Background location help page, search summary](https://support.google.com/googleplay/android-developer/answer/9799150?hl=en)
- Geofencing is being removed as an approved foreground-service use; Google points to the Geofence API — [October 2026 policy announcement, search summary](https://support.google.com/googleplay/android-developer/answer/18100766?hl=en)
- Apps targeting Android 14+ must declare their foreground service types in Play Console — [Foreground service types](https://developer.android.com/develop/background-work/services/fgs/service-types)

**Background location**
- Needs approval: one declared core feature, a short video (30 seconds or less recommended), and an in-app disclosure that uses the word "location" and says it is used in the background or when the app is closed — [Background location help page, search summary](https://support.google.com/googleplay/android-developer/answer/9799150?hl=en)

**SMS**
- SMS permissions are limited to the default SMS, Phone or Assistant handler, with narrow exceptions reviewed by form. Other apps may not even declare them in the manifest — [SMS and Call Log policy, search summary](https://support.google.com/googleplay/android-developer/answer/10208820?hl=en&visit_id=637628307902777086-798137722&rd=1)

### Inferences
- Opening the user's messaging app with a draft needs no SMS permission, so it avoids this policy.
- Automatic arrival detection with the Geofence API needs background location and its Play review. Checking distance to the next stop inside the active-route service avoids that, provided the service exists for navigation rather than geofencing alone.
- If the app never tracks location itself (hands off to Google Maps), it may need no location permission, and none of the location declarations.
- Target API 36 for the first build, and test on Android 17, since its audio rule applies regardless of target.

### Gaps
- Whether location and foreground-service declarations are enforced on an internal-testing-only app was not confirmed.
- Sources differ on when the precise-location form opened: "December 2026" versus "already open".

## 6. How should a user-entered API key be stored, given EncryptedSharedPreferences' status?

### Takeaway
Do not start with `EncryptedSharedPreferences`: it is deprecated. Encrypt the key with a non-exportable Android Keystore key and store only the encrypted text, most simply with DataStore 1.3.0's new `datastore-tink` module. Exclude it from backup and let the user re-enter the key on a new phone.

### Cited Findings
- All `security-crypto` APIs were deprecated "in favour of existing platform APIs and direct use of Android Keystore". The final 1.1.0 release was on 30 July 2025, with nothing newer listed as of December 2026 — [AndroidX Security releases](https://developer.android.com/jetpack/androidx/releases/security)
- The class reference says to use plain `SharedPreferences` instead. It warns that the encrypted file should not be auto-backed up, because the decryption key is likely gone after a restore — [EncryptedSharedPreferences](https://developer.android.com/reference/androidx/security/crypto/EncryptedSharedPreferences)
- Android Keystore keys never enter the app's process and can be bound to secure hardware, so they are hard to extract. An attacker who compromises the app or OS may still be able to *use* them — [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
- StrongBox is not necessary for most apps — [Android Keystore](https://developer.android.com/privacy-and-security/keystore)
- DataStore 1.3.0 (stable) adds `datastore-tink`, whose `AeadSerializer` encrypts stored data. Google's sample uses an AES256-GCM key set protected by an Android Keystore master key — [DataStore releases](https://developer.android.com/jetpack/androidx/releases/datastore)
- Internal storage is already private to the app and encrypted on Android 10+ — [App-specific storage](https://developer.android.com/training/data-storage/app-specific)
- For credentials that should survive a phone change, Google suggests Block Store rather than preferences or files — [Auto Backup](https://developer.android.com/identity/data/autobackup)

### Inferences
- For a single owner's routing key, private app storage is already reasonable protection. Keystore encryption adds defense against copied files and backups at low cost.
- Exclude both the encrypted DataStore file and Tink's `keyset_prefs` file from cloud backup *and* device transfer. Handle decryption failure by asking for the key again, not by crashing.
- Never put the key in source code, the APK, logs or crash reports. Mask it on screen.
- When workers join, move the key to a small server so it is not copied to every phone.

### Gaps
- No Google page was found that prescribes one pattern specifically for user-entered third-party API keys; the recommendation combines the deprecation note, Keystore guidance and DataStore release notes.
