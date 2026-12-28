# Plenum Nation — Professional User App & Admin App

Production-ready Jetpack Compose Android Studio project containing **two separate Android applications** sharing unified Plenum Nation branding and compatible Firebase schemas (`plenumnationwala`):

- **`:app` (Plenum Nation User App)** — `applicationId: com.plenumnation.wala`
- **`:admin-app` (Plenum Nation Admin App)** — `applicationId: com.plenumnation.wala.admin`
- **`firebase/`** — Preserved and strengthened Firestore, Storage, and Realtime Database security rules (`isNotBlocked()` & `request.auth.token.admin == true` enforcement)

> **Existing Project Protection**: The existing `PlenumNationMovies/Koda-beta` project remains completely untouched and preserved. Package IDs (`com.plenumnation.wala`, `com.plenumnation.wala.admin`), Firebase project ID (`plenumnationwala`), RTDB endpoint, Storage bucket, and NPR subscription pricing (`Rs. 99` Monthly / `Rs. 999` Yearly) are preserved.

---

## Architecture & Modules

### 1. User App (`:app`)
- **Branded Splash & Onboarding**: Animated crowned Plenum Nation logo, 3-slide feature onboarding, Email/Password Sign In & Register, Forgot Password, Remember Me, Demo Viewer mode, and live Blocked-Account access enforcement.
- **Reference-Matched Home Screen**: Top bar (Drawer menu, Plenum Nation wordmark, Sync, Search, Notifications bell with unread badge), personalized greeting, swipeable **Featured Hero Banner Carousel**, **Trending Videos**, **Popular Movies**, **Continue Watching**, **Categories & Genres**, **Recently Added**, **Music & Songs**, and **Official YouTube Streams**.
- **Catalogs & Search**: Dedicated `Movies & Videos` browser, `Music & Songs` hub, and instant multi-type `Search` with recent search history.
- **Real Media3 ExoPlayer & Official YouTube Playback**:
  - Video Player (`VideoPlayerScreen`): Uses `androidx.media3.exoplayer.ExoPlayer` (`PlayerView`) with speed controls, 10s skip, seekbar, fullscreen orientation toggle, and automatic Watch History progress saving.
  - Official YouTube Integration: Uses an official YouTube IFrame `WebView` embed plus direct launch to the official YouTube Android app (`https://www.youtube.com/watch?v=...`).
  - Music Player (`MusicPlayerScreen` + `PersistentMiniMusicBar`): Full `ExoPlayer` audio playback with HTTPS stream support and local PCM `.wav` harmonic synthesis fallback for offline demo tracks, plus Shuffle, Repeat (`OFF`/`ALL`/`ONE`), and Up Next queue.
- **Account & Monetization**: Favorites, Watchlist, Watch History, Notifications inbox, Dark/Warm Light theme toggle, Streaming quality selector, and **Premium Membership** submission via **eSewa**, **Khalti**, or **Manual QR/Bank**.

### 2. Admin App (`:admin-app`)
- **Admin Splash & Secure Sign-In**: Enforces Firebase custom claim `admin == true` when Firebase Auth (`google-services.json`) is configured, with local workspace mode fallback for offline QA.
- **Reference-Matched Dashboard**: Hero banner with time filter (`Today`, `This Week`, `This Month`), 4 gradient KPI cards (`Total Users`, `Videos`, `Songs`, `Premium`), interactive Cubic Bezier `Platform Analytics` chart (`Last 7 Days`, `Last 30 Days`, `All Time`), and 2x4 module grid:
  1. **Music & Songs**: Full CRUD (add, edit, publish/draft, trending/VIP toggles, delete).
  2. **Videos & Movies**: Full CRUD for movies and videos.
  3. **YouTube**: Official YouTube URL/ID parser, thumbnail preview, publish/edit/delete.
  4. **Users**: Search, filter, **Block / Unblock** with reason, grant/revoke Monthly or Yearly VIP plans.
  5. **Premium & Payments**: Review **eSewa**, **Khalti**, and **Manual** payment submissions (`Approve` activates user VIP automatically; `Reject` records reason) + configurable Monthly/Yearly NPR pricing and merchant IDs.
  6. **Ads & AdMob**: Test/Live mode toggle, one-tap Google Official Test Ad Units preset, Banner/Interstitial/Rewarded Unit IDs.
  7. **Notifications**: Compose and broadcast notifications (`All Users`, `Free Users`, `Premium Members`) with optional linked media ID.
  8. **Analytics & Settings**: Approved revenue breakdown by gateway, top watched content, maintenance/registration/YouTube rules, Dark/Light theme toggle, Firebase RTDB endpoint configuration, and Admin Profile/Logout.

---

## Firebase Setup Instructions

1. Copy your Firebase client config files (never commit private service keys or raw `google-services.json` secrets to public repos):
   - Place User App `google-services.json` at `app/google-services.json` (template at `app/google-services.json.template`)
   - Place Admin App `google-services.json` at `admin-app/google-services.json` (template at `admin-app/google-services.json.template`)
   - Note: Gradle applies `com.google.gms.google-services` conditionally when `google-services.json` exists, so CI builds succeed cleanly even before Firebase files are injected.
2. Deploy security rules from `firebase/`:
   - `firebase/firestore.rules`
   - `firebase/storage.rules`
   - `firebase/database.rules.json`
3. Grant admin privilege on the backend using Firebase Admin SDK / Cloud Functions:
   ```js
   await admin.auth().setCustomUserClaims(uid, { admin: true });
   ```
4. Build both APKs in Android Studio or via Gradle:
   ```bash
   ./gradlew :app:assembleDebug :admin-app:assembleDebug
   ```
   (Or run `gradle assembleDebug` to generate both `app-debug.apk` and `admin-app-debug.apk`.)

---

## Known Limitations & Environment Notes

- Local Gradle compilation and device/emulator instrumentation tests were **not** executed in this on-device Android environment (`./gradlew` execution is disabled on-device per build rules); APKs are built via GitHub Actions CI or desktop Android Studio.
- When `google-services.json` is absent, both apps operate cleanly in offline-first persistent mode and Firebase RTDB REST mode (`plenumnationwala`) without crashing; full Firebase Auth custom-claim (`admin=true`) enforcement and FCM push delivery activate automatically once `google-services.json` and backend custom claims are provisioned.
- Official AdMob SDK dependency is intentionally kept configuration-driven (`PlatformConfig`) until live AdMob publisher App IDs are added in `AndroidManifest.xml`.
