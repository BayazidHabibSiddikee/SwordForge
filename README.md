# SwordForge

SwordForge is a local-first Android file manager and study workspace. This repository also contains SwordHall Control, a future operator console for optional hosted services shared by SwordForge and MechaSim.

## Layout
- apps/android — Kotlin + Jetpack Compose Android application.
- apps/admin-console — React + TypeScript control-console prototype.
- platform — future shared account, entitlement, subscription and AI-usage service contract.
- docs — product scope, architecture and milestones.

Open apps/android in Android Studio, sync Gradle and run on Android 8.0 (API 26) or newer. Folder access uses Android's Storage Access Framework; no broad storage permission is requested.

Run the admin prototype from apps/admin-console with npm install and npm run dev. It uses sample data only.

The initial SwordForge commit contained only privacy and terms documents, not application source. This starter therefore does not claim to include the existing Google Drive OAuth integration. Reintegrate and verify that implementation before advertising Drive as available.

Never put Google OAuth secrets, payment keys or AI provider keys in the Android application or browser bundle.
