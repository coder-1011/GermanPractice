# German Practice

An Android app for practicing German while living in a German-speaking household.

When listening mode is on, the app transcribes speech through the microphone, detects
whether each phrase is German or English, and translates it the other way:

- **German → English**
- **English → German**

The original phrase and its translation are shown together on screen in real time, and
every translated phrase is saved to a persistent local log you can scroll back through.

## Status

Early development, built in phases.

- [x] **Phase 1 — Speech to screen.** Microphone permission handling, `SpeechRecognizer`
      integration, and a minimal screen with a Listen button and live transcription.
- [ ] **Phase 2 — Detection + translation.** On-device language identification and
      German↔English translation (offline), shown alongside the original.
- [ ] **Phase 3 — Logging.** Local database of past entries (text, translation,
      detected language, timestamp) with a scrollable history screen.
- [ ] **Phase 4 — Polish.** UI refinements, clear listening indicator, edge-case
      handling (no speech, permission denied, mic unavailable), delete entries.
- [ ] **Phase 5 — Continuous listening.** Foreground service with a persistent
      notification so listening continues in the background.

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose
- **Speech-to-text:** Android `SpeechRecognizer`
- **Language detection:** ML Kit Language Identification
- **Translation:** ML Kit Translation (on-device, offline)
- **Local storage:** Room
- **Background listening:** Foreground Service (planned)

## Build & run

Open the project in Android Studio, let Gradle sync, then run on a device or emulator.

- `minSdk` 26, `targetSdk` 36
- Speech recognition needs a device with Google's speech services installed
  (standard on physical phones; often missing on emulators).

## Project layout

```
app/src/main/java/com/example/germanpractice/
├─ MainActivity.kt              # Compose entry point
├─ speech/                      # SpeechRecognizer wrapper
├─ ui/                          # Compose screens + view models
└─ ui/theme/                    # Material 3 theme
```

`PROGRESS.md` tracks phase-by-phase development notes.
