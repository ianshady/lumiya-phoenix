# Building the test APK by hand (what was done on 2026-12-01)

The Gradle daemon cannot run in Muse's sandbox, so the test APK
(`lumiya-phoenix-test.apk`) was produced with a manual pipeline that mirrors
what AGP does. The scripts live in this `rebuild/` folder; they were run from
a scratch dir (`/tmp/verify`) with the portable tools in `~/workspace/tools/`
(JDK 17, Android SDK platform/build-tools 34, R8 8.5.35 standalone jar).

## Pipeline

1. **Dependencies** — `dl.py` downloads every dependency AAR/jar pinned in
   `app/build.gradle` (Google Maven, Maven Central, JitPack) and extracts
   `classes.jar`s and `res/` trees.
2. **Resource merge** — `merge_res.py` merges the app `res/` with all AAR
   `res/` trees the way AGP's resource merger does: file resources
   first-wins by priority (app first), values items merged per
   configuration, `<attr>` and `<declare-styleable>` definitions unioned
   (this is what reconciles the `Carousel` and `SearchView` styleables that
   material/appcompat/constraintlayout each extend differently).
   Config dirs are normalized (`values-sw600dp-v13` ≡ `values-sw600dp`),
   and attrs defined both standalone and inline in styleables are unified
   into one standalone definition with bare references in the styleables.
3. **Recovered styleables** — `recover_styleables.py` re-declares 7 app
   styleables (`InsetColoringLayout`, `DashedSeparatorView`,
   `OnlineIndicatorView`, `ButteryProgressBar`, `LoadingLayout`,
   `PreferenceSubPage`, `RingtonePreference`) whose declarations were lost
   with the original `attrs.xml`. Their contents were recovered from the
   decompiled `R.java` styleable arrays. (The original APK's
   `resources.arsc` contains no styleable entries at all — the original
   build's resource shrinker stripped them; the arrays in `R` are what the
   code actually uses.)
4. **Link** — `aapt2 compile --dir merged-res` + `aapt2 link` with the
   project manifest (package injected), `--min-sdk-version 26
   --target-sdk-version 34 --version-code 66 --version-name 3.4.2
   --output-text-symbols symbols.txt`.
5. **Real R classes** — `gen_r2.py` regenerates every `R.java` (48 library
   packages + the app R in both `com.lumiyaviewer.lumiya.phoenix` and
   `com.lumiyaviewer.lumiya`) from the link's `symbols.txt`, so the IDs
   compiled into the bytecode match the linked resource table exactly.
   Library ownership comes from each AAR's `R.txt`. Four material R
   symbols whose resources no longer exist in the shipped constraintlayout
   (`attr/animate_relativeTo` and its styleable indices) are emitted as 0 —
   they belong to Material MotionLayout paths Lumiya never executes.
6. **Compile** — `compile2.sh`: javac over all 1,918 sources (app +
   generated R + bundled VR/WebRTC/protobuf-nano sources from
   `bundled-library-sources/`), classpath = android-34 `android.jar` + the
   dependency jars. **Result: 0 errors.** The recovered
   `com/lumiyaviewer/lumiya/R.java` is excluded from the compile — the
   generated R replaces it (it is kept in the tree for reference).
7. **Dex** — R8 8.5.35 `D8 --min-api 26` over the compiled classes + all
   dependency jars → `classes.dex` + `classes2.dex`.
   Note: `--release` mode crashes R8 with a StackOverflow on the bundled
   `com.google.vr.internal.controller.NativeCallbacks` class, so the dex
   was built without `--release` (only difference: debug info retained).
8. **Assemble + sign** — dex files, `lib/<abi>/*.so` from
   `app/src/main/jniLibs`, and `assets/` are added to the linked APK,
   `zipalign -p 4`, then signed with the test keystore
   `lumiya-rebuild-test.jks` (alias `lumiya-test`, password `lumiya-test`)
   in the project root.

## Verification performed

- `aapt2 dump badging` on the rebuilt APK matches the original APK exactly:
  package `com.lumiyaviewer.lumiya.phoenix`, versionCode 66, versionName
  3.4.2, minSdk 26, targetSdk 34, label "Lumiya Phoenix", launchable
  activity `com.lumiyaviewer.lumiya.ui.login.LoginActivity`, native code
  for arm64-v8a / armeabi-v7a / x86 / x86_64.
- `apksigner verify` passes.
- Every component class declared in the manifest exists in the dex, with
  one exception: `com.lumiyaviewer.lumiya.ui.render.VrActivity` — which is
  also absent from the original APK's dex (a dead manifest entry in the
  original build too).

## Caveats

- The test APK is signed with a NEW key, so it cannot update-install over
  the original Phoenix build; install it on a device/emulator without the
  original, or uninstall the original first.
- First real Gradle sync should still be done in Android Studio; expect to
  wire `bundled-library-sources/` as source sets (see README-RECOVERY.md)
  and to replace the generated-R step with AGP's own.

## Correction (2026-12-01, later): the first test APK crashed on launch

The first signed test APK crashed instantly. Cause: the dependency set
fetched by `dl.py` did not match the original build's classpath — several
artifacts were the wrong variant/version and some transitive libraries were
missing entirely, so classes the app touches at startup were absent from
the dex (no compile-time check catches this; javac only needs the classes
the *sources* name). The rebuilt APK fixes the set, verified by diffing
the rebuilt dex's class list against the original APK's (15,473 vs 15,572
classes; every remaining difference is a compiler-naming synthetic,
an annotation-only class, or a test/desugar artifact):

- `androidx.lifecycle:lifecycle-runtime` ships as an anchor AAR with no
  classes; the real classes (`LifecycleRegistry`, `ReportFragment`, the
  runtime-ktx helpers) live in `lifecycle-runtime-android`. Missing
  `LifecycleRegistry` was the immediate crash: every activity instantiates
  it in its constructor.
- Kotlin stdlib is **2.0.21**, not 1.9.24 (the original dex contains
  `kotlin.uuid` and other 2.0-only classes). `app/build.gradle` updated.
- emoji2 is **1.3.0**, not 1.4.0, and its shaded flatbuffer classes live
  in the AAR's `libs/repackaged.jar`, which must also go into the dex.
- `androidx.collection` is the **1.1.0** jar (Java `ArrayMap` impls +
  collection-ktx 1.1.0), not collection-jvm 1.4.4.
- Transitives `dl.py` never fetched, now included: concurrent-futures,
  slidingpanelayout, legacy-support-core-utils, documentfile,
  customview-poolingcontainer, localbroadcastmanager, interpolator,
  annotation-experimental, resourceinspection-annotation, print,
  versionedparcelable, coordinatorlayout, window, checker-qual,
  error_prone_annotations, j2objc-annotations.
- `rebuild/setup-deps.sh` reproduces the corrected dependency state
  (dl.py + the correction layer) under `~/workspace/lumiya-rebuild-work/`;
  `gen_r3.py` supersedes `gen_r2.py` (ownership also derived from AAR
  res/), and `rrefs.py`/`rcheck.py` audit that every R field referenced
  by any bundled jar exists in the generated R classes (result: 0 missing).

## Correction 2 (2026-12-01, later still): raw resource IDs + jar resources

The dependency-fixed APK still crashed on launch. Two more hand-build gaps,
both now fixed:

1. **Raw resource-ID literals in the decompiled sources.** JADX restored
   most resource references symbolically, but left the original build's
   numeric IDs inline in 283 places across 33 files — including the theme
   pick in `GlobalOptions.updateFromPreferences` (runs from
   `LumiyaApp.onCreate`). A hand-rolled resource table assigns different
   IDs, so those literals pointed at wrong resources. `fix_literals.py`
   resolved every literal against the original APK's resource dump and
   rewrote it as a symbolic `com.lumiyaviewer.lumiya.R.<type>.<name>`
   reference (correct under any future AGP build too). One literal in
   WebRTC's `MediaCodecUtils` is a codec constant, not a resource ID, and
   was left alone.
2. **Jar resources were not packaged.** AGP copies every dependency jar's
   non-class entries into the APK; the manual assembly didn't. Missing
   were, among 133 files: `META-INF/services/kotlinx.coroutines.internal.
   MainDispatcherFactory` (without it, the first `Dispatchers.Main` use
   throws), the `kotlin/*.kotlin_builtins` files, and OkHttp's
   `publicsuffixes.gz`. `assemble.py` now adds them (signatures and jar
   manifests excluded, first jar wins on duplicates).

Also verified in passing: the merged manifest in the rebuilt APK is
component-for-component identical to the original's — no library
components were lost in the hand build.

## Correction 3 (2026-12-02): styleable index constants — THE launch crash

The third test APK still crashed instantly. Static audits (classes,
references, resources, manifest, files) all passed, so the launch was
executed under Robolectric (rig in the rebuild work dir, `robo/`:
test_config.properties -> base.apk as android_resource_apk, offline
android-all). It reproduced the crash exactly:

    AppCompatDelegateImpl.createView -> TypedArray.getString
    ArrayIndexOutOfBoundsException: Index 1946 out of bounds for length 889

Root cause: the generated R classes (gen_r3.py) carried the ORIGINAL
build's styleable index constants, but the styleable int[] arrays were
rebuilt by aapt2 in a different order/length. 278 x 7 = 1946 (the bogus
index, in TypedArray entry units) vs 127 x 7 = 889 (the real
AppCompatTheme array length). Every obtainStyledAttributes read with an
index past its array end crashed; AppCompat reads the theme this way at
the first setContentView, so the app died on launch in every hand build.
Earlier audits checked that R fields EXIST, never their values.

Fix: `fix_styleable_indices.py` recomputes every styleable index
constant as the position of the attribute's ID in the rebuilt styleable
array (symbols.txt order; framework attrs via android.R). 8,095
constants processed, 4,109 corrected, 0 unresolved. Verified: the
Robolectric launch test (LumiyaApp.onCreate + LoginActivity
create/start/resume, full login layout inflation) passes.

Lesson for any future hand build: after generating R, ALWAYS audit
styleable index values against the arrays, and run the Robolectric
launch test before shipping a test APK.

## Correction 4 (2026-12-02): login path — two stacked decompiler injuries

Build 4 launched and rendered the login screen on-device, but every login
failed with the generic "Failed to connect to login server." dialog (any
exception in `SLAuth.Login` maps to that message in `SLGridConnection`).
The original build logged in fine on the same phone/network, isolating the
fault to the rebuild. Reproduced end-to-end in the Robolectric rig against
the real Linden login endpoint (the sandbox needs the user's
"Other TCP connections" permission set to Ask for direct egress):

1. **`SLAuth.SendLoginRequest` control flow (JADX try/catch merge).** The
   XmlPullParserException handler's statements (`Debug.Warning(e)` + throw
   `IOException("Login reply parse error")`) had been hoisted into the
   unconditional flow after the parse block, and the redirect `continue`
   was lost. Linden's first login hop returns an *indeterminate* reply
   with `next_url`/`next_method`; the rebuilt code processed the redirect,
   then fell into `Debug.Warning(null)` -> Kotlin null-check NPE -> login
   died. Restored from the original smali: parse errors alone take the
   Warning+throw path; a final reply returns directly (after the MFA-hash
   store update from smali `try_start_3`, which the merge had also
   dropped); responses close via try/finally on all paths.
2. **`SLAuthReply.<init>(String, String, XmlPullParser)` was a stub.**
   The only "Method not decompiled" body in the whole tree (JADX type-
   inference overflow, 562 units): it threw `UnsupportedOperationException`
   on every login reply. The injury was invisible earlier only because
   injury 1's empty `catch (Throwable)` swallowed it. Reconstructed in
   full from the original smali (788 lines): `require(methodResponse)` +
   `skipUntilTag` navigation to the reply struct, the 17-member dispatch
   (`session_id`/`secure_session_id`/`agent_id` via `UUIDPool`,
   `circuit_code`/`sim_port` via `Integer.decode`, `login` -> success /
   isIndeterminate, `inventory-root` and `buddy-list` via the surviving
   helper methods, etc.), "Not found name" throw for a member without a
   name tag, and the unconditional end-of-parse field assignments.

Verified live: the rig now completes the full login exchange with Linden
and returns a parsed `SLAuthReply` carrying the server's real
authentication-failure message for dummy credentials (previously: NPE).
Launch test still passes. Rule for future audits: grep the tree for
"Method not decompiled" stubs — a compiling throw-stub is silent damage.

## Correction 5 — BlockingQueue timed poll: Condition.await outside the lock (2026-12-02, build 6)

Found from an on-device diagnostic log (Debug logging temporarily restored
in a side build): after a fully successful login (caps fetched, event queue
running, friends received), opening the 3D world crashed the process within
~200 ms of the GL surface being created. Two `PrimCompute` worker threads
died with:

```
java.lang.IllegalMonitorStateException
    at AbstractQueuedSynchronizer$ConditionObject.await
    at com.lumiyaviewer.lumiya.res.collections.WeakQueue.poll(WeakQueue.java:333)
    at ThreadPoolExecutor.getTask
```

