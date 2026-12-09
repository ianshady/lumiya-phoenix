# Lumiya Phoenix — build 66 (TEST BUILD, never published)

Build 66 widens the diagnostic instrument per
`pelvis-anchor-audit.md` §10. Build 65's session acquitted the
CAV path for both of Nessa's latest symptoms — the pictured
wearer's pelvis piece "on the floor" and her transparent
arm/leg attachments — because GEOM samples CAV roots only and
no field anywhere records alpha. Build 66 closes both gaps.
**Staging only: no rendering or composition code changes; the
builds 45/46/51/53 fence is untouched.** Everything else is
build 65 — the build-62 controls, the build-63 text
compensation and BINDCENSUS, the build-64 DiagLog, the
build-65 GEOM refinement (GEOM's fields are unchanged in name,
order and meaning; the new lines are additive).

- Package `com.lumiyaviewer.lumiya.phoenix`, versionCode
  **124**, versionName **"66"**, test keystore (signer
  identical to builds 37–65; update-installs over them).
- **The log file is `Downloads/lumiya-debug-log.txt`** — the
  canonical name build 64's logger established, unchanged;
  DiagLog's build stamps now read 66.
- Series-75 pipeline in `build-tools/` (`compile-75.sh` /
  `compile-tests-75.sh` / `make-classes-jar-75.py` /
  `d8-75.sh` / `link-75.sh` / `assemble-75.py`).

## Item 1 — GEOMW, the wearer-path landing probe (§10.3)

Landing samples for pelvis-attached prims on the two non-CAV
paths GEOM cannot see, from hooks in `DrawableAttachments.Draw`:

- **branch=rigged30 / rigged20** — wearer-skinned rigged
  attachments. GL30 samples before the draw from the wearer
  skeleton's joint-world array; GL20 samples after the draw
  from the mapped matrices the draw consumed (GEOM's source
  rule; the probe never calls `UpdateRiggedMatrices`).
- **branch=rigid** — rigid attachments, sampled with the model
  snapshot taken before the attachment-matrix push; the prim's
  landing is `model ∘ attachmentMatrix ∘ primWorld`.

Line (one per sample; fields mirror GEOM's where they
translate):

```
GEOMW path=wearer branch=rigged30|rigged20|rigid wearer=<avatar uuid>
  point=<name> pointid=<id> prim=<uuid> mesh=<uuid|->
  modelorg=<x,y,z> gl=30|20|- joint=<bone|-> slot=<n|-1>
  w=<w|-> face=<n|-1> vert=<n|-1> vbind=<x,y,z|->
  vland=<x,y,z> jointland=<x,y,z> anchorland=<x,y,z>
  delta=<x,y,z> anchordelta=<x,y,z> anchor=<bone>
  ajw=<x,y,z> ainvbind=<x,y,z|-> abind=<x,y,z|-> abindshape=<x,y,z|->
```

`vland` is the representative vertex's world landing via the
full skinning product (rigid: the prim's own world origin);
`anchorland` is the wearer's anchor-joint (mPelvis) landing;
**`anchordelta` is the decider number** — a piece lying on the
floor under a standing wearer reads `anchordelta` z ≈
−(pelvis height). Discipline is GEOM's, on its own counters:
gate before compute, first sample per prim always emits,
state-change/1200-draw heartbeat at most once per second per
prim, global non-first cap 5/s, session cap 1500.

## Item 2 — ALPHA, the worn-prim alpha census (§10.4)

At a worn prim's first draw — and again whenever its
classification changes (TE-driven churn, material resolution
landing; debounced 1 s per prim, global cap 5/s, session cap
1500) — one line per prim, censusing **all three paths**
(hooks at the top of `DrawableObject.Draw` / `DrawRigged` /
`DrawRigged30`; unattached objects are never censused):

```
ALPHA path=cav|wearer|rigid wearer=<avatar uuid> root=<uuid>
  prim=<uuid> mesh=<uuid|-> nf=<n>
  f<j>{wa=<a> [mat=<asset uuid> mode=OPAQUE|MASK|BLEND|unresolved fa=<a>]
        ea=<a> cls=cull|opaque|blend txa=0|1} ...
```

Per geometry face: `wa` is the stored **wire** alpha (the TE
colour in the raw, pre-material draw params); `mat`/`mode`/
`fa` are the render material's asset, glTF alpha mode and
baseColorFactor alpha when the face carries one; `ea` is the
**effective** alpha of the colour `DrawablePrim` actually
stored — the exact quantity the α0 gate consumes; `cls` is the
gate's own verdict via `getFaceRenderMask` (cull = mask 0,
opaque = 1, blend = 2); `txa` is the texture's alpha-layer
flag, the gate's second input. One line therefore states which
quantity a transparent face carries at draw: wire-zero
(wa=0), material-zeroed (wa=1, fa=0, BLEND), or gate-culled
despite a live wire.

