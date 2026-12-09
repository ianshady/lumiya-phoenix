# Lumiya Phoenix — build 6.9 (RELEASE build)

Build 6.9 is build 68 with **all diagnostic logging and staging
removed** — the clean release build, following the line's own
clean-build precedent (builds 56/61: probes stripped, production
changes in). Nessa confirmed build 68's placement fix on device
2026-12-08 (11:20–11:23 MST: "its fixed — Kathryn has her
attachment corrected and moving with her animations as it
should"; her own worn animesh works; placements fine) and
directed: "remove logging and push this release." From this
release on, build numbers carry a decimal point: this is
**6.9**, not 69 (versionCode is unchanged as Android's internal
counter: **127**).

- Package `com.lumiyaviewer.lumiya.phoenix`, versionCode
  **127**, versionName **"6.9"**, test keystore (signer
  identical to builds 37–68; update-installs over them).
- **No debug log is written.** DiagLog and the Downloads
  `lumiya-debug-log.txt` machinery are gone entirely, as are
  all probes that fed it.
- Series-78 pipeline in `build-tools/` (`compile-78.sh` /
  `compile-tests-78.sh` / `make-classes-jar-78.py` /
  `d8-78.sh` / `link-78.sh` / `assemble-78.py`). Pipeline
  identity proven first: the series-77 pipeline on the
  unmodified build-68 tree reproduced build 68's shipped
  dexes bit-for-bit (`classes.dex` md5
  `f30dde5f9f2d2252375d57d514f4c130`, `classes2.dex` md5
  `4a4c13cb7090cf9be99d6fcb54bfdf65`).

## What was stripped

Removed outright (files deleted):
- `com.lumiyaviewer.lumiya.DiagLog` — the Downloads log sink,
  its eager open in `WorldViewActivity.onResume`, and its
  build stamps.
- `render.DiagGeom` (GEOM + GEOMW + the build-67 palette
  `pkey` term), `render.DiagAlpha` (ALPHA census),
  `render.DiagAnim` (ANIM stream census).

Removed from call sites (deletion-only edits; zero lines added
in any file):
- `ControlAvatar`: the DiagAnim staging block (proxies,
  signalled/consumed views, sample + poll) and its two call
  sites; the DiagGeom compose records (fields, land/anchor
  helpers, attached/keeplast/standalone hooks) and the two
  draw emissions. The build-68 seam
  `applyComposedModelToProgram$app_debug` and both GL30 call
  sites are **untouched**.
- `DrawableAttachments`: the DiagGeom import, the GEOMW
  wearer helpers, and the rigged30 / rigged20 / rigid sample
  blocks in the draw loops.
- `DrawableObject`: the three DiagAlpha first-draw census
  calls; the `diagMeshData$app_debug` /
  `diagDrawablePrim$app_debug` accessors.
- `DrawablePrim`, `DrawableGeometry`: the probe accessor
  chain (`diagMeshData$app_debug`, the `diagAlpha*` face
  accessors).
- `MeshData`: BINDCENSUS — the census fields, the
  constructor's capture locals and capture statements, the
  census method and its `setMeshId` trigger, and the
  `diagRiggingData$app_debug` accessor.
- `MeshRiggingData`, `MeshFace`: the probe accessors
  (`diagJoints$app_debug`, `diagJointMatrices$app_debug`,
  `diagMappedJointMatrices$app_debug`,
  `diagPositions$app_debug`, `diagInfluences$app_debug`).
- `SLObjectInfo`: the `diagRawDrawParams$app_debug`
  accessor (the `rawDrawParams` field itself is production
  and stays).
- `WorldViewActivity`: the eager `DiagLog.openSession` call
  in `onResume`.

Kept deliberately: rig/test views with no Diag dependency
(`getSequenceInfos`, `getAnimatedVolumeIDs`,
`getRootWorldState`, …), `AvatarAnimationState`'s
`hasAnimationData$app_debug` (a plain accessor in a
Kotlin-metadata class; its only caller was the ANIM probe,
and it carries no logging), and the `SLAvatarAppearance`
DetachDiag `Debug.Printf` lines (build-56 baseline, as in
build 61). The four probe-only rig tests (GeomProbeTest,
DiagWornProbeTest, DiagPaletteAnimProbeTest,
DiagLogDownloadsTest) are excluded from the series-78 test
boards; they test the removed probes.

Everything else is build 68 exactly: the placement seam fix,
the build-62 texture-size and render-scale controls, the
build-63 text compensation, and every accumulated fix back
through the published build 37.

## Boards

- **Shape board: fully green** — LockScaleSkeletonTest,
  CavLateFoldTest, SkeletonAtCreationTest, PlacementTest,
  PortPhase0Test, AnimeshControlAvatarTest 12/12,
  AnimeshDrawLivenessTest, WingDeltaHarnessTest,
  ShapeAnimCompositionHarnessTest, BlendUnitDisciplineTest,
  CavObjWorldSubmitTest 1/1. The builds 45/46/51/53 fence
  holds.
- **Standard board: the exact baseline signature** — the
  four asset-dependent suites fail identically to every
  build on this line (AnimeshControlAvatarTest 12/3,
  WingDeltaHarnessTest 3/3, ShapeAnimCompositionHarnessTest
  4/4, BlendUnitDisciplineTest 3/3, the known asset-fixture
  NPE); everything else passes, incl. WhatsNewTest,
  GlPerfControlsTest (ALL PASS), TextScaleCompensationTest
  (139 checks), FaceMaterialMaskTest.

## Dex discipline

- `classes.dex` byte-identical to build 68 (md5
  `f30dde5f9f2d2252375d57d514f4c130`, verified in the shipped
  APK) — the stripped classes all lived in `classes2.dex`.
- Shipped-APK string check (both dexes): `DiagLog`,
  `DiagGeom`, `DiagAlpha`, `DiagAnim`, `DIAGLOG`,
  `BINDCENSUS`, `lumiya-debug-log` — **0 occurrences each**;
  `applyComposedModelToProgram` (the build-68 seam) present.
- aapt2 link: resource symbols identical to series-71
  (9,991, no additions — no resource change), asserted by
  the link script.
- In-APK verification: badging 127 / "6.9", signer identical
  (SHA-256 `e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`),
  `apksigner verify` passes.

## Publication

Published to https://github.com/ianshady/lumiya-phoenix as
release `build-6.9` (tag `build-6.9`), superseding build 37
as the baseline of record. The repository's main carries
this cleaned source; the test keystore is gitignored and is
not in the commit.