**Root cause (JADX try-region merge, same family as Correction 4.1).** In
`WeakQueue.poll(long, TimeUnit)` and the identical copy in
`PriorityBinQueue.poll(long, TimeUnit)` (both in `res/collections/`), JADX
had merged the original's two try blocks (which share one catch-all
unlock+rethrow handler) into a `do { try { poll() } finally { unlock } }
while (notEmpty.await(...))` — placing `await()` *after* the unlock, i.e.
waiting on a condition without holding its lock. Every worker thread that
found the queue empty died instantly; the uncaught exceptions killed the
process. `take()` in both classes decompiled correctly and shows the
original shape.

**Fix.** Both methods restored from the original smali (identical
structure in both classes): lock once; loop { try poll(); if non-null
return; } while (await(timeout, unit)) — with the await inside the locked
region and a single finally-unlock covering returns and throws.

Also audited every other `Condition.await` site in the tree
(SLUserNameFetcher, ExportChatHistoryTask, OpportunisticExecutor,
PrimComputeExecutor.beforeExecute, utils/PriorityBinQueue) — all hold
their locks correctly; the injury was confined to these two methods.

Two other warnings from the same log were checked and are **faithful
stock behavior, not damage**: (1) `LLSDMap.toObject` throws
`LLSDValueTypeException` for `AgentGroupDataInfo`'s
`List<? extends ...>` fields because the original's reflective mapper
rejects wildcard type arguments (verified in the original smali and field
signatures); the caller catches it and group data arrives via the UDP
handler instead. (2) A one-off `VoiceChatInfo` null delivery to
`ActiveChatsListAdapter` at first subscribe — the original bytecode has
the same null check and the same initially-null value.

## Correction 6 — WorldViewRenderer.onSurfaceChanged: integer division for aspectRatio (2026-12-02, build 7)

Found from the build-6 diagnostic log: with the Correction 5 queue fix in
place, the PrimCompute workers survive, but the GL thread now dies the
moment the world view's surface changes:

```
java.lang.IllegalArgumentException: left == right
    at android.opengl.Matrix.frustumM
    at com.lumiyaviewer.lumiya.render.MatrixStack.glFrustumf(MatrixStack.java:74)
    at com.lumiyaviewer.lumiya.render.WorldViewRenderer.onSurfaceChanged(WorldViewRenderer.java:1894)
```

**Root cause (JADX numeric injury).** `rc.aspectRatio = width / height;`
with `width`/`height` both `int` is integer division. The original smali
computes `(float) width / (float) height` (`int-to-float` on both operands,
then `div-float`). Whenever the surface is portrait or square
(width <= height) the rebuilt code produces aspectRatio 0 (or a truncated
1), so the frustum's left and right planes coincide and `frustumM` throws.
The surrounding math (FOV 60, `tanHalf = tan(FOV * PI / 360) * 0.5f`, near
0.5, far = drawDistance) matches the original exactly; only the division
was wrong.

**Fix.** `rc.aspectRatio = ((float) width) / ((float) height);` A sweep of
render/ and ui/ for other int width/height divisions feeding floats found
no further instances.

Note for future diagnostic rounds: `SLInventoryHTTPFetchRequest` reports
fetch failures via `Exception.printStackTrace()` (stderr/logcat), invisible
in the file log; the diagnostic build now also mirrors System.err into the
log file so those traces are captured.

## Correction 7 — greenDAO AbstractDao.loadAllFromCursor: identity-scope lock leaked on the common cursor path (2026-12-02, build 8)

The empty-world bug (and the flaky inventory/friends freezes since build 5)
was a leaked database lock, not a networking or dispatch problem. Diagnostic
builds v6–v8 traced it: the simulator sent everything (166 ObjectUpdate, 90
LayerData in one session), the circuit received everything, but the circuit
worker thread parked forever inside
`SLAgentCircuit.HandleOnlineNotification -> FriendManager.setUsersOnline ->
AbstractDao.load -> IdentityScopeObject.get -> ReentrantLock.lock()`, and
every later message queued behind it (queue depth grew unbounded; how far
the worker got before parking varied per run, matching the flaky symptoms).

Root cause: in `de.greenrobot.dao.AbstractDao.loadAllFromCursor`, JADX had
restructured the original's single try/catchall so that
`identityScope.unlock()` existed only in the `finally` of the
window-bounds (`else`) branch. The common path (fast cursor / no window)
locked the identity scope and never unlocked it. The first thread to call
`loadAll()` on a DAO held that DAO's identity-scope lock forever; the next
different thread to touch the DAO parked permanently. Verified against the
original smali: lock, one try region covering both branches, unlock on the
normal and exception exits.

Fix: restructured to lock -> try { both branches } finally { unlock },
matching the original control flow. The other identityScope lock sites in
AbstractDao (executeInsertInTx, updateInTx) were checked and are balanced.
Verified with a Robolectric test (LeakTest): loadAll on one thread, then
loadAll/load from a second thread completes (previously it would park).
LaunchTest passes.

## Correction 8 — toString() methods renamed to getters by JADX (build 9)

