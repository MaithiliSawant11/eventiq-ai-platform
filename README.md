# MICESCAPE / EventIQ

MICESCAPE is an Android event-planning portfolio demo. It opens with **Sign in as Demo**, which takes you straight to the dashboard with no credentials.

## Build and run

1. Open this folder in Android Studio. Use a JDK 17 or newer for Gradle and install the Android SDK requested during sync (API 36.1).
2. Choose an Android device or emulator running API 24 or newer and click **Run**. To build an APK from Windows, run `gradlew.bat assembleDebug`. On macOS or Linux run `./gradlew assembleDebug`. The result is `app/build/outputs/apk/debug/app-debug.apk`.
3. Tap **Sign in as Demo**. Use **Profile → Sign out of demo** to return to the welcome screen.

## Recruiter walkthrough

1. Select **New Event**, enter event details, and save it as a draft or create an active event. Resume a draft from **Your events** and verify the dashboard updates after you create or delete an event.
2. In **Vendors**, browse six Mumbai businesses, open a business link, and save a favorite. Switch cities to see sample listings.
3. In **AI Tools**, try a Wedding with 200 guests. Tap **Estimate budget** for an illustrative INR estimate, then **Find Mumbai venues** to get up to five listings ranked by capacity fit.

Demo events and vendor favorites stay on the device between visits. Sign-in, event planning, vendor browsing, budget estimation, and venue matching run locally. Business and venue source links use the browser.

## EventIQ model and data

The APK includes a budget model trained on synthetic event data, 21 Mumbai venue listings with published capacity data, and six real Mumbai businesses, and clearly labeled sample vendor listings. Vendor cards use bundled category photos. The training notebook and optional authenticated API are in `backend/`. The Android demo runs independently of that API. With the backend requirements installed, run `python backend/export_android.py` to regenerate the planner assets.
