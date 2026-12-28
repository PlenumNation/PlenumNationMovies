# Plenum Nation Movies

Plenum Nation is an Android entertainment app (music, video, and movies) built in Kotlin and Jetpack Compose, accompanied by a starter admin companion app.

## Repository layout

- `Koda-beta/` — Active Android Gradle project (`settings.gradle.kts`, `gradlew`, modules)
  - `Koda-beta/app/` — User app (`com.plenumnation.wala`, label `Plenum Nation`)
    - Dedicated **Movies** tab in Video mode (`data/movies/`, `ui/movies/`): browse featured/top-rated/classic shelves, live search across title/director/cast/genre, filter & sort sheet (genre, release era, minimum rating, language), full movie detail screen with related movies, direct player launch when a Firestore entry includes a `youtubeVideoId`, and official YouTube search fallback for catalog entries.
    - Existing music & video streaming, local library, downloads, and settings flows.
  - `Koda-beta/admin-app/` — Companion Admin app scaffold (`com.plenumnation.wala.admin`)
  - `Koda-beta/firestore.rules` & `Koda-beta/storage.rules` — Starter role-based Firebase security rules (`media` collection stores published movies).
- `.github/workflows/build-apk.yml` — GitHub Actions CI workflow that runs Movies unit tests and builds debug APKs for `:app` and `:admin-app`.

## Build & test locally

Requirements: JDK 21 and Android SDK platform `android-37.1` (for `:app`).

```bash
cd Koda-beta
./gradlew :app:testDebugUnitTest --tests "com.ivor.ivormusic.data.movies.*"
./gradlew :app:assembleDebug :admin-app:assembleDebug
```

## Security

Do not commit service-account private keys, signing keys, passwords, or other secrets. Use local configuration or GitHub Actions secrets (`GOOGLE_SERVICES_JSON_B64`, etc.) for sensitive values. See `Koda-beta/PLENUM_NATION_SETUP_NP.md` for Firebase Admin claim and setup notes.