JADX renamed two `toString()` overrides to getter-style names ("renamed
from: toString, reason: from getter"), so the classes silently fell back to
Object.toString():
- ui/render/WorldViewActivity$SelectableAttachment: getAttachmentName() ->
  toString(). The "Select HUD to use" picker showed raw
  `WorldViewActivity$SelectableAttachment@<hash>` instead of HUD names.
- ui/chat/AvatarPickerForInvite$RoleEntry: getRoleTitle() -> toString()
  (group role picker had the same defect).
Both verified against the original smali (only toString() exists there; no
such getter), and no code called the getter names. A sweep for other
non-getter renames (hashCode etc.) found only Kotlin property metadata,
which is genuine.

## Correction 9 — SLGesturePlayer.runSteps: finally-reset folded into catch (build 10)

Same injury family as Corrections 5 and 7. The original bytecode (smali,
SLGesturePlayer.runSteps, orig. lines 776-781) runs `playing.set(false)` on
EVERY exit: the step loop's catchall handler prints the failure and falls
through to the reset, and the normal path reaches the same reset. JADX
restructured it so the reset survived only inside the catch block's inner
try/finally. On normal completion `playing` stayed true forever, and since
playGesture/playParsedGesture gate on `playing.compareAndSet(false, true)`,
exactly one gesture could play per session — matching the on-device report
("1 played and that was all"). Restored as catch { Printf } finally {
playing.set(false) } (the original's extra reset on the error path is
idempotent).

## Correction 10 — TerrainData.updateVerticesInRegion: dropped loop exit (build 11) — THE empty-world root cause

The diag v13 log's PRIMSTACK capture (115 samples, all identical) showed the
single PrimCompute worker RUNNABLE forever inside
TerrainData.updateVerticesInRegion <- getPatchInfo <- the terrainUpdate
task. Every other compute task (object updates, draw-list rebuild, geometry)
queues behind it on the one-thread executor, so the world never renders —
and how much ran first varied per session, matching all earlier symptoms.
Smali (orig. lines 58-102): the inner column loop is top-tested and exits at
the bottom via `if-eq i5, i3 -> next row`. JADX restructured it as
`if (i5 <= i3) { while (true) { ...; if (i5 != i3) i5++; } }` — the exit
branch was dropped, so the loop spins forever on the last column of the
first dirty patch. Restored as the original nested for loops (identical to
the Lumiya-Redux Kotlin). Verified A/B in a JVM harness: getPatchInfo hung
>10s before the fix, returns immediately with correct vertex heights after.
A tree-wide sweep for the same shape (while(true) with no break/return/
blocking call) found only 4 text-parser loops, which exit via parser
exceptions and work on-device.

## Correction 11 — PrimPath.generate() circle-path loop runs once (build 12)

Same dropped-loop-edge family as Correction 10. In generate(), CurveType 48
(LL_PCODE_PATH_CIRCLE: torus/tube/ring/sphere-type prims), the X-flip pass
over the path points was decompiled as `while (true) { if (i5 < size) {...}
break; }` — the unconditional break makes it execute exactly once, so only
the first path ring gets its X set and every other ring keeps a wrong X;
the extrusion shears instead of closing round. Original smali (generate,
orig. lines 177-184) loops back (`goto :goto_3`) while i5 < size. Restored
as a for loop over all path points. A tree-wide sweep for the same shape
(while(true) with a top-level break/return) found this loop only. The rest
of the prim/sculpt generator (PrimVolume, PrimVolumeFace, PrimProfile,
PrimMath, VertexArray) and the gesture effect paths (SLAvatarControl.
playAnimation, AnimationData, SLSoundPlayer.playGestureSound) audited
faithful in the same pass — two suspicious integer-division patterns in
PrimVolume/PrimVolumeFace were cleared by smali as genuine original code.

## Correction 12 — SoundManager.playAsset $default calls rebuilt with wrong mask (build 13)

Diagnostic sign-out pages (Sound page) proved every gesture with a CACHED
sound aborted: "playback failed: Parameter specified as non-null is null:
method SoundManager.playAsset, parameter soundClass". JADX had rebuilt
two playAsset$default invocations as direct playAsset calls with mask-24
ternaries. Original smali: playGestureSound calls playAsset$default with
mask 0x78 (loop/attached/soundClass/distMeters all defaulted; defaults
from SoundManager.playAsset$default smali: false / null /
SoundClass.SOUNDS / Float.NaN) — the Java evaluated soundClass=null
(Kotlin null-check throws, killing the whole gesture in runSteps) and
distMeters=0.0f. playIMSessionSound: original mask 0x58 (soundClass
passed = INTERFACE; distMeters defaulted to NaN) — Java passed 0.0f.
Both restored as direct calls with the original effective arguments in
SLSoundPlayer. Tree-wide sweep of the same shape (89 grep hits, 4 true
candidates): SLSoundPlayer:467 and :804 (original mask really is 0x18;
passed soundClass/distance sit in the correct branches) and
AbuseReportService copy$default sites (mask 0x19ff identical) all
verified FAITHFUL — no other broken sites exist.

## Correction 13 — WearItemList / ChangeOutfit loops never run (build 13)

Same changed-flag injury family in SLAvatarAppearance: WearItemList had
`boolean hadChanges = false; while (hadChanges) { it.next(); ... }` —
smali proves the condition is it.hasNext(). Single-item WearItem and the
COF UpdateMultiLayer pass were complete no-ops (wearing an item from
inventory did nothing). ChangeOutfit had the identical shape with
wearablesChanged/it2 — the wearable half of every outfit change was
dead. Both conditions restored to the iterator checks. Found by the
WT_SHAPE audit, which verified the login wearables chain itself
(HandleAgentWearablesUpdate, UnpackPayload, SLWearableType codes,
addWearable) faithful — the missing shape is not deleted by this code.

## Correction 14 — SLWearableData constructor threw on every real wearable (build 14)

Found by the Redux-comparison avatar-render audit. SLWearableData was
hand-reconstructed during recovery and its section loop was garbled in
three places: an unconditional `throw new WearableFormatException(eShared)`
at the end of the parameters loop body and again in the textures loop
(eShared is null on success -> the exception constructor's non-null
check turned it into an NPE), and fall-through into the permissions
"{...}" block-skip after ANY section (smali: that block is entered only
from permissions/sale_info; parameters/textures exits return to the loop
head). SLWearable.onData catches only WearableFormatException, so the
NPE escaped and NO wearable asset (shape, skin, hair, eyes, clothing)
ever loaded: getAppearanceParams() never received wearable overrides,
so the own avatar rendered with default shape params and no wearable
textures. Constructor rewritten to the smali/Redux flow (per-line errors
logged via Debug.Warning and skipped; sections resume at the first
unconsumed line; brace-skip only for permissions/sale_info; bad section
count wraps as WearableFormatException(cause)). Verified behaviorally
in a plain-JVM harness: permissions-only / parameters-only /
textures-only / full files all parse with correct counts (before: all
but permissions-only threw). The rest of the avatar pipeline
(SLPolyMesh, morphs, skeleton, skinning, BakeLayer) audited FAITHFUL
vs Redux + smali — including the masked-morph `byte & -1`, which
Phoenix smali proves genuine; do not "fix" it to 0xFF.

## Correction 15 — PBR materials never parsed: LLSD envelope not unwrapped (build 15)

Root cause proven by a live fetch, not a theory. Every material asset failed
to parse in every diag session (0 resolved; 108–455 failures per session).
The ViewerAsset CDN returns the asset as `Content-Type:
application/vnd.ll.material`, 200, with the body an LLSD/Binary envelope:
`<? LLSD/Binary ?>` + binary LLSD map `{"data": "<glTF JSON>", "type":
"GLTF 2.0", "version": "1.1"}`. Verified against a real asset fetched live
from `asset-cdn.glb.agni.lindenlab.com` (uuid
b287b62c-13a7-abdd-2eca-de7350e09473, 822 bytes; the JSON inside parses
cleanly). Lumiya's `GLTFMaterialStore.onAssetBytes` fed the raw bytes
straight to `new JSONObject(...)`, which threw on the `<?` header — so no
PBR material ever loaded and every PBR face rendered with the default
material. Smali proves the ORIGINAL `onAssetBytes` did the same
(`new String(bytes, UTF_8)` -> `fromAssetJSON`, no unwrap): this is a bug in
Phoenix 3.4.2 itself, not a decompiler injury. Fetch URL, material UUIDs
(`PrimVolumeParams.RenderMaterialIDs` from ObjectUpdate), and the JSON
parser are all correct; only the unwrap was missing.

Fix: `GLTFMaterialStore.extractGLTFJson(bytes)` — if the text starts with
`<? LLSD/Binary ?>` (or `<?llsd/binary`), parse with the project's own
`LLSDStreamingParser.parseAny` (its content detector recognises the header)
and take the map's `"data"` string; otherwise pass through unchanged;
unparseable input falls back to the raw text so `fromAssetJSON`'s own catch
still handles it. Other `<?` bodies (e.g. an XML error document) are
deliberately not sent to the XML parser. Applied in project + diag copy.

Verified in a plain-JVM harness (`GltfUnwrapTest`, 16/16 checks) against the
real 822-byte asset: raw bytes -> null (bug reproduced); unwrapped -> material
with the asset's exact texture UUIDs, alphaMode MASK, factors ~1.0; plain
JSON passes through; XML garbage falls back safely. Full javac 0 errors;
Robolectric LaunchTest + LeakTest pass on the fixed classes.

Still open and NOT fixed by this: wearable asset fetches (bodypart/clothing)
return HTTP 403 from the same ViewerAsset path in every session, which may
cap what Correction 14 delivers on-device. See Correction 16.

## Correction 16 — HTTP asset failure now falls back to the UDP transfer (build 15)

The wearable-403 audit proved the 403s are CDN-side (anonymous HTTP GETs for
bodypart/clothing are refused; a random UUID 403s identically) and that
Phoenix never recovers: original smali `tryStartHttpAssetFetch$lambda$3`
reports `AssetData(-1, null)` on any non-2xx / empty body / IOException and
never starts a UDP transfer, while `onRequest` only uses UDP when HTTP
cannot *start*. Stock Lumiya (Redux `SLTransferManager.onRequest`) fetched
every asset over UDP `TransferRequest` to the sim. So assets the CDN will
not serve anonymously failed permanently, however often retried — which is
why Correction 14's parser fix could never show results: no wearable bytes
ever arrived.

Fix: in `SLTransferManager.tryStartHttpAssetFetch$lambda$3`, on any HTTP
failure (status != 1) and when the call was not cancelled, call the new
`tryStartUdpAssetFetch(assetKey)` — the exact UDP sequence from `onRequest`
(`new SLTransfer(agentID, sessionID, assetKey, 10000.0f)` ->
`activeTransferIds.forcePut` -> `BeginTransfer`). Applied in project + diag
copy. The -1 result is still reported to the cacher, so the existing retry
machinery keeps running; subscribers stay subscribed (`SubscriptionPool`
delivers every result; `SLWearable.onData` only unsubscribes on dispose),
so the UDP completion's `EndTransfer` -> `onResultData(1, bytes)` still
reaches the wearable and parses even after earlier -1 deliveries (and even
after its 3 `retryFetch` attempts are spent).

Checks done before applying (audit's open items, all verified in source):
- Threading: `BeginTransfer` -> `SendMessage` is safe from the
  `AssetHttpFetch` executor thread — `SendMessage` touches only an
  `AtomicInteger` seqnum, a `ConcurrentLinkedQueue`, and `selector.wakeup()`.
- Retry storm: the check-and-put is atomic under the synchronized
  `activeTransferIds` BiMap, so a retry cycle while a UDP transfer is in
  flight re-fails the HTTP fetch and waits instead of stacking a second
  transfer; if the sim refuses the UDP transfer, `EndTransfer` clears the
  mapping, so the next retry starts one fresh UDP attempt. Cancellation
  still works via `onRequestCancelled` -> `CancelTransfer`.
- Smali re-verified: lambda$3 contains no `SLTransfer` construction or
  `BeginTransfer` call — the missing fallback is genuine Phoenix behaviour,
  not a decompiler artefact.

Verified: full-tree javac 0 errors in project (1897 files) and diag copy
(1898 files); Robolectric LaunchTest passes (app + login create) and
LeakTest passes on the fixed classes. The Robolectric rig cannot test a
real transfer (sandbox blocks UDP), so on-device proof is still owed: a
diag log should show `Transfer: HTTP asset fetch failed ... falling back
to UDP transfer` + `Transfer: Starting transfer` for the four wearable
UUIDs, followed by the wearables arriving. If the sim also refuses the UDP
transfer, that result itself narrows the fault to Linden-side asset state
and the next step is the wear-from-inventory control test / a re-upload,
not more client code.

## Correction 17 — relay object chat silently dropped (SLAgentCircuit)
Found by chat-text-audit.md (2026-12-02). In HandleChatFromSimulator's SourceType 2 branch, JADX inserted a `break;` inside the try after `UUID.fromString(relayMatch.getGroupValues().get(1))`, exiting the switch before the stripped-text extraction and both HandleChatEvent calls. Smali (smali_classes20/SLAgentCircuit.smali) shows the try/catch falling through into the speakerUUID posting block — no switch exit. Effect: object chat with blank FromName matching RELAY_CHAT_REGEX with a UUID in group(1) was silently dropped. Fix: deleted the `break;` in project + diag copy. NOTE: this explains relay-format object chat only — it is NOT the empty-chat-panel cause; the rest of the chat delivery chain audited faithful (see chat-text-audit.md §11, live-gate discard is the prime runtime suspect; discrimination needs the diag log's "ChatView:" Printf lines).

## Correction 18 — long-press crash: inverted null check in updateObjectPanel (WorldViewActivity)
Found by longpress-audit.md (2026-12-02). In the sitting branch copy of the object-panel tail (ui/render/WorldViewActivity.java:2111), JADX flipped the profile guard: `if (profile == null && Objects.equal(profile.getObjectUUIDValue(), picked.getId()))` dereferences profile exactly when it is null. Smali (updateObjectPanel, orig. Kotlin lines 978-980) has `if-eqz` — null skips the block; original condition is `profile != null && ...`. The null is the normal state at first pick: handlePickedObject subscribes and calls updateObjectPanel immediately, before the profile arrives via onSelectedObjectProfile. Effect: sitting (incl. ground-sit) + long-press on a non-avatar object = deterministic NPE on the main thread. Fix: `profile == null` -> `profile != null` at line 2111, project + diag copy. Secondary (not fixed): the same method carries 24 JADX "Code duplicated" warnings — the sitting if/else was duplicated instead of merged; the fall-through copy lost the profile-name body and has degenerate visibility ternaries. De-duplication to the single smali flow is a follow-up, not a crash fix.

## Correction 19 — ALL MESH DEFORMED: UShort.MAX_VALUE recompilation trap in MeshFace (root cause of the build-15 mesh explosion)
Found by mesh-decode-probe.md (2026-12-02) after five audits (shapeparams, rigged-gl, llsd-binary, mesh-delivery, GL30 A/B) exonerated everything else. MeshFace decodes positions/normals/texcoords as `(asShortBuffer.get() & UShort.MAX_VALUE)`. In the original smali that is a true zero-extension (const 0xffff + and-int). But kotlin.UShort.MAX_VALUE exposed to Java is a SHORT constant equal to -1, so javac folds the expression to `iconst_m1; iand` — a no-op (verified by javap on the shipped classes2.jar vs smali). Every component with raw ushort >= 0x8000 therefore decoded as raw-65536 (negative), displaced by exactly one full domain width: exploded spiky shards on every mesh, while counts, indices (separate path), prims and terrain (different decode) stayed perfect. The source TEXT is faithful, which is why every instruction-level audit passed it — only the compiled bytecode is wrong. Proof: an independent unsigned decoder vs shipped MeshData+MeshFace on 4 real assets, every LOD — signed decode reproduced shipped output with 0 mismatches; unsigned mismatch count exactly equalled the count of raw components >= 0x8000 (e.g. 36,061/68,790 position components on one LOD, maxDiff 1.00002 = one domain width); a 6-face cube asset collapsed every vertex to the min corner. Fix: `& UShort.MAX_VALUE` -> `& 0xFFFF` at all 8 sites in MeshFace.java (3 position + 3 normal + 2 texcoord), project + diag copy. Verified after rebuild: the same probe now reports 0 mismatches (positions/normals/indices) on all 4 assets, all LODs; remaining probe FAILs are edge-coherence heuristics on tiny placeholder LODs (a cube's edges legitimately span its box). RULE: any `& U<type>.MAX_VALUE` in decompiled Kotlin code must be checked at the BYTECODE level after recompilation — javap for `iconst_m1; iand` after the load. A tree-wide sweep of the pattern is in ushort-sweep.md.

## Correction 20 — the UShort trap was tree-wide: 52 more folded masks (ushort-sweep.md)
The sweep of the Correction-19 pattern found 56 `& UShort.MAX_VALUE` expressions across 31 files (excluding MeshFace); EVERY one is folded to `iconst_m1; iand` in the recompiled bytecode while every corresponding smali site zero-extends with const 0xffff — there is not one healthy site, and no UByte/UInt/ULong variants exist. Applied the same smali-dictated fix (`& UShort.MAX_VALUE` -> `& 0xFFFF`) to all 52 sites present in the compiled app sources (project + diag copy; the remaining textual hits are in uncompiled Guava bundled sources, which ship as the pinned jar). Live-broken highlights: LLQuaternion.parseU16Vec3 X/Y/Z (rotation unpack for ImprovedTerseObjectUpdate + ObjectUpdateCompressed — the hottest object traffic), LLVector3.parseU16Vec X/Y (position X/Y and scale/extents in compressed/terse updates; Z was a literal mask and always correct), PrimPathParams Begin/End + PrimProfileParams (prim path/profile cuts from full ObjectUpdates), DynamicSLMessage.unpackField U16, and the DrawableGeometry index-validation guard. Moot-but-fixed: 15 ObjectUpdate Path/Profile sites whose consumers re-mask with a real & 65535, TimeDilation x4 (no consumers), and ~19 port/coordinate sites whose real values never reach 0x8000. Verified: javac 0 errors; javap on LLQuaternion/LLVector3/MeshFace shows zero iconst_m1; mesh probe still 0 mismatches; LaunchTest + LeakTest pass.

## Correction 21 — object panel buttons wrong: updateObjectPanel de-duplicated to the smali flow
Found by panel-visibility-audit.md (2026-12-02) after Nessa reported build 16 shows PAY instead of SIT on long-press. JADX had duplicated updateObjectPanel's tail instead of merging the sitting if/else: copy 2 (unconditional, always ran last) had degenerate ternaries — SIT always GONE, STAND always GONE, PAY always VISIBLE — and destroyed the flags at entry; copy 1 (sitting-gated) had canSitOn inverted on isAvatar and SIT/STAND/PAY conditions each inverted on one term. Smali (Kotlin 953-989) is a single ungated flow: sittingOnPicked = isSitting && state != null && picked.localID == state.sittingOn(); canSitOn = !isAvatar && !sittingOnPicked; SIT visible iff canSitOn && canSit; STAND iff sittingOnPicked && canStandUp; PAY gone iff !isPayable && saleType == 0; CHAT/icon iff isAvatar. Fix (audit option (a), project + diag copy): replaced the gated flag block with the ungated smali computation, flipped the three inverted conditions in copy 1 (!canSitOn, !sittingOnPicked, !isPayable), and deleted copy 2 wholesale (95 lines). Correction 18's profile guard is preserved in the surviving copy. This closes the longpress-audit's de-duplication follow-up.

## Correction 22 — chat panel permanently empty: ChatMessageDao called the wrong id getter
Found by runtime reproduction (Robolectric ChatLoaderTest + DaoInsertTest, 2026-12-02), after two static audits had verified the whole chat chain faithful. ChatMessage.getId() is a Kotlin Identifiable getter that converts null -> 0 (genuine, smali-verified); the nullable view is getIdOrNull(). The original ChatMessageDao.bindValues and getKey call getIdOrNull() (smali lines 176 and 923), but JADX decompiled both call sites as getId(). Since getId() never returns null, bindValues bound _id = 0 on EVERY insert: the first chat message of an install landed as row 0 and every subsequent insert died on the UNIQUE constraint inside the database-executor task (silently), so the chat DB never accumulated messages and both the local-chat panel and IM windows had nothing to show. getKey also returned 0 instead of null, corrupting AbstractDao key handling. Fix: both call sites -> getIdOrNull() (project + diag copy). Tree-wide check: ChatMessage is the only entity with the getId/getIdOrNull split, and the smali tree contains getIdOrNull invocations only in ChatMessageDao — the injury is confined to these two sites. Verified in the rig: DaoInsertTest (3 null-id inserts -> rows 1,2,3) and ChatLoaderTest (history load + live append through the real ActiveChattersManager/ChatMessageLoader) both pass after the fix; both failed before it.

## Correction 23 — offline IM "(sent at ...)" dates stuck in Jan 1970 (genuine upstream bug, fixed at Nessa's request)
Not a decompiler injury: SLChatEvent's IM constructor computes new Date(Timestamp * 1000) where Timestamp is an int (U32 seconds). The int multiplication overflows for any modern timestamp, wrapping to a small value near the epoch — message-to-message deltas survive (mod 2^32), so offline IMs showed e.g. "Jan 11, 1970 3:29:10 PM" with correct relative spacing. The Phoenix smali does the identical mul-int/lit16 0x3e8 + int-to-long, and Redux has the same Kotlin line — the bug is in stock Lumiya and in the original Phoenix build. Fixed per Nessa's explicit request ("The time stamps need fixing also", 2026-12-02): Timestamp * 1000L (long multiplication), project + diag copy. Only site of this shape in the tree (the LLSD date paths use double math and are unaffected). Already-stored messages keep their wrapped origTimestamp in the DB; only newly arriving offline IMs get correct dates.

## Correction 24 — HUDs never render: inverted branch in WorldViewRenderer.onDrawFrame
Audit: hud-display-audit.md. JADX duplicated the frame tail (nametags -> hover -> HUD block) into two copies inside onDrawFrame, and BOTH copies invert the HUD branch: `if (displayedHUDid != 0) { touchHUDEvents.clear(); } else { <entire HUD draw pass> }` — when a HUD is selected, only the touch queue clears; the draw pass (depth clear, projectionHUDMatrix, DrawableHUD.Draw, hover text) sits under == 0, where drawableHUD is always null by construction. No execution path could ever draw a HUD. Phoenix smali (.line 595): `iget displayedHUDid; if-eqz -> :cond_29` (zero case = clear only); Redux WorldViewRenderer.kt:562 agrees; javap on the shipped classes2.jar confirmed the inversion is compiled in. Secondary: copy A's handleHUDTouch guard was De Morgan-flipped (would fire with a null intersect, never a real one); copy B dropped the handleHUDTouch call entirely (no-op if/else on the Draw result), and copy A's second sub-branch had the same no-op. Fix (project + diag): both heads -> `displayedHUDid == 0` for the clear-only arm; all four Draw sites now do `drawableHUD2 = drawableHUD; if (intersect != null && touchEvent != null) handleHUDTouch(...)`. Everything else in the HUD chain verified faithful (SLAttachmentPoint HUD IDs 31-38, attachmentIDFromState decode, picker/plumbing, DrawableHUD vs Redux, ortho projection; no settings gate exists).

## Correction 25 — Manage Accounts: selecting an account crashes the app (CREATOR renamed)
Audit: manage-accounts-crash-audit.md. JADX renamed AccountList.AccountInfo's Parcelable CREATOR field to a Kotlin-style Companion INSTANCE (marker comment: "renamed from: CREATOR, reason: from kotlin metadata"). Android's Parcel machinery looks up the creator reflectively by the literal field name CREATOR; marshalling the "selected_account" extra in ManageAccountsActivity.onItemClick worked (list displays fine), but LoginActivity.onActivityResult's getParcelableExtra forced an unparcel -> BadParcelableException, uncaught on the main thread -> app closes on EVERY account selection. Typed login never touches the extra, consistent with normal login working. Phoenix smali: `.field public static final CREATOR:...AccountInfo$CREATOR;` — a real Parcelable.Creator class. Sweep: the "renamed from: CREATOR" marker occurs only in AccountList.java; all 11 other CREATOR classes in the tree are intact. Fix (project + diag): field INSTANCE -> CREATOR, inner class Companion -> CREATOR, incl. constructors. A lower-ranked data-dependent candidate (unguarded UUID.fromString in AccountInfo(SharedPreferences,...)) is genuine stock behavior (identical in Redux) and does not fit the symptom — not patched.

## Correction 26 — own group list always empty: LLSDMap.toObject rejects wildcard list types (genuine original bug, fixed at Nessa's request)
Not a decompiler injury. AgentGroupDataInfo's three LLSD fields are List<? extends AgentDataEntry/GroupDataEntry/NewGroupDataEntry> — and the ORIGINAL Phoenix smali field signatures genuinely carry the wildcard ("Ljava/util/List<", "+", "Lcom/...$AgentDataEntry;", ">;"
), exactly as recompiled. But LLSDMap.toObject's List branch only accepts a single type argument that is a plain Class; a WildcardType is not a Class, so every conversion throws LLSDValueTypeException ("requested java.util.List, actual LLSDArray", LLSDMap.java:214). Smali LLSDMap contains zero WildcardType handling — the original throws identically. The bug was masked while simulators still sent the deprecated UDP AgentGroupDataUpdate (whose handler builds the list without LLSD); on today's grid that form no longer arrives (0 occurrences across 1,331 MSGRX counter dumps in the 2026-12-02 full diag log), so the event-queue route — now the only route — died at conversion every time: on-device stack trace shows SLUserProfiles.HandleAgentGroupDataUpdate (SLUserProfiles.java:171) -> LLSDMap.toObject throwing for every delivery (18 events / 18 exceptions in the log), while the other-avatar AvatarGroupsReply path stayed healthy over UDP. Fix (project + diag copy, deliberate deviation from the original, same precedent as Correction 15): in LLSDMap.toObject's List branch, resolve a WildcardType type argument to its single upper bound before the Class check (import java.lang.reflect.WildcardType; ~6 lines, no other mapper change). Blast radius is exact: the only two toObject call sites in the tree are SLUserProfiles.java:171 (own groups, EQ) and :206 (AvatarGroupsReply, EQ), both converting AgentGroupDataInfo. Proof before build: plain-JVM harness GroupDataParseTest builds a realistic sim EQ body (AgentData + 2 GroupData entries + NewGroupData) from the app's own LLSD node classes and runs the handler's exact path — against build-22 classes it throws the identical LLSDValueTypeException; with the patched LLSDMap it parses fully and new AvatarGroupList(info) yields avatarID = agent UUID, Groups.size() = 2, newGroupDataValid = true, per-index ListInProfile true/false (23 assertions, ALL PASS). Bytecode-verified post-compile: javap on the rebuilt LLSDMap shows instanceof/checkcast java/lang/reflect/WildcardType + getUpperBounds in the List branch. Build 23: javac 0 errors (1,897 files), LaunchTest + LeakTest pass, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66). Audits: groups-and-nametags-audit.md Part A + groups-arrival-audit.md (both routes audited faithful; the fault was this genuine conversion bug, upstream of everything they cleared).

## Correction 27 — group list construction dies on absent GroupTitle: lateinit field the wire never sends (genuine original bug, fixed at Nessa's request)
Found by the fresh-diag session log (2026-12-02 20:14) after Correction 26 let the AgentGroupDataUpdate event-queue body parse for the first time: construction then died with `kotlin.UninitializedPropertyAccessException: lateinit property GroupTitle has not been initialized` at AgentGroupDataInfo$GroupDataEntry.getGroupTitle (AgentGroupDataInfo.java:173) <- AvatarGroupList$AvatarGroupEntry.<init> (AvatarGroupList.java:71) <- AvatarGroupList.<init> (AvatarGroupList.java:147) <- SLUserProfiles.HandleAgentGroupDataUpdate (SLUserProfiles.java:173); the router wrapped it as "InvocationTargetException in handler for LLSDMap" and delivery never happened. Mechanism: the real sim body carries NO GroupTitle key — Firestorm's LLAgentGroupDataUpdateViewerNode (indra/newview/llagent.cpp) is the authoritative key list: AgentData[0].AgentID; GroupData[i]: GroupID, GroupPowers, AcceptNotices, GroupInsigniaID, GroupName, Contribution; NewGroupData[i]: ListInProfile. No titles anywhere in this message. GroupTitle is a Kotlin lateinit String, the LLSD mapper never sets it, and the entry constructor reads it unconditionally. NOT a decompiler injury: the original Phoenix smali getGroupTitle() contains the identical guarded getter (`iget-object; if-eqz -> Intrinsics.throwUninitializedPropertyAccessException("GroupTitle")`) — lateinit is genuine original bytecode, and Redux declares the same property shape. It could never fire historically: the UDP path builds entries through the other AvatarGroupEntry constructor (which sets GroupTitle = null), and the event-queue path died earlier at Correction 26's wildcard throw. Full field-vs-keylist enumeration (audit: groups-second-landmine-audit.md) convicts GroupTitle as the ONLY landmine of this class: the other lateinit fields (the AgentData/GroupData lists, GroupName) are keys the body always carries; AgentDataEntry.AvatarID is absent from the body but is a plain nullable field and AvatarGroupList.<init> null-checks it with an AgentID fallback; every remaining field is a primitive (safe default) or a plain nullable UUID; NewGroupData is plain nullable. Fix (project + diag copy, deliberate minimal deviation, C15/C26 precedent): `public String GroupTitle = "";` in AgentGroupDataInfo.GroupDataEntry — one line. The mapper instantiates via cls.newInstance(), so the initializer runs; where a GroupTitle key IS present (the AvatarGroupsReply event-queue route, which carries titles) the mapper's field.set still overwrites it. AvatarGroupList logic and the mapper are untouched. Harness correction: Correction 26's synthetic body had fed a GroupTitle key the wire never sends, masking this fault; GroupDataParseTest now builds EXACTLY the Firestorm key list. Pre-fix run (C26 mapper + original DTO) reproduces the on-device stack frame-for-frame (AgentGroupDataInfo.java:173 / AvatarGroupList.java:71 / :147); post-fix ALL PASS (27 checks — list built, 2 entries, exact names/powers, per-index ListInProfile, titles read "" without throwing), and the harness re-run against the final build-24 classes2.jar is ALL PASS. Bytecode-verified: javap on the shipped GroupDataEntry constructor shows `ldc "" -> putfield GroupTitle`. Build 24: javac 0 errors (1,897 files), LaunchTest + LeakTest pass, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66).

