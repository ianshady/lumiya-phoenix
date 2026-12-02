# Build report — 2026-12-01

## What was verified, and how

Gradle itself cannot run in the sandbox this project was scaffolded in: the
Gradle daemon's local socket protocol fails there even for an empty project
(`Could not receive a message from the daemon / Unexpected type tag 109`,
reproduced with a one-line test project, two JDKs and two Gradle user homes).
That is an environment fault, not a project fault — Android Studio on a normal
machine runs the daemon fine.

So verification was done with the same tools AGP drives under the hood,
fetched and run directly (Android SDK platform 34 + build-tools 34.0.0,
Temurin JDK 17, dependency AARs/JARs at the exact pinned versions):

| Check | Result |
|---|---|
| `aapt2 compile` of `app/src/main/res` | ✅ **0 errors** |
| `aapt2 link` (app res + all dependency res + manifest + assets) | ✅ **0 errors**, produces a linked APK (6.9 MB, resources/assets only) and generates `com.lumiyaviewer.lumiya.phoenix.R` |
| `javac` of all sources (app + generated R + bundled VR/WebRTC/protobuf sources, classpath = android.jar + 76 dependency artifacts) | ❌ **2,216 errors in 381 of 1,864 files** — root causes below |
| Gradle sync/build | ⚠️ Not runnable in the scaffold sandbox (daemon fault above). First real check is opening the project in Android Studio. |

Full logs are in `verification/` (`aapt2-compile.log`, `aapt2-link.log`,
`javac.log`).

## The compile errors, by root cause

Most of the 2,216 errors cascade from a handful of systematic JADX artifacts.
In rough order of leverage:

1. **LLSD `getValue()` overload collapse (~130 direct errors, large cascades
   in LLSD-heavy files).** In Kotlin these were properties `asBinary`,
   `asBoolean`, `asDate`, `asDouble`, `asInt`, `asLong`, `asString`, `asURI`
   (JADX preserved the original names in `/* JADX INFO: renamed from: … */`
   comments). JADX renamed every one to `getValue()`, producing 8 methods
   that differ only by return type — illegal in Java — in
   `slproto/llsd/LLSDNode.java` and its `types/` subclasses, and call sites
   like `node.getValue()` assigned to `String`/`float`/`int`
   ("byte[] cannot be converted to …"). Fix: restore the `asX()` names in the
   ~11 LLSD files and rewrite call sites to match the type they use.

2. **Synthetic lambda captures (`this.f$0`).** JADX rendered Kotlin lambda
   captures as anonymous classes that reference a field `f$0` it never
   declared. Concentrated in `ui/render/WorldViewActivity.java` (117 errors)
   and `ui/render/CardboardActivity.java` (94). Fix per site: declare the
   captured field (type = the enclosing activity) in the anonymous class and
   initialise it, or convert the anonymous class back to a lambda.

3. **Three files JADX failed to type at all** — declarations emitted as
   `?? r14` / `?? r2` / `?? r24` (parse errors, and the surrounding code has
   boolean/int scrambling, e.g. `r14 = 1` for a boolean):
   - `slproto/baker/BakeLayer.java` (lines 194, 307)
   - `slproto/assets/SLWearableData.java` (line 47)
   - `render/WorldViewRenderer.java` (line 561)
   
   These three need manual reconstruction; the lossless smali for each is in
   the companion recovery (`lumiya-phoenix-source/apktool-source/`,
   `smali_classes*/com/lumiyaviewer/lumiya/…`). A fourth file with the same
   defect, `com/firestorm/abusereport/service/AbuseReportService.java`, was
   unambiguous (`int r2 = this.label;`) and **has been fixed**.

4. **`super()` not first statement in constructor (43 errors)** — JADX
   ordering artifact in Kotlin constructors with property initialisers.

5. **`getUuid()` has protected access in ChatterIDWithUUID (56 errors)** —
   one class hierarchy to widen/repair; every error is the same root cause.

6. **Bundled libraries not yet wired (affects VR/WebRTC files only).**
   `org.webrtc` and the Google VR SDK have no matching Maven artifacts, so
   their recovered sources sit in `bundled-library-sources/`. Until they are
   turned into library modules, files that use them report missing packages
   (`Vr.VREvent`, `com.google.protobuf.nano` — the VR proto runtime — and
   WebRTC's `SimulcastAlignedVideoEncoderFactory.java` also has its own
   `??`-style parse damage). The voice/VR features are the only app areas
   blocked on this.

7. **Long tail** — remaining "cannot find symbol" and type errors scattered
   across ~380 files, many of which disappear once 1–5 are fixed because
   they are cascades (e.g. `slproto/baker/BakeLayers.java` fails mostly
   because `BakeLayer` doesn't parse; inventory fetch files fail mostly on
   the LLSD issue).

## Bottom line

- Resources, manifest, assets and native libs: **recovered and verified**.
- Code: **1,483 of 1,864 verified files compile clean today**; the rest are
  blocked by the six root causes above, not by 2,216 separate problems.
- Realistic path to a building APK: fix LLSD (1), the lambda captures (2),
  the three damaged files (3), then re-run this same javac pass and work
  down what remains, and wire VR/WebRTC as modules (6) last — the app
  compiles furthest without them if VR/voice entry points are temporarily
  stubbed.

---

## Repair outcome (2026-12-01)

All repair work is complete. The full source set — app sources, generated R,
bundled VR/WebRTC/protobuf-nano sources: **1,918 files, javac 0 errors**
(down from the 2,216-error baseline above). A signed test APK was built with
a manual aapt2 + javac + D8 pipeline (Gradle cannot run in the build
sandbox); see `rebuild/BUILD-APK.md` for the exact steps, scripts, and
verification results. Highlights of the repair rounds:

- LLSD `getValue()` overload collapse undone (methods renamed back to
  `asX()` per the smali ground truth; hundreds of call sites).
- The three type-damaged files (`BakeLayer`, `SLWearableData`,
  `WorldViewRenderer`) and the `MeshData(File)` constructor reconstructed
  instruction-by-instruction from smali.
- Kotlin/JADX artifacts fixed throughout: synthetic `this$0`/`f$0` captures,
  `$default` bridge classes for Kotlin default arguments, lost
  `Continuation` variance, duplicate `break;` statements, scrambled
  try/catch and loop structures, dropped `throws` declarations restored
  (and bogus ones stripped), definite-assignment restored for
  register-copy locals.
- Checked-exception families reconciled: `LLSDException` and
  `AssetFormatException` are unchecked (as in the original Kotlin), dead
  catches removed, missing `throws` added up the call chains.
- VR/WebRTC needed no stubbing: the bundled sources compile in-tree.
- 7 app styleables whose declarations were lost were recovered from the
  decompiled `R` arrays and re-declared (see `rebuild/BUILD-APK.md`).

The test APK is signed with the new test keystore in the project root
(`lumiya-rebuild-test.jks`), so it will not update-install over the
original build.
