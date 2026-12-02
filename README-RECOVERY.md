# Lumiya Phoenix — Android Studio project (recovered)

Scaffolded 2026-12-01 from the decompiled source of
`lumiya-phoenix-r85-clean_1_7f0m.apk` (Lumiya Phoenix **3.4.2**, versionCode 66).
Open this folder in Android Studio and let it sync. See **BUILD-REPORT.md** for
exactly what has been verified and what still needs repair — please read it
before assuming the state of the build.

## Layout

| Path | Contents |
|---|---|
| `app/src/main/java/com/lumiyaviewer/` | Your recovered code: 1,522 `.java` files (app + `com.firestorm` additions + greenDAO runtime in `de/greenrobot/`) |
| `app/src/main/java/com/lumiyaviewer/lumiya/databinding/` | Recovered ViewBinding classes (119). Generation is **off** in `build.gradle`; these are the sources of truth until layouts are re-annotated. |
| `app/src/main/res/` | Your resources only (see "Resources" below) |
| `app/src/main/assets/` | Assets exactly as shipped in the APK |
| `app/src/main/jniLibs/` | Precompiled native libs from the APK (WebRTC voice, GVR, OpenJPEG, rawbuf) for arm64-v8a, armeabi-v7a, x86, x86_64 |
| `bundled-library-sources/` | Decompiled library code that has no matching Maven artifact at the right version: Google VR SDK (`com/google/vr`, `com/google/vrtoolkit`), WebRTC (`org/webrtc`), PhotoView sources, greenDAO test classes. **Not compiled yet** — these need to become library modules or be replaced by artifacts. |
| `verification/` | Logs from the verification passes described in BUILD-REPORT.md |

## Decisions baked into this scaffold

- **AGP 8.7.3 / Gradle 8.9 / compileSdk 34 / minSdk 26 / targetSdk 34** — all
  recovered from the APK metadata, not guessed.
- **Namespace `com.lumiyaviewer.lumiya.phoenix`.** AGP generates
  `phoenix.R` + `phoenix.BuildConfig`. The recovered
  `com.lumiyaviewer.lumiya.R`, `lumiya.BuildConfig` and the sub-module
  `BuildConfig` classes (`cloud.common`, `voice.common`, `rawbuffers`) are kept
  as plain sources because your code imports them; only the duplicate
  `phoenix.R` was removed.
- **`android.nonFinalResIds=false`** (in `gradle.properties`) because decompiled
  code uses `R` fields in `switch` statements.
- **Dependencies are pinned to the versions found in the APK**
  (`META-INF/*.version` files): AndroidX core 1.13.1, appcompat 1.7.0,
  material 1.12.0, lifecycle 2.8.7, fragment 1.8.5, room 2.6.1,
  coroutines 1.8.0, OkHttp 4.12.0, kotlin-stdlib 1.9.24, and more — see
  `app/build.gradle`. Guava 33.2.1-android and Gson 2.11.0 are close matches
  (their exact versions weren't recorded in the APK).
- **greenDAO** (`de.greenrobot.dao`) is compiled from the recovered sources in
  the app module: your DAO classes were generated against that exact 2.x
  runtime, which isn't reliably published anymore. Its test-scaffolding
  classes were moved to `bundled-library-sources/de/greenrobot/dao/test/`.

## Resources — important

The Apktool decode contained the **merged** resources of the whole APK
(yours + every library's). Shipping those in the app module would duplicate
the dependencies and break AAPT2 (it also contained Apktool artifacts:
40 `$…__0.xml` split-drawable files and a generated `values/public.xml`).

The split was done by name against the actual AARs of the pinned
dependencies: **1,004 library files and 13,221 library values entries were
removed**. What remains (1,070 files) is yours: 930 strings, `Theme.Lumiya`,
119 layouts, etc. Caveat: if you had deliberately *overridden* a library
resource, the override was removed with it and the library's version will
win — check anything you remember overriding.

## Signing

No keystore was recovered (it was never in the APK). Builds will use the
debug key until you create a new keystore — note that a new keystore means
the rebuilt app **cannot update-install over** the original Phoenix build;
it will install side-by-side only if the package is changed, otherwise it
must be installed after uninstalling.