## Feature (build 25) — group titles on name tags, Settings -> 3D option
New feature at Nessa's request (2026-12-02), NOT a correction: the original has no Title parsing at all (smali confirms SLObjectInfo.parseNameValuePairs had only AttachItemID / DisplayName branches). Each avatar's active group title rides in the ObjectUpdate NameValue block's `Title` line — the same line Firestorm's LLVOAvatar reads via getNVPair("Title") for its name tag. Changes (Java in project + diag copy):
- SLObjectInfo: new public field `groupTitle` (+ getGroupTitle()). parseNameValuePairs resets it at the start of every parse (absent Title line -> empty, never stale) and gains a `Title ` branch mirroring the DisplayName 4-token skip, with one robustness tweak: a Title line whose value token is missing yields "" instead of the last metadata token. When the title changes across a parse, a new private updateNameTag() helper (mirroring updateAttachments) asks the avatar's DrawableAvatar to recompose its tag; the SpatialIndex lookup is null-safe before the drawable exists.
- DrawableAvatarStub: composition moved into composeNameTag(name) — name + "\n" + title when GlobalOptions.showGroupTitles is on and the title is non-empty; otherwise exactly the old single line. onChatterNameUpdated uses it; a new public refreshNameTag() re-composes from the retriever's current resolved name (the title-change entry point). DrawableHoverText / DrawableTextBitmap already render multi-line strings, so no renderer work was needed.
- GlobalOptions: `showGroupTitles` field + getShowGroupTitles() + `getBoolean("show_group_titles", true)` in updateFromPreferences (the legacyUserNames pattern). Default ON. Read live at composition time, so toggling takes effect on the next name/title refresh of each tag.
- Settings row: CheckBoxPreference android:key="show_group_titles" in res/xml/preferences_3d.xml (hosted by SettingsPage.Page3D), literal title "Show group titles in name tags" and literal summary, android:defaultValue="true" — no new string resources, R unchanged.
Resource rebuild (one-time, for the sandbox pipeline): base.apk regenerated with the modified preferences XML. merged-res/xml/preferences_3d.xml updated with the one file (the merged tree was verified byte-identical to project HEAD for this file before the change); aapt2 compile + link re-run with the documented flags (manifest from the rebuild workdir, min 26 / target 34 / versionCode 66 / versionName 3.4.2). The invocation was validated first: linking the UNMODIFIED merged tree reproduced the shipped base.apk (identical entry list and sizes, identical symbols.txt). The new base.apk has symbols identical to the old (R unchanged) and unchanged badging; `aapt2 dump xmltree` shows the show_group_titles CheckBoxPreference in the rebuilt base.apk AND in the final signed build-25 APK. Pre-change base.apk preserved as base.apk.bak-pre25 in the rebuild workdir. (In the AGP / Android Studio build the row comes from the project res/ directly — no manual step.)
Proof: plain-JVM harness NameValueParseTest runs the real parseNameValuePairs over wire-format NameValue payloads ("Name TYPE CLASS SENDTO value" lines): Title parsed in full including multi-word values, DisplayName handling unchanged, an absent Title line clears a previously set title, an empty or valueless Title line yields "" without throwing — ALL PASS (7 checks). Build 25: javac 0 errors (1,897 files), LaunchTest + LeakTest pass, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66). Notes: lumiya-rebuild-work/nametag-feature.md; feasibility audit: groups-and-nametags-audit.md Part B.

