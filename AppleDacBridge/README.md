# Apple DAC Bridge (Android)

A small offline Android companion app for inspecting USB audio outputs and querying Android's public bit-perfect mixer support.

## Target
- OPPO Reno 13 / ColorOS 16 (device behavior must be tested)
- TRN Black Pearl USB DAC
- No root
- Android 8.0+ install target; bit-perfect mixer API requires Android 14+ and OEM/driver support

## Important limitation
This app cannot intercept, capture, or redirect Apple Music's protected playback stream. `AudioManager.setPreferredMixerAttributes()` is scoped to playback from this app's UID and does not modify Apple Music. The app currently acts as a DAC diagnostics / mixer-capability companion, not an Apple Music plugin or a music player.

## Build
Open this folder in Android Studio (recent version with Android Gradle Plugin 8.7.3 support), allow Gradle sync, then Build > Build APK(s). The debug APK will be at `app/build/outputs/apk/debug/app-debug.apk`.

## What it does
- Detects connected USB audio output devices via Android AudioManager.
- Displays sample rates, encodings, and channel counts reported by Android.
- On Android 14+, queries supported mixer attributes and looks for `MIXER_BEHAVIOR_BIT_PERFECT`.
- Lets the user request that mixer behavior for this app's media playback usage.
- Does not upload data or request account permissions.

## Verification
A successful `setPreferredMixerAttributes()` call means Android accepted the preference for this app. It does not prove the USB hardware actually receives bit-identical samples, and it says nothing about Apple Music playback.
