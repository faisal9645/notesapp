# Privacy Policy for Notes

**Last updated:** December 14, 2026  
**App Package:** `com.faisal.notes`  
**Contact:** [GitHub Issues](https://github.com/faisal9645/notesapp/issues)

Notes is built to be private, fast, and local-first. This policy explains what data the app collects, why it is collected, and how you can control or delete it.

## 1. Data Stored Locally on Your Device

When you use Notes offline (without signing in), all notes, checklists, tags, reminders, and app preferences stay strictly on your device in local app storage. We do not receive or transmit this data.

## 2. Optional Google Sign-In & Cloud Sync

If you choose to sign in with Google:
- **Authentication data:** Your Google account name, email address, profile photo URL, and Firebase user ID (`uid`) are processed via **Google Identity / Credential Manager** and **Firebase Authentication** solely to sign you in and isolate your synced data.
- **Synced content:** Your notes, checklists, tags, note colors, archive/trash flags, and reminder timestamps are stored in **Google Cloud Firestore** strictly under your private user path (`users/{uid}/notes/{noteId}`), protected by owner-only Firestore Security Rules.

## 3. Permissions Used

- **Internet / Network State:** Required only for optional Google Sign-In and cloud sync.
- **Notifications (`POST_NOTIFICATIONS`):** Used to display scheduled note reminders you create.
- **Alarms (`SCHEDULE_EXACT_ALARM`):** Optionally used on Android 12+ so reminders fire at the exact minute you select (gracefully falls back to standard reminders if denied).
- **Biometrics (`USE_BIOMETRIC`):** Used solely on-device via Android `BiometricPrompt` to unlock locked notes or App Lock. Biometric data never leaves your device.
- **Boot Completed (`RECEIVE_BOOT_COMPLETED`):** Used to reschedule your pending note reminders after a device restart.
- **Vibrate:** Used for subtle haptic feedback when enabled in Settings.

## 4. Data Sharing & Advertising

- We **do not** sell your personal data.
- We **do not** display ads or integrate third-party advertising SDKs.
- We **do not** use cross-app tracking or behavioral analytics.
- Data is processed only by Google Firebase (Authentication and Cloud Firestore) when you explicitly opt into Google Sign-In.

## 5. Data Retention & Deletion

- **Trash retention:** Notes moved to Trash stay for 30 days and are then automatically purged locally and in the cloud.
- **Export anytime:** You can export your notes as JSON or Markdown inside the app at any time.
- **Delete Account & Cloud Data:** Open **Settings → Delete Account & Cloud Data** inside the app to permanently delete your Firebase Authentication account, user metadata document, and all synced cloud notes. You can also request deletion via [GitHub Issues](https://github.com/faisal9645/notesapp/issues).

## 6. Children's Privacy

Notes does not knowingly collect personal information from children under 13.

## 7. Changes to This Policy

Updates to this policy will be posted alongside new releases of Notes with an updated revision date above.