## Feature fix (build 26) — name-tag titles: line order, remote avatars, live toggle
Three on-device defects in the build-25 feature (Nessa, 2026-12-02 20:44). Java changes in project + diag copy.

1. **Title rendered BELOW the name; SL convention is title above.** Convicted: DrawableAvatarStub.composeNameTag returned `name + "\n" + title`. Fix: `title + "\n" + name` when the option is on and the title is non-empty; otherwise exactly the single name line.

2. **Other avatars' titles never show (own avatar's did).** Parse and storage were exonerated for remotes first: plain-JVM harness RemoteTitlePathTest drives the REAL creation path — SLObjectInfo.Companion.create + ApplyObjectUpdate, exactly as SLAgentCircuit.HandleObjectUpdate invokes them — and a remote instance's groupTitle is set at create() and survives later full updates, identical to the self path. Instance identity is code-verified (AvatarVisualState holds the same SLObjectAvatarInfo the parser writes; both drawable kinds compose from it; the UserNames SubscriptionPool delivers the current value on subscribe and on every update). The convicted break is in the build-25 refresh wiring: SLObjectInfo.updateNameTag() resolved the drawable ONLY via SpatialObjectIndex.getDrawableAvatar, which reads DrawableStore.drawableAvatarCache — the FULL drawable cache. Avatars drawn as stubs live in the separate drawableAvatarStubCache, and every remote past RenderSettings.avatarCountLimit (default "5") is drawn as a stub (DrawListAvatarEntry.addToDrawList). A stub's tag is composed only when its name resolves; if the Title-bearing parse lands after that composition (title set or changed by a later full ObjectUpdate — the exact case the change hook exists for), the refresh was silently dropped and the stub kept its name-only tag forever. Her own avatar always takes the full-drawable path, so its refresh landed — the reported self/remote asymmetry. Fix: updateNameTag() replaced by a public refreshNameTag() that refreshes BOTH caches; new getDrawableAvatarStub accessors on SpatialObjectIndex and the SpatialIndex facade mirror the existing getDrawableAvatar pair (DrawableStore.drawableAvatarStubCache is already a public field, so the store is untouched). Rig-proven in NameTagRigTest (below). Honest limit: the precise per-avatar on-device event ordering cannot be observed from the desk; what is proven is that the stub representation had NO refresh route at all in build 25 and has one now — and fix 3's settings refresh forces re-composition of every tracked tag in-session, so any tag composed before its title arrived is corrected live.

3. **Settings toggle had no visible effect.** Chain traced end to end: the CheckBoxPreference writes the default SharedPreferences; GlobalOptions.initialize() registers GlobalOptions as the change listener; onSharedPreferenceChanged -> updateFromPreferences reads "show_group_titles" into the field (rig-proven live: a commit() flip changes getShowGroupTitles() immediately, both directions) and publishes GlobalOptionsChangedEvent. The first links were never broken — the last one was: nothing re-composed already-built tag bitmaps on a settings change, and a static crowd produces no name/title refreshes (the build-25 note "takes effect on the next refresh of each tag" was wrong in practice). Fix at the architecture's existing seam: WorldViewActivity.onGlobalOptionsChanged (the @EventHandler that already handles this event for the sim-time override) now also iterates circuit.getGridConnection().parcelInfo.allObjectsNearby (a ConcurrentHashMap) and calls refreshNameTag() on every avatar info — re-composing full and stub tags in both directions without restart or relog. The handler's event wiring is code-traced (same @EventHandler mechanism as the pre-existing handler); the refresh path it invokes is rig-proven.

Proof: rig test NameTagRigTest (robo/tests) — real create() path for a remote avatar, real DrawableStore/SpatialObjectIndex enabled in the facade, stub cache populated exactly as DrawListAvatarEntry does, retriever resolvedName set by reflection: info.refreshNameTag() composes the STUB's tag as "Guardian of the Grid\nJane Doe" (title above name); option on + empty title -> "John Smith"; preference commit to false -> getShowGroupTitles() false and refresh re-composes to "Jane Doe"; commit back to true -> title returns. OK (1 test). Harnesses re-run against build-26 classes: RemoteTitlePathTest ALL PASS, NameValueParseTest ALL PASS (7 checks). Build 26: javac 0 errors (1,897 files), LaunchTest + LeakTest pass, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66). Cosmetic leftover: the settings summary text still says "under their name" (build-25 resource string) — left unchanged; build 26 has no resource changes. Files: render/avatar/DrawableAvatarStub.java (order), slproto/objects/SLObjectInfo.java (refreshNameTag dual-cache, public), render/spatial/SpatialObjectIndex.java + render/spatial/SpatialIndex.java (getDrawableAvatarStub), ui/render/WorldViewActivity.java (settings-change refresh-all).

## Feature fix (build 27) — name-tag toggle: EventBus lifecycle gap convicted; foreground re-apply added

On-device verdict on build 26 (Nessa, 2026-12-02 21:13): remote titles show and placement is right, but the Settings toggle STILL does not turn titles off. Build 26's refresh-all hung off WorldViewActivity.onGlobalOptionsChanged via GlobalOptionsChangedEvent; the rig had invoked the refresh directly, so the event-to-handler link itself was never proven — and in the real wiring it never fires in the failing scenario.

Step-1 conviction (all four links paper-traced):
(a) Preference store identity — CLEARED. SettingsFragment (ui/settings/SettingsFragment.java) extends PreferenceFragmentCompat and only calls addPreferencesFromResource; no setSharedPreferencesName/Mode anywhere in the tree, so its PreferenceManager uses the AndroidX default store — the same store GlobalOptions.initialize() reads and listens on (LumiyaApp.getDefaultSharedPreferences() -> androidx PreferenceManager.getDefaultSharedPreferences; original smali LumiyaApp$Companion confirms the identical call).
(b) Event registration lifecycle — CONVICTED. ThemedActivity.onStart() calls EventBus.subscribe((Activity) this) and onStop() calls EventBus.unsubscribeActivity(this) (original smali ThemedActivity has the identical pair — genuine original design, not an injury). Settings is a separate activity (SettingsActivity); while it is in front, WorldViewActivity is stopped and unsubscribed, and unsubscribeActivity removes all of its HandlerInfos from the bus. GlobalOptions' own listener (registered on the prefs object for the process lifetime, not lifecycle-bound) still updates the field and publishes GlobalOptionsChangedEvent, but the world activity is not subscribed at that moment, so build 26's refresh never ran; on return, onStart re-subscribes but nothing re-publishes or re-checks. The app itself acknowledges this lifecycle shape elsewhere: WorldViewActivity.onResume directly re-reads chat_over_3d / arrows_rotate_avatar / cam_button_enabled from the default prefs and rebuilds RenderSettings on every resume.
(c) Handler reality — CLEARED. @EventHandler on WorldViewActivity.onGlobalOptionsChanged confirmed in the compiled build-26 classes (javap -v shows RuntimeVisibleAnnotations: com.lumiyaviewer.lumiya.eventbus.EventHandler); other subscribers (SLVoice.java:228, SLSoundPlayer.java:928, StreamingMediaService.java:109, UserFunctionsFragment.java:560) receive the same event — it publishes fine; only the stopped activity misses it.
(d) Refresh loop — CLEARED on build-26 evidence (iterates the live parcelInfo.allObjectsNearby map, filters isAvatar(), refreshNameTag() reaches both drawable caches, rig-proven both directions). It simply never executed in the failing scenario.

Fix (project + diag copy; ui/render/WorldViewActivity.java only): the build-26 refresh-all loop is extracted into a public refreshAllNameTags(); onGlobalOptionsChanged now calls it AND records the applied value in a new field nameTagShowTitlesApplied; a new public applyGroupTitlesOptionOnResume() — invoked from onResume() alongside the existing direct pref re-reads — compares GlobalOptions.getShowGroupTitles() against the applied value and, on difference, refreshes every nearby avatar's tag and updates the record. The event path still covers changes made while the world activity is started; the resume seam guarantees the visible result after any Settings round-trip regardless of event timing.

Cosmetic fix bundled: the show_group_titles summary in res/xml/preferences_3d.xml now says the title appears ABOVE their name (build 25's resource text said "under"). base.apk resource rebuild repeated with the build-25 flow (pre-change backup base.apk.bak-pre27 in the rebuild workdir): aapt2 compile + link with the documented flags; symbols identical to pre-change, badging unchanged, APK entry list identical; aapt2 dump xmltree on the FINAL signed build-27 APK shows the corrected summary.

Proof: new rig test robo/tests/ToggleWiringRigTest.java — (a) a real AndroidX CheckBoxPreference attached through a real PreferenceManager + PreferenceScreen (the exact mechanism SettingsFragment uses) persists show_group_titles into the app default store (name com.lumiyaviewer.lumiya.phoenix_preferences), visible through LumiyaApp.getDefaultSharedPreferences(), and GlobalOptions' own listener flips getShowGroupTitles() live, both directions; (b) a WorldViewActivity instance (Unsafe-allocated, wired by reflection to an Unsafe-allocated circuit whose SLGridConnection.parcelInfo is a real SLParcelInfo holding the remote avatar in allObjectsNearby) — applyGroupTitlesOptionOnResume() re-composes the avatar's STUB tag from "Guardian of the Grid\nJane Doe" to "Jane Doe" after the framework toggle-off, is a no-op when nothing changed, restores the title after toggle-on, and refreshAllNameTags() re-composes directly. OK (1 test). Paper/javap-proven only: the one-line onResume() call into the seam (javap -c confirms onResume invokes applyGroupTitlesOptionOnResume; onResume itself is framework-guaranteed) and the EventBus registration lifecycle (source + original smali trace). Regression against build-27 classes: NameTagRigTest OK (1 test), plain-JVM harnesses NameValueParseTest ALL PASS (7 checks) and RemoteTitlePathTest ALL PASS. Build 27: javac 0 errors (1,897 files), LaunchTest OK (2 tests) + LeakTest OK (1 test), signed + apksigner-verified, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2); seam and helper confirmed present in the shipped classes2.dex. Files: ui/render/WorldViewActivity.java (refreshAllNameTags helper, nameTagShowTitlesApplied field, applyGroupTitlesOptionOnResume + onResume call), app/src/main/res/xml/preferences_3d.xml (summary wording).

## Feature (build 28) — toggle for group chat in the 3D view overlay

Nessa (2026-12-02 21:23): group chat messages render as fading-text "bubbles" over the 3D view, which is confusing; she wants a toggle for group chat only. Design source: lumiya-rebuild-work/group-bubble-audit.md (read-only feed trace). The overlay is ui/render/FadingTextViewLog — nearby chat, 1:1 IM and group chat all funnel ActiveChattersManager -> chatEventBus -> WorldViewActivity/CardboardActivity -> FadingTextViewLog.handleChatEvent, by original stock design (not an injury; the toggle is a new feature on faithful behavior). Java changes in project + diag copy (diag sources only; no diag binary built).

Event plumbing: ActiveChattersManager.ChatMessageEvent carried only isPrivate (== type User), so Group and Local were indistinguishable at the consumer. Extended with a boolean isGroup field + getIsGroup(), constructor now (ChatMessage, boolean isNewMessage, boolean isPrivate, boolean isGroup). Both construction sites updated — HandleChatEvent's bus post (isGroup = resolvedChatter.getType() == ChatterType.Group.ordinal()) and onMessageUpdated's update post (isGroup = chatterID.getChatterType() == ChatterType.Group). The only event consumers (WorldViewActivity.ChatEventHandler, CardboardActivity.ChatEventHandler) pass the event through untouched.

Gate: early return at the top of FadingTextViewLog.handleChatEvent — if the event isGroup and GlobalOptions.getShowGroupChatBubbles() is false, the event is dropped. One check in the single shared consumer covers both event flavors (new + update) and both 3D surfaces (flat + Cardboard VR). Deliberately NOT gated in ActiveChattersManager: DB insert, loaders (chat windows / ChatPanelView), unread counts and notifications are upstream and unaffected. Scoping: the gate suppresses all group-chatter overlay lines (session text, group notices, group system/invitation lines), matching the request. No live-apply seam needed: bubbles are per-message transient TextViews decided at arrival; already-visible ones expire in ~6 s.

Setting: GlobalOptions public field showGroupChatBubbles + getShowGroupChatBubbles() + getBoolean("show_group_chat_bubbles", false) in updateFromPreferences, mirroring showGroupTitles but default OFF (opposite of build 25 by design: this display was requested gone). Settings row: CheckBoxPreference android:key="show_group_chat_bubbles" in res/xml/preferences_3d.xml directly under the chat_over_3d row, literal title "Show group chat in 3D view", literal summary "Show group chat messages over the 3D view", android:defaultValue="false" — no new string resources, R unchanged.

