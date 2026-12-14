# Play Store Deployment Checklist (`com.faisal.notes`)

Follow these steps to publish Notes to Google Play:

## 1. Create a Dedicated Firebase Project (for Google Sign-In & Sync)
1. Go to [Firebase Console](https://console.firebase.google.com/) and create a **new** project for Notes (do **not** reuse any private project).
2. Add an Android app with package name **`com.faisal.notes`**.
3. Enable **Authentication → Sign-in method → Google** and enter a support email.
4. Create a **Cloud Firestore** database (Standard edition) and deploy the rules and indexes from this repository:
   ```bash
   npx -y firebase-tools@latest deploy --only firestore:rules,firestore:indexes
   ```
5. Download `google-services.json` and place it at `app/google-services.json` (gitignored).
   Confirm it includes an `oauth_client` entry with `"client_type": 3` (Web Client ID).

## 2. Generate Your Upload Keystore & Build Signed AAB
1. Generate a secure upload keystore (keep an offline backup!):
   ```powershell
   .\scripts\generate_upload_keystore.ps1 -OutputPath upload-keystore.jks
   ```
2. Copy `keystore.properties.example` to `keystore.properties` (gitignored) and fill in your passwords/alias.
3. Add the **SHA-1 and SHA-256** fingerprints of your **upload key** in Firebase Console → Project Settings → Android app.
4. Build the Play App Bundle (`.aab`):
   ```powershell
   .\gradlew.bat clean :app:testDebugUnitTest :app:lintRelease :app:bundleRelease
   ```
   Output bundle: `app/build/outputs/bundle/release/app-release.aab`

## 3. Configure Google Play Console
1. Create a new app in [Google Play Console](https://play.google.com/console):
   - Default language: English
   - App name: `Notes`
   - Free / App
2. Enable **Play App Signing** (recommended / required for new apps).
3. **Important for Google Sign-In:** After uploading your first bundle to Internal Testing, copy the **App signing key certificate SHA-1 & SHA-256** from Play Console → *Test and release → App integrity → App signing* and add **both** to Firebase Console → Project Settings → Android app. (Without this, Google Sign-In fails on Play-installed builds!)
4. Privacy Policy & Account Deletion URLs (already created in `docs/index.html` and hosted via GitHub Pages):
   - Privacy Policy URL: `https://faisal9645.github.io/notesapp/`
   - Account Deletion URL: `https://faisal9645.github.io/notesapp/#account-deletion`
   *(In-app deletion is implemented under **Settings → Delete Account & Cloud Data**.)*
5. Fill out **Data safety**, **Content rating**, **Target audience**, **App access** (note that offline access needs no login), and **Permissions** (no restricted `USE_EXACT_ALARM` permission is declared).
6. Upload graphic assets (ready in `store/assets/`):
   - App icon (`512 × 512 px` PNG): `store/assets/app_icon_512.png`
   - Feature graphic (`1024 × 500 px` PNG): `store/assets/feature_graphic_1024x500.png`
   - Phone screenshots: 2–8 screenshots (`16:9` or `9:16`, min 1080 px) captured from a real device or emulator showing Notes Grid/List, Editor with Markdown preview, Dark/AMOLED theme, and Settings.
7. Check Play Console's latest **targetSdk** requirement when publishing (this project ships with `compileSdk = 35` / `targetSdk = 35` to match SDK 35; bump to 36 when SDK 36 is installed if required by Play Console at submission time).
8. Roll out: **Internal testing → Closed testing (12+ testers for 14 days for new personal accounts) → Production**.
