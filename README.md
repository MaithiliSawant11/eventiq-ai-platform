# MICESCAPE / EventIQ portfolio APK

Open the MICESCAPE project folder in Android Studio and install the Android SDK requested by Gradle.

1. Create or use a free Firebase project. Register Android application ID `com.aistudio.micescape.events` and enable Email/Password in Authentication. Configure a minimum password length of 12 in the Firebase password policy.
2. Place its Android configuration at `app/google-services.json`. On Windows run `.\gradlew.bat assembleDebug` from the project folder.
3. Install `app/build/outputs/apk/debug/app-debug.apk`. Sign up with a test email, open the verification link, then tap **I've verified my email**. Try signing out and signing back in.

Firebase authentication and opening listing source links need internet. The APK includes the budget model and Mumbai venue dataset. Event data and favorites are local to each account on each device. The six-city vendor directory uses fictional sample profiles. Mumbai venue recommendations use the separate bundled operator listing data and capacity matching. Budget estimates use a model fitted on synthetic event data.

For a demo, create and delete an event, switch cities and categories, favorite a vendor, and try the budget and venue tools. Repeat under a second verified account to check that local records are isolated. The original notebook and optional API remain in `backend/` for reproducibility. Run `python backend/export_android.py` with the backend requirements installed to regenerate the bundled planner assets.