Resource rebuild (sandbox pipeline): build-25/27 flow repeated. Backups base.apk.bak-pre28 / merged.zip.bak-pre28 / symbols.txt.bak-pre28. Flow re-validated first: linking the UNMODIFIED merged.zip reproduced the shipped base.apk (identical entry list/sizes and symbols). Modified preferences_3d.xml copied into merged-res/xml/ (merged copy verified byte-identical to project HEAD before the change); aapt2 compile --dir merged-res -> merged28.zip; aapt2 link (documented flags) -> base28.apk + symbols28.txt IDENTICAL to symbols.txt (R unchanged), badging unchanged, entry names identical; promoted to base.apk / merged.zip / symbols.txt. aapt2 dump xmltree shows the show_group_chat_bubbles CheckBoxPreference (defaultValue=false) in the rebuilt base.apk AND in the final signed build-28 APK.

Proof: new rig test robo/tests/GroupBubbleGateTest.java — OK (2 tests). (a) View-level, real FadingTextViewLog + real ChatMessage DBOs: option defaults OFF (via the real SharedPreferences -> GlobalOptions listener path); group+off -> no overlay child; local+off -> child; 1:1 IM+off -> child with "[IM] " prefix intact; group+on -> child; off again -> gated, and an update-flavor group event is a harmless no-op. (b) Plumbing, the REAL ActiveChattersManager.HandleChatEvent with events captured off the real chatEventBus: group chatter -> isGroup=true/isPrivate=false; local -> both false; user -> isPrivate=true/isGroup=false. Paper-traced only: the onMessageUpdated construction site (same expression shape, source-verified; its update-flavor post is exercised at the view level in (a)). Build 28: javac 0 errors (1,897 files), LaunchTest OK (2 tests) + LeakTest OK (1 test), signed + apksigner-verified, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2). Clean-build hygiene: BENTO probe strings occur 0 times in the final APK's dex (classes2/ held the diag probe compile before this build; compile2.sh replaced it). Files: slproto/users/manager/ActiveChattersManager.java (ChatMessageEvent isGroup + both construction sites), ui/render/FadingTextViewLog.java (gate + GlobalOptions import — the audit said the import already existed; it did not), GlobalOptions.java (field/getter/preference read), app/src/main/res/xml/preferences_3d.xml (settings row, project only).

## Diag build — BENTO probe extension: positions + mGroin (2026-12-03, diag copy ONLY)

Triggered by new on-device evidence (2026-12-03 01:20): a remote, adult-looking avatar with a groin-rigged attachment deformed into long spikes. mGroin is also an extension bone (SLSkeletonBoneID: ordinal 149, animatedIndex 123), but rounds 1–3 only ever read mWing2Left/mTail3, and BENTO-E read rotation basis only — joint world POSITIONS have never been observed, while bento-scale-audit.md and firestorm-bento-study.md both point at positions and the override-vs-shape-offset interaction. Changes are in the diag copy only (lumiya-rebuild-work/diag-project); the clean project tree is verified probe-free (0 BENTO/BentoProbeG/bentoE2 hits in app sources).

- BENTO-E (render/avatar/AvatarSkeleton.UpdateGlobalPositions, same ~2 s throttle): each bone section now also logs the world translation t=(elements 12,13,14), and a third section for mGroin(anim123) was added in the same format.
- BENTO-E2 (new line, same throttle block): the position INPUTS each of the three bones consumed at composition — base=(getBasePosition()) and off=(getPosition() − basePosition, the shape-offset contribution, exact by SLSkeletonBone's own definition), plus ovr=%b. There is no override flag to read: SLSkeletonBone.setPositionOverride() overwrites basePosition in place and nothing else mutates it, so ovr is computed as base != the SLDefaultSkeleton default (mWing2Left (−0.168,0.169,0.067), mTail3 (−0.168,0,0), mGroin (0.064,0,−0.097), epsilon 1e-5). Firestorm discards the shape offset while an override is active; Lumiya adds it on top — E2 logs both addends so the session log shows whether both landed on an overridden joint.
- BENTO-G (slproto/mesh/MeshRiggingData.BentoProbeG$app_debug): the slot scan now also finds mGroin (ordinal 149) and logs the jointWorld × IBM product for it in the identical BENTO-G format when a rig binds it. The Draw call chain (DrawableAttachments → DrawableObject → DrawablePrim → DrawableGeometry → MeshData → MeshRiggingData) is unchanged — it already delegates per rig.
- Deliberately NOT changed: the BENTO-C2/F scan gate still covers animatedIndex 106–122, so F does not dump mGroin's IBM and C2 does not list groin-only rigs; G covers the groin product on its own. Widening the C2/F gate is a possible follow-up if the G data calls for it.

Build: compile-diag.sh javac exit 0, 0 errors of 1,898 files; re-jar → D8 → assemble.py → zipalign → apksigner (test keystore) → ~/workspace/lumiya-phoenix-diag.apk (35,727,012 bytes, built 2026-12-03 08:25 UTC). Verified: LaunchTest OK (2 tests) + LeakTest OK (1 test) against the diag classes; javap shows AccountList$AccountInfo static field CREATOR; probe strings BENTO-A/B/C rig/C2 rig/D/E skel/E2 skel/F rig/G rig and "mGroin(anim123)" all present in the shipped classes2.dex (checked in the final APK); apksigner verify passes; aapt2 badging matches the original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2). Diag build only — no GitHub commit or release.

## Correction 28 — overridden joints keep the shape offset on top: Firestorm override rule adopted (build 29, genuine original behaviour changed at Nessa's request)

Found by the Bento hunt (2026-12-02/03): wings/tail fold and bunch on Nessa's small avatar while adult avatars render correctly; live probes cleared anim selection, rotation content, composed rotations and mesh->bone bindings, leaving joint POSITIONS as the unobserved factor. The scale audit (bento-scale-audit.md) showed size enters only via visual params, uniformly over all 133 bones, and that under Height the wing/tail bones receive additive offsets and no scale (tail offset x = -0.02 per joint in avatar_params.xml, byte-identical to the original APK) -- so on a small avatar those joints' positions are dominated by the offset term. The Firestorm study (firestorm-bento-study.md) then found the one mechanism with the exact size-dependent signature, in the interaction between mesh joint-position overrides and shape offsets.

NOT a decompiler injury: the rebuild's composition is instruction-identical to the original Phoenix smali, and stock Redux (lumiya-redux SLSkeletonBone.kt) has the identical code -- setPositionOverride replaces basePosition, and updateGlobalPos / getPositionX/Y/Z still add the bone's shape offset on top at every composition: effective local position = override x parent.scale + shapeOffset. Modern Firestorm does the opposite: LLJoint::setPosition(requested, apply_attachment_overrides) (indra/llcharacter/lljoint.cpp:336; flag defaults false, lljoint.h:233) DISCARDS the requested position and substitutes the active override; the skeletal-distortion apply passes the flag true (indra/llappearance/llpolyskeletaldistortion.cpp:217-219, comment SL-315), so while an override is active the joint's position IS the override and shape offsets never land on it. On removal, updatePos (lljoint.cpp:568) restores m_posBeforeOverrides (saved at first add, lljoint.cpp ~:432). Re-verified at those lines for this fix. At adult Height ~= 0 the added term is ~0 (measured 0.13 mm), so adults are unaffected; at Height -2.3 each overridden tail joint gains +0.046 in x and each wing joint up to (0.035, -0.035), accumulating down the chain -- the observed fold.

Lifecycle check (decides the implementation shape): in Phoenix, overrides are applied exactly once per skeleton -- SLSkeleton.applyJointTranslations is called only from the AvatarSkeleton constructor (AvatarSkeleton.java:74), and DrawableAvatar.doShapeParamsUpdate (DrawableAvatar.java:776) builds a WHOLE NEW AvatarSkeleton and swaps it in whenever shape params or the rigged-mesh set change. Overrides are never removed from or re-applied to a live skeleton, so Firestorm's m_posBeforeOverrides save/restore has no counterpart need here: a per-bone flag set at override time is exact for the skeleton's whole life.

Fix (project + diag copy, deliberate deviation from the original, C15/C26/C27 precedent; slproto/avatar/SLSkeletonBone.java only): new field `positionOverrideActive`, set true in setPositionOverride; the shape offset is gated on it at both composition seams -- getPositionX/Y/Z return basePosition alone while an override is active, and updateGlobalPos composes with effective offset (0,0,0) for overridden bones. Bones without overrides are completely unaffected; scale handling, rotations, the last-writer-wins winner rule, pelvis-to-foot and deformHierarchy are untouched. NOT adopted from Firestorm: the greatest-UUID winner rule, scale overrides / mLockScaleIfJointPosition (not parsed by Lumiya at all), and the 0.1 mm override threshold -- out of scope, noted in the study.

Proof before build: new rig test robo/tests/OverrideOffsetGateTest.java builds REAL AvatarSkeletons through the full constructor path (applyJointTranslations, then shape deform) with overrides on mTail3 (-0.20, 0.01, 0.02) and mWing2Left (-0.19, 0.18, 0.05), for a small shape (Height byte 0 = value -2.3, other params at authored defaults) and an adult shape (Height value 0). PRE-fix classes: small-shape displacement (composed - override) == measured shape offset component-for-component -- mTail3 (+0.0460, 0, 0), mWing2Left (+0.0345, -0.0345, 0), matching the study's prediction; adult displacement 0.0001 (the byte-quantized Height residual). POST-fix classes: displacement (0,0,0) for both bones and both shapes; composed world delta for mTail3 equals the override-only prediction exactly (-0.0780, 0.0100, 0.0200); non-overridden mTail4 keeps its offset locally and its world position shifts by exactly its parent's delta. OK (1 test). Rig note: the test needs the asset-bearing resource APK (robo/base-assets.apk = base.apk + the 225 merged assets, via robo/testroot2) because SLAvatarParams.<clinit> reads character/avatar_params.xml through LumiyaApp's AssetManager, which the stock rig's base.apk cannot serve; harness/stubclasses rides first on the classpath for the pure-Java DirectByteBuffer stub (SLBaseAvatar -> SLPolyMesh loads the native rawbuf library otherwise). Regression: LaunchTest OK (2), LeakTest OK (1), NameTagRigTest OK, ToggleWiringRigTest OK, GroupBubbleGateTest OK (2).

Build 29: javac 0 errors (1,897 files), D8 -> assemble (2 dex, 15 .so, 225 assets, 133 jar resources), signed + apksigner-verified, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2). javap on shipped classes shows the positionOverrideActive field; the string is present in the final APK's classes2.dex; BENTO probe strings occur 0 times in the final APK's dex (clean build). Honest limit: the fix changes behaviour ONLY for bones whose worn meshes carry alt-bind joint-position overrides; if a given wing/tail rig carries none, its joints are untouched by this change and the BENTO-E2 diag data (base vs off per bone, ovr flag) remains the fallback evidence for that case. Files: slproto/avatar/SLSkeletonBone.java (flag + gate in setPositionOverride, getPositionX/Y/Z, updateGlobalPos).

## Correction 29 — override admission threshold: default-restating alt-bind entries never become overrides (build 30, completes Correction 28)

Motivating evidence (on-device, build 29): the tail is FIXED (hangs naturally), but the wings are now OVER-STRETCHED -- spread too wide and taut. The wing-override merge audit (wing-override-merge-audit.md) convicted the mechanism: Lumiya admits an override entry for EVERY joint a worn mesh lists in joint_names with an alt_inverse_bind_matrix, with no admission test (MeshData.java skin parse; merge is plain last-writer-wins over the ConcurrentHashMap-backed riggedMeshes set, identical in Java/smali/Redux). Her 85-joint body rig therefore contributes wing entries authored at the standard skeleton's span; C28 changed the wings at all only because those entries activated positionOverrideActive, and with the shape offset now discarded the wing joints sit at the raw (adult-span) values. The tail's overrides come from dedicated tail rigs whose entries are genuinely non-default, so C28 fixed it. C28 had adopted Firestorm's composition rule (discard the offset while an override is active) WITHOUT the admission gate that decides which entries earn override status in Firestorm. C29 adopts the gate, completing the rule.

Firestorm gate semantics, re-read at the source for this fix: LLVOAvatar::addAttachmentOverridesForObject calls addAttachmentPosOverride only when pJoint->aboveJointPosThreshold(jointPos) (indra/newview/llvoavatar.cpp:7873-7877). LLJoint::aboveJointPosThreshold (indra/llcharacter/lljoint.cpp:398-403): diff = pos - getDefaultPosition(); returns diff.lengthSquared() > LL_JOINT_TRESHOLD_POS_OFFSET^2, with LL_JOINT_TRESHOLD_POS_OFFSET = 0.0001f m (0.1 mm, lljoint.h:57) -- a EUCLIDEAN (squared-length) comparison, strictly greater, against the joint's authored default position (mDefaultPosition, set once at joint setup from the skeleton XML, llavatarappearance.cpp:656). An entry at or under 0.1 mm from default never becomes an override and the shape offset keeps applying to that joint.

