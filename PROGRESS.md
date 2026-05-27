# Development log

Phase-by-phase notes for the German Practice app. See README.md for the overview.

## Phase checklist

- [x] Phase 1 — Speech to screen (RECORD_AUDIO permission, SpeechRecognizer, Listen button + live text)
- [ ] Phase 2 — Detection + translation (ML Kit Language ID + Translation, DE↔EN, model download)
- [ ] Phase 3 — Logging (Room: original/translation/language/timestamp, scrollable history screen)
- [ ] Phase 4 — Polish (UI, listening indicator, edge cases, delete-entry)
- [ ] Phase 5 — Continuous listening (Foreground Service + notification, recognizer loop)

## Log

### Phase 1 — Speech to screen
Files:
- `app/src/main/AndroidManifest.xml` — RECORD_AUDIO permission.
- `app/src/main/java/com/example/germanpractice/speech/SpeechRecognizerManager.kt` — wraps `SpeechRecognizer` + `RecognitionListener`.
- `app/src/main/java/com/example/germanpractice/ui/ListenViewModel.kt` — holds UI state (isListening, recognizedText, errorMessage).
- `app/src/main/java/com/example/germanpractice/ui/ListenScreen.kt` — Compose screen, Listen/Stop button, runtime permission request, live text card.
- `app/src/main/java/com/example/germanpractice/MainActivity.kt` — Compose entry point using `GermanPracticeTheme`.

Dependency added (version catalog): `androidx-lifecycle-viewmodel-compose` in `gradle/libs.versions.toml`, referenced as `implementation(libs.androidx.lifecycle.viewmodel.compose)` in `app/build.gradle.kts`.

Notes:
- Emulators usually lack the Google speech recognition service, so live transcription is best verified on a physical device.

## Decisions
- Package `com.example.germanpractice`; Kotlin DSL build files with a version catalog.
- minSdk 26, compileSdk/targetSdk 36.

## Next step
- Verify Phase 1 transcription on a physical device, then begin Phase 2 (language detection + DE↔EN translation).
