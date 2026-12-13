# MY DELIVERY — Native Android Buyer App

A mobile-first Android marketplace app for MY DELIVERY buyers.

## Current project status

This repository contains the Phase 2 native Android foundation:
- Kotlin + Jetpack Compose + Material 3
- Application ID: `com.aistudio.mydelivery.vqrkzm`
- Minimum Android version: API 24
- Brand color: `#168B45`
- Official MY DELIVERY logo, launcher icons, and bundled fonts
- Splash, onboarding, buyer login/registration UI, home shell, bottom navigation, profile, notifications shell, and theme settings
- Light / Dark / System theme preference stored locally with DataStore

**Important:** Authentication is currently a local Phase 2 demo implementation. Firebase Auth and Firestore are not connected yet. Product catalog, category grids, cart, checkout, favorites, order history, and live notifications remain planned integration work. Do not use local demo authentication for real customer accounts or production orders.

## Product decisions already reflected in the project

- Buyer-only Android app. Seller management remains on the MY DELIVERY website.
- No Pharmacy category.
- One checkout can create one separate order per seller/company, containing that seller's items.
- Buyers pay each seller directly; MY DELIVERY does not collect payment in the app in the initial release.
- No live driver GPS tracking.

## Open the project

1. Download or clone this repository.
2. Open the project root in Android Studio.
3. Allow Gradle sync to finish.
4. Run the `:app` configuration on an Android device or emulator.

## Firebase integration — not yet configured

The app is intended to connect to the existing Firebase project `my-delivery-dbbed`. Before enabling Firebase:
- Confirm the existing website's Firestore collection and field schema.
- Confirm the Firebase Authentication sign-in methods.
- Add the matching Android `google-services.json` locally from the Firebase project settings.
- Keep service-account keys, signing keystores, passwords, and private API secrets out of this public repository.
- Preserve existing Firestore data and security rules. Do not create a replacement Firebase project or overwrite rules as part of app setup.

## Build notes

The Android application module is in `app/`. Gradle dependency versions are managed in `gradle/libs.versions.toml`.

A successful Phase 2 build/test was reported by Google AI Studio. This repository has not yet been independently rebuilt from this checkout after upload.
