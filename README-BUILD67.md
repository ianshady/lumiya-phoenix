# Lumiya Phoenix — build 67 (TEST BUILD, never published)

Build 67 is the staging build `pelvis-anchor-audit.md` §14.6
named and Nessa approved on 2026-12-08 ("Build the palette +
animation staging"). Build 66's sessions left exactly one
unmeasured quantity in the Kathryn case: the palette's pose
content. GEOM's emission key (branch|attachId|skeleton|
reconcile version) carries no palette content, so a control
avatar whose palette falls to bind mid-session — the one state
consistent with her screenshot — is invisible to the staging,
and no probe recorded the ObjectAnimation stream itself
(§8.3's standing gap). Build 67 closes both gaps and raises
the ALPHA census cap that truncated build 66's first session.
**Staging only: no rendering or composition code changes; the
builds 45/46/51/53 fence is untouched.** Everything else is
build 66 — the build-62 controls, the build-63 text
compensation and BINDCENSUS, the build-64 DiagLog, the
build-65 GEOM refinement, the build-66 GEOMW + ALPHA.

- Package `com.lumiyaviewer.lumiya.phoenix`, versionCode
  **125**, versionName **"67"**, test keystore (signer
  identical to builds 37–66; update-installs over them).
- **The log file is `Downloads/lumiya-debug-log.txt`** —
  unchanged; DiagLog's build stamps now read 67.
- Series-76 pipeline in `build-tools/` (`compile-76.sh` /
  `compile-tests-76.sh` / `make-classes-jar-76.py` /
  `d8-76.sh` / `link-76.sh` / `assemble-76.py`). Run on the
  unmodified build-66 tree first, it reproduced build 66's
  shipped dexes bit-for-bit (`classes.dex` md5
  `f30dde5f9f2d2252375d57d514f4c130`, `classes2.dex` md5
  `1ed859e5415bf5e3aa522d8ca951b538`).

## Item 1 — the palette-content term in the GEOM state key (§14.6)

`ControlAvatar`'s GEOM draw hook now also passes the CAV
anchor joint's jointWorld translation quantised to centimetres
(an O(1) read of three floats out of the array the draw is
about to consume; the probe still never calls
UpdateRiggedMatrices), and `DiagGeom` folds it into the
emission state key and appends it to the line as the trailing
`pkey` field. Existing GEOM fields keep their names, order and
meaning. A palette falling to (or recovering from) bind moves
the anchor by decimetres while branch, attachment, skeleton
identity and reconcile version stand still — and now forces
fresh GEOM lines for the root's prims. Rate discipline is
unchanged: gate before compute, first sample per prim always
emits, state change or 1200-draw heartbeat at most once per
second per prim, global non-first cap 5/s, session cap 1500.

## Item 2 — ANIM, the ObjectAnimation stream census (§8.4)

New class `DiagAnim`, sampled from `ControlAvatar` at the end
of `updateAnimations` (every consumption transition) and from
a per-frame poll in `maybeUpdateAnimations` gated on O(1)
integer proxies (so the baseline of a never-signalled root, a
signal stored on a volume the consumption union never visits,
and animation data landing are all stated). One line per
control-avatar root, on change only:

```
ANIM root=<uuid> playing=0|1 sig=<anim uuid:seq,...|->
  run=<anim uuid:seq | anim uuid:seq:nodata | anim uuid:0:stopped,...|->
```

`sig` is the signalled set **as stored** on every volume of
the linkset — what the sim delivered, consumed or not. `run`
is the consumed set as `updateAnimations` tracks it: a plain
seq means consumed and started (data loaded); `:nodata` means
the sequence is tracked but its animation data has not loaded
(the deferred-start / A-S1 shape); `0:stopped` means
signalled-then-stopped. The readings split §8.3's open pair:
sig empty all session → never signalled; sig names X and run
never does → signalled, never consumed; run stuck at
X:nodata → consumed, never started. First sample per root
always emits (a never-signalled root earns `sig=- run=-`),
changes debounce 1 s per root under a global non-first cap of
5/s, session cap 1500 with a single `ANIM capped=1500` note;
a change the debounce turns away is not consumed and fires on
a later frame.

## Item 3 — ALPHA session cap 1500 → 6000

Build 66's first session hit the cap mid-file (§11: file line
2868 of 4083), leaving late-appearing prims uncensused. The
change-only discipline is unchanged (first draw + classification
change, 1 s per-prim debounce, global 5/s); the higher cap
buys coverage of long sessions, not more churn per prim. The
`ALPHA capped=6000` note prints the cap, so a truncated census
is always self-declaring in the log.

