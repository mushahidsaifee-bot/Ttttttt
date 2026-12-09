# Masjid-e-Ahlebaith (GAZI) — Firebase Setup & Google Play Release Guide

## 1. Provisioned Firebase Environment
- **Android Package (`applicationId`)**: `com.aistudio.masjidahlebaith.mzkqrw`
- **Firebase Project ID**: `gen-lang-client-0844148334`
- **Firestore Database ID**: `ai-studio-android-3eec967e-4975-4e51-9d46-ed5e2311967f`
- **Cloud Firestore Rules**: `/firestore.rules` (deployed & tested with 6/6 emulator tests passing in `/firestore.test.js`)
- **Cloud Firestore Indexes**: `/firestore.indexes.json`

## 2. Firebase Console & Auth Setup
1. Open [Firebase Console](https://console.firebase.google.com/project/gen-lang-client-0844148334) → **Authentication** → **Sign-in method** → enable **Google** (and optionally **Email/Password** for web admin sign-in).
2. Add your **release SHA-1 and SHA-256** fingerprints under **Project Settings → Your Apps → Android app (`com.aistudio.masjidahlebaith.mzkqrw`)** before publishing to Google Play.
3. Add a **Web App** in **Project Settings → Your Apps** to get the Web `apiKey` and `appId` for `/admin.html`.
4. To grant additional admins access to `/admin.html`:
   - Sign in with the primary admin account (`mushahidsaifee@gmail.com`) and open Section **2. User Management → Admin Allowlist** in `/admin.html`, OR add a document `/admins/{uid}` directly in Firestore.

## 3. Hosting `/admin.html` & Initial Sample Data
- `/admin.html` is a single self-contained HTML file with no build step required. Open it locally over a static server or host it on **Firebase Hosting**.
- After signing in, click **Seed Initial Sample Mosque Data** on the Overview tab to populate initial prayer timings (`Asia/Kolkata`), GAZI organisation details, UPI settings (`ahelesunnatwal@ucobank`), the 3 main mosques, and private recipient contacts (`Maulana`, `Mouzene`, `Trust Member`).

## 4. Cloud Functions & FCM Push Notifications (`/functions/index.js`)
When a notification document is created in `/notifications/{id}` from `/admin.html`, the Cloud Function `dispatchMasjidNotification` automatically resolves matching user `fcmToken` values (filtering `notificationsEnabled == true` and `accountStatus == "active"`), sends FCM notifications in chunks of 500, and updates `deliveryStatus` to `sent` (or `failed`).

Deploy Cloud Functions & indexes from project root:
```bash
cd functions && npm install && cd ..
firebase deploy --only functions,firestore:indexes --project gen-lang-client-0844148334
```
*(Requires Firebase Blaze plan for Cloud Functions deployment; the Android app and `/admin.html` work completely on the Spark free tier even before deploying Cloud Functions.)*

## 5. Optional Configuration
- **Google Maps SDK Key**: Add `MAPS_API_KEY=<your_key>` in the **AI Studio Secrets** panel. If unset, the Contact Us screen gracefully displays a fallback location card with working Google Maps & Directions intents.
- **Custom Adhan Recitation Audio**: Replace `/app/src/main/res/raw/adhan_1.ogg` through `adhan_5.ogg` with full high-quality Adhan recitations before building your release AAB.

## 6. Google Play Store Release Checklist
- **Light Theme Only**: Confirmed — dark mode and system theme overrides are disabled (`android:forceDarkAllowed="false"` + `lightColorScheme`).
- **Permissions**: Minimal least-privilege permissions (`INTERNET`, `ACCESS_NETWORK_STATE`, `POST_NOTIFICATIONS` requested at runtime on Android 13+ only when notifications are enabled). No broad storage permissions (`MediaStore` on Android 10+ and photo intents avoided).
- **Privacy & Account Deletion**: Users can update their profile and permanently delete their account and inquiries directly inside **Settings → Delete Account**.
- **Generate Signed Android App Bundle (AAB)**:
  1. Export project from AI Studio or configure release signing keystore environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_PASSWORD`).
  2. Run `./gradlew :app:bundleRelease` to produce `/app/build/outputs/bundle/release/app-release.aab`.
  3. Complete Google Play Console **Data Safety** (Account info: Name, Email, User ID, optional Device FCM token; Account deletion supported in-app) and upload the `.aab` to Internal/Closed Testing before Production rollout.
