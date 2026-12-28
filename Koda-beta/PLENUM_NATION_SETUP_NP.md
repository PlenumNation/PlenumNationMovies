# Plenum Nation — प्रारम्भिक Android Studio Project

## यस चरणमा गरिएको काम
- मूल Koda User App को स्रोत/खेलाडी संरचना जस्ताको तस्तै राखिएको छ; applicationId `com.plenumnation.wala` बनाइएको छ।
- Launcher/app label `Plenum Nation` बनाइएको छ।
- तपाईंले दिएको Firebase project `plenumnationwala` को User App config राखिएको छ।
- छुट्टै `:admin-app` Android module सुरु गरिएको छ; package `com.plenumnation.wala.admin` र तपाईंले दिएको Admin Firebase config राखिएको छ।
- Firebase Auth, Firestore, Storage, Realtime Database र Messaging dependencies थपिएका छन्।
- Firestore/Storage का प्रारम्भिक deny-by-default/role-based rules राखिएका छन्। Admin अधिकार Firebase custom claim `admin=true` बाट मात्र मानिन्छ।
- Premium मूल्य: मासिक रु. ९९, वार्षिक रु. ९९९। eSewa/Khalti/manual review लाई आगामी integration scope मा राखिएको छ।

## अहिले पूरा नभएका उत्पादन-स्तरका काम
- Admin sign-in, server-side custom-claim provisioning, live CRUD/upload, user block/unblock, analytics, FCM sending, AdMob live unit configuration, Play Billing/alternative payment policy checks र eSewa/Khalti live merchant API अझै जोड्न/परीक्षण गर्न बाँकी छन्।
- Admin UI हाल प्रारम्भिक navigation/dashboard scaffold मात्र हो; यसलाई production-ready भन्न मिल्दैन।
- Firebase rules deploy गर्नुअघि वास्तविक data schema र Cloud Functions सँग मिलाएर emulator/security test गर्नुपर्छ।
- AdMob मा अहिले Test Ads मात्र राख्नुपर्नेछ।

## Firebase Admin role
Android app बाट `admin=true` custom claim आफैँ सेट गर्न सकिँदैन। यो विश्वसनीय server/Cloud Functions वा Firebase Admin SDK बाट मात्र दिनुहोस्। Service-account private key कहिल्यै APK वा source ZIP मा नराख्नुहोस्।

## Build स्थिति
यस वातावरणमा Gradle dependency download/build test पुष्टि गरिएको छैन। Android Studio मा खोल्दा Gradle Sync र build चलाएर आएको पहिलो error log पठाउनुहोस्।
