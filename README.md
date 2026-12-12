# Tasbeeh Counter

A lightweight, offline digital tasbeeh (dhikr counter) for Android. Built with
Kotlin, native XML layouts, Material 3 and SharedPreferences only.

## Features

- Large circular tap counter, increments by one on every tap
- Five predefined dhikr options: SubhanAllah, Alhamdulillah, Allahu Akbar,
  Astaghfirullah, Durood Sharif
- Current dhikr shown in the header card with Arabic script
- Reset button with a confirmation dialog
- Count and selected dhikr saved automatically in SharedPreferences and restored
  on every launch
- Elegant green, cream and gold Islamic-inspired design with Amiri typography
- Branded emerald-and-gold launch splash, including the Android 12+ system splash
- Responsive layout for small phones, modern phones, tablets and landscape

No accounts, no ads, no analytics, no network access, no database, no
permissions.

## Tech stack

| Item | Value |
| --- | --- |
| Language | Kotlin 2.2.20 |
| UI | Native XML layouts + Material 3 components |
| Architecture | ViewModel + StateFlow + repository abstraction |
| Persistence | Android SharedPreferences only |
| Min SDK | 26 (Android 8.0) |
| Target / compile SDK | 36 (Android 16) |
| Build | Gradle 8.13, Android Gradle Plugin 8.13.1, JDK 17 bytecode |
| App ID | `com.tasbeeh.counter` |

Target SDK 36 follows the Google Play requirement for new apps and app updates
in 2026. Min SDK 26 covers adaptive launcher icons and roughly 98% of active
devices while keeping the codebase modern.

## Project structure

```
app/src/main/java/com/tasbeeh/counter/
  MainActivity.kt              Screen wiring, dialogs, animations, insets
  data/Dhikr.kt                Fixed dhikr list (stable storage keys)
  data/TasbeehRepository.kt    Persistence contract
  data/TasbeehPreferences.kt   SharedPreferences implementation
  ui/TasbeehViewModel.kt       State + save-on-change logic

app/src/main/res/
  layout/activity_main.xml     Responsive single-screen UI
  values/                      Colors, theme, styles, strings, dimens
  font/                        Amiri Regular/Bold (SIL OFL)
  drawable/                    Gradients, ornament, icons
  mipmap-*/                    Launcher icons + adaptive icon

app/src/test/                  JVM and Robolectric tests
store/play-store-icon-512.png  512x512 Play Console icon
store/tasbeeh-logo-512.png     512x512 opaque brand logo
store/tasbeeh-feature-graphic-1024x500.png  Play feature graphic
licenses/OFL-Amiri.txt         Font license
```

## Build

Open the project folder in Android Studio and let Gradle sync, or use a
terminal:

```bash
./gradlew :app:assembleDebug
./gradlew :app:installDebug      # requires a connected device/emulator
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

## Tests

```bash
./gradlew :app:testDebugUnitTest
```

Covered by automated tests:

- Counter increments, persistence and upper-bound handling
- Reset dialog: cancel keeps the count, confirm resets to zero and persists
- Dhikr picker: five options, selected value is saved and displayed
- Saved count and dhikr restored after relaunch
- SharedPreferences defaults, unknown dhikr fallback, corrupt negative count
- Layout fit on 320x480, 411x891, 800x1280 and 800x360 configurations
  (no horizontal overflow, no card/counter/reset overlap)
- Layout renders to PNG in `app/build/reports/screenshots/` for visual review

These are JVM/Robolectric tests. The project was compiled and linted on this
machine; install it on a physical device or emulator for final touch-feel,
TalkBack and OEM launcher checks.

## Release build (AAB)

The release build enables R8 minification and resource shrinking. Signing is
configured only when a `keystore.properties` file exists, so no secrets are
committed.

1. Generate your own upload keystore (keep it backed up; never commit it):

   ```bash
   keytool -genkeypair -v -keystore upload-keystore.jks \
     -alias upload -keyalg RSA -keysize 4096 -validity 10000
   ```

2. Copy `keystore.properties.example` to `keystore.properties` and fill in the
   store path, passwords and alias. `keystore.properties` and `*.jks` are
   already ignored by Git.

3. Build the bundle:

   ```bash
   ./gradlew :app:bundleRelease
   ```

   Output: `app/build/outputs/bundle/release/app-release.aab`

Without `keystore.properties`, `bundleRelease` still compiles and produces an
unsigned bundle for inspection; sign it before uploading to Play Console.

Before the first upload, change `applicationId` in `app/build.gradle.kts` if
`com.tasbeeh.counter` is already taken, then verify the app in a clean install.

## Privacy and Play Console

The app collects nothing and requests no permissions. All data stays in the
app's private SharedPreferences. See [PRIVACY.md](PRIVACY.md) for a policy
template and Data Safety answers. Google Play approval is never guaranteed;
complete the Data Safety form and policy checks yourself before publishing.

## Design notes

- Palette: deep emerald `#0B4F35`, gold `#C9A45C`, cream `#FFFEFB`
- Amiri (SIL Open Font License) for headings, dhikr and counter digits
- Circular counter uses a radial green gradient, fine gold ring and inner ring
- Subtle tap-scale and count pop animations; no vibration or sound
- Edge-to-edge layout with system bar inset handling
- TalkBack: counter is exposed as a button with a live count description

## License

App source: add your preferred license before publishing. The bundled Amiri
fonts are licensed under the SIL Open Font License 1.1
(`licenses/OFL-Amiri.txt`).
