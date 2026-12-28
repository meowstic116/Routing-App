# Phone test (build step 0)

A small throwaway app that answers one question: can our app reopen itself over
Google Maps when the driver arrives, on a real phone?

## Install
1. Open `app-debug.apk` on the phone and allow installing from that source.
2. Open **Route Phone Test** and tap each "Allow" button. Leave battery alone at first.
3. If "Display over other apps" is greyed out: Settings > Apps > Route Phone Test >
   three-dot menu > **Allow restricted settings**, then try again.
4. On Samsung, Auto Blocker may stop the install; turn it off while installing.

## Test
1. Add 2-3 nearby stops, tap **Start route**, and drive with Google Maps.
2. Park and leave the phone alone. The report should open about 10 seconds later.
3. Save the report. Google Maps should start directions to the next stop.
4. Try one leg with the screen locked, and one where you stop at a light near the stop.
5. Tap **Share log** and send it back.

Go if every arrival reopens the app or shows the notification, with no false arrivals.

## Arrival rule
Within 75 m, slower than 1.5 m/s, for 8 seconds (`ArrivalDetector.kt`).

## Build
Needs JDK 17+ and the Android SDK (platform 36): `./gradlew testDebugUnitTest assembleDebug`

Checked on an Android 14 emulator with a stand-in for Google Maps, not on a real phone.
