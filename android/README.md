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

The default API URL is the hosted service, `https://spamguard.sikapal.org/`.
The app checks the service status whenever the main screen resumes; tap the
status chip to check again. To use a local development server instead, set
`spamguardApiBaseUrl` in `android/gradle.properties`, with a trailing slash:

```properties
spamguardApiBaseUrl=http://10.0.2.2:8000/
```

The `10.0.2.2` address is specific to the Android emulator and will not reach a
developer computer from a physical phone. Local HTTP traffic is blocked by
Android's default network security policy; use HTTPS for the hosted service.
Internet access is declared in the manifest, while no cleartext exception is
needed for the production API.

The Android feature branches are stacked so each step builds on the previous
one: `feature/android-network` → `develop`,
`feature/android-analyse` → `feature/android-network`, then
`feature/android-modele` → `feature/android-analyse`. After merging a parent
branch, retarget the next pull request to `develop`.
