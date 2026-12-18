# Notes

A standalone, fast, privacy-first Android notes app built with **Jetpack Compose**, **Material 3**, **Room**, **Biometric Vault**, **Google Sign-In**, and **Cloud Firestore** sync.

## Features

- **Notes & Checklists** — Rich notes with interactive checklists, progress bars, inline editing, reordering, and auto-move completed items.
- **Markdown Toolbar & Preview** — Quick formatting for bold, italic, headings, bullets, quotes, timestamps, Undo/Redo history, and live Markdown reading mode.
- **Google Sign-In & Real-Time Cloud Sync** — Optional sign-in with Google via Android Credential Manager + Firebase Auth + Firestore (`users/{uid}/notes/{noteId}`) with last-write-wins offline sync and owner-only security rules.
- **100% Offline Guest Mode** — Works completely offline without creating an account.
- **Biometric Vault & App Lock** — Lock individual notes or the whole app using fingerprint, face unlock, or device screen lock.
- **Smart Reminders** — Quick timers, presets, and custom date/time pickers with boot rescheduling and **Snooze 1h** / **Done** notification actions.
- **Archive & 30-Day Trash** — Swipe actions in list view, restore notes from Trash, automatic 30-day purge, and permanent deletion.
- **Tags, Categories, Templates & Search** — Instant search across titles, bodies, checklists, categories, and `#tags` with match highlighting.
- **Premium Themes** — System, Light, Dark, and Pure Black (AMOLED) themes, 6 accent colors, Rounded / Sans / Editorial Serif typography, and compact card mode.
- **Data Ownership & Play Store Compliance** — Verified JSON backup export/import (also compatible with legacy `local-notes-v1` JSON exports), single-note Markdown export, Share-to-Notes intent, in-app Privacy Policy, and **Delete Account & Cloud Data**.

## Tech Stack

- Kotlin 2.2 · Jetpack Compose (BOM 2025.08) · Material 3
- Room 2.7 (SQLite, migrations v1→v4) · Moshi (KSP codegen)
- Firebase Auth · Cloud Firestore · AndroidX Credentials (`googleid`)
- AndroidX Biometric · Coil · Kotlinx Coroutines

## Release bundle

[NotesApp 2.1.1 AAB](releases/NotesApp-v2.1.1-unsigned.aab) (version code 3) includes the Firebase client settings from the published 2.1.0 APK. It is unsigned. Sign it with the existing NotesApp upload key before uploading to Google Play.

## Build Locally

Requirements: **JDK 21** and **Android SDK 36**.

```powershell
# Run unit tests
.\gradlew.bat :app:testDebugUnitTest

# Build debug APK
.\gradlew.bat :app:assembleDebug

# Build release App Bundle (AAB) for Play Store
.\gradlew.bat :app:bundleRelease
```

## Enable Google Sign-In & Cloud Sync

1. Copy `app/google-services.json.example` or download your real `google-services.json` from Firebase Console (package name `com.faisal.notes`) into `app/google-services.json` (gitignored).
2. Enable **Authentication → Google** in Firebase Console and ensure your debug/upload/Play App Signing SHA-1 & SHA-256 fingerprints are registered.
3. Deploy Firestore rules & indexes:
   ```bash
   npx -y firebase-tools@latest deploy --only firestore:rules,firestore:indexes
   ```

The app builds and runs cleanly offline even without `google-services.json`.

## Play Store Deployment

See:
- [store/play_store_checklist.md](store/play_store_checklist.md) — Step-by-step Play Console & Play App Signing guide
- [store/store_listing.md](store/store_listing.md) — Store listing copy, release notes, and Data Safety declarations
- [store/privacy_policy.md](store/privacy_policy.md) — Privacy Policy template ready for hosting
- `scripts/generate_upload_keystore.ps1` — Generate a 4096-bit upload keystore and print SHA-1/SHA-256 fingerprints
