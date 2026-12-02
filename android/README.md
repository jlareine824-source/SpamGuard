# SpamGuard Android

Open the `android` directory in Android Studio and run the `app` configuration.
The project targets Java and supports Android 7.0 (API 24) and later.

The default API URL is `http://10.0.2.2:8000/`, which reaches the host computer
from the Android emulator. For a physical device, add the following property to
`android/gradle.properties`, using the computer's address on the same Wi-Fi
network:

```properties
spamguardApiBaseUrl=http://192.168.1.10:8000/
```

The FastAPI server must be running and listening on port 8000. Local HTTP is
enabled for this development setup.
