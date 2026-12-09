# Lumiya Phoenix — build 65 (TEST BUILD, never published)

One item on build 64's base: **the GEOM probe's `hostjoint`
refinement** named in `pelvis-anchor-audit.md` §9.5. Build
64's device session measured everything about the
misplaced-not-floating animesh except the frame side: GEOM's
`hostjoint` field (the host wearer's joint landing) filled
only when a prim's dominant joint was mPelvis, mKneeLeft or
mHead, and the case's linkset is dominated by face, groin and
limb bones — it fired **0 of 447 samples**, leaving the one
comparison that could state the misplacement unmeasured.
Build 65 fills `hostjoint` from the sample's **anchor** joint
on every attached-CAV sample. Everything else is build 64,
byte-for-byte where it counts (below).

Package `com.lumiyaviewer.lumiya.phoenix`, versionCode **123**,
versionName **"65"**, test keystore (signer SHA-256
`e6df23359ee89b2e933547c9d436ace6e9aa34f257d080c89f2c2871c6101d53`,
identical to builds 37–64; update-installs over them).
`classes.dex` byte-identical to builds 61/62/63/64.

## The change (probe only — no composition is touched)

- **Compose hook** (`ControlAvatar.diagGeomAttached`): besides
  the three joint landings it has recorded since build 63, it
  now records the host wearer's landing for the **anchor**
  joint — the attachment point's bone (mPelvis for a
  pelvis-attached piece), resolved by the same rule the draw
  hook has always applied to the line's `anchor` field (now
  factored into one helper both hooks use). The keeplast
  branch keeps the last attached composition's records, as
  before; the standalone hook clears the new record with the
  other three.
- **Probe** (`DiagGeom`): on attached/keeplast samples,
  `hostjoint` is the anchor record, whatever the prim's
  dominant joint is. When no anchor record exists, the
  build-63/64 rule stands as fallback (the host's landing for
  the dominant joint, for the three recorded joints). Two
  fields are **appended** to the GEOM line — existing fields
  keep their names, order and meaning:
  - `cavland` — the CAV's own anchor-joint **world** landing
    (`model ∘ ajw`; `ajw` alone is skeleton-space);
  - `hostdelta` — `cavland − hostjoint`: the frame-side
    displacement §9.5 names, stated per sample. If it reads
    ≈ 0 across a session, the frame is acquitted and the
    residue is authored (item-side); if it is a constant
    non-zero vector, that vector *is* the displacement.
- **Log stamp**: the DiagLog header/SESSION literals move
  from `build=64` to `build=65` (the log must name the build
  that wrote it — the same stamp update every build makes).
  The sink itself — eager open on session start, canonical
  `Downloads/lumiya-debug-log.txt`, counted failures, no
  permanent latch — is build 64's, unchanged.

Untouched: BINDCENSUS, the sampling discipline (gate before
compute, per-prim debounce + 1200-draw heartbeat, 5/s global
cap, 1500-line session cap), the build-62 controls, the
build-63 text compensation, and all composition / routing /
skeleton code — the builds 45/46/51/53 fence is not
approached. The classes-jar delta against build 64 is
confined to the three edited source files' classes —
`DiagLog` + `DiagLog$Writer` (the stamp), `DiagGeom` + its
two inner classes, `ControlAvatar` + one synthetic inner
class; 7 class files, nothing added or removed (5,248
entries both sides).

## Pipeline identity (before any edit)

The series-74 pipeline on the *unmodified* build-64 tree
reproduces build 64's shipped dexes exactly (`classes.dex`
md5 `f30dde5f9f2d2252375d57d514f4c130`, `classes2.dex` md5
`779d546b44b0af307ad391542952ca8b` — the latter is build
64's packaged value).

## Rig proof — GeomProbeTest (g), new

- **Groin-dominant fixture** (the §9.5 case's shape): a mesh
  whose dominant joint is mGroin, anchored at mPelvis, sampled
  under a translated model with an anchor record present.
  `hostjoint` is the anchor record verbatim (build 64 printed
  `-` for this prim), `cavland` is `model ∘ ajw` to the
  centimetre, and `hostdelta` is their exact difference. The
  skinning product itself still lands the representative
  vertex on the groin joint.
- **No anchor record**: the same prim gets no `hostjoint`
  (the fallback knows only pelvis/kneeL/head) and no
  `hostdelta`, while `cavland` is still stated.
- **Old cases do not regress**: a head-dominant prim *with*
  an anchor record takes the anchor's landing (the build-65
  rule); the same prim *without* one falls back to build
  64's rule and takes the host's head landing. Test (a)'s
  pelvis-dominant standard bind asserts `cavland` and a
  vanishing `hostdelta` alongside its build-63 assertions.

Full boards at build 61–64's signature; shape board fully
green including `GeomProbeTest` (7) and the animesh fence
suites. Full evidence: `build65-notes.md` in
`~/workspace/lumiya-rebuild-work/`.

## Reading the device result

Install 65 over 64 (same signer). Enter the 3D view once —
that alone leaves **`Downloads/lumiya-debug-log.txt`** with
the `build=65` header (the build-64 logger behaviour). A
session in view of the misplaced animesh wearer then produces
GEOM lines whose `hostjoint` is populated on **every**
attached sample, beside `ajw`, the new `cavland`, and
`hostdelta` — the first log that can state the piece's
offset from its wearer as a number. (If the canonical file is
ever absent, the foreign-file residual from build 64 still
applies: look for `lumiya-debug-log (1).txt`, whose first
line names it as the log.)
