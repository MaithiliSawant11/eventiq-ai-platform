# MICESCAPE / EventIQ
Open this directory in Android Studio. Install the SDK requested by Gradle. Start the backend on your computer with Python 3.12 in a virtual environment, from the repository root:

    python -m pip install -r backend/requirements.txt
    python -m uvicorn backend.api:app --host 127.0.0.1 --port 8000

Run the debug app on the standard Android emulator. Open AI Tools and try Find Mumbai venues for 200 guests. API documentation is at http://localhost:8000/docs. Models run locally with no paid API or hosting. The budget and success models use synthetic event data. Mumbai venue prices are unavailable.

A physical device can use USB debugging with adb reverse tcp:8000 tcp:8000 and eventiqUrl=http://127.0.0.1:8000 in local Gradle user properties. For a release supply an HTTPS eventiqUrl Gradle property plus KEYSTORE_PATH, STORE_PASSWORD and KEY_PASSWORD environment variables and your upload alias as configured in app/build.gradle.kts. Other inherited planning modules are separate from the three EventIQ endpoints.
