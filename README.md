# taskit

App to create any selected text into a task in your calendar app.

TaskIt: Turn Any Text into a Calendar Task

TaskIt lets you create calendar events from any app with just a tap. Select or copy text from messages, emails, or notes — then share it to TaskIt. Instantly, your words become a task, ready to be scheduled in the calendar app of your choice.

⚡ One-Tap Flow: No typing, no clutter — just tap and confirm
🔒 Private & Offline: Works entirely on-device, no internet required
📅 Calendar Freedom: Launches your preferred calendar app for final edits and save
📋 Full Context: Uses your original text as the event title and description
🗓️ Smart Parsing: Automatically detects dates and times from natural language

Whether it’s a reminder, a meeting, or a quick to-do, TaskIt turns intent into action — fast.

---

## Build & Test

All Gradle commands run from the `android/` directory. Release builds require signing credentials configured in `android/key.properties`.

### Prerequisites

- JDK 17
- Android SDK (`compileSdk = 36`, `minSdk = 24`)

### Run Unit Tests

```bash
cd android
./gradlew testDebugUnitTest
```

### Build APK

- **Debug APK**:

  ```bash
  cd android
  ./gradlew assembleDebug
  ```

  Output: `build/app/outputs/apk/debug/taskit-debug.apk`
- **Release APK**:

  ```bash
  cd android
  ./gradlew assembleRelease
  ```

  Output: `build/app/outputs/apk/release/taskit-release.apk`

### Build Android App Bundle (AAB)

- **Debug AAB**:

  ```bash
  cd android
  ./gradlew bundleDebug
  ```
  Output: `build/app/outputs/bundle/debug/app-debug.aab`
- **Release AAB** (for Google Play):

  ```bash
  cd android
  ./gradlew bundleRelease
  ```
  Output: `build/app/outputs/bundle/release/app-release.aab`
