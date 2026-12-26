# USTAKA TOOLBOX — Personal Android Workshop

**Independent personal app.** It does not replace or modify the existing USTAKA PRO service.

## What's in this starter build

- Kotlin + Jetpack Compose Android application.
- Dark workshop dashboard and navigation.
- CameraX live camera preview with runtime permission handling.
- Offline room geometry and material-area calculators.
- Local calculation history for the current app session.
- Bluetooth paired-device discovery screen.
- Bluetooth Classic ELM327 SPP transport class (`Elm327Client`).
- Gemini HTTPS proxy client. The Gemini secret is deliberately not stored in the APK.
- 12 professional tool categories.
- ARCore and ML Kit dependencies declared for the next integration step.

## Open and build

1. Install Android Studio and Android SDK Platform 36.
2. Install JDK 17 (Android Studio's embedded JBR 17 is suitable).
3. Open this folder (`ustaka-toolbox`) in Android Studio.
4. Allow Gradle sync and dependency downloads.
5. Connect the TECNO CI8n with USB debugging enabled.
6. Run the `app` configuration. The debug application ID is `com.ustaka.toolbox.debug`.

The archive intentionally does not include `local.properties`, signing keys, Firebase config, or API secrets.

## Current implementation status

This is a working **starter/MVP source project**, not a claim that every advertised hardware feature is already integrated. Camera preview and manual geometry calculators are implemented. The ARCore SDK and ML Kit dependency are prepared but AR point placement, Depth API measurement, object-label UI and a custom offline model still need implementation and device testing. Bluetooth currently lists paired devices; the ELM327 transport class is provided, but the UI does not yet connect/select an adapter. Laser distance meters use vendor-specific BLE/classic protocols, so the exact make/model is required before measurement data can be read.

## Gemini setup

The app calls a user-owned HTTPS endpoint that accepts:

```json
{ "prompt": "...", "app": "USTAKA_TOOLBOX" }
```

and returns:

```json
{ "answer": "..." }
```

Deploy a small backend (Cloudflare Worker, Firebase Functions, or your own server) that stores `GEMINI_API_KEY` as a server secret and calls Gemini. Do not put the key in Kotlin, `local.properties`, Git, or the APK. Enter the endpoint in the Gemini screen. The Android client requires HTTPS.

## Device compatibility

- CameraX supports a broad range of Android devices.
- ARCore is optional. At runtime, check `ArCoreApk.checkAvailability()` and install/update Google Play Services for AR if supported.
- Depth API support is a separate capability; do not assume that ARCore support means Depth API support.
- TECNO CI8n exact ARCore/Depth certification has not been confirmed. Keep manual and Bluetooth measurement fallbacks enabled.

## Bluetooth

- Pair the ELM327 or laser meter in Android Bluetooth settings first.
- Android 12+ runtime permissions `BLUETOOTH_SCAN` and `BLUETOOTH_CONNECT` are declared.
- Many inexpensive ELM327 adapters use Bluetooth Classic SPP; some use BLE. This project includes a basic Classic SPP transport only.
- A laser distance meter's measurement protocol must be identified from its manufacturer documentation or SDK.

## Source references

- Room measurement reference: https://github.com/mk1mz/ar-room-measure
- ARCore Android SDK: https://github.com/google-ar/arcore-android-sdk
- ReMeasure reference: https://github.com/Qu4X/ReMeasure
- OpenCV: https://github.com/opencv/opencv
- TensorFlow examples: https://github.com/tensorflow/examples
- CameraX docs: https://developer.android.com/media/camera/camerax
- ARCore supported devices: https://developers.google.com/ar/devices

Before copying source code from third-party repositories, review their current licenses and notices. This project references those projects; it does not silently vendor their source.


## Автоматическая сборка и обновления

См. [docs/AUTO_BUILD_AND_UPDATES.md](docs/AUTO_BUILD_AND_UPDATES.md). GitHub Actions собирает подписанный APK и публикует GitHub Release. В приложении на главном экране есть проверка обновлений. Для CI обязательно один раз настроить постоянный ключ подписи через GitHub Actions Secrets.