Fix part 1 (project + diag copy; slproto/avatar/SLSkeletonBone.java, setPositionOverride): the incoming translation is compared against the bone's defaultBasePosition -- captured at construction from the SLDefaultSkeleton data and never mutated, the exact analog of Firestorm's mDefaultPosition; at apply time (AvatarSkeleton constructor -> SLSkeleton.applyJointTranslations, the only caller) basePosition still holds that default. If the squared distance is <= (0.0001f)^2 the entry is ignored ENTIRELY: basePosition is NOT replaced and positionOverrideActive stays false, so the bone composes exactly as if the mesh had listed no entry for it (default + shape offset, pre-C28 behaviour for that bone). Choice documented: the sub-threshold value does not replace basePosition -- numerically immaterial (<= 0.1 mm) and it keeps getBasePosition()-based reads coherent (base == default iff no override is active, which is what the BENTO-E2 diag's value-based ovr flag assumes). A supra-threshold entry behaves exactly as C28 (base replaced, flag set, offset discarded).

Fix part 2 (project + diag copy; slproto/mesh/MeshData.java, alt_inverse_bind_matrix block): Firestorm's validity gate (llvoavatar.cpp:7836-7845 -- overrides processed only when bindCnt > 0 && bindCnt == jointCnt, else the mesh's overrides are ignored entirely) DOES map cleanly onto this parse, so it is adopted too: the jointTranslations map is now built only when altIbmNode.getCount() == ints.length (joint_names count, capped at MAX_RIGGED_MESH_JOINTS as everywhere in this parse). Previously a short alt array was indexed out of bounds by the entry loop (floats3[(i9*16)+12..] with no bounds check -- an ArrayIndexOutOfBoundsException during mesh load) and a long one silently truncated; now a count-mismatched mesh simply contributes no joint translations and renders/skins normally, as in Firestorm.

NOT adopted (unchanged from C28): the greatest-UUID winner rule (Lumiya's merge stays last-writer-wins -- a separate, order-dependence question), scale overrides / mLockScaleIfJointPosition (not parsed by Lumiya).

Proof before build: robo/tests/OverrideOffsetGateTest.java extended with defaultRestatingOverrideIsNotAdmitted (real AvatarSkeletons, small shape Height = -2.3 unless stated): (a) mWing2Left override exactly equal to its default (-0.168, 0.169, 0.067) -> base stays the default and composed == no-override composed (-0.1335, 0.1345, 0.067), i.e. the (+0.0345, -0.0345, 0) offset applies again; (b) override 0.05 mm off the default -> same, value not adopted; (c) mTail3 override 0.2 mm off its default -> admitted, composed == override, offset discarded; (d) adult shape with an equal-to-default override -> composed unchanged. OK (2 tests) including all C28 assertions (genuine overrides on mTail3/mWing2Left: displacement (0,0,0), world deltas exact, mTail4 keeps its offset). Regression: LaunchTest OK (2), LeakTest OK (1), NameTagRigTest OK (1), ToggleWiringRigTest OK (1), GroupBubbleGateTest OK (2).

Build 30: javac 0 errors (1,897 files), D8 -> assemble (2 dex, 15 .so, 225 assets, 133 jar resources), signed + apksigner-verified, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2); threshold comparison present in shipped SLSkeletonBone bytecode (javap); BENTO probe strings occur 0 times in the final APK's dex (clean build). Honest limit: the threshold cures the wings only if the winning wing entries in her worn set are default-restating (sub-case a3 of the audit). If the body rig's wing entries are genuinely non-default adult-span values AND win the merge, the threshold admits them and the wings stay over-stretched -- then the winner-rule question (hash-order vs Firestorm's greatest-UUID) reopens, and the BENTO-E2 diag data (winning base value per wing bone) remains the discriminator. Files: slproto/avatar/SLSkeletonBone.java (threshold gate in setPositionOverride), slproto/mesh/MeshData.java (count-equality gate in the alt-bind block).

Diag build — REBUILT 2026-12-03 (16:56 UTC, diag copy ONLY): recompiled fresh from current diag-project sources so the diag now carries Corrections 28+29 (the 08:25 UTC diag binary predated them and must not be resent). Probes widened for the remote arms/face deformation case: BENTO-EA (arm chain basis+translation, anim 8-15), BENTO-EF (facial subset: mFaceEyeAltLeft/Right, mFaceCheekUpperLeft/Right, mFaceJaw, mFaceChin), BENTO-E2A (arm base/off/ovr), BENTO-E2F (ALL mFace* bones, anim 30-75), BENTO-E2H (all mHind* bones, anim 124-132; E2 ovr now derived against a pristine SLDefaultSkeleton instance); BENTO-F/BENTO-G watched slots extended to arm anim 8-15. Verified: javac 0 errors (1,898 files), LaunchTest + LeakTest pass, CREATOR in-binary, C28 field + C29 threshold constant and MeshData count-equality gate in shipped bytecode, all probe strings (incl. BENTO-EA/EF/E2A/E2F/E2H) in the final APK's dex, badging matches original.
Diag build — REBUILT 2026-12-03 (17:39 UTC, diag copy ONLY): one new probe, BINDSHAPE, in MeshData.SetupBuffers30 — logs the bindShapeMatrix elements [0],[5],[10],[12],[13],[14] + 3x3 det immediately BEFORE the uBindShapeMatrix glUniformMatrix4fv write (rig id = identityHashCode of the MeshRiggingData, pairing 1:1 with BENTO-G), plus a BINDSHAPE-RB line reading the uniform back via glGetUniformfv from the same program handle/location immediately AFTER the write; ~2 s throttle per MeshData instance; no lod= field (LOD not available at that call point). Targets the cm-authored mesh collapse: the parser is proven to read the compensation into the field (bindshape-asset-probe.md), so this separates field-lost-before-write from fault-below-write. Verified: javac 0 errors (1,898 files), LaunchTest + LeakTest pass, CREATOR in-binary, C28 field + C29 threshold constant in shipped bytecode, BINDSHAPE/BINDSHAPE-RB and all BENTO probe strings in the final APK's dex, badging matches original, apksigner verify passes. Clean tree untouched (0 BINDSHAPE hits). Diag only — no GitHub.

Correction 30 (build 31): glTF OPAQUE materials ignore baseColorFactor alpha in the face tint

Root cause (te-alpha-audit.md, bindshape-session-analysis.md, bindshape-route2-audit.md): SLObjectInfo.gltfFace applied tintRGBA(source, material.baseColorFactor) unconditionally -- factor alpha included -- and alphaMode is consulted nowhere in the render path. Genuine original Phoenix bug, instruction-identical to the original smali; NOT a decompiler injury. Per the glTF spec, an OPAQUE material renders fully opaque and its factor alpha is ignored. Real content ships OPAQUE materials with baseColorFactor [1,1,1,0]: of the 280 materials tinted in the 2026-12-03 10:42 MST session, five carry factor alpha 0 verbatim (four with no alphaMode key = OPAQUE, one MASK with cutoff 1.0). Tint x 0 -> stored TE color top byte 0xFF -> DrawablePrim.getFaceRenderMask == 0 on every affected face -> the prim never binds in either GL30 rigged pass, so MeshData.SetupBuffers30 never runs for it (the cm-sleeve collapse: the kimono sleeves of Karasu Kuro, mesh assets f22e8315/2aa924af -- 14 rigs with zero BINDSHAPE lines in the session log while the same skeleton's 24 healthy rigs logged 105). Why the original build never showed it: Correction 15's envelope bug made fromAssetJSON return null for every material asset, so the tint path was dead code in the original; the C15 fix (build 15) switched materials on and exposed the latent bug -- two original bugs cancelling out. Milder form: OPAQUE materials with 0 < alpha < 1 demoted faces to the alpha pass. All draw routes, the mask gate, the wire TE parse, the tint arithmetic and the material parse are smali-faithful and were NOT patched.

Fix (slproto/objects/SLObjectInfo.java, gltfFace only): when material.getAlphaMode() == GLTFMaterial.ALPHA_MODE_OPAQUE, tint with a clone of baseColorFactor whose [3] is forced to 1.0f. RGB tinting untouched; BLEND/MASK keep the factor alpha; the material's live factor array is never mutated. A labeled deviation from the original (C15/C26/C27 precedent), taken from the glTF spec, shipped at Nessa's instruction 2026-12-03.

Proof: robo/tests/TintAlphaGateTest.java OK (1 test), discrimination-verified (fix stashed -> test fails; restored -> passes; BLEND/MASK alpha-0 faces stay transparent). Regression: LaunchTest OK (2), LeakTest OK (1).

Build 31: javac 0 errors (1,897 files), D8 -> assemble (2 dex, 15 .so, 225 assets, 133 jar resources), signed + apksigner-verified, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2); dexdump shows the getBaseColorFactor -> getAlphaMode -> clone -> 1.0f -> tintRGBA sequence in gltfFace; 0 BENTO/BINDSHAPE probe strings in the final dex (clean build). Honest limits: rig-proven, on-device verdict owed -- the kimono avatar's sleeves (and the same outfit's face rig) should render instead of vanishing; the one MASK alpha-0 material is intentionally untouched (spec renderers discard it too); object-to-rig correlation in the session log remains unprovable, so the on-device look is the verdict. Files: slproto/objects/SLObjectInfo.java (gltfFace).

## Feature (build 32) — Run toggle: persistent AlwaysRun button above Ground Sit

Commission (Nessa, 2026-12-04): "a run button toggle added to the gui, add it above the ground sit button", with source delivered alongside. Base: pristine build 31 (b11d9d7); the delta is the toggle only.

The codebase had no run state at all: the AGENT_CONTROL_FAST_* constants exist in SLMoveEvents and SendAgentUpdate already ORs the FAST bits into every movement flag (verified instruction-identical in the original smali), but nothing ever told the simulator the agent's run preference, so the avatar walked. The Linden-protocol run mechanism is the agent's AlwaysRun flag, pushed with the reliable SetAlwaysRun message (Firestorm llagent.cpp: LLAgent::setAlwaysRun()/clearAlwaysRun() -> sendWalkRun()). Lumiya already contained a complete, never-sent SetAlwaysRun message class -- this feature wires it up at the same layer Firestorm uses: SLAvatarControl gains a per-circuit isAlwaysRun flag with getAlwaysRun()/setAlwaysRun(boolean); on change, setAlwaysRun sends SetAlwaysRun { AgentID, SessionID, AlwaysRun } reliably via the existing SendMessage path (SendAlwaysRunMessage(), modelled on SendAgentAnimation). ON = the simulator treats the already-sent FAST movement flags as running, so the avatar runs whenever it moves; OFF = normal walk. The state lives in the per-circuit SLAvatarControl for the whole world session (a fresh circuit starts at walk, matching the sim default, and the button re-syncs from the control instance).

UI (res/layout/world_view.xml, @id/bottom_button_controls_layout): the ground sit button was a direct child of the bottom control row; it is now the lower element of a small vertical LinearLayout in the same slot whose upper element is the new button_run_toggle -- Run sits directly above Ground Sit, immediately left of Stand Up, right of the movement D-pad. The button follows the panel's conventions (ImageButton, @dimen/fab_button_diameter square, 14dip padding, white 24dp glyph -- the official Material "directions_run" icon, new res/drawable/icon_material_run.xml). Visibility is gated in updateObjectPanel() by the same showMoveControls condition as the D-pad, and it fades with the rest of the overlay. The panel has no selected-state idiom, so the ON state is a new background selector (res/drawable/fab_shape_move_control_run.xml -- a copy of fab_shape_move_control.xml plus a state_selected item reusing the pressed artwork's accent-filled circle), driven by setSelected() synced from avatarControl.getAlwaysRun() in updateObjectPanel(), so the indicator cannot drift from the real state. WorldViewActivity gains onRunToggleButton() (flips the flag, refreshes the panel) wired in initContentView; WorldViewBinding gains the buttonRunToggle field through the bind chain.

Resource pipeline: builds 25-28's flow on the build copy's own merged-res -- link of the unmodified copy first reproduced the shipped base.apk; symbol table gained exactly 4 symbols (id/button_run_toggle, drawable/icon_material_run, drawable/fab_shape_move_control_run, string/description_run_toggle), none removed; R regenerated from the new link, then fix_styleable_indices applied (8,095 processed, 4,109 corrected, 0 unresolved -- the first rig run reproduced the exact C3 launch crash and the fix eliminated it).

Proof: javac 0 errors (1,897 files); LaunchTest OK (2 tests), LeakTest OK (1 test), WorldViewTest OK (1 test -- WorldViewActivity created against the new resources, exercising the modified binding chain and panel update with the new button present); D8 -> assemble (2 dex, 15 .so, 225 assets, 133 jar resources), signed + apksigner-verified, badging matches original (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2); in-dex check shows setAlwaysRun / SendAlwaysRunMessage / onRunToggleButton; aapt2 xmltree on the shipped APK confirms the run toggle directly above ground sit with the run icon and selector background. Files: slproto/modules/SLAvatarControl.java (flag + SendAlwaysRunMessage), ui/render/WorldViewActivity.java (wiring + sync), databinding/WorldViewBinding.java (buttonRunToggle field), res/layout/world_view.xml (stack), res/values/strings.xml (description_run_toggle), res/drawable/icon_material_run.xml (new), res/drawable/fab_shape_move_control_run.xml (new).

