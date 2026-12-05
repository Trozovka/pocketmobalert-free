# PocketMOBAlert

**Man-overboard alarm for two phones.** When a crew member must go out on an exposed deck, he takes one phone and you keep the other. If he goes into the water, his phone goes with him, the signal between the two phones is lost, and your phone sounds a loud alarm at once. It saves the time, and the position if the phone has one.

**Why it matters.** A man overboard is often not seen. The minutes before someone notices decide whether he is found. This raises the alarm in seconds. It works by Bluetooth only: no internet, no SIM. Steel between the two phones shortens the range, so test it on your ship first.

One app, open source (GPLv3). Free with the full alarm for up to 2 paired crew phones. A one-time Pro unlock inside the app gives unlimited paired crew, the full alert history and a MOB waypoint sent to OpenCPN.

A man-overboard alarm that uses the crew's own phones. No extra hardware, no internet: two or more phones on
the same boat watch each other over Bluetooth.

**Crew mode** sends a small Bluetooth signal in the background. **Watch mode** listens for the paired crew
phones and sounds a loud alarm as soon as one goes out of range. Every phone can run both modes at once, so the
crew protect each other; no single "captain's phone" is needed.

**In one minute:** you need one buddy and two phones. Your buddy going out on deck puts their phone on
**Crew Mode**; you stay on watch with your phone on **Watch Mode**. If your buddy falls in the water, their
phone's signal is lost and **your phone sounds the alarm** right away, saving the time and position. Switch
roles and they watch you.

**Range:** works best when you and your buddy work close together, within about 10-30 m (less behind steel).
Steel decks and walls block Bluetooth, so walk around your ship once to test it.

**Compared with a PLB.** A phone is bigger and less waterproof than a PLB, and it only works if the person is carrying it.
A PLB costs USD 250-600 per person; with this app, protecting one more crew member costs nothing, because
everyone already has a phone.

**The alarm never needs internet.** Detection and alarm run only over Bluetooth, so having no signal on deck
makes no difference. The Google Play build asks for internet permission only so that Google Play can handle the
Pro purchase. The direct-download build does not ask for internet permission at all.

Made by **John Winsome Munar**, Master Mariner ([captainmunar.com](https://captainmunar.com) · [GitHub](https://github.com/Trozovka)).

Keywords: man overboard, MOB alarm, crew overboard, Bluetooth, BLE, safety, PLB alternative, offline, Android, boat, ship, seafarers, open source, GPLv3.

---

## For seafarers

### Screenshots

| Crew Mode | Watch Mode |
|---|---|
| ![Crew Mode](screenshots/01_crew_mode.png) | ![Watch Mode](screenshots/02_watch_mode.png) |

### What it does

- **Crew mode:** sends the Bluetooth signal with the screen off (tested over 65 seconds screen-off on real phones).
- **Watch mode:** listens all the time. Pairing is simple: bring the phone close and give it a name
  ("Chief Engineer", "Skipper").
- A two-step check (about 8 seconds at worst) tells a real man-overboard apart from a normal short loss of
  signal (someone going below deck), without delaying a real alarm.
- Alarm at full volume with vibration, even on silent or Do Not Disturb, and passed on to every other watching
  phone on board.
- Saves the GPS position and time the moment the alarm goes off.
- Free, with no time limit: the full alarm, for up to 2 paired crew phones, with the latest alert saved.
- Pro unlock (one-time, inside the app): unlimited paired crew phones, the full alert history, and an optional
  "MOB" waypoint sent to OpenCPN on the same local network.

The alarm itself is never locked. Free and Pro sound the same alarm.

### Get the app

- **Google Play:** the app is in closed testing now and opens to everyone when Google approves it. The link will be put here and on [captainmunar.com](https://captainmunar.com).
- **Direct download, for phones without Google Play:** the APK is on
  **[GitHub Releases](https://github.com/Trozovka/pocketmobalert-free/releases)**, also reached from
  [captainmunar.com](https://captainmunar.com). Android asks you to allow installs from this source the first
  time. That is normal for a download outside Google Play. The Pro unlock is bought through Google Play, so the
  direct download has the free features: the full alarm for up to 2 paired crew phones, with the latest alert saved.

After installing, allow Bluetooth, location and notifications, and allow the battery exemption when asked.

Questions or a fault to report: hello@captainmunar.com.

### How to use it: run both modes on every phone

Crew mode and Watch mode work separately and can run together. For two or more people to protect each other,
**every phone should run both modes**: each phone sends its own signal *and* watches for the others. If one
phone only sends and another only watches, only the sending person is protected.

1. On each phone, start **Crew mode**.
2. On each phone, open **Watch mode**, bring the other phones close one by one and name them.
3. Keep the phones with the crew. If one goes out of range, the watching phones sound the alarm.

### Privacy

No account, no adverts, no tracking. Everything stays on the phone. The full text is in
[docs/privacy-policy.html](docs/privacy-policy.html).

---

## For developers

### Technical details

- Crew mode = BLE peripheral advertising with a stable per-install identifier; survives Doze once the
  battery-optimization exemption is granted.
- Watch mode = continuous BLE scanning with a two-phase separation check (worst case about 8 s).
- Alarm on the alarm audio stream (bypasses silent/DND) and relayed to every paired Watch device.
- Free limits: 2 paired crew devices, alert log narrowed to the latest entry, no OpenCPN waypoint. The core
  alarm loop is never gated.

### Tech stack

- Kotlin + Jetpack Compose, MVVM.
- Three Gradle modules: `:core` (BLE beacon/scan services, pairing, alarm, SQLite alert log via Room,
  entitlement logic and all screens), `:play` (the Google Play build, with the Pro unlock through Google Play
  Billing) and `:app` (the direct-download build, without billing). Internal package names still say `lite`;
  they are kept so existing installs keep updating.
- The foreground-service/wake-lock/battery-exemption pattern comes from
  [android-toolkit-for-seafarer-apps](https://github.com/Trozovka/android-toolkit-for-seafarer-apps) as a git
  submodule.
- minSdk 26 (Android 8.0).
- Not a fork: written from scratch. No open-source project did phone-to-phone BLE beacon + watch/alarm for MOB
  safety; the closest were generic BLE proximity libraries, none maritime and none with multi-device alarm relay.

### Build from source

Requires JDK 17 and the Android SDK (platforms 34 and 36). The Gradle wrapper handles the rest.

```bash
git clone --recurse-submodules https://github.com/Trozovka/pocketmobalert-free.git
cd pocketmobalert-free
export ANDROID_HOME=~/android-sdk   # wherever your SDK lives
./gradlew test                 # run the unit tests
./gradlew :play:assembleDebug  # the Google Play build, play/build/outputs/apk/debug/
./gradlew :app:assembleDebug   # the direct-download build, app/build/outputs/apk/debug/
```

Install the APK on an Android phone (sideload). A build you make yourself is signed with your own key, so
Google Play Billing will not answer it and Pro cannot be bought in it; see the licence note below.

## Licence

GNU General Public License, version 3. See [LICENSE](LICENSE) for the full text.

```
Copyright (c) 2026 John Winsome Munar
```

In plain words: you may read, build, change and share this code. If you pass on or publish a changed version,
you must publish your source code under the same licence and keep the copyright notice above.

Versions released before 6 December 2026 were under the MIT licence, and those copies stay under it.

**Name and icon.** The licence covers the code. The name "PocketMOBAlert" and the app icon are not part of it.
A changed version must use its own name and its own icon, so users can tell it from the original.

<sub>Note: An extra help. It does not replace a lifejacket, a PLB or AIS-MOB beacon, or the ship's man-overboard procedure.</sub>
