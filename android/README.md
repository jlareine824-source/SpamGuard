# SpamGuard Android

Open the `android` directory in Android Studio and run the `app` configuration.
The project targets Java and supports Android 7.0 (API 24) and later.

The app provides SMS analysis, a model-metrics screen, and a session-only
analysis history. The analysis screen also includes sample messages, a visual
spam score, a near-threshold human-review warning, and tailored safety guidance.
Start the API from the repository root before testing:

```powershell
python -m uvicorn api.main:app --reload --host 0.0.0.0 --port 8000
```

The default API URL is `http://10.0.2.2:8000/`, which reaches the host computer
from the Android emulator. For a physical device, add the following property to
`android/gradle.properties`, using the computer's address on the same Wi-Fi
network:

```properties
spamguardApiBaseUrl=http://192.168.1.10:8000/
```

The FastAPI server must be running and listening on port 8000. Local HTTP is
allowed only for the emulator host by default. For a physical device, also add
the same LAN address as a `<domain>` in
`app/src/main/res/xml/network_security_config.xml`.

The Android feature branches are stacked so each step builds on the previous
one: `feature/android-network` → `develop`,
`feature/android-analyse` → `feature/android-network`, then
`feature/android-modele` → `feature/android-analyse`. After merging a parent
branch, retarget the next pull request to `develop`.
