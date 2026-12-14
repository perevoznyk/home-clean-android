# Home Clean

Android app (Kotlin, Jetpack Compose, Room, WorkManager) for planning recurring home cleaning and maintenance.
Package: `eu.belgium.perevoznyk.home.clean`

## Build
1. Open the `HomeClean` folder in Android Studio (latest stable, with Android 17 / API 37 SDK installed).
2. Let Gradle sync. `gradle/wrapper/gradle-wrapper.properties` points to Gradle 9.1.0, which Android Studio downloads by itself.
   To create the `gradlew` scripts for command-line builds run once: `gradle wrapper --gradle-version 9.1.0`.
3. Run the `app` configuration.

If sync complains about a plugin version, adjust the versions in the root `build.gradle.kts`
(AGP, Kotlin, KSP and Room must match your Android Studio release).

## Notes
- Reminders are checked every 15 minutes (Android's minimum for background work), so a notification can arrive up to ~15 minutes after the chosen time.
- `store/ic_launcher_512.png` is the 512x512 icon for the Play Store listing.
