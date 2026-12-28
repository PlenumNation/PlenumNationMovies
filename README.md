# Plenum Nation Movies

Plenum Nation is the planned Android entertainment platform for music and video in one app.

## Repository layout

The source project will be organized as:

- `user-app/` — Android user application (music and video player)
- `admin-app/` — separate Android administration application
- `firebase/` — Firebase rules, indexes, and backend configuration
- `docs/` — setup, build, release, and administration guides

## Planned capabilities

### User app
- Browse and play movies, videos, and music
- Search and category browsing
- YouTube video integration using official YouTube links/player flows
- Firebase-backed user authentication and content metadata

### Admin app
- Manage movies, videos, and songs
- Manage YouTube entries
- User management, including block/unblock
- Dashboard and analytics
- Push notifications and app settings

## Build status

This repository was empty when initialized. The complete Android source has **not** yet been uploaded. The existing local Android Studio project (`Koda-beta`) must be supplied or pushed into this repository before APKs can be built from GitHub.

## Security

Do not commit service-account private keys, signing keys, passwords, or other secrets. Use local configuration or GitHub Actions secrets for sensitive values. Firebase client configuration should be checked for the correct Android application IDs before release.