## Rig proof — DiagPaletteAnimProbeTest (new, shape board, 2/2)

- **Palette fall forces GEOM emission:** a fixture CAV at the
  admitted anchor (−0.078, 0, 0.167 — Kathryn's winner) earns
  its first GEOM line (`pkey=-8,0,17`); an unchanged redraw is
  gated out; the palette then falls to bind (0,0,1.067) with
  branch, attachment, skeleton and reconcile version untouched
  — the fall inside the interval is debounced (not consumed),
  and after the interval a fresh line is forced:
  `pkey=0,0,107`, ajw and vland at bind.
- **ANIM readings:** one fixture CAV reads all three ways —
  baseline `sig=- run=- playing=0` (never signalled, a positive
  line); after an ObjectAnimation lands on the root and is
  consumed, `sig=<uuid>:7 run=<uuid>:7:nodata playing=1`
  (consumed, data never loads in the rig — not started); a
  second signal stored on an unflagged child the consumption
  union never visits appears in `sig` and never in `run`
  (signalled, never consumed).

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
  DiagPaletteAnimProbeTest 2/2. The 45/46/51/53 fence holds.

## Dex discipline

- `classes.dex` **byte-identical to build 66** (md5
  `f30dde5f9f2d2252375d57d514f4c130`, verified in the shipped
  APK).
- `classes2.dex` md5 `a3bd1918d8ced39ba10164a3bb36c49b`
  (build 66: `1ed859e5415bf5e3aa522d8ca951b538`). Class list:
  **+3, none removed** — `DiagAnim`, `DiagAnim$State`,
  `DiagAnim$State-IA` (D8's synthetic accessor). At the
  compiled-class level, against the pre-edit tree compiled
  through the same pipeline: **5,022 of 5,032 class files
  byte-identical**; changed (10): `DiagLog`, `DiagLog$Writer`,
  `DiagAlpha`, `DiagAlpha$State`, `DiagGeom`,
  `DiagGeom$Selection`, `DiagGeom$State`, `ControlAvatar`,
  `ControlAvatar$1`, `ControlAvatar$2` — exactly the
  compilation units of the touched sources; added (2 class
  files): `DiagAnim`, `DiagAnim$State`.
- aapt2 link: resource symbols identical to series-71 (9,991,
  no additions — no resource change), asserted by the link
  script.
- In-APK verification: badging 125 / "67", signer identical
  (SHA-256 `e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`),
  and the packaged `classes2.dex` carries the staging strings
  (`ANIM root=`, `pkey=`, `DIAGLOG SESSION build=67`,
  `ANIM capped=`, `ALPHA capped=`).

## Source delta (5 files + 1 new + 1 test)

- `DiagLog.java` — the two build-stamp literals 66 → 67.
- `render/DiagGeom.java` — the palette-key overload of
  `sample$app_debug` (the build-63/65 signature delegates with
  a constant term), the effective key in the gate, the
  trailing `pkey` field.
- `render/DiagAnim.java` — **new**, the stream census.
- `render/DiagAlpha.java` — `SESSION_CAP` 1500 → 6000.
- `render/animesh/ControlAvatar.java` — the draw hook's
  palette-term computation; the ANIM sample/poll helpers and
  their two call sites (`updateAnimations`,
  `maybeUpdateAnimations`).
- `build-tools/DiagPaletteAnimProbeTest.java` — **new** rig
  proof (series-76 pipeline scripts are the series-75 set with
  the number bumped and the link stamp at 125 / "67").

## What her next session will state

One short session in view of Kathryn (wearer
`2a866f13-9cad-4d76-9fdd-93721244391a`; her set rezzes as root
`28e4a0be-9e70-eed3-1a88-2718ce9522ee` if she wears the same
product):

- **If the bind-freeze candidate is real:** GEOM lines for her
  root appear **mid-session** — the palette fall is now a state
  change — with `ajw` still the admitted (−0.078, 0, 0.167),
  low prims' `vland` dropping ~1.0 m while `hostdelta` holds
  ≈ (0.01, −0.01, 0.107), and `pkey` stepping as the palette
  content moves. Her root's ANIM line states the stream side
  of the same interval: `sig=-` throughout (never signalled →
  the wag was never asked for; item-side), or `sig` naming an
  animation whose `run` entry is absent (signalled, never
  consumed) or stuck at `:nodata` (the A-S1 deferred start).
- **If it is not:** no mid-session GEOM lines for her root
  while the fragment shows, and her ANIM line reads healthy
  (`sig` and `run` agreeing, plain seq) — the bind candidate
  closes and the fragment is authored geometry, item-side.

Nothing here claims a fix. Her verdict decides, as always.
