# MICESCAPE / EventIQ
Open this directory in Android Studio. Install the SDK requested by Gradle. Start the backend on your computer with Python 3.12 in a virtual environment, from the repository root:

    python -m pip install -r backend/requirements.txt
    python -m uvicorn backend.api:app --host 127.0.0.1 --port 8000

Run the debug app on the standard Android emulator. Open AI Tools and try Find Mumbai venues for 200 guests. API documentation is at http://localhost:8000/docs. Models run locally with no paid API or hosting. The budget and success models use synthetic event data. Mumbai venue prices are unavailable.

A physical device can use USB debugging with adb reverse tcp:8000 tcp:8000 and eventiqUrl=http://127.0.0.1:8000 in local Gradle user properties. For a release supply an HTTPS eventiqUrl Gradle property plus KEYSTORE_PATH, STORE_PASSWORD and KEY_PASSWORD environment variables and your upload alias as configured in app/build.gradle.kts. Other inherited planning modules are separate from the three EventIQ endpoints.

## Accounts and release configuration

Register Android application ID `com.aistudio.micescape.events` in your Firebase project and enable the Email/Password provider. Put the downloaded Android configuration in `app/google-services.json`. Set your Firebase password policy to require at least 12 characters. The app requires email verification before opening the dashboard. Profiles show the signed-in email, and event records, favorites and payment records are stored per account on the device.

Set `FIREBASE_PROJECT_ID` on the API host to the same Firebase project ID. For local PowerShell testing, set `$env:FIREBASE_PROJECT_ID = "your-project-id"` before starting Uvicorn. The API validates Firebase ID tokens against Google's public keys. Health remains public. Use a throwaway test account for local HTTP and HTTPS on the public backend.

The Docker build context is the repository root and the Dockerfile is `backend/Dockerfile`. Configure the host's port and `FIREBASE_PROJECT_ID`. Set the Android release `eventiqUrl` property to the verified HTTPS URL and make the signed bundle with `gradlew bundleRelease`.

Before submitting to Play, test signup, unverified access denial, email verification, wrong password, reset, sign-out, two-account data isolation, account deletion, and API denial without a token. Publish the external account deletion page and privacy policy, complete Play's data disclosure, and verify the signed bundle on a real device. The in-app deletion clears that account's database on the current device. Local records do not sync across devices.