## Pipeline identity (before any edit)

The series-75 pipeline on the *unmodified* build-65 tree
reproduced build 65's shipped dexes bit-for-bit:
`classes.dex` md5 `f30dde5f9f2d2252375d57d514f4c130`,
`classes2.dex` md5 `635547667045f5338ad0ed1f52c3126f`.
javac 0 errors of 1,908 sources; classes jar 5,248 entries.

## Rig proof — DiagWornProbeTest (new, shape board, 7/7)

- **GEOMW rigged:** a pelvis-weighted vertex planted 0.25 m
  off the joint reads back `delta = anchordelta =
  (0.250, 0, 0)` under a translated model.
- **GEOMW rigid:** a prim at the wearer's ground level reads
  `anchordelta = (0, 0, −1.067)` — the floor as a number.
- **ALPHA per mode** (sleeves mesh, driven through the real
  `withGLTFMaterials` pass; every `cls` cross-checked against
  `getFaceRenderMask` on the real stored colour): wire α 0
  culls under BLEND fa=0, MASK fa=1 and OPAQUE fa=0 alike; at
  wire α 1, OPAQUE fa=0 is rescued by Correction 30 (ea=1,
  opaque), BLEND fa=0 zeroes the face (ea=0, cull), MASK
  fa=0.5 halves it (ea=0.502, blend). No-material and
  unresolved-material faces print wa=ea and `mode=unresolved`
  respectively; cav/wearer/rigid paths all named; unattached
  objects never censused; classification changes re-emit after
  the debounce.
- Boards: standard board at the exact baseline signature (the
  four asset-dependent suites fail identically at 12/3, 3/3,
  4/4, 3/3, as on every build on this line); shape board fully
  green, fence suites included (AnimeshControlAvatarTest
  12/12).
- Dex discipline: `classes.dex` byte-identical to build 65.
  `classes2.dex`: class list +3 (`DiagAlpha`, `DiagAlpha$State`,
  `DiagAlpha$State-IA`); at the compiled-class level, 5,022 of
  5,032 class files byte-identical — the delta is exactly the
  eight class files of the seven touched sources (DiagLog +
  its Writer, DiagGeom, DrawableObject, DrawableAttachments,
  DrawablePrim + its Companion, SLObjectInfo) plus the two new
  DiagAlpha class files, verified against a reverse-edited
  pre-edit tree compiled through the same pipeline.

## Reading the device result

In view of the pictured wearer, the next session's log states:

- for any **non-CAV pelvis piece** (wearer-skinned or rigid),
  a GEOMW line whose `anchordelta` z is ≈ −1.0…−1.1 if the
  piece is on the floor, or ≈ 0 if it rides at her pelvis —
  the measurement build 65 could not make;
- for the **arm/leg attachments**, an ALPHA line per prim
  (whichever path they take) stating, per face, whether the
  transparency is wire-authored (wa=0), material-driven
  (mode + fa), or a gate cull of a live wire (wa=1, ea=0, no
  material entry) — and `txa` says whether the texture's own
  alpha layer is in play.

Her verdict decides, as always.
