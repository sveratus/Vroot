# Code Editor (Android)

Simple dark-theme code editor for Android — a WebView editor with line numbers,
New / Open / Save (via the system file picker, e.g. into the Download folder),
language selector and font size controls.

- Package: `ro.florin.codeeditor`, version 1.0.2
- minSdk 24, targetSdk 34
- Built without Gradle (aapt2 + javac + d8 + zipalign + apksigner), see `build.sh`
- Signed release APK is built locally, not committed here. The release keystore
  is NOT in this repo — keep it safe, it signs future updates.

## Build

```bash
bash build.sh
```

Requires JDK 17 and Android SDK (cmdline-tools, platform android-34,
build-tools 34.0.0) with `ANDROID_HOME` set, plus the release keystore
referenced in `build.sh`.
