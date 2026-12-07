# MsHeadphoneOff 🎧🔊

An Android utility app designed to fix hardware headphone jack issues (such as a stuck physical headphone jack detected state common on older devices like **Redmi Note 4 / MIUI**). MsHeadphoneOff forcefully routes device audio to the internal loudspeaker using advanced reflection APIs, foreground services, and periodic background enforcement.

---

## 🚀 Features

- **Forced Speaker Routing**: Bypasses stuck hardware headphone jack states using internal `AudioManager` reflection (`setWiredHeadsetOn`, `setRouting`, `isSpeakerphoneOn`).
- **Persistent Foreground Service**: Runs as a low-priority foreground service (`SpeakerEnforceService`) to prevent Android OS from killing the routing enforcement loop.
- **Aggressive Enforcement Loop**: Periodically re-applies speaker routing every 500ms to ensure audio never gets hijacked by faulty hardware triggers.
- **Recents Dismissal & Boot Resilience**: Automatically restarts via `AlarmManager` if cleared from recents (MIUI task killer) and restarts automatically on device boot (`BootReceiver`).
- **Built-in Speaker Test**: Includes an audio generator utility (`SpeakerTest`) to instantly verify loudspeaker output.
- **Bengali & English UI**: Clean Material 3 / AppCompat interface with status indicators.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin
- **UI**: Android Views / XML with Material Components
- **Core Components**:
  - `AudioRoutingManager`: Manages audio routing reflection (`AudioManager` reflection methods `setWiredHeadsetOn` and `setRouting`).
  - `SpeakerEnforceService`: Foreground service running continuous enforcement loops.
  - `BootReceiver`: Starts enforcement automatically on device reboot.
  - `AudioDeviceMonitor` / `SpeakerTest`: Monitors audio state and provides test tone generation.

---

## 📱 Supported Devices & Android Versions

- Designed specifically for legacy devices with broken/stuck audio jack hardware (tested on Redmi Note 4 running MIUI).
- Compatible with Android 8.0 (Oreo) up to modern Android versions (with foreground service support).

---

## 🏗️ Building and Running

1. Clone the repository:
   ```bash
   git clone https://github.com/rokib3101/MsHeadphoneOff.git
   ```
2. Open the project in **Android Studio**.
3. Sync Gradle and run the app on your device or emulator (`app:assembleDebug`).

---

## 📄 License

This project is licensed under the MIT License.
