# Plenum Nation Admin setup (Firebase)

## Firebase project
Both Android apps use the `plenumnationwala` Firebase project. The Admin Android application ID is `com.plenumnation.wala.admin`; the User app ID is `com.plenumnation.wala`.

## First admin account
1. In Firebase Console, enable Authentication > Email/Password and Anonymous sign-in. The Koda User App uses an anonymous Firebase identity for catalogue access and per-device block/premium status.
2. Create the administrator account in Authentication. Do not allow public self-registration in the Admin app.
3. Obtain the new account UID from Firebase Authentication.
4. Assign the Firebase custom claim `admin: true` from a trusted environment using Firebase Admin SDK. Never put a service-account private key in either APK, GitHub, or a client app. Example Node.js (run only in a trusted Admin SDK environment):

```js
const { getAuth } = require('firebase-admin/auth');
await getAuth().setCustomUserClaims('REPLACE_WITH_ADMIN_UID', { admin: true });
```

5. Sign in with that email/password in the Admin app. The app refreshes the ID token and refuses access unless the `admin` claim is true.

## Data collections
- `media/{id}`: `title`, `subtitle`, `artistOrDirector`, `category`, `genre`, `description`, `streamUrl`, `posterUrl`, `youtubeId`, `type` (`SONG`, `VIDEO`, `MOVIE`, `YOUTUBE`), `status` (`published`), optional `storagePath` for files uploaded by Admin, and `createdAt` / `updatedAt`.
- `users/{uid}`: `displayName`, `email`, `isBlocked`, `blockReason`, `isPremium`, `premiumPlan`, `premiumExpiryMs`, `updatedAt`.
- `paymentRequests/{id}`: `uid`, `amountNpr`, `plan` (`MONTHLY` or `YEARLY`), `gateway`, `status` (`pending`, `approved`, `rejected`). Admin approval atomically marks the request approved, writes `subscriptions/{uid}`, and updates the user's `isPremium`, `premiumPlan`, and `premiumExpiryMs` fields. This is manual review, not automated gateway verification.
- `subscriptions/{uid}`: `uid`, `plan`, `status` (`active`), `amount`, `provider`, `paymentRequestId`, `startedAt`, `expiresAt`, `updatedAt`.
- `announcements/{id}`: `title`, `body`, `active`, `createdAt`. The User App reads active announcements from Firestore.
- `notifications/{id}`: `title`, `message`, `target`, `mediaId`, `isRead`, `createdAt`. The Admin app writes these documents; signed-in, non-blocked users can read them.

## Deploy rules
From the repository root, install Firebase CLI, select the correct Firebase project, then run `firebase deploy --only firestore:rules,storage,database,functions`. Review the rules in `Koda-beta/firestore.rules`, `Koda-beta/storage.rules`, and `firebase/database.rules.json` against your final schema first. Test with Firebase Emulator before production deployment. Cloud Functions deployment requires the Firebase project to use the Blaze billing plan.

## External services not enabled by source code alone
- FCM push delivery is implemented by `functions/index.js`: creating an active Firestore announcement broadcasts to `plenum_all`; Admin notifications route to `plenum_all`, `plenum_free`, or `plenum_premium` based on their target. The User App updates its audience topic after account/premium sync and removes segment subscriptions on sign-out. A daily scheduled function also expires overdue subscriptions and clears the user's premium entitlement. Deploy the Cloud Functions before expecting push delivery or automatic expiry; foreground/background behavior still needs device testing.
- eSewa/Khalti live payment verification requires merchant credentials and server-side verification. Admin review can approve/reject recorded requests, but this is not a live payment gateway integration.
- AdMob production placements require your real app/ad unit IDs. Use test ads until the account and app are approved.
- The Koda User App now has a Plenum catalogue screen from its Home toolbar. It reads published Firestore media and announcements, plays Admin-uploaded audio through the existing Koda music service, plays direct video URLs in an in-app Media3 player, and opens managed YouTube links through the official YouTube app. Its anonymous Firebase user record is what Admin block/premium controls target. This needs real-device testing with Anonymous Auth enabled.
