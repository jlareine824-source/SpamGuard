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

The hosted API is configured in `app/build.gradle` as
`https://spamguard.sikapal.org/`. The Android app reads this value through
`BuildConfig.API_BASE_URL` and does not contain Retrofit calls in `MainActivity`.
Cleartext HTTP is disabled in `AndroidManifest.xml`.

The Android feature branches are stacked so each step builds on the previous
one: `feature/android-network` → `develop`,
`feature/android-analyse` → `feature/android-network`, then
`feature/android-modele` → `feature/android-analyse`. After merging a parent
branch, retarget the next pull request to `develop`.
