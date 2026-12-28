# ARCHITECTURE_PLAN.md — Plenum Nation User & Admin Platform

## 1. Overview & Project Structure
- **Project Name**: `PLENUMNATIONPROFESSIONALApp`
- **Modules**:
  - `:app` — **Plenum Nation User App** (`applicationId = "com.plenumnation.wala"`, `namespace = "com.plenumnation.wala"`)
  - `:admin-app` — **Plenum Nation Admin App** (`applicationId = "com.plenumnation.wala.admin"`, `namespace = "com.plenumnation.wala.admin"`)
  - `firebase/` — Preserved Firestore & Storage security rules (`firestore.rules`, `storage.rules`) compatible with Koda-beta and `plenumnationwala`.
- **Existing Project Protection**: The existing `PlenumNationMovies/Koda-beta` directory remains untouched; all application IDs, Firebase project identifiers (`plenumnationwala`), RTDB (`https://plenumnationwala-default-rtdb.asia-southeast1.firebasedatabase.app`), Storage bucket (`plenumnationwala.firebasestorage.app`), Firestore collections, and NPR pricing (`Rs. 99` Monthly / `Rs. 999` Yearly) are preserved.
- **Build & Toolchain Alignment**:
  - `compileSdk = 35`, `minSdk = 26`, `targetSdk = 35`, `JDK 17`
  - `AGP 8.5.2`, `Kotlin 2.0.21`, `org.jetbrains.kotlin.plugin.compose`
  - `Compose BOM 2024.10.01`, Material 3, `material-icons-extended`, `fragment-ktx:1.8.4`
  - `Media3 ExoPlayer 1.4.1`, `Coil 2.7.0`, `Firebase BOM 33.5.1` (conditional `google-services` plugin when `google-services.json` is present)
  - `android.enableR8.fullMode=false`

## 2. Theme Palette (Matched to Reference Design + Light Mode Toggle)
- **Midnight Dark (Default)**:
  - Background: `#0A0B1E`
  - Surface / Card: `#14162C`
  - Elevated Surface: `#1B1E3B`
  - Border: `#282B52`
  - Primary Accent (Electric Purple): `#8B5CF6`
  - Secondary / Action Accent (Cinema Red): `#EF4444`
  - Premium Gold: `#F59E0B`
  - Success Emerald: `#22C55E`
  - Info Blue: `#3B82F6`
  - Text Primary: `#F8FAFC`, Secondary: `#A5B4FC`, Muted: `#94A3B8`
- **Warm Light (Toggleable & Persisted)**:
  - Background: `#F8F7F4`, Surface: `#FFFFFF`, Elevated: `#EFECE6`, Border: `#E2DDD4`, Primary: `#6D28D9`, Secondary: `#DC2626`, Text Primary: `#0F172A`, Text Muted: `#475569`

## 3. Shared Firebase & Offline-First Data Schema
- `media/{mediaId}`: Movies, Videos, Songs, Official YouTube entries (`type`, `title`, `subtitle`, `artistOrDirector`, `category`, `genre`, `releaseYear`, `durationSeconds`, `posterUrl`, `streamUrl`, `youtubeId`, `isTrending`, `isPopular`, `isFeatured`, `isPremiumOnly`, `status`, `rating`, `viewCount`, `createdAt`, `updatedAt`)
- `users/{uid}`: User accounts (`uid`, `displayName`, `email`, `photoUrl`, `isBlocked`, `blockReason`, `isPremium`, `premiumPlan`, `premiumExpiryMs`, `role`, `createdAt`, `updatedAt`)
- `subscriptions/{uid}`: Active subscription record (`uid`, `plan`, `amountNpr`, `gateway`, `status`, `startedAt`, `expiresAt`)
- `paymentRequests/{requestId}`: Payment verification queue (`id`, `uid`, `userEmail`, `userName`, `plan`, `amountNpr`, `gateway` (`ESEWA`/`KHALTI`/`MANUAL`), `transactionRef`, `proofNote`, `status` (`pending`/`approved`/`rejected`), `reviewedBy`, `rejectionReason`, `createdAt`, `updatedAt`)
- `notifications/{notificationId}`: Push announcements (`id`, `title`, `message`, `target`, `mediaId`, `createdAt`)
- `appConfig/main`: Platform config (`monthlyPriceNpr`, `yearlyPriceNpr`, `esewaMerchantName`, `esewaId`, `khaltiMerchantName`, `khaltiPublicId`, `adsEnabled`, `admobTestMode`, `admobAppId`, `bannerUnitId`, `interstitialUnitId`, `rewardedUnitId`, `maintenanceMode`, `allowRegistrations`, `youtubeEnabled`)

## 4. Navigation Routes & Screens
### User App (`:app`)
- `splash` -> Animated Plenum Nation splash + auth/block verification
- `onboarding` -> 3-slide branded onboarding
- `auth` -> Sign In / Create Account / Forgot Password + Blocked User enforcement
- `home` -> Reference-matched Home (Header, Greeting, Featured Hero Carousel, Trending Videos, Popular Movies, Continue Watching, Recently Added, Categories, Music & Songs, YouTube Picks)
- `movies` -> Movies, Videos & YouTube browser with genre/type/access filters
- `music` -> Music & Songs hub with playlists, top tracks, audio queue
- `profile` -> User Profile, Membership badge, Theme toggle, Playback & Backend Settings, Logout
- `search` -> Instant multi-type search + recent history + category discovery
- `details/{mediaId}` -> Full Media Details, Watchlist/Favorites, Related titles, Play/YouTube launch
- `video_player/{mediaId}` -> ExoPlayer video playback + Official YouTube IFrame/App launch + progress tracking
- `music_player` -> Full-screen ExoPlayer audio player (streams + synthesized PCM fallback) + queue/shuffle/repeat
- `favorites` -> Favorites & Watchlist tabs
- `history` -> Continue Watching + Watch History
- `premium` -> Monthly (Rs. 99) / Yearly (Rs. 999) + eSewa, Khalti & Manual payment submission
- `notifications` -> User Notification inbox with unread badge sync

### Admin App (`:admin-app`)
- `admin_splash` -> Branded Admin Splash
- `admin_login` -> Secure Admin Login (Firebase Auth `admin=true` claim verification + Local Operator credential fallback)
- `admin_dashboard` -> Reference-matched Dashboard (Hero Banner + Time Filter, 4 Gradient KPI Cards, Cubic Bezier Analytics Chart, 2x4 Module Grid)
- `admin_songs` -> Music & Songs CRUD
- `admin_videos` -> Movies & Videos CRUD
- `admin_youtube` -> Official YouTube Entry Manager
- `admin_users` -> User Directory, Block/Unblock, Premium Grant/Revoke
- `admin_payments` -> Payment Verification (eSewa/Khalti/Manual Approve & Reject) + Pricing Config
- `admin_admob` -> AdMob Test/Live Configuration & Ad Unit Manager
- `admin_notifications` -> Push Notification Composer & History
- `admin_analytics_settings` -> Revenue Analytics, App Settings, Firebase Sync Config, Admin Profile & Logout
