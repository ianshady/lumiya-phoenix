# Lumiya Phoenix — build 68 (TEST BUILD, never published)

Build 68 is the fix `pelvis-anchor-audit.md` §17 convicts.
Nessa redirected the hunt on 2026-12-08 (10:31–10:39 MST) to
her own worn animesh — "When I wear a full skeletal animesh
its always on the ground not where it should be", "the pelvis
animesh attachment is still not connected to her visually",
"I think its because of how we have animesh set up" — and
dated the fault herself: "Remember we changed the rule about
animesh not merging with the original avatar skeleton, we
fixed how animesh was rendering when we did that but also I
said it wasn't placed right, each animesh I wore appeared on
the floor between my feet." This is also the build-37 open
item ("worn animesh sits at her FEET — attachment-point
position not registered"), never closed. The audit found the
divergence between what the probes compute and what the draw
submits; the fix delivers the composed placement to the
shader. **All build-67 staging (GEOM/GEOMW/ALPHA/ANIM/
BINDCENSUS) is retained unchanged; the builds 45/46/51/53
fence is untouched — the skeleton separation stays; only the
placement's delivery changes.** Everything else is build 67 —
the build-62 controls, the build-63 text compensation, the
build-64 DiagLog, the build-65/66/67 probes.

- Package `com.lumiyaviewer.lumiya.phoenix`, versionCode
  **126**, versionName **"68"**, test keystore (signer
  identical to builds 37–67; update-installs over them).
- **The log file is `Downloads/lumiya-debug-log.txt`** —
  unchanged; DiagLog's build stamps now read 68.
- Series-77 pipeline in `build-tools/` (`compile-77.sh` /
  `compile-tests-77.sh` / `make-classes-jar-77.py` /
  `d8-77.sh` / `link-77.sh` / `assemble-77.py`). Run on the
  unmodified build-67 tree first, it reproduced build 67's
  shipped dexes bit-for-bit (`classes.dex` md5
  `f30dde5f9f2d2252375d57d514f4c130`, `classes2.dex` md5
  `a3bd1918d8ced39ba10164a3bb36c49b`).

## The conviction (§17, in one paragraph)

The GEOM probe and the GL30 draw consume the same palette,
the same invBind/bindShape tables and the same jointWorld
array — but **not the same model frame**.
`RenderContext.setupRiggedMeshProgram` uploads
`uObjWorldMatrix` from the objWorld stack top **at setup
time**, and `DrawablePrim.DrawRigged30` never re-applies it.
`ControlAvatar.drawPrim` is the one caller that changes the
stack top between setup and draw: it composes
`this.modelMatrix` (host world ∘ pelvis translate ∘
attachment matrix ∘ root local ∘ scale fixup) and pushes it —
and until this build nothing uploaded the pushed value. So a
worn animesh was skinned under the setup-time frame: the
wearer's pelvis-translated placement (the **place frame**,
whose origin is the wearer's ground point). The composed
model differs from that frame by exactly the attachment
matrix ∘ root local — **the attachment placement** — so the
animesh's skeleton was rooted at the ground point instead of
hung on the attachment point (~0.92 m above it at the pelvis
point): the whole body on the ground between her feet, its
pelvis ~0.9 m below the anchor, correctly posed throughout.
The probe reads `this.modelMatrix` directly, which is why
three sessions of probe readings said "seated" while the
pixels sat on the floor. The wearer GL30 path is innocent
(its model genuinely is the setup-time frame) and the GL20
path is innocent (`DrawFast20` applies the uniform at draw
time, after the push). Before the skeleton separation a worn
animesh borrowed the wearer's skeleton and its model
genuinely was that frame — placement came for free; the
separated path kept the wearer path's submit discipline
while its model became a different matrix. Nessa's 10:36
hypothesis, confirmed in shape: the missing term is the
attachment placement's *delivery*, not the skeleton merge.

Firestorm has no such split to lose the term in:
`LLControlAvatar::matchVolumeTransform`
(llcontrolavatar.cpp:182-206) writes the attachment placement
into the control avatar's skeleton root world transform
itself (`mRoot->setWorldPosition`, :197;
`mRoot->setWorldRotation`, :198), so placement and palette
are one data path. §17 carries the term-by-term table.

## The fix (one seam, two call sites)

`ControlAvatar.drawPrim`'s GL30 passes (1 and 2) now call the
new seam `applyComposedModelToProgram$app_debug` immediately
after pushing `this.modelMatrix` and before `DrawRigged30`;
the seam re-applies the program's `uObjWorldMatrix` from the
stack top — the composed model — via the same
`glObjWorldApplyMatrix` the setup uses. Nothing else in the
draw changes: the composition, the palette, the joint buffer
upload, the probe hooks and their order are all untouched,
and the fix deliberately does **not** bake placement into the
jointWorld array (every other consumer of that array — the
probe included — reads it in skeleton space).

## The Avatar Center question (her 11:04 diagnosis)

Her own diagnosis — animesh attaches at **Avatar Center**, a
point that "carries no bones at all" — was traced term by
term (§17.6). Avatar Center is point 40, joint `mRoot` in
Firestorm's `avatar_lad.xml`, position/rotation zero: in
Firestorm its attachment frame **is** the avatar placement,
and the CAV root is placed by that frame ∘ the root's local
transform — no bone participates. Phoenix's skeleton gives
the boneless point an attachment matrix by construction
(`AvatarSkeleton.updateAttachmentMatrix`, bone-null branch:
the root bone's position ∘ the point's own offset — for
Avatar Center, translation (0, 0, 1.067)), so the composed
model for a centre-attached animesh is hostWorld ∘
T(0, 0, pelvisTerm ≈ +0.135) ∘ rootLocal — Firestorm's
placement within the pelvisTerm residue. **The composition
handles the boneless point; what it never got was delivery**
— the same missing upload as every other point. Her dog
(attached and detached repeatedly in her Firestorm session,
root `fd543a59…`, "created control av for 10 prims") is
placed correctly by this build's fix if the composed model
was the only missing term — her verdict will say. No
point-40 special case was added: the fence holds, and the
fix is point-independent.

## Rig proof — CavObjWorldSubmitTest (new, shape board, 1/1)

The twins-class worn fixture (pelvis point, host at
(100, 50, 20) rotated, palette pelvis converged to the
admitted override (−0.078, 0, 0.167)):

- The submission sequence is replayed on a production
  `MatrixStack` step for step: push host world, apply
  drawParts' pelvis translate in place → the setup-time
  capture **is** the place frame (elementwise, tol 1e-4).
- Under that frame the palette's pelvis lands at
  (99.664, 50, 19.308) — **0.903 m from the wearer's anchor**
  (the place-frame host pelvis): the pre-fix symptom, in
  numbers.
- Push the composed model and call production's seam → the
  applied matrix **is** the composed model, element for
  element (tol 0).
- Under the applied frame the pelvis lands at
  (100.013, 49.967, 20.206) — **0.093 m from the anchor**
  (the PlacementTest budget is 0.30; the device hostdelta
  band is ~0.107) — and the skeleton origin lifts by
  **0.967 m**, the attachment height the pre-fix submission
  dropped.

## Boards

- **Standard board: the exact baseline signature** (the four
  asset-dependent suites fail identically to every build on
  this line: AnimeshControlAvatarTest 12/3,
  WingDeltaHarnessTest 3/3, ShapeAnimCompositionHarnessTest
  4/4, BlendUnitDisciplineTest 3/3); everything else passes,
  incl. DiagLogDownloadsTest (6), TextScaleCompensationTest
  (139 checks), GlPerfControlsTest (ALL PASS),
  FaceMaterialMaskTest (3).
- **Shape board: fully green** — LockScaleSkeletonTest,
  CavLateFoldTest, SkeletonAtCreationTest, PlacementTest,
  PortPhase0Test, AnimeshControlAvatarTest 12/12,
  AnimeshDrawLivenessTest, WingDeltaHarnessTest,
  ShapeAnimCompositionHarnessTest, BlendUnitDisciplineTest,
  GeomProbeTest 7/7, DiagWornProbeTest 7/7,
  DiagPaletteAnimProbeTest 2/2, CavObjWorldSubmitTest 1/1.
  The 45/46/51/53 fence holds. (Note: GeomProbeTest's
  file-latch check failed on the first-ever board run in the
  fresh series-77 rig directory and passed alone and on every
  later run — the DiagLog latch clearing on a fresh fake
  Downloads state, not a code path this build touches; the
  two DiagLog changes are stamp literals.)

## Dex discipline

- `classes.dex` **byte-identical to build 67** (md5
  `f30dde5f9f2d2252375d57d514f4c130`, verified in the shipped
  APK).
- `classes2.dex` md5 `4a4c13cb7090cf9be99d6fcb54bfdf65`
  (build 67: `a3bd1918d8ced39ba10164a3bb36c49b`). At the
  compiled-class level, against the build-67 tree compiled
  through the same pipeline: **5 of 5,034 class files
  differ, none added or removed** — `DiagLog`,
  `DiagLog$Writer` (the stamps) and `ControlAvatar`,
  `ControlAvatar$1`, `ControlAvatar$2` (the fix).
- aapt2 link: resource symbols identical to series-71
  (9,991, no additions — no resource change), asserted by
  the link script.
- In-APK verification: badging 126 / "68", signer identical
  (SHA-256 `e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`),
  packaged dexes match the pipeline output md5-for-md5, and
  the packaged `classes2.dex` carries
  `applyComposedModelToProgram` and `DIAGLOG SESSION
  build=68`.

## Source delta (2 files + 1 test)

- `render/animesh/ControlAvatar.java` — the
  `RiggedMeshProgram30` import, the
  `applyComposedModelToProgram$app_debug` seam with its
  BUILD 68 comment, and one call in each GL30 pass of
  `drawPrim`. All staging hooks untouched.
- `DiagLog.java` — the two build-stamp literals 67 → 68.
- `build-tools/CavObjWorldSubmitTest.java` — **new** rig
  proof (series-77 pipeline scripts are the series-76 set
  with the number bumped, the icu4j-76.1.jar dependency name
  restored, and the link stamp at 126 / "68").

## What her next session will state

Install build 68 (update-installs over 37–67), wear her own
full-skeletal animesh, and screenshot it; then view Kathryn.

- **If the conviction is right:** the animesh sits at its
  attachment, posed — not on the ground between her feet;
  the dog stands beside her as it does in Firestorm;
  Kathryn's pelvis animesh reads visually connected at the
  pelvis. In the log (`Downloads/lumiya-debug-log.txt`,
  header build=68), her root's GEOM readings are unchanged —
  the probe always read the composed model — but for the
  first time they describe the pixels: `hostdelta`
  ≈ (0.01, −0.01, 0.107) is now what she sees.
- **If the animesh still lands on the ground:** the fix is
  falsified on device and the divergence is in the inputs at
  device time, not the composition or its delivery — the
  named next step is a DRAWFRAME staging line per CAV root
  (the draw-submitted frame beside the probe's), per the
  original commission's outcome 2.

Nothing here claims a confirmed fix. Her verdict decides, as
always.