## Release (build 34) — unified line published: features + rendering fixes on build 32

Commission (Nessa, 2026-12-04): publish the current unified test line as the build 34 release, with README and these notes updated. Base: build 32 (ec7efdd). The delta is the accumulated unified line, each item harness-proven before delivery and verdicted on-device by Nessa.

Features: clickable profile links in profile text (ProfileTextLinkifier across the profile tabs); long-press your own avatar in the world view opens a worn-items Inventory panel (WornItemsPanelView + WornItemRemover) for removing attachments and wearables in-world (the original's own-avatar pick discard in WorldSurfaceView was removed so the long-press reaches the panel); animesh support — a port of Firestorm's LLControlAvatar (extra-param 112 ANIMATED flag; the ObjectAnimation message routed SLAgentCircuit -> SLParcelInfo -> SLObjectInfo; worn animesh is inert — not drawn while worn).

Rendering fixes: mesh rigging interning restored (MeshRiggingData.hashCode returns 0 as in the original, so interning works — partial deformation improvement on its own); shape x animation composition corrected (animated joint translations compose with shape offsets per the Linden viewer; parent scaling applied to the composed offset); face classification for rigged meshes — faces with placeholder TE alpha draw from their texture when they carry no material ID (the pet/attachment never-draw family), bake-placeholder (BOM) faces are exempt so BOM skins render correctly, and faces whose glTF material resolves MASK/BLEND now take their alpha from the material's own baseColorFactor instead of being culled when the material lands (the vanishing-ears mechanism); joint-position overrides compose per-mesh with provenance — greatest mesh UUID wins, pelvis takes its winner instead of summing candidates (MeshJointTranslations); a VAO attribute-layout capture guard (VaoLayoutGuard in DrawableGeometry) drops and recaptures a vertex-array set whose captured layout does not match the drawing route, fixing avatars that deformed when their pose went live. Worn-PBR investigation closed by rig proof: born-attached objects' material IDs are absent from the wire data this client receives (the unpacker and parenting paths were exonerated by WornMaterialUnpackerTest) — no client change was made for it.

Proof: the full rig board green on the shipped classes — LaunchTest (2), LeakTest (1), OverrideProvenanceTest (7, incl. regression identity on 279 real winner decisions captured from Firestorm sessions), VaoLayoutGuardTest (12), FaceMaterialMaskTest (6), AnimeshControlAvatarTest (9), Unified2FeaturesTest (12), WingDeltaHarnessTest (3), ShapeAnimCompositionHarnessTest (4), BlendUnitDisciplineTest (3), C31InternTest PASS. Build: javac 0 errors (1,904 files), D8 -> assemble (2 dex, 15 .so, 225 assets, 133 jar resources), signed with the recovery test key + apksigner-verified, badging matches (com.lumiyaviewer.lumiya.phoenix, versionCode 66, versionName 3.4.2). On-device verdicts (Nessa): unified10 "works great, no new errors or deforming issues" and fixed her big character's ear placements; unified11 "the girl did not fold"; unified12 "everything and everyone rendering really well". Known remaining issue, accepted by Nessa: one avatar class (Karasu's hair) still deforms — an original-Phoenix bug, hunt closed at her direction.

## Release (build 35) — worn animesh corrected, facing snap, sound rules, camera save

Commission (Nessa, 2026-12-05): publish the accumulated test line (internal builds 35-44) as the public build 35 release, versionName "35" / versionCode 77, with README and these notes updated. Base: build 34 (02b3cc7). The source delta is 17 files.

Worn animesh corrected to the reference model: the build-34 port's guards (registry refusal for attached roots, isAttached() kill switches, the SLParcelInfo ObjectAnimation drop, the inert skip in DrawableAttachments) are removed; a control avatar is created for any ANIMATED-flagged linkset, attached or not; worn prims skin to the control avatar's own skeleton and its ObjectAnimation stream plays while worn; the wearer contributes only the attachment point's world transform as root anchor. Proven against Firestorm's own session log (control avatars created after attach, overrides folding into the control avatar, no teardown at detach) and by AnimeshControlAvatarTest (12). A swap-time fold (fresh skeleton uploaded before its first composition) is fixed in the same line: compose-on-swap plus a draw-side refusal to upload a never-composed skeleton.

Facing snap fixed (original Phoenix bug): animation rotation keys decode with w forced >= 0, so a pelvis yaw track crossing the +/-180-degree seam has adjacent keys with quaternion dot ~ -1; LLQuaternion.setLerp blended them with no hemisphere correction and the mid-segment sample collapsed to near-identity — facing snapped away and back every loop, only in seam-crossing animations. setLerp now negates the second operand when dot < 0 (Linden's nlerp check); its only caller is AnimationRotKeyframe.setInterpolated. Harness: seam pair sweeps 167.5 -> 0.0 -> -167.5 degrees before, 172 -> 188 smoothly after; non-seam pairs bit-identical. On-device verdict (Nessa): "The flip stopped and worked great."

Sound rules (Nessa's classification and distance rulings): sources not connected to an avatar are classed AMBIENT in SLSoundPlayer.sourceClassFor; positioned sources postpone (attached) or drop (one-shot triggers) until the agent position is known instead of playing at full volume on a null distance. On-device verdict (Nessa): "Sounds seem fixed."

Camera position save/reset: the stock manual-camera button gains Save and Reset buttons beside it while camera mode is on (HUD and camera buttons swapped in the top cluster). Save captures the framed eye into the follow offset that reproduces it (CameraParams.captureOffsetFromCurrentFraming) and persists it (CameraSavedOffset, SharedPreferences); leaving camera mode adopts the saved offset after the stock re-seat; entry applies it; Reset clears to the default. With no saved offset, entering/leaving camera mode is byte-for-byte stock. An earlier floating-panel design (internal builds 40/42) was removed at Nessa's direction in favour of this one. Also in this line: an in-app What's New page (whatsnew_array, 31 items for version 35).

Proof: full rig board green on the shipped classes — LaunchTest (2), LeakTest (1), WhatsNewTest (1), CameraOffsetTest (5, incl. captureKeepsFramingAcrossCameraModeExit and noSavedOffsetExitIsStock), SoundClassGateTest (2), OverrideProvenanceTest (7), VaoLayoutGuardTest (12), FaceMaterialMaskTest (6), Unified2FeaturesTest (12), WornMaterialUnpackerTest (6), WorldViewTest (1), C31InternTest PASS, FacingFlipHarness ALL PASS; shape rig: AnimeshControlAvatarTest (12), WingDeltaHarnessTest (3), ShapeAnimCompositionHarnessTest (4), BlendUnitDisciplineTest (3). Build: javac 0 errors (1,905 files), D8 -> assemble (2 dex, 15 .so, 225 assets, 133 jar resources), signed with the recovery test key + apksigner-verified; the shipped APK badges versionName "35" / versionCode 77 (the manual pipeline stamps at link time; app/build.gradle keeps the recovered 66 / "3.4.2"). Known remaining item, unchanged from build 34: one avatar class (Karasu's hair) still deforms — an original-Phoenix bug, hunt closed at Nessa's direction. The worn-animesh anchor on small-stature shapes was audited to the composition algebra (anchor-term-audit.md): with the wearer's pelvis override in the fixture the composition is correct; no code change was made.

## Release (build 36) — transparent-texture handling restored to build 32

Commission (Nessa, 2026-12-05): on build 35, transparent textures behaved oddly across the board (not only PBR): a script-alpha touch overlay stuck visible at rest, tint/lace layers smeared, alpha-state footwear showed through itself. Two repair attempts on the current machinery (internal builds 36/37: a pass-2 depth-mask bracket, then a back-to-front sort plus an authored-alpha provenance rule) did not cure it on-device — the depth bracket made layering worse. Nessa directed restoring the build 32 behaviour, which she verdicted good, and the release ("we need to release it either way"). Base: build 35 (9049e0c). The source delta is 7 files.

The restoration: a delta census (build 32 = ec7efdd vs the current line) found gltfFace/tintRGBA identical in both trees — the PBR composition never changed; all 9 deltas sat in the face classification/promotion layer grown after build 32 (FIX1/FIX2 classification, the NOID alpha-0 promotion with its HUD/rigged/BOM exemptions, fix 4's classifyFaceMaterialOpaque + restoreMaterialFaceAlpha, the build-37 authoredAlphaFaceMask provenance) plus the 36/37 pass-2 experiments. Build 36 removes all of it: DrawablePrim.java and PrimDrawParams.java are build 32's files wholesale (one retention: getBindShapeMatrix, needed by worn animesh, which postdates 32); SLObjectInfo is surgically restored to build-32 shape (withGLTFMaterials as in 32; the authored-alpha observation and HUD threading deleted); GLTFMaterialStore.resolvedMaterial removed (its only consumers were the removed rules); the depth bracket and sort are out of DrawableAttachments.Draw and ControlAvatar.drawPrim. The mask rule is build 32's: mask 0 iff the stored colour's top byte is exactly 0xFF; the TE byte is stored verbatim.

Settled during the census, from build 32's code: the fix-4 target population (MASK/BLEND materials over placeholder-alpha-0 TE colours) never appeared on build 32 at all — culled from the first frame, there being no promotion machinery; the "draws at attach, vanishes when the material lands" dynamic existed only on the unified line. Known price of this release, stated in the README: that population returns to its build-32 state (not drawn). Nessa's verdict on the restored build (internal stamp 38): "Fixed."

Proof: pipeline re-validated against the previous build before use; javac 0 errors (1,905 sources); shipped dex = 15,502 classes; dexcheck ALL PASS (14 checks — every removed symbol occurs 0 times in the shipped dex, glDepthMask invocations in both restored draw methods = 0, the 2-arg build-32 mask present); full rig boards green, including the restored build-32 FaceMaterialMaskTest (3). The release APK is the verdicted build restamped only: versionName "36" / versionCode 81, dex md5-identical to the tested build, base-APK diff = AndroidManifest.xml only. Signed with the recovery test key + apksigner-verified (app/build.gradle keeps the recovered 66 / "3.4.2"; the manual pipeline stamps at link time).

## Release (build 37) — texture refresh button

Commission (Nessa, 2026-12-05): a GUI button that reloads all textures in the vicinity, like the desktop (Firestorm) viewer's texture-refresh keypress; placed directly below the AnimSync button at her direction. Base: build 36 (8c729a7). The source delta is 15 files.

Firestorm's refresh destroys each distinct texture used by an object (TE diffuse + normal/specular + all glTF slots; sculpt maps via a mesh-rebuild callback) so the fetch -> decode -> GL chain re-runs. Lumiya's version (new res/textures/TextureRefresher.java) applies that per-texture destruction to the whole loaded scene and goes one step further on disk so the reload is a genuine network re-fetch: per distinct texture it drops the decoded raw files (both quality variants), the .jp2 (both paths), the fetch-failure bookkeeping (new TextureCompressedCache.clearFetchState — cooldown/streak/settled-failure), the TextureCache and GLTextureCache entries, then resets every face holder (GLCleanup) so faces re-request next frame. Covered set: all live DrawablePrims in the prim cache (rezzed objects, attachments, HUDs, animesh) plus full avatars' baked/BOM body-part textures. Exclusions: terrain, sculpt maps (geometry inputs; no safe Lumiya hook for Firestorm's rebuild callback), name-tag/text and particle textures, impostor stubs; one limit — a body part's morph copy of the decoded image refreshes only on its next appearance update (the drawn texture refreshes fully). A failed re-fetch is re-covered by the faces' normal retry; in-flight fetches at press time may land with their in-flight copy (the same race as Firestorm; a second press covers it); an empty scene reports 0.

UI: a new vertical stack (anim_sync_stack_layout) at AnimSync's slot in the top cluster — AnimSync on top, texture refresh directly beneath (the Run/Ground-Sit idiom); new Material refresh icon (res/drawable/icon_material_refresh.xml); the handler mirrors AnimSync's (Debug log + toast "Reloading N textures").

Proof: pipeline re-validated against build 36 before use; javac 0 errors (1,906 sources); shipped dex = build 36's 15,502 classes + exactly 2 new (TextureRefresher, the click listener); new rig test TextureRefreshTest OK (2 — a fixture scene of 2 prims sharing a texture + a baked avatar part refreshes exactly 4 distinct textures, per-layer deletion/invalidation/face-reset verified, an out-of-scene control texture untouched in every layer); full standard + shape boards green; in-binary dexcheck ALL PASS (16 checks, incl. the compiled stack order). The release APK is the tested build restamped only: versionName "37" / versionCode 83, dex md5-identical, base-APK diff = AndroidManifest.xml only. Signed with the recovery test key + apksigner-verified (app/build.gradle keeps the recovered 66 / "3.4.2"; the manual pipeline stamps at link time).
