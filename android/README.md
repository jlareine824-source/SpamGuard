# SpamGuard Android

Open the `android` directory in Android Studio and run the `app` configuration.
The project targets Java and supports Android 7.0 (API 24) and later.

## Requirements

The Android Gradle Plugin 8.7.3 and Gradle 8.9 require JDK 17. In Android
Studio, open **Settings > Build, Execution, Deployment > Build Tools > Gradle**
and select or download **JDK 17** as the Gradle JDK. The system Java version
can be different; Android Studio must use JDK 17 for this project.

The app provides SMS analysis, a model-metrics screen, and a session-only
analysis history. The analysis screen also includes sample messages, a visual
spam score, a near-threshold human-review warning, and tailored safety guidance.

## Build and run

Start the API from the repository root in one PowerShell terminal:

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

Check that the API is ready from another terminal:

```powershell
Invoke-RestMethod http://localhost:8000/api/sante
```

In a second terminal, set `JAVA_HOME` to your JDK 17 installation, then build
and test from the Android project directory:

```powershell
$env:JAVA_HOME = "C:\Path\to\jdk-17"
$env:Path = "$env:JAVA_HOME\bin;$env:Path"
Set-Location .\android
.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug
```

With an emulator running, use Android Studio's **Run app** action or install
from the same terminal with `.\gradlew.bat :app:installDebug`. The debug APK is
created at `android\app\build\outputs\apk\debug\app-debug.apk`.

The default API URL is `http://10.0.2.2:8000/`, which reaches the host computer
from the Android emulator. For a physical device, add the following property to
`android/gradle.properties`, using the computer's address on the same Wi-Fi
network:

```properties
spamguardApiBaseUrl=http://192.168.1.10:8000/
```

For a USB-connected phone, add `spamguardApiBaseUrl=http://127.0.0.1:8000/` to
the local `android/local.properties` file and run
`adb reverse tcp:8000 tcp:8000`. This forwards the phone's loopback connection
to the API on the computer without requiring a LAN address.

The FastAPI server must be running and listening on port 8000. Local HTTP is
allowed only for the emulator host by default. For a physical device, also add
the same LAN address as a `<domain>` in
`app/src/main/res/xml/network_security_config.xml`.

For API setup and model training instructions, see the repository
[README](../README.md).
